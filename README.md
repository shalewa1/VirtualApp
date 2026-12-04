# VirtualAppPubg

A fork of [VirtualApp](https://github.com/asLody/VirtualApp) modified to run PUBG Mobile inside a virtualized Android environment.

---

## How virtualization works

VirtualAppPubg is a full Android framework virtualization layer that runs guest APKs without system installation. The architecture intercepts system services at the Binder level using dynamic proxies and reflection.

### Stub process architecture

The host manifest declares 13 stub process slots (`:p0` through `:p12`), each containing:
- A `StubContentProvider` that bootstraps the guest application
- `StubActivity` components (themed and translucent variants) that host guest activities
- Isolated task affinities (`com.virtualapppubg.vt0` through `vt12`)

When launching a guest app, `VActivityManagerService.queryFreeStubForProcess()` allocates a free stub slot â€” either an unused stub, one with a stale OS process (which gets killed), or an idle virtual process (20+ seconds old with no activities).

### Guest app startup flow

1. **Process spawn**: `VActivityManagerService.performStartProcessLocked()` triggers the stub ContentProvider in the target process
2. **Attachment**: `ContentProvider.onCreate()` calls `VClientImpl.bindApplication(pkg, processName)`
3. **Native hooks**: `IOHook.hookNative()` sets up native-level interception; `IOHook.disablePointerTagging()` disables MTE
4. **Storage setup**: Creates per-app data directories and registers `IOHook.redirect()` mappings for `/data/data/<pkg>`, external storage, and OBB paths
5. **LoadedApk rewriting**: `fixLoadedApk()` creates a custom ClassLoader loading the guest APK (plus splits and shared libraries), then patches `mAppDir`, `mDataDir`, `mLibDir` fields to virtual paths
6. **Application creation**: `LoadedApk.makeApplication()` instantiates the guest Application and attaches it to ActivityThread
7. **Provider/receiver installation**: Guest ContentProviders are instantiated; static BroadcastReceivers are registered dynamically with synthetic action names

### Activity launch redirection

When the guest calls `startActivity()`:

1. `Hook_StartActivity` intercepts the call
2. `VirtualCore.resolveActivityInfo()` looks up the target in the virtual package database
3. `VActivityManager.redirectTargetActivity()` returns a stub activity from the host manifest
4. The real Intent is wrapped in `V.Extra.TargetIntent` with the stub as the visible target
5. `HCallbackHook` intercepts `ActivityThread.mH` messages (`LAUNCH_ACTIVITY` / `EXECUTE_TRANSACTION`), extracts the real Intent, and replaces the stub ActivityInfo with the guest's real ActivityInfo

### Identity spoofing

The guest app sees:
- **Package name**: Its original package name (e.g., `com.tencent.ig`)
- **UID**: `Process.myUid()` for all virtual apps, making them appear to share the same UID space
- **Process name**: Spoofed via `Process.setArgV0()` and `DdmHandleAppName`
- **User ID**: Always 0 (UserManager hooks ensure this)

In reality, it runs as the host package in a stub process with all system calls intercepted.

---

## Private API hooks

The framework hooks 36+ Android system services via `ServiceManager.sCache` injection and dynamic proxying (`Proxy.newProxyInstance`). No root is required â€” all interception is done through reflection on hidden framework fields.

### PackageManager (`IPackageManager`)

**Hook target**: `ActivityThread.sPackageManager`, ServiceManager `"package"` service

| Method | Spoofed behavior | Purpose |
|--------|-----------------|---------|
| `getPackageInfo()` | Returns `PackageInfo` from `VPackageManager`; patches signatures via `getHostPackageInfoInternal()` | Make guest APKs appear as installed packages |
| `getApplicationInfo()` | Returns `ApplicationInfo` with `FLAG_SYSTEM` for GMS packages | App metadata queries |
| `queryIntentActivities()` | Merges virtual package results with system results | Intent resolution finds virtual components |
| `checkPermission()` | Returns `PERMISSION_GRANTED` for virtual apps | Grant permissions without system grant |
| `checkSignatures()` | Returns signature match for virtual apps | Pass GMS signature verification |
| `getPackageUid()` | Returns `Process.myUid()` for virtual packages | UID queries return consistent values |
| `getPackagesForUid()` | Returns all virtual packages + GMS packages | Makes apps appear to share UID space |

**Signature spoofing** (`GmsSigFix`): Copies `PackageInfo.signatures` (pre-API 28) or `signingInfo` (API 28+) from the host's real PackageInfo to pass Play Integrity checks.

### ActivityManager (`IActivityManager`)

**Hook target**: `ActivityManager.IActivityManagerSingleton`, `ActivityManagerNative.gDefault`, ServiceManager `"activity"`

| Method | Spoofed behavior | Purpose |
|--------|-----------------|---------|
| `startActivity()` | Wraps Intent in `V.Extra.TargetIntent`, redirects to stub activity | Launch guest activities via manifest-declared stubs |
| `bindService()` / `startService()` | Routes to `VActivityManager` for virtual services | Service lifecycle management |
| `registerReceiver()` | Rewrites IntentFilter actions, wraps in `ProxyIIntentReceiver` | Dynamic receiver registration |
| `broadcastIntent()` | Sets `requiredReceiverPermission` to `VirtualCore.getPermissionBroadcast()` | Broadcast isolation |
| `getContentProvider()` | Returns mock `ContentProviderHolder` with proxy hooks for GMS providers | Provider interception |
| `getRunningAppProcesses()` | Rewrites `processName` and `pkgList` for virtual processes | Process list spoofing |

**Handler callback hook** (`HCallbackHook`): Intercepts `ActivityThread.mH` messages:
- `LAUNCH_ACTIVITY` (100) / `EXECUTE_TRANSACTION` (159): Extracts real Intent, replaces stub ActivityInfo
- `CREATE_SERVICE` (114): Initializes GMS classloader fixes

### Account Manager (`IAccountManager`)

**Hook target**: ServiceManager `"account"` via `HookAccountBinder`

| Method | Spoofed behavior | Purpose |
|--------|-----------------|---------|
| `getAccounts()` | Returns `VAccountManager.getAccounts()` | Virtual account isolation |
| `addAccountExplicitly()` | Stores in `VAccountManager` | Account creation goes to virtual storage |
| `getPassword()` / `getUserData()` | Returns from virtual storage; generates synthetic data for GMS keys | Credential storage |
| `peekAuthToken()` | Generates synthetic JWT for `audience:` tokens | OAuth flow support |

**Synthetic data generation**: For GMS queries, generates fake `GoogleUserId` (`"1044" + hash(account.name) + "4961"`), `SCOPES`, `EXP` (30 days ahead), and permission grants.

### Device identifiers

**TelephonyPatch** (ITelephony via `"phone"` service):
- `getDeviceId()`, `getImei()`, `getMeid()`, `getSubscriberId()` â€” return null
- `getCellLocation()`, `getLine1NumberForDisplay()` â€” intercepted

**DeviceIdentifiersPatch** (IDeviceIdentifiersPolicyService, Android 10+):
- `getSerialForPackage()`, `getSerial()` â€” return `"unknown"`
- Replaces guest package names with host package in all calls

### Storage services

**MountServicePatch** (IMountService/IStorageManager via `"mount"`/`"storage"`):
- `getVolumeList()`: Calls `VirtualStorage.rewriteVolumes()` to redirect volume paths
- `mkdirs()`: Intercepts directory creation for path redirection

**AppOpsManagerPatch** (IAppOpsService via `"appops"`):
- Replaces UID and package names in `checkOperation`, `noteOperation`, `startOperation`
- Forces `checkPackage` to return 0 (success)
- Auto-allows storage operations (codes 59, 60, 81, 82, 83)

### Content providers

**ProviderHook.fixExistingProviders()**: Patches `ActivityThread.mProviderMap` to wrap all `IContentProvider` instances:
- `settings` â†’ `SettingsProviderHook` (device identity spoofing)
- `gservices` / `com.google.android.gsf.gservices` â†’ `GservicesProviderHook` (fake `android_id`, `google_play_services_version`)
- `downloads` â†’ `DownloadProviderHook` (path virtualization)

### Permissions

**Hook_CheckUidPermission**: Grants most permissions for `myUid`, system (1000), and root (0). Denies `INTERACT_ACROSS_USERS` and `INTERACT_ACROSS_USERS_FULL` to prevent detection.

---

## Storage layout

### Internal data directory structure

Guest apps get isolated storage under the host's private directory:

```
/data/user/0/{hostPkg}/app_VApps/{guestPkg}/
    apk/
        base.apk              # Copied guest APK
    lib/                      # Extracted native .so files
    dalvik-cache/             # DEX optimization cache
    cache/
    files/
    databases/
    shared_prefs/
```

For cloned instances, a suffix is appended:
```
/data/user/0/{hostPkg}/app_VApps/{guestPkg}_c1/   # Clone index 1
```

### External storage structure

Virtual external storage root:
```
/storage/emulated/0/Android/data/{hostPkg}/files/Storage/0/
    Android/
        data/{guestPkg}/files/
        data/{guestPkg}/cache/
        obb/{guestPkg}/
        media/{guestPkg}/
    DCIM/, Download/, Documents/, Movies/, Music/ ...
```

### Path redirection mappings

`VClientImpl.setupStorage()` registers these `IOHook.redirect()` mappings:

| Guest path | Redirected to |
|-----------|---------------|
| `/data/data/{guestPkg}` | `{hostData}/app_VApps/{guestPkg}` |
| `/data/user/0/{guestPkg}` | `{hostData}/app_VApps/{guestPkg}` |
| `/data/user_de/0/{guestPkg}` | `{hostData}/app_VApps/{guestPkg}` |
| `/data/data/{guestPkg}/lib` | `{appInfo.libDir}` |
| `/storage/emulated/0/Android/data/{guestPkg}` | `{virtualExtRoot}/Android/data/{guestPkg}` |
| `/storage/emulated/0/Android/obb/{guestPkg}` | `{virtualExtRoot}/Android/obb/{guestPkg}` |
| `/sdcard/Android/data/{guestPkg}` | (same as above) |

`VirtualStorage.getRealStorageAliases()` covers all known mount points: `/storage/emulated/{userId}`, `/storage/self/primary`, `/sdcard`, `/mnt/sdcard`, `/mnt/runtime/*/emulated/{userId}`, `/mnt/user/{userId}/primary`, `/mnt/pass_through/{userId}/emulated/{userId}`.

### LoadedApk field patching

Beyond native redirection, `fixLoadedApk()` patches Java framework objects directly:

```java
apk.mAppDir  = appInfo.apkPath;
apk.mResDir  = appInfo.apkPath;
apk.mDataDir = appInfo.dataDir;
apk.mLibDir  = appInfo.libDir;
apk.mDataDirFile                  = new File(appInfo.dataDir);
apk.mDeviceProtectedDataDirFile   = new File(appInfo.dataDir);
apk.mCredentialProtectedDataDirFile = new File(appInfo.dataDir);
```

This ensures `Context.getFilesDir()`, `Context.getDataDir()`, and related methods return virtual paths.

---

## PUBG Mobile specifics

This fork adds `setupPubgEnvironment()` in `VClientImpl`. It runs from `handleBindApplication` â†’ `setupStorage` for every process whose package name contains `pubg`, `tencent.ig`, or `vng`. It writes several files into the guest's data directory before the app reads them.

### 1. GCloud config (`GCloudCoreSP.xml`)

If a real `GCloudCoreSP.xml` exists on the device at `/data/data/<pkg>/shared_prefs/` and is readable, it is copied into the virtual data directory. Otherwise, a hardcoded fallback is written. The virtual copy is always overwritten on each startup.

Hardcoded fallback:

```xml
<?xml version='1.0' encoding='utf-8' standalone='yes' ?>
<map>
    <string name="GCloud.config">p/eRFfMOQqF+A6MIyikrGA==</string>
    <string name="game.rcconfig">KWCsQ5hhMO6iu+ONRmxA+Q==</string>
    <string name="RemoteConfig.config">64a0t6NycLWdqVipxWGufA==</string>
</map>
```

Each value is an opaque 16-byte blob (one AES block). This codebase does not decode them. With this file present, PUBG's SDK (`libtgpa.so`) emits these log messages (observed via logcat):

```
I TGPA: start router is not open in cloud config!
I TGPA: All task in tgpa_Init thread has done
I TGPA: sdk async init over!
```

The process then continues without aborting.

### 2. Analytics consent flags (`StatEventReportedFlag`)

`StatEventReportedFlag` is in the game's UE4 saved folder (`files/UE4Game/ShadowTrackerExtra/ShadowTrackerExtra/Saved/`). The file is always overwritten at startup with every flag set to `true`:

```
app_launch=true
loading_completed=true
patch_check=true
patch_start=true
patch_completed=true
privatepolicy_start=true
privatepolicy_acceptall=true
```

A daemon thread (`Virtualapppubg-PUBG-FlagWatcher`) checks the file every 250 ms and rewrites it only when `exists() && length() < 100`. The full file is 148 bytes, so the watcher only acts if the file is cut to under 100 bytes.

### 3. Version, region, and cache files

Files are copied from the real install if present and of a reasonable size; otherwise a hardcoded fallback is written.

- **`SrcVersion.ini`**: copied if present and â‰¥30 bytes. Otherwise:
  ```ini
  [version]
  firstversion=4.6.0.21530
  lastversion=4.6.0.21530
  bootnum=8
  AppVersion=4.7.0.21740
  SrcVersion=4.7.0.21783
  ```

- **`coverversion.ini`**: copied if present and â‰¥120 bytes. Otherwise:
  ```ini
  [main]
  lastregion=0C9ACD
  lastshop=1FB9E56F811E
  lastsplitminipak=69
  savedregion=0C9ACD
  savedshop=1FB9E56F811E
  savedsplitminipak=69
  ```

- **`GUID`**: copied if present and â‰¥10 bytes. Otherwise written as `5bdd531b-8035-4dd1-992e-a0e0d10dc07e`. Every install that uses the fallback gets the same GUID.

- **`GCloud.config`, `RemoteConfig.config`, `game.rcconfig`**: copied from the real external cache if present and their size differs from the already-cached copy.

- **`Saved/Paks/`**: directory created if absent.

Note: the hardcoded version numbers will go out of date as PUBG updates.

---

## Building

**Windows:**
```
gradlew.bat :lib:assembleRelease
```

**Unix/macOS:**
```
./gradlew :lib:assembleRelease
```

The APK is produced at `lib/build/outputs/apk/release/lib-release.apk`.

**Install via adb:**
```
adb install lib/build/outputs/apk/release/lib-release.apk
```

Add PUBG Mobile as a virtual app inside VirtualAppPubg, then launch it.

---

## Acknowledgements

- [VirtualApp](https://github.com/asLody/VirtualApp): the underlying app-virtualization framework
- GCloudCore / TGPA research: analysis of `libtgpa.so` and the GCloudCoreSP shared-prefs schema
- [Claude](https://claude.ai): $20/mo subscription
