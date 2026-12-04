package com.virtualapppubg.client.hook.patchs.pm;

import android.app.ActivityThread;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.IPackageManager;
import android.content.pm.PackageInfo;
import android.util.Log;
import android.os.Build;
import android.content.pm.Signature;
import android.content.pm.PackageManager;
import android.os.IBinder;
import android.os.Process;
import com.virtualapppubg.client.VClientImpl;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.client.hook.base.HookBinder;
import com.virtualapppubg.client.hook.base.HookObject;
import com.virtualapppubg.client.hook.base.Patch;
import com.virtualapppubg.client.hook.base.PatchObject;
import com.virtualapppubg.client.hook.base.ResultStaticHook;
import com.virtualapppubg.internal.w2.j;
import com.virtualapppubg.internal.z2.b;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Patch({Hook_GetPackageInfo.class, Hook_GetApplicationInfo.class, Hook_GetActivityInfo.class, Hook_GetServiceInfo.class, Hook_GetPermissions.class, Hook_GetProviderInfo.class, Hook_GetReceiverInfo.class, Hook_GetPermissionFlags.class, Hook_CheckSignatures.class, Hook_ResolveIntent.class, Hook_ResolveService.class, Hook_ResolveContentProvider.class, Hook_QueryIntentActivities.class, Hook_QueryIntentServices.class, Hook_QueryIntentReceivers.class, Hook_QueryIntentContentProviders.class, Hook_QueryContentProviders.class, Hook_CheckPermission.class, Hook_RevokeRuntimePermission.class, Hook_SetPackageStoppedState.class, Hook_GetInstalledPackages.class, Hook_GetInstalledApplications.class, Hook_SetApplicationEnabledSetting.class, Hook_GetApplicationEnabledSetting.class, Hook_SetApplicationBlockedSettingAsUser.class, Hook_GetApplicationBlockedSettingAsUser.class, Hook_DeleteApplicationCacheFiles.class, Hook_GetInstallerPackageName.class, Hook_GetInstallSourceInfo.class, Hook_IsPackageAvailable.class, Hook_IsPackageForzen.class, Hook_GetComponentEnabledSetting.class, Hook_SetComponentEnabledSetting.class, Hook_GetPackageUid.class, Hook_GetPackageGids.class, Hook_GetPackagesForUid.class, Hook_GetNameForUid.class, Hook_CheckUidPermission.class, Hook_AddPackageToPreferred.class, Hook_RemovePackageFromPreferred.class, Hook_ClearPackagePreferredActivities.class, Hook_GetPreferredActivities.class, Hook_ClearPackagePersistentPreferredActivities.class, Hook_GetPermissionGroupInfo.class, Hook_DeletePackage.class, Hook_GetPackageInstaller.class, Hook_AddOnPermissionsChangeListener.class, Hook_RemoveOnPermissionsChangeListener.class, Hook_ActivitySupportsIntent.class, Hook_GetSharedLibraries.class})
public final class PackageManagerPatch extends PatchObject<IPackageManager, HookObject<IPackageManager>> {
    private static IPackageManager sRealPM;
    private static final Map<String, ApplicationInfo> sHostAiCache = new ConcurrentHashMap();
    private static final Map<String, PackageInfo> sHostPiCache = new ConcurrentHashMap();
    private static final ThreadLocal<Boolean> sCallingHost = new ThreadLocal<>();

    public static ApplicationInfo getHostApplicationInfo(String str) {
        if (str == null || isCallingHost()) {
            return null;
        }
        Map<String, ApplicationInfo> map = sHostAiCache;
        ApplicationInfo applicationInfo = map.get(str);
        if (applicationInfo != null) {
            return applicationInfo;
        }
        sCallingHost.set(Boolean.TRUE);
        try {
            ApplicationInfo hostApplicationInfoInternal = getHostApplicationInfoInternal(str);
            if (hostApplicationInfoInternal != null) {
                map.put(str, hostApplicationInfoInternal);
            }
            return hostApplicationInfoInternal;
        } finally {
            sCallingHost.set(Boolean.FALSE);
        }
    }

    private static ApplicationInfo getHostApplicationInfoInternal(String str) {
        IPackageManager realPM = getRealPM();
        if (realPM != null) {
            try {
                ApplicationInfo applicationInfo = (ApplicationInfo) new b(realPM).b("getApplicationInfo", str, 0, 0).a;
                if (applicationInfo != null) {
                    return applicationInfo;
                }
            } catch (Throwable unused) {
            }
            try {
                ApplicationInfo applicationInfo2 = (ApplicationInfo) new b(realPM).b("getApplicationInfo", str, 0L, 0).a;
                if (applicationInfo2 != null) {
                    return applicationInfo2;
                }
            } catch (Throwable unused2) {
            }
            try {
                ApplicationInfo applicationInfo3 = (ApplicationInfo) new b(realPM).b("getApplicationInfo", str, 0).a;
                if (applicationInfo3 != null) {
                    return applicationInfo3;
                }
            } catch (Throwable unused3) {
            }
        }
        try {
            Context context = VirtualCore.getCore().getContext();
            if (context != null) {
                return context.getPackageManager().getApplicationInfo(str, 0);
            }
            return null;
        } catch (Throwable unused4) {
            return null;
        }
    }

    public static PackageInfo getHostPackageInfo(String str, int i) {
        if (str == null || isCallingHost()) {
            return null;
        }
        String str2 = str + "_" + i;
        Map<String, PackageInfo> map = sHostPiCache;
        PackageInfo packageInfo = map.get(str2);
        if (packageInfo != null) {
            return packageInfo;
        }
        sCallingHost.set(Boolean.TRUE);
        try {
            PackageInfo hostPackageInfoInternal = getHostPackageInfoInternal(str, i);
            if (hostPackageInfoInternal != null) {
                map.put(str2, hostPackageInfoInternal);
            }
            return hostPackageInfoInternal;
        } finally {
            sCallingHost.set(Boolean.FALSE);
        }
    }

    /**
     * Resolves a PackageInfo from the real (unhooked) system package manager, filling in the
     * signatures that GMS checks when they are missing ("GmsSigFix" in the APK).
     */
    private static PackageInfo getHostPackageInfoInternal(String str, int i) {
        IPackageManager realPM = getRealPM();
        PackageInfo packageInfo = null;
        if (realPM != null) {
            try {
                for (Method method : realPM.getClass().getMethods()) {
                    if (!"getPackageInfo".equals(method.getName()) || method.getParameterTypes().length != 3) {
                        continue;
                    }
                    method.setAccessible(true);
                    Class<?> flagsType = method.getParameterTypes()[1];
                    if (flagsType == Long.TYPE) {
                        packageInfo = (PackageInfo) method.invoke(realPM, str, (long) i, 0);
                    } else if (flagsType == Integer.TYPE) {
                        packageInfo = (PackageInfo) method.invoke(realPM, str, i, 0);
                    } else {
                        continue;
                    }
                    if (packageInfo != null) {
                        break;
                    }
                }
            } catch (Throwable th) {
                Log.e("GmsSigFix", "getHostPackageInfoInternal realPM method invoke error: " + th);
            }
            if (packageInfo == null) {
                try {
                    packageInfo = (PackageInfo) new b(realPM).b("getPackageInfo", str, i, 0).a;
                } catch (Throwable unused) {
                }
            }
            if (packageInfo == null) {
                try {
                    packageInfo = (PackageInfo) new b(realPM).b("getPackageInfo", str, (long) i, 0).a;
                } catch (Throwable unused2) {
                }
            }
        }
        boolean wantSignatures = (i & PackageManager.GET_SIGNATURES) != 0 || (i & 0x08000000 /* GET_SIGNING_CERTIFICATES */) != 0;
        if (packageInfo == null || (wantSignatures && (packageInfo.signatures == null || packageInfo.signatures.length == 0))) {
            try {
                Context context = VirtualCore.getCore().getContext();
                if (context != null) {
                    PackageInfo hostInfo = context.getPackageManager().getPackageInfo(str, i | PackageManager.GET_SIGNATURES);
                    if (hostInfo != null) {
                        if (packageInfo == null) {
                            packageInfo = hostInfo;
                        } else {
                            if (hostInfo.signatures != null) {
                                packageInfo.signatures = hostInfo.signatures;
                            }
                            if (Build.VERSION.SDK_INT >= 28) {
                                try {
                                    Field signingInfo = PackageInfo.class.getField("signingInfo");
                                    Object value = signingInfo.get(hostInfo);
                                    if (value != null) {
                                        signingInfo.set(packageInfo, value);
                                    }
                                } catch (Throwable unused3) {
                                }
                            }
                        }
                    }
                }
            } catch (Throwable th2) {
                Log.e("GmsSigFix", "getHostPackageInfoInternal hostContext error: " + th2);
            }
        }
        if (packageInfo != null && (packageInfo.signatures == null || packageInfo.signatures.length == 0) && Build.VERSION.SDK_INT >= 28) {
            try {
                Object signingInfo = PackageInfo.class.getField("signingInfo").get(packageInfo);
                if (signingInfo != null) {
                    packageInfo.signatures = (Signature[]) signingInfo.getClass().getMethod("getApkContentsSigners").invoke(signingInfo);
                }
            } catch (Throwable unused4) {
            }
        }
        if (packageInfo != null && wantSignatures && (packageInfo.signatures == null || packageInfo.signatures.length == 0)) {
            try {
                Context context2 = VirtualCore.getCore().getContext();
                if (context2 != null) {
                    String sourceDir = packageInfo.applicationInfo != null ? packageInfo.applicationInfo.sourceDir : null;
                    if (sourceDir == null && str.equals(context2.getPackageName())) {
                        sourceDir = context2.getApplicationInfo().sourceDir;
                    }
                    if (sourceDir != null) {
                        PackageInfo archive = context2.getPackageManager().getPackageArchiveInfo(sourceDir, PackageManager.GET_SIGNATURES);
                        if (archive != null && archive.signatures != null) {
                            packageInfo.signatures = archive.signatures;
                        }
                    }
                }
            } catch (Throwable unused5) {
            }
        }
        if (packageInfo == null) {
            Log.e("GmsSigFix", "getHostPackageInfoInternal returning null for " + str);
            return null;
        }
        Log.e("GmsSigFix", "getHostPackageInfoInternal resolved: " + str + " sigs=" + (packageInfo.signatures != null ? Integer.valueOf(packageInfo.signatures.length) : "null"));
        if ("com.google.android.gms".equals(str)) {
            Thread thread = Thread.currentThread();
            Log.e("GmsSigFix", "Caller thread: " + thread.getName() + " (" + thread.getId() + ")");
            for (StackTraceElement element : thread.getStackTrace()) {
                Log.e("GmsSigFix", "    at " + element);
            }
        }
        return packageInfo;
    }

    public static IPackageManager getPM() {
        return ActivityThread.getPackageManager();
    }

    public static IPackageManager getRealPM() {
        IPackageManager iPackageManager = sRealPM;
        return iPackageManager != null ? iPackageManager : getPM();
    }

    public static boolean isCallingHost() {
        return Boolean.TRUE.equals(sCallingHost.get());
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public void applyHooks() {
        super.applyHooks();
        Boolean bool = Boolean.TRUE;
        addHook(new ResultStaticHook("addPermissionAsync", bool));
        addHook(new ResultStaticHook("addPermission", bool));
        addHook(new ResultStaticHook("getHarmfulAppWarning", null));
        addHook(new ResultStaticHook("setHarmfulAppWarning", null));
        addHook(new ResultStaticHook("isAutoRevokeWhitelisted", bool));
        addHook(new Hook() { // from class: com.virtualapppubg.client.hook.patchs.pm.PackageManagerPatch.1
            @Override // com.virtualapppubg.client.hook.base.Hook
            public String getName() {
                return "getHarmfulAppWarnings";
            }

            @Override // com.virtualapppubg.client.hook.base.Hook
            public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
                return j.b(new ArrayList());
            }
        });
        addHook(new Hook() { // from class: com.virtualapppubg.client.hook.patchs.pm.PackageManagerPatch.2
            @Override // com.virtualapppubg.client.hook.base.Hook
            public String getName() {
                return "getNameForUid";
            }

            @Override // com.virtualapppubg.client.hook.base.Hook
            public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
                if (isAppProcess() && objArr != null && objArr.length > 0) {
                    Object obj2 = objArr[0];
                    if ((obj2 instanceof Number) && ((Number) obj2).intValue() == Process.myUid()) {
                        VClientImpl client = VClientImpl.getClient();
                        String currentPackage = client != null ? client.getCurrentPackage() : null;
                        if (currentPackage != null) {
                            return currentPackage;
                        }
                    }
                }
                return method.invoke(obj, objArr);
            }
        });
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public HookObject<IPackageManager> initHookObject() {
        IPackageManager pm = getPM();
        // R8 renames our compileOnly IPackageManager stub to a short name in the app's
        // PathClassLoader. Load the REAL android.content.pm.IPackageManager from the boot
        // classloader (pm's loader) so the proxy interface matches what system casts expect.
        Class<?> pmRealClass = IPackageManager.class; // fallback
        try {
            ClassLoader bootCl = pm != null ? pm.getClass().getClassLoader() : null;
            if (bootCl != null) {
                pmRealClass = bootCl.loadClass("android.content.pm.IPackageManager");
            } else {
                pmRealClass = Class.forName("android.content.pm.IPackageManager", false,
                        ClassLoader.getSystemClassLoader());
            }
        } catch (Throwable t) {
            Log.e("VIRTUALAPPPUBG_ACC", "PackageManagerPatch: could not load real IPackageManager: " + t);
        }
        ClassLoader proxyCl = PackageManagerPatch.class.getClassLoader();
        return new HookObject<>(proxyCl, pm, pmRealClass);
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public void inject() throws IllegalAccessException, NoSuchFieldException {
        Field declaredField = ActivityThread.class.getDeclaredField("sPackageManager");
        declaredField.setAccessible(true);
        HookObject<IPackageManager> hookObject = getHookObject();
        sRealPM = (IPackageManager) hookObject.getBaseObject();
        final IPackageManager iPackageManager = (IPackageManager) hookObject.getProxyObject();
        declaredField.set(null, iPackageManager);
        final IBinder iBinderAsBinder = iPackageManager.asBinder();
        new HookBinder<IPackageManager>() { // from class: com.virtualapppubg.client.hook.patchs.pm.PackageManagerPatch.3
            @Override // com.virtualapppubg.client.hook.base.HookBinder
            
            public IPackageManager mo0createInterface(IBinder iBinder) {
                return iPackageManager;
            }

            @Override // com.virtualapppubg.client.hook.base.HookBinder
            public IBinder queryBaseBinder() {
                return iBinderAsBinder;
            }
        }.injectService("package");
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        return getHookObject().getProxyObject() != getPM();
    }
}
