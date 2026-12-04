package com.virtualapppubg.client;

import android.app.ActivityThread;
import android.app.Application;
import android.app.IActivityManager;
import android.app.Instrumentation;
import android.app.LoadedApk;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.ContentProvider;
import android.content.Context;
import android.content.IContentProvider;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ApplicationInfo;
import android.content.pm.ProviderInfo;
import android.content.pm.ServiceInfo;
import android.content.res.CompatibilityInfo;
import android.os.Build;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.Process;
import android.os.RemoteException;
import android.util.Log;
import com.virtualapppubg.IOHook;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.hook.delegate.AppInstrumentation;
import com.virtualapppubg.client.hook.patchs.content.ContentServicePatch;
import com.virtualapppubg.client.hook.patchs.pm.PackageManagerPatch;
import com.virtualapppubg.client.hook.providers.ProviderHook;
import com.virtualapppubg.client.hook.security.VirtualapppubgKeyStoreHook;
import com.virtualapppubg.helper.proto.AppInfo;
import com.virtualapppubg.helper.proto.ReceiverInfo;
import com.virtualapppubg.helper.storage.VirtualStorage;
import com.virtualapppubg.internal.n2.c;
import com.virtualapppubg.internal.n2.d;
import com.virtualapppubg.internal.p2.g;
import com.virtualapppubg.internal.w2.h;
import com.virtualapppubg.internal.w2.i;
import com.virtualapppubg.internal.w2.l;
import com.virtualapppubg.internal.w2.n;
import com.virtualapppubg.internal.k.j;
import com.virtualapppubg.internal.z2.b;
import com.virtualapppubg.internal.z2.e;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.zip.ZipFile;

/**
 * Client runtime living in every virtual (stub) process. The virtual ActivityManagerService
 * drives it through {@link IVClient}: {@code bindApplication} turns the stub process into the
 * guest application process, the {@code schedule*} calls run guest services.
 */
public class VClientImpl extends IVClient.Stub {
    private static final int BIND_APPLICATION = 10;
    private static final String TAG = "VClientImpl";
    private static final VClientImpl gClient = new VClientImpl();
    private static final Map<String, Boolean> sClassesDexCache = new ConcurrentHashMap<>();
    private static final String APACHE_LEGACY = "/system/framework/org.apache.http.legacy.jar";
    private static final String APACHE_LEGACY_BOOT = "/system/framework/org.apache.http.legacy.boot.jar";

    private c mBoundApplication;
    private Application mInitialApplication;
    private IBinder token;
    private Instrumentation mInstrumentation = AppInstrumentation.getDefault();
    private final d mH = new d(this);
    private final Map<String, LoadedApk> strongRefPackages = new HashMap<>();

    public static VClientImpl getClient() {
        return gClient;
    }

    private static void copyFile(File file, File file2) {
        try {
            File parent = file2.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            FileInputStream in = new FileInputStream(file);
            FileOutputStream out = new FileOutputStream(file2);
            try {
                byte[] buffer = new byte[8192];
                int read;
                while ((read = in.read(buffer)) > 0) {
                    out.write(buffer, 0, read);
                }
                out.flush();
                out.getFD().sync();
            } finally {
                out.close();
                in.close();
            }
        } catch (Throwable unused) {
        }
    }

    /** Sets the (hidden) ApplicationInfo directory field {@code name} to {@code value} if it is null. */
    private static void fillNullAppInfoDir(ApplicationInfo applicationInfo, String str, String str2) {
        try {
            Field field = ApplicationInfo.class.getDeclaredField(str);
            field.setAccessible(true);
            if (field.get(applicationInfo) == null) {
                field.set(applicationInfo, str2);
            }
        } catch (Throwable unused) {
        }
    }

    /** Points the host's ActivityThread$AppBindData at the guest application. */
    private void fixBoundApp(c cVar, Object obj) {
        if (obj == null) {
            return;
        }
        try {
            b bound = new b(obj);
            bound.m("appInfo", cVar.b);
            bound.m("processName", cVar.a);
            bound.m("info", cVar.e);
        } catch (Throwable unused) {
        }
    }

    /**
     * Rewrites a LoadedApk so it loads the guest APK (+ code splits + org.apache.http.legacy) with
     * an isolating class loader, and so every data/lib directory points into the virtual storage.
     */
    private void fixLoadedApk(LoadedApk loadedApk, AppInfo appInfo) {
        if (loadedApk == null || appInfo == null) {
            return;
        }
        try {
            ClassLoader systemClassLoader = ClassLoader.getSystemClassLoader();
            ClassLoader parent = systemClassLoader != null ? systemClassLoader.getParent() : null;
            if (parent == null) {
                parent = systemClassLoader;
            }
            com.virtualapppubg.internal.n2.a parentLoader = new com.virtualapppubg.internal.n2.a(parent, systemClassLoader);
            ApplicationInfo ai = appInfo.getApplicationInfo();
            if (ai == null || ai.splitSourceDirs == null || ai.splitSourceDirs.length == 0) {
                try {
                    ApplicationInfo hostInfo = PackageManagerPatch.getHostApplicationInfo(appInfo.packageName);
                    if (hostInfo != null && hostInfo.splitSourceDirs != null && hostInfo.splitSourceDirs.length > 0 && ai != null) {
                        ai.splitSourceDirs = hostInfo.splitSourceDirs;
                        ai.splitPublicSourceDirs = hostInfo.splitPublicSourceDirs != null ? hostInfo.splitPublicSourceDirs : hostInfo.splitSourceDirs;
                        if (Build.VERSION.SDK_INT >= 26) {
                            Field field = ApplicationInfo.class.getField("splitNames");
                            Object splitNames = field.get(hostInfo);
                            if (splitNames != null) {
                                field.set(ai, splitNames);
                            }
                        }
                    }
                } catch (Throwable unused) {
                }
            }
            String dexPath = appInfo.apkPath;
            if (ai != null && ai.splitSourceDirs != null) {
                for (String split : ai.splitSourceDirs) {
                    if (split != null && !split.equals(appInfo.apkPath) && new File(split).exists() && hasClassesDex(split)) {
                        dexPath = dexPath + File.pathSeparator + split;
                    }
                }
            }
            String legacy = new File(APACHE_LEGACY).exists() ? APACHE_LEGACY : APACHE_LEGACY_BOOT;
            if (new File(legacy).exists()) {
                dexPath = dexPath + File.pathSeparator + legacy;
            }
            String abi = ai != null ? getPrimaryCpuAbi(ai) : null;
            if (abi == null && Build.SUPPORTED_ABIS != null && Build.SUPPORTED_ABIS.length > 0) {
                abi = Build.SUPPORTED_ABIS[0];
            }
            if (abi == null) {
                abi = "arm64-v8a";
            }
            String librarySearchPath = appInfo.libDir;
            if (appInfo.apkPath != null) {
                librarySearchPath = appInfo.apkPath + "!/lib/" + abi + File.pathSeparator + appInfo.libDir;
                if (ai != null && ai.splitSourceDirs != null) {
                    for (String split : ai.splitSourceDirs) {
                        if (split != null && !split.equals(appInfo.apkPath)) {
                            librarySearchPath = split + "!/lib/" + abi + File.pathSeparator + librarySearchPath;
                        }
                    }
                }
            }
            if (appInfo.apkPath != null && appInfo.apkPath.startsWith("/data/app/")) {
                try {
                    File apkDir = new File(appInfo.apkPath).getParentFile();
                    if (apkDir != null && apkDir.exists()) {
                        File arm64 = new File(apkDir, "lib/arm64");
                        File arm64v8a = new File(apkDir, "lib/arm64-v8a");
                        if (arm64.exists() && arm64.isDirectory()) {
                            librarySearchPath = arm64.getAbsolutePath() + File.pathSeparator + librarySearchPath;
                        } else if (arm64v8a.exists() && arm64v8a.isDirectory()) {
                            librarySearchPath = arm64v8a.getAbsolutePath() + File.pathSeparator + librarySearchPath;
                        }
                    }
                } catch (Throwable unused2) {
                }
            }
            com.virtualapppubg.internal.n2.b classLoader = new com.virtualapppubg.internal.n2.b(dexPath, librarySearchPath, parentLoader);
            if (ai != null) {
                injectSplitDexPaths(classLoader, ai);
            }
            b apk = b.i(loadedApk);
            apk.m("mClassLoader", classLoader);
            setQuietly(apk, "mDefaultClassLoader", classLoader);
            setQuietly(apk, "mAppDir", appInfo.apkPath);
            setQuietly(apk, "mResDir", appInfo.apkPath);
            setQuietly(apk, "mDataDir", appInfo.dataDir);
            setQuietly(apk, "mLibDir", appInfo.libDir);
            setQuietly(apk, "mDataDirFile", new File(appInfo.dataDir));
            setQuietly(apk, "mDeviceProtectedDataDirFile", new File(appInfo.dataDir));
            setQuietly(apk, "mCredentialProtectedDataDirFile", new File(appInfo.dataDir));
            try {
                if (ai != null) {
                    apk.m("mApplicationInfo", ai);
                    if (ai.splitSourceDirs != null) {
                        apk.m("mSplitAppDirs", ai.splitSourceDirs);
                        apk.m("mSplitResDirs", ai.splitPublicSourceDirs != null ? ai.splitPublicSourceDirs : ai.splitSourceDirs);
                        if (Build.VERSION.SDK_INT >= 26) {
                            Object splitNames = ApplicationInfo.class.getField("splitNames").get(ai);
                            if (splitNames != null) {
                                apk.m("mSplitNames", splitNames);
                            }
                        }
                    }
                }
            } catch (Throwable unused3) {
            }
            apk.m("mResources", null);
        } catch (Throwable unused4) {
        }
    }

    private static void setQuietly(b target, String field, Object value) {
        try {
            target.m(field, value);
        } catch (Throwable unused) {
        }
    }

    /** Clone index N of a ":cN" process name, or 0. */
    private static int cloneIndex(String processName) {
        if (processName == null) {
            return 0;
        }
        int idx = processName.indexOf(":c");
        if (idx <= 0) {
            return 0;
        }
        try {
            return Integer.parseInt(processName.substring(idx + 2));
        } catch (Throwable unused) {
            return 0;
        }
    }

    /**
     * Turns this stub process into the guest application process (the APK's single linear
     */
    public void handleBindApplication(c cVar) {
        if (this.mBoundApplication != null) {
            return;
        }
        this.mBoundApplication = cVar;
        IOHook.disablePointerTagging();
        try {
            Process.setThreadPriority(Process.myTid(), -8);
        } catch (Throwable unused) {
        }
        com.virtualapppubg.internal.w2.c.t();
        com.virtualapppubg.internal.w2.c.j();
        com.virtualapppubg.helper.compat.b.d();
        try {
            ContentServicePatch.getDefault().inject();
        } catch (Throwable unused2) {
        }
        if (Build.VERSION.SDK_INT >= 30) {
            try {
                Class.forName("android.app.PropertyInvalidatedCache").getMethod("disableForTestMode").invoke(null);
            } catch (Throwable unused3) {
            }
            try {
                Class.forName("android.permission.PermissionManager").getMethod("disablePermissionCache").invoke(null);
            } catch (Throwable unused4) {
            }
        }
        IOHook.hookNative();
        startDetectorPlugin(cVar.b.packageName);
        Class<?> ensureContextFixerLoaded = com.virtualapppubg.internal.q2.c.a;
        try {
            installCrashShield();
        } catch (Throwable unused5) {
        }
        VirtualCore core = VirtualCore.getCore();
        ActivityThread mainThread = VirtualCore.mainThread();
        AppInfo appInfo = core.findApp(cVar.b.packageName);
        if (appInfo != null) {
            adoptHostInstalledApk(cVar, appInfo);
            File libDir = new File(appInfo.libDir);
            File[] libs = libDir.listFiles();
            boolean hasLibs = false;
            if (libs != null) {
                for (File lib : libs) {
                    if (lib.getName().endsWith(".so")) {
                        hasLibs = true;
                        break;
                    }
                }
            }
            if (!hasLibs && !h.t(cVar.b.packageName)) {
                com.virtualapppubg.internal.w2.c.e(new File(appInfo.apkPath), libDir, cVar.b.packageName);
            }
            try {
                g.b(cVar.a, cVar.b);
            } catch (Throwable unused6) {
            }
            try {
                VirtualStorage.prepareForApp(cVar.b.packageName);
            } catch (Throwable unused7) {
            }
            setupStorage(cVar, appInfo);
        }
        if (cVar.b != null) {
            int clone = cloneIndex(cVar.a);
            String dataDir;
            if (clone > 0 && appInfo != null) {
                dataDir = appInfo.dataDir + "_c" + clone;
            } else if (appInfo != null) {
                dataDir = appInfo.dataDir;
            } else {
                dataDir = cVar.b.dataDir;
            }
            if (dataDir != null) {
                cVar.b.dataDir = dataDir;
                fillNullAppInfoDir(cVar.b, "deviceProtectedDataDir", dataDir);
                fillNullAppInfoDir(cVar.b, "credentialProtectedDataDir", dataDir);
            }
        }
        try {
            this.mBoundApplication.e = mainThread.getPackageInfoNoCheck(cVar.b, CompatibilityInfo.DEFAULT_COMPATIBILITY_INFO);
        } catch (Throwable unused8) {
        }
        Context appContext = null;
        if (this.mBoundApplication.e == null) {
            try {
                appContext = core.getContext().createPackageContext(cVar.b.packageName, Context.CONTEXT_INCLUDE_CODE | Context.CONTEXT_IGNORE_SECURITY);
            } catch (Throwable unused9) {
                appContext = null;
            }
            if (appContext != null) {
                try {
                    Field packageInfo = appContext.getClass().getDeclaredField("mPackageInfo");
                    packageInfo.setAccessible(true);
                    this.mBoundApplication.e = (LoadedApk) packageInfo.get(appContext);
                } catch (Throwable unused10) {
                }
            }
        }
        if (cVar.c != null) {
            for (Object shared : cVar.c) {
                String sharedPkg = (String) shared;
                AppInfo sharedApp = core.findApp(sharedPkg);
                if (sharedApp != null) {
                    LoadedApk sharedApk = mainThread.getPackageInfoNoCheck(sharedApp.getApplicationInfo(), CompatibilityInfo.DEFAULT_COMPATIBILITY_INFO);
                    fixLoadedApk(sharedApk, sharedApp);
                    this.strongRefPackages.put(sharedPkg, sharedApk);
                }
            }
        }
        fixLoadedApk(this.mBoundApplication.e, appInfo);
        try {
            Field securityViolation = this.mBoundApplication.e.getClass().getDeclaredField("mSecurityViolation");
            securityViolation.setAccessible(true);
            securityViolation.set(this.mBoundApplication.e, Boolean.FALSE);
        } catch (Throwable unused11) {
        }
        try {
            Field applicationInfo = this.mBoundApplication.e.getClass().getDeclaredField("mApplicationInfo");
            applicationInfo.setAccessible(true);
            applicationInfo.set(this.mBoundApplication.e, cVar.b);
        } catch (Throwable unused12) {
        }
        if (cVar.b != null) {
            fixApplicationInfo(cVar.b);
        }
        if (this.mBoundApplication.e != null && cVar.b != null) {
            this.strongRefPackages.put(cVar.b.packageName, this.mBoundApplication.e);
            try {
                Field packages = mainThread.getClass().getDeclaredField("mPackages");
                packages.setAccessible(true);
                Object map = packages.get(mainThread);
                if (map instanceof Map) {
                    ((Map) map).put(cVar.b.packageName, new WeakReference<>(this.mBoundApplication.e));
                }
            } catch (Throwable unused13) {
            }
            try {
                injectSplitDexPaths(this.mBoundApplication.e.getClassLoader(), cVar.b);
            } catch (Throwable unused14) {
            }
        }
        fixBoundApp(this.mBoundApplication, VirtualCore.getHostBindData());
        // The engine targets SDK 28 behaviour for every guest.
        ApplicationInfo ai = cVar.b;
        if (ai != null && ai.targetSdkVersion > 28) {
            ai.targetSdkVersion = 28;
        }
        try {
            int targetSdk = ai != null ? ai.targetSdkVersion : 28;
            n.b(Math.min(targetSdk, 28));
        } catch (Throwable unused15) {
        }
        if (Build.VERSION.SDK_INT >= 28) {
            try {
                String proc = cVar.a != null ? cVar.a.replace(":", "_").replace("/", "_") : "main";
                String pkg = cVar.b.packageName != null ? cVar.b.packageName.replace(":", "_").replace("/", "_") : "pkg";
                Class.forName("android.webkit.WebView").getMethod("setDataDirectorySuffix", String.class).invoke(null, pkg + "_" + proc);
            } catch (Throwable unused16) {
            }
        }
        try {
            com.virtualapppubg.internal.w2.c.b();
        } catch (Throwable unused17) {
        }
        try {
            e.c(cVar.b.packageName, cVar.a);
        } catch (Throwable unused18) {
        }
        VirtualapppubgKeyStoreHook.install(VirtualCore.getCore().getHostPkg(), cVar.b.packageName);
        if (appContext == null && this.mBoundApplication.e != null) {
            try {
                Method createAppContext = Class.forName("android.app.ContextImpl").getDeclaredMethod("createAppContext", ActivityThread.class, LoadedApk.class);
                createAppContext.setAccessible(true);
                appContext = (Context) createAppContext.invoke(null, mainThread, this.mBoundApplication.e);
            } catch (Throwable unused19) {
            }
        }
        if (appContext != null) {
            try {
                Method install = Class.forName("android.security.net.config.NetworkSecurityConfigProvider").getDeclaredMethod("install", Context.class);
                install.setAccessible(true);
                install.invoke(null, appContext);
            } catch (Throwable unused20) {
            }
        }
        try {
            com.virtualapppubg.internal.u2.e.a().c(cVar.b.packageName, 0);
        } catch (Throwable unused21) {
        }
        try {
            ProviderHook.fixExistingProviders();
        } catch (Throwable unused22) {
        }
        boolean special = h.t(cVar.b.packageName);
        Application application;
        if (special) {
            application = h.u(cVar.e, appContext, cVar.b.packageName);
        } else {
            try {
                application = cVar.e.makeApplication(false, null);
            } catch (Throwable unused23) {
                try {
                    application = cVar.e.makeApplication(true, null);
                } catch (Throwable unused24) {
                    application = null;
                }
            }
        }
        if (application == null && appContext instanceof Application) {
            application = (Application) appContext;
        }
        if (application == null) {
            try {
                application = new Application();
                Method attachBaseContext = android.content.ContextWrapper.class.getDeclaredMethod("attachBaseContext", Context.class);
                attachBaseContext.setAccessible(true);
                attachBaseContext.invoke(application, appContext != null ? appContext : VirtualCore.getCore().getContext());
            } catch (Throwable unused25) {
                application = new Application();
            }
        }
        this.mInitialApplication = application;
        try {
            Field initialApplication = mainThread.getClass().getDeclaredField("mInitialApplication");
            initialApplication.setAccessible(true);
            initialApplication.set(mainThread, application);
        } catch (Throwable unused26) {
        }
        com.virtualapppubg.internal.q2.c.a(application);
        if (special) {
            h.l(application, cVar.b.packageName);
            h.r(application, cVar.b.packageName);
        }
        if (cVar.d != null) {
            installContentProviders(application, cVar.d);
        }
        try {
            ProviderHook.fixExistingProviders();
        } catch (Throwable unused27) {
        }
        if (!"com.google.android.gms".equals(cVar.b.packageName)) {
            installReceivers(application, com.virtualapppubg.internal.u2.e.a().e(cVar.a));
        }
        VirtualCore.getCore().getAppLifecycleCallback();
        if (!h.w()) {
            try {
                this.mInstrumentation.callApplicationOnCreate(application);
            } catch (Throwable unused28) {
            }
        }
        com.virtualapppubg.internal.u2.c.g().a();
    }

    /**
     * If the guest package is also installed on the device, run it from the host-installed APK
     * (splits, shared libraries, ABI and flags included) instead of the virtual copy.
     */
    private void adoptHostInstalledApk(c cVar, AppInfo appInfo) {
        try {
            ApplicationInfo hostInfo = PackageManagerPatch.getHostApplicationInfo(cVar.b.packageName);
            if (hostInfo == null || hostInfo.sourceDir == null || !new File(hostInfo.sourceDir).exists()) {
                return;
            }
            appInfo.apkPath = hostInfo.sourceDir;
            appInfo.dependSystem = true;
            cVar.b.sourceDir = hostInfo.sourceDir;
            if (hostInfo.splitSourceDirs != null && hostInfo.splitSourceDirs.length > 0) {
                cVar.b.splitSourceDirs = hostInfo.splitSourceDirs;
                cVar.b.splitPublicSourceDirs = hostInfo.splitPublicSourceDirs != null ? hostInfo.splitPublicSourceDirs : hostInfo.splitSourceDirs;
                if (Build.VERSION.SDK_INT >= 26) {
                    try {
                        Field field = ApplicationInfo.class.getField("splitNames");
                        Object splitNames = field.get(hostInfo);
                        if (splitNames != null) {
                            field.set(cVar.b, splitNames);
                        }
                    } catch (Throwable unused) {
                    }
                }
            }
            if (hostInfo.sharedLibraryFiles != null && hostInfo.sharedLibraryFiles.length > 0) {
                cVar.b.sharedLibraryFiles = hostInfo.sharedLibraryFiles;
            }
            String legacy = new File(APACHE_LEGACY).exists() ? APACHE_LEGACY : APACHE_LEGACY_BOOT;
            if (new File(legacy).exists()) {
                String[] shared = cVar.b.sharedLibraryFiles;
                if (shared == null) {
                    cVar.b.sharedLibraryFiles = new String[]{legacy};
                } else {
                    boolean present = false;
                    for (String s : shared) {
                        if (legacy.equals(s)) {
                            present = true;
                            break;
                        }
                    }
                    if (!present) {
                        String[] grown = new String[shared.length + 1];
                        System.arraycopy(shared, 0, grown, 0, shared.length);
                        grown[shared.length] = legacy;
                        cVar.b.sharedLibraryFiles = grown;
                    }
                }
            }
            String installedAbi = getPrimaryCpuAbi(hostInfo);
            if (installedAbi != null) {
                String hostAbi;
                try {
                    hostAbi = getPrimaryCpuAbi(VirtualCore.getCore().getContext().getApplicationInfo());
                } catch (Throwable unused2) {
                    hostAbi = null;
                }
                // An arm host running an x86-built install keeps the host ABI (native bridge).
                if (hostAbi != null && hostAbi.toLowerCase().contains("arm") && installedAbi.toLowerCase().contains("x86")) {
                    setPrimaryCpuAbi(cVar.b, hostAbi);
                } else {
                    setPrimaryCpuAbi(cVar.b, installedAbi);
                }
            }
            cVar.b.flags = hostInfo.flags;
            appInfo.setApplicationInfo(cVar.b);
        } catch (Throwable unused3) {
        }
    }

    /**
     * Per-app (and per-clone) data directories plus the external data / OBB locations. In the
     * shipped APK IOHook.redirect only validates the licence token (no native redirection);
     * isolation comes from dataDir/LoadedApk rewriting and the storage hooks.
     */
    private void setupStorage(c cVar, AppInfo appInfo) {
        String pkg;
        String dataDir;
        String extDataDir;
        try {
            IOHook.hook();
            pkg = cVar.b.packageName;
            int clone = cloneIndex(cVar.a);
            dataDir = clone > 0 ? appInfo.dataDir + "_c" + clone : appInfo.dataDir;
            File data = new File(dataDir);
            if (!data.exists()) {
                data.mkdirs();
            }
            new File(data, "files").mkdirs();
            new File(data, "databases").mkdirs();
            new File(data, "shared_prefs").mkdirs();
            new File(data, "cache").mkdirs();
            IOHook.redirect("/data/data/" + pkg + "/lib", appInfo.libDir);
            IOHook.redirect("/data/user/0/" + pkg + "/lib", appInfo.libDir);
            IOHook.redirect("/data/user_de/0/" + pkg + "/lib", appInfo.libDir);
            IOHook.redirect("/data/data/" + pkg, dataDir);
            IOHook.redirect("/data/user/0/" + pkg, dataDir);
            IOHook.redirect("/data/user_de/0/" + pkg, dataDir);
            extDataDir = clone > 0 ? VirtualStorage.getDataDir(pkg).getPath() + "_c" + clone : VirtualStorage.getDataDir(pkg).getPath();
            File extData = new File(extDataDir);
            if (!extData.exists()) {
                extData.mkdirs();
            }
            new File(extData, "files").mkdirs();
            new File(extData, "cache").mkdirs();
            IOHook.redirect("/storage/emulated/0/Android/data/" + pkg, extDataDir);
            IOHook.redirect("/sdcard/Android/data/" + pkg, extDataDir);
            IOHook.redirect("/mnt/sdcard/Android/data/" + pkg, extDataDir);
        } catch (Throwable unused) {
            return;
        }
        try {
            setupPubgEnvironment(pkg, dataDir, extDataDir);
            String hostPkg = VirtualCore.getCore().getHostPkg();
            File hostObb = new File("/storage/emulated/0/Android/data/" + hostPkg + "/files/Storage/0/Android/obb/" + pkg);
            File virtualObb = VirtualStorage.getObbDir(pkg);
            File proObb = new File("/storage/emulated/0/_VirtualapppubgPRO/Android/obb/" + pkg);
            File realObb = new File("/storage/emulated/0/Android/obb/" + pkg);
            String obb;
            if (hostObb.exists() && hostObb.isDirectory()) {
                obb = hostObb.getPath();
            } else if (virtualObb.exists() && virtualObb.isDirectory()) {
                obb = virtualObb.getPath();
            } else if (proObb.exists() && proObb.isDirectory()) {
                obb = proObb.getPath();
            } else if (realObb.exists() && realObb.isDirectory()) {
                obb = realObb.getPath();
            } else {
                obb = hostObb.getPath();
            }
            IOHook.redirect("/storage/emulated/0/Android/obb/" + pkg, obb);
            IOHook.redirect("/storage/self/primary/Android/obb/" + pkg, obb);
            IOHook.redirect("/sdcard/Android/obb/" + pkg, obb);
            IOHook.redirect("/mnt/sdcard/Android/obb/" + pkg, obb);
            if (!hostObb.getPath().equals(obb)) {
                IOHook.redirect(hostObb.getPath(), obb);
            }
            if (!virtualObb.getPath().equals(obb)) {
                IOHook.redirect(virtualObb.getPath(), obb);
            }
        } catch (Throwable unused2) {
        }
    }

    /** uid, data dirs, nativeLibraryDir, publicSourceDir and primaryCpuAbi of the bound app. */
    private static void fixApplicationInfo(ApplicationInfo ai) {
        ai.uid = Process.myUid();
        if (ai.dataDir != null) {
            fillNullAppInfoDir(ai, "deviceProtectedDataDir", ai.dataDir);
            fillNullAppInfoDir(ai, "credentialProtectedDataDir", ai.dataDir);
        }
        if (ai.sourceDir != null && ai.sourceDir.startsWith("/data/app/")) {
            try {
                File apkDir = new File(ai.sourceDir).getParentFile();
                if (apkDir != null && apkDir.exists()) {
                    File arm64 = new File(apkDir, "lib/arm64");
                    File arm64v8a = new File(apkDir, "lib/arm64-v8a");
                    if (arm64.exists() && arm64.isDirectory()) {
                        ai.nativeLibraryDir = arm64.getAbsolutePath();
                    } else if (arm64v8a.exists() && arm64v8a.isDirectory()) {
                        ai.nativeLibraryDir = arm64v8a.getAbsolutePath();
                    }
                }
            } catch (Throwable unused) {
            }
        }
        if (ai.nativeLibraryDir == null && ai.dataDir != null) {
            ai.nativeLibraryDir = ai.dataDir + "/lib";
        }
        if (ai.publicSourceDir == null) {
            ai.publicSourceDir = ai.sourceDir;
        }
        if (getPrimaryCpuAbi(ai) == null) {
            String hostAbi;
            try {
                hostAbi = getPrimaryCpuAbi(VirtualCore.getCore().getContext().getApplicationInfo());
            } catch (Throwable unused2) {
                hostAbi = null;
            }
            if (hostAbi != null && !hostAbi.isEmpty()) {
                setPrimaryCpuAbi(ai, hostAbi);
            } else if (Build.SUPPORTED_ABIS != null && Build.SUPPORTED_ABIS.length > 0) {
                setPrimaryCpuAbi(ai, Build.SUPPORTED_ABIS[0]);
            }
        }
    }

    /** ApplicationInfo.primaryCpuAbi is a hidden framework field. */
    private static String getPrimaryCpuAbi(ApplicationInfo ai) {
        try {
            Field field = ApplicationInfo.class.getDeclaredField("primaryCpuAbi");
            field.setAccessible(true);
            return (String) field.get(ai);
        } catch (Throwable th) {
            return null;
        }
    }

    private static void setPrimaryCpuAbi(ApplicationInfo ai, String abi) {
        try {
            Field field = ApplicationInfo.class.getDeclaredField("primaryCpuAbi");
            field.setAccessible(true);
            field.set(ai, abi);
        } catch (Throwable unused) {
        }
    }

    /** Whether {@code path} is a zip containing classes.dex (cached). */
    public static boolean hasClassesDex(String str) {
        if (str == null) {
            return false;
        }
        Boolean cached = sClassesDexCache.get(str);
        if (cached != null) {
            return cached;
        }
        boolean result = false;
        try {
            ZipFile zipFile = new ZipFile(str);
            try {
                result = zipFile.getEntry("classes.dex") != null;
            } finally {
                zipFile.close();
            }
        } catch (Throwable unused) {
        }
        sClassesDexCache.put(str, result);
        return result;
    }

    /** Adds code splits, shared libraries and org.apache.http.legacy to {@code classLoader}. */
    public static void injectSplitDexPaths(ClassLoader classLoader, ApplicationInfo applicationInfo) {
        if (classLoader == null) {
            return;
        }
        try {
            Method addDexPath;
            try {
                addDexPath = classLoader.getClass().getMethod("addDexPath", String.class);
            } catch (Throwable unused) {
                addDexPath = Class.forName("dalvik.system.BaseDexClassLoader").getDeclaredMethod("addDexPath", String.class);
                addDexPath.setAccessible(true);
            }
            if (addDexPath == null) {
                return;
            }
            if (applicationInfo != null && applicationInfo.splitSourceDirs != null) {
                for (String split : applicationInfo.splitSourceDirs) {
                    if (split != null && !split.equals(applicationInfo.sourceDir) && new File(split).exists() && hasClassesDex(split)) {
                        try {
                            addDexPath.invoke(classLoader, split);
                        } catch (Throwable unused2) {
                        }
                    }
                }
            }
            if (applicationInfo != null && applicationInfo.sharedLibraryFiles != null) {
                for (String library : applicationInfo.sharedLibraryFiles) {
                    if (library != null && new File(library).exists() && hasClassesDex(library)) {
                        try {
                            addDexPath.invoke(classLoader, library);
                        } catch (Throwable unused3) {
                        }
                    }
                }
            }
            String legacy = new File(APACHE_LEGACY).exists() ? APACHE_LEGACY : APACHE_LEGACY_BOOT;
            if (new File(legacy).exists()) {
                addDexPath.invoke(classLoader, legacy);
            }
        } catch (Throwable unused4) {
        }
    }

    /** Instantiates the guest's content providers and publishes them to the virtual AMS. */
    private void installContentProviders(Context context, List<ProviderInfo> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Context wrapped = (context == null || (context instanceof l)) ? context : new l(context);
        ArrayList<IActivityManager.ContentProviderHolder> holders = new ArrayList<>();
        for (ProviderInfo providerInfo : list) {
            try {
                Context providerContext = providerInfo != null
                        && (h.t(providerInfo.packageName) || "com.google.android.gms".equals(providerInfo.packageName)) ? context : wrapped;
                IActivityManager.ContentProviderHolder holder = com.virtualapppubg.internal.w2.b.b(providerContext, providerInfo);
                if (holder == null) {
                    ClassLoader classLoader = providerContext.getClassLoader();
                    if (providerInfo.name == null) {
                        continue;
                    }
                    ContentProvider provider = (ContentProvider) Class.forName(providerInfo.name, true, classLoader).newInstance();
                    provider.attachInfo(providerContext, providerInfo);
                    IContentProvider iContentProvider = getIContentProvider(provider);
                    if (iContentProvider == null) {
                        continue;
                    }
                    holder = new IActivityManager.ContentProviderHolder(providerInfo);
                    holder.provider = iContentProvider;
                }
                holder.noReleaseNeeded = true;
                holders.add(holder);
            } catch (Throwable unused) {
            }
        }
        if (holders.isEmpty()) {
            return;
        }
        com.virtualapppubg.internal.u2.c.g().m(holders);
    }

    /** ContentProvider.getIContentProvider() is a hidden framework method. */
    private static IContentProvider getIContentProvider(ContentProvider provider) throws Exception {
        Method method = ContentProvider.class.getDeclaredMethod("getIContentProvider");
        method.setAccessible(true);
        return (IContentProvider) method.invoke(provider);
    }

    private void installCrashShield() {
        com.virtualapppubg.internal.w2.c.j();
    }

    /**
     * Registers the guest's static receivers dynamically. Receivers without filters get the
     * synthetic "<hostPkg>.BRC_<pkg>_<cls>" action used for explicit broadcasts. Static receivers
     * therefore only fire while the guest process is alive.
     */
    private static void installReceivers(Context context, List<ReceiverInfo> list) {
        ClassLoader classLoader = context.getClassLoader();
        for (ReceiverInfo receiverInfo : list) {
            ComponentName componentName = receiverInfo.component;
            IntentFilter[] filters = receiverInfo.filters;
            if (filters == null || filters.length == 0) {
                IntentFilter filter = new IntentFilter();
                filter.addAction(VirtualCore.getReceiverAction(componentName.getPackageName(), componentName.getClassName()));
                filters = new IntentFilter[]{filter};
            }
            for (IntentFilter filter : filters) {
                try {
                    BroadcastReceiver receiver = (BroadcastReceiver) classLoader.loadClass(componentName.getClassName()).newInstance();
                    if (receiverInfo.permission != null) {
                        context.registerReceiver(receiver, filter, receiverInfo.permission, null);
                    } else {
                        context.registerReceiver(receiver, filter);
                    }
                } catch (Throwable unused) {
                }
            }
        }
    }

    /** NPEs from the legacy action bar / PhoneWindow (recursively through the cause chain). */
    private static boolean isShieldable(Throwable th) {
        if (th == null) {
            return false;
        }
        String message = th.getMessage();
        if (th instanceof NullPointerException) {
            if (message != null && (message.contains("ActionBarContainer") || message.contains("setAlpha"))) {
                return true;
            }
            for (StackTraceElement frame : th.getStackTrace()) {
                String className = frame.getClassName();
                if (className.contains("WindowDecorActionBar") || className.contains("ActionBarOverlayLayout") || className.contains("PhoneWindow")) {
                    return true;
                }
            }
        }
        Throwable cause = th.getCause();
        return cause != null && isShieldable(cause);
    }

    private void sendMessage(int i, Object obj) {
        Message message = Message.obtain();
        message.what = i;
        message.obj = obj;
        this.mH.sendMessage(message);
    }

    private void setupPubgEnvironment(String str, String str2, String str3) {
        if (str == null || !(str.contains("pubg") || str.contains("tencent.ig") || str.contains("vng"))) {
            return;
        }
        try {
            File file = new File(str2, "shared_prefs");
            if (!file.exists()) {
                file.mkdirs();
            }
            File file2 = new File(file, "GCloudCoreSP.xml");
            File file3 = new File("/data/data/" + str + "/shared_prefs/GCloudCoreSP.xml");
            if (file3.exists() && file3.canRead()) {
                copyFile(file3, file2);
            } else {
                writeFile(file2, "<?xml version='1.0' encoding='utf-8' standalone='yes' ?>\n<map>\n    <string name=\"GCloud.config\">p/eRFfMOQqF+A6MIyikrGA==</string>\n    <string name=\"game.rcconfig\">KWCsQ5hhMO6iu+ONRmxA+Q==</string>\n    <string name=\"RemoteConfig.config\">64a0t6NycLWdqVipxWGufA==</string>\n</map>\n");
            }
            File file4 = new File(str3, "cache");
            if (!file4.exists()) {
                file4.mkdirs();
            }
            File file5 = new File("/sdcard/Android/data/" + str + "/cache");
            if (!file5.exists()) {
                file5 = new File("/storage/emulated/0/Android/data/" + str + "/cache");
            }
            boolean z = false;
            if (file5.exists() && file5.isDirectory()) {
                String[] strArr = {"GCloud.config", "RemoteConfig.config", "game.rcconfig", "GUID"};
                int i = 0;
                for (int i2 = 4; i < i2; i2 = 4) {
                    String str4 = strArr[i];
                    File file6 = new File(file5, str4);
                    File file7 = new File(file4, str4);
                    if (file6.exists() && (!file7.exists() || file7.length() != file6.length())) {
                        copyFile(file6, file7);
                    }
                    i++;
                }
            }
            File file8 = new File(file4, "GUID");
            if (!file8.exists() || file8.length() < 10) {
                writeFile(file8, "5bdd531b-8035-4dd1-992e-a0e0d10dc07e");
            }
            File file9 = new File(str3, "files/UE4Game/ShadowTrackerExtra/ShadowTrackerExtra/Saved");
            if (!file9.exists()) {
                file9.mkdirs();
            }
            File file10 = new File(file9, "StatEventReportedFlag");
            writeFile(file10, "app_launch=true\nloading_completed=true\npatch_check=true\npatch_start=true\npatch_completed=true\nprivatepolicy_start=true\nprivatepolicy_acceptall=true\n");
            File file11 = new File(file9, "SrcVersion.ini");
            File file12 = new File("/sdcard/Android/data/" + str + "/files/UE4Game/ShadowTrackerExtra/ShadowTrackerExtra/Saved/SrcVersion.ini");
            if (!file12.exists()) {
                file12 = new File("/storage/emulated/0/Android/data/" + str + "/files/UE4Game/ShadowTrackerExtra/ShadowTrackerExtra/Saved/SrcVersion.ini");
            }
            try {
                if (file12.exists() && file12.canRead()) {
                    copyFile(file12, file11);
                    if (!file11.exists() || file11.length() < 30) {
                        writeFile(file11, "[version]\nfirstversion=4.6.0.21530\nlastversion=4.6.0.21530\nbootnum=8\nAppVersion=4.7.0.21740\nSrcVersion=4.7.0.21783\n");
                    }
                } else {
                    writeFile(file11, "[version]\nfirstversion=4.6.0.21530\nlastversion=4.6.0.21530\nbootnum=8\nAppVersion=4.7.0.21740\nSrcVersion=4.7.0.21783\n");
                }
            } catch (Throwable unused) {
            }
            File file13 = new File(file9, "coverversion.ini");
            File file14 = new File("/sdcard/Android/data/" + str + "/files/UE4Game/ShadowTrackerExtra/ShadowTrackerExtra/Saved/coverversion.ini");
            if (!file14.exists()) {
                file14 = new File("/storage/emulated/0/Android/data/" + str + "/files/UE4Game/ShadowTrackerExtra/ShadowTrackerExtra/Saved/coverversion.ini");
            }
            try {
                if (file14.exists() && file14.canRead()) {
                    copyFile(file14, file13);
                    z = true;
                }
            } catch (Throwable unused2) {
            }
            if (!z || !file13.exists() || file13.length() < 120) {
                writeFile(file13, "[main]\nlastregion=0C9ACD\nlastshop=1FB9E56F811E\nlastsplitminipak=69\nsavedregion=0C9ACD\nsavedshop=1FB9E56F811E\nsavedsplitminipak=69\n");
            }
            File file15 = new File(file9, "Paks");
            if (!file15.exists()) {
                file15.mkdirs();
            }
            try {
                Thread thread = new Thread(new j(null, 7, file10), "Virtualapppubg-PUBG-FlagWatcher");
                thread.setDaemon(true);
                thread.start();
            } catch (Throwable th) {
                Log.e(TAG, "setupPubgEnvironment error", th);
            }
        } catch (Throwable th2) {
            Log.e(TAG, "setupPubgEnvironment error", th2);
        }
    }

    /** Writes {@code content} (UTF-8) to {@code file}, creating parent directories. */
    public static void writeFile(File file, String str) {
        try {
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            FileOutputStream out = new FileOutputStream(file, false);
            try {
                out.write(str.getBytes("UTF-8"));
                out.flush();
                out.getFD().sync();
            } finally {
                out.close();
            }
        } catch (Throwable unused) {
        }
    }

    @Override // com.virtualapppubg.client.IVClient
    public void bindApplication(String str, ApplicationInfo applicationInfo, List<String> list, List<ProviderInfo> list2) {
        if (isBound()) {
            return;
        }
        g.b(str, applicationInfo);
        c cVar = new c();
        cVar.a = str;
        cVar.b = applicationInfo;
        cVar.c = list != null ? list : new ArrayList<String>();
        cVar.d = list2 != null ? list2 : new ArrayList<ProviderInfo>();
        if (Looper.myLooper() == Looper.getMainLooper()) {
            handleBindApplication(cVar);
        } else {
            sendMessage(BIND_APPLICATION, cVar);
        }
    }

    /** Package of the bound guest app (from the bind data, available before Application creation). */
    public String geCurrentPackage() {
        c cVar = this.mBoundApplication;
        if (cVar != null) {
            return cVar.b.packageName;
        }
        return null;
    }

    @Override // com.virtualapppubg.client.IVClient
    public IBinder getAppThread() {
        return VirtualCore.mainThread().getApplicationThread();
    }

    public Application getCurrentApplication() {
        return this.mInitialApplication;
    }

    public String getCurrentPackage() {
        return geCurrentPackage();
    }

    public LoadedApk getPackageInfo() {
        c cVar = this.mBoundApplication;
        if (cVar != null) {
            return cVar.e;
        }
        return null;
    }

    public List<String> getSharedPackages() {
        c cVar = this.mBoundApplication;
        return cVar != null ? cVar.c : Collections.<String>emptyList();
    }

    @Override // com.virtualapppubg.client.IVClient
    public IBinder getToken() {
        return this.token;
    }

    public boolean isBound() {
        return this.mBoundApplication != null;
    }

    @Override // com.virtualapppubg.client.IVClient
    public void scheduleBindService(IBinder iBinder, Intent intent, boolean z) {
        Log.e("VIRTUALAPPPUBG_ACC", "VClientImpl.scheduleBindService: token=" + iBinder + " intent=" + intent + " rebind=" + z + " proc=" + VirtualCore.getCore().getProcessName());
        i.b(VirtualCore.mainThread().getApplicationThread(), iBinder, intent, z);
    }

    @Override // com.virtualapppubg.client.IVClient
    public void scheduleCreateService(IBinder iBinder, ServiceInfo serviceInfo) {
        Log.e("VIRTUALAPPPUBG_ACC", "VClientImpl.scheduleCreateService: info=" + (serviceInfo != null ? serviceInfo.name : "null")
                + " pkg=" + (serviceInfo != null ? serviceInfo.packageName : "null") + " proc=" + VirtualCore.getCore().getProcessName());
        i.c(VirtualCore.mainThread().getApplicationThread(), iBinder, serviceInfo);
    }

    @Override // com.virtualapppubg.client.IVClient
    public void scheduleServiceArgs(IBinder iBinder, boolean z, int i, int i2, Intent intent) {
        com.virtualapppubg.internal.w2.i.e(VirtualCore.mainThread().getApplicationThread(), iBinder, z, i, i2, intent);
    }

    @Override // com.virtualapppubg.client.IVClient
    public void scheduleStopService(IBinder iBinder) {
        i.f(VirtualCore.mainThread().getApplicationThread(), iBinder);
    }

    @Override // com.virtualapppubg.client.IVClient
    public void scheduleUnbindService(IBinder iBinder, Intent intent) {
        i.g(VirtualCore.mainThread().getApplicationThread(), iBinder, intent);
    }

    /** Set once by StubContentProvider.initProcess before attachClient. */
    public void setToken(IBinder iBinder) {
        if (this.token == null) {
            this.token = iBinder;
        }
    }

    /** Entry point used by the stub provider: bind {@code pkg} into this {@code processName}. */
    public void bindApplication(String str, String str2) {
        if (isBound()) {
            return;
        }
        AppInfo appInfo = VirtualCore.getCore().findApp(str);
        if (appInfo == null) {
            return;
        }
        ApplicationInfo applicationInfo = appInfo.getApplicationInfo();
        List<String> sharedPackages;
        try {
            try {
                sharedPackages = com.virtualapppubg.internal.u2.e.d.b().querySharedPackages(str);
            } catch (RemoteException e) {
                g.a(e);
                throw null;
            }
        } catch (Throwable unused) {
            sharedPackages = null;
        }
        List<ProviderInfo> providers = null;
        try {
            try {
                providers = com.virtualapppubg.internal.u2.e.d.b().queryContentProviders(str2, 0).getList();
            } catch (RemoteException e2) {
                g.a(e2);
                throw null;
            }
        } catch (Throwable unused2) {
        }
        bindApplication(str2, applicationInfo, sharedPackages, providers);
    }

    /**
     * Loads the detector plugin into this hosted-app process and runs all checks asynchronously.
     * The detector APK must be installed inside Virtualapppubg as a guest app named
     * "com.virtualapppubg.detector"; its native library is extracted alongside its APK.
     *
     * If the detector is not installed the method is a silent no-op.
     */
    private static void startDetectorPlugin(final String hostedPkg) {
        try {
            AppInfo detectorApp = VirtualCore.getCore().findApp("com.virtualapppubg.detector");
            if (detectorApp == null) return;
            String resolvedApkPath = detectorApp.apkPath;
            // If apkPath is missing/invalid (dependSystem case), fall back to system install
            if (resolvedApkPath == null || !new java.io.File(resolvedApkPath).exists()) {
                try {
                    android.content.pm.ApplicationInfo ai =
                        VirtualCore.getCore().getContext().getPackageManager()
                            .getApplicationInfo("com.virtualapppubg.detector", 0);
                    if (ai != null && ai.sourceDir != null) resolvedApkPath = ai.sourceDir;
                } catch (Throwable ignored) {}
            }
            if (resolvedApkPath == null || !new java.io.File(resolvedApkPath).exists()) {
                android.util.Log.w("VirtualapppubgDetector", "startDetectorPlugin: APK not found, apkPath=" + detectorApp.apkPath);
                return;
            }
            final String apkPath = resolvedApkPath;
            final String libDir  = detectorApp.libDir;
            new Thread("detector-" + hostedPkg) {
                @Override public void run() {
                    try {
                        ClassLoader parent = Thread.currentThread().getContextClassLoader();
                        if (parent == null) parent = ClassLoader.getSystemClassLoader();
                        java.io.File odexDir = VirtualCore.getCore().getContext()
                                .getDir("detector_odex", 0);
                        ClassLoader cl = new dalvik.system.DexClassLoader(
                                apkPath, odexDir.getAbsolutePath(), libDir, parent);
                        Class<?> checkerCls = cl.loadClass("com.virtualapppubg.detector.SvcChecker");
                        // Load the native lib (may already be loaded by the main classloader)
                        try {
                            System.loadLibrary("detector");
                        } catch (UnsatisfiedLinkError e) {
                            java.io.File so = new java.io.File(libDir, "libdetector.so");
                            try {
                                if (so.exists()) System.load(so.getAbsolutePath());
                            } catch (Throwable ignored) {}
                        } catch (Throwable ignored) {}
                        // Run checks
                        java.lang.reflect.Method checkMethod =
                                checkerCls.getMethod("check", android.content.Context.class);
                        android.content.Context ctx = VirtualCore.getCore().getContext();
                        Object result = checkMethod.invoke(null, ctx);
                        // Log summary to identify the hosted process
                        android.util.Log.i("VirtualapppubgDetector/" + hostedPkg,
                                "detector result: " + result);
                    } catch (Throwable t) {
                        android.util.Log.w("VirtualapppubgDetector", "plugin load failed for "
                                + hostedPkg + ": " + t);
                    }
                }
            }.start();
        } catch (Throwable t) {
            android.util.Log.w("VirtualapppubgDetector", "startDetectorPlugin error: " + t);
        }
    }
}
