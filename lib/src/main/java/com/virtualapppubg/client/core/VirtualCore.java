package com.virtualapppubg.client.core;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.ActivityThread;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
import android.content.res.AssetManager;
import android.content.res.Resources;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteException;
import android.text.TextUtils;
import android.util.Log;
import com.virtualapppubg.client.hook.patchs.pm.PackageManagerPatch;
import com.virtualapppubg.helper.proto.AppInfo;
import com.virtualapppubg.helper.proto.InstallResult;
import com.virtualapppubg.helper.proto.VActRedirectResult;
import com.virtualapppubg.helper.proto.VRedirectActRequest;
import com.virtualapppubg.helper.storage.VirtualStorage;
import com.virtualapppubg.internal.o2.e;
import com.virtualapppubg.service.IAppManager;
import com.virtualapppubg.service.IPackageManager;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public final class VirtualCore {
    public static final String[] GMS_PACKAGES;
    public static final VirtualCore m;
    public static final ConcurrentHashMap n;
    public static final ConcurrentHashMap o;
    public PackageManager a;
    public String b;
    public ActivityThread c;
    public Context d;
    public Object e;
    public String f;
    public String g;
    public int h;
    public IAppManager i;
    public boolean j;
    public PackageInfo k;
    public HashMap l;

    static {
        VirtualCore virtualCore = new VirtualCore();
        virtualCore.l = new HashMap();
        m = virtualCore;
        n = new ConcurrentHashMap();
        o = new ConcurrentHashMap();
        GMS_PACKAGES = new String[]{"com.google.android.gsf", "com.google.android.gsf.login", "com.google.android.gms", "com.android.vending", "com.google.android.play.games"};
    }

    /** Activity.getActivityToken() is a hidden framework API. */
    private static IBinder getActivityToken(Activity activity) {
        try {
            return (IBinder) Activity.class.getMethod("getActivityToken").invoke(activity);
        } catch (Throwable th) {
            return null;
        }
    }

    public static boolean a(IAppManager iAppManager) {
        IBinder iBinderAsBinder;
        return iAppManager != null && (iBinderAsBinder = iAppManager.asBinder()) != null && iBinderAsBinder.isBinderAlive() && iBinderAsBinder.pingBinder();
    }

    public static VirtualCore getCore() {
        return m;
    }

    public static Object getHostBindData() {
        return getCore().e;
    }

    public static ComponentName getOriginComponentName(String str) {
        String str2 = String.format("%s.BRC_", getCore().getHostPkg());
        if (str == null || !str.startsWith(str2)) {
            return null;
        }
        return ComponentName.unflattenFromString(str.replaceFirst(str2, "").replace("_", "/"));
    }

    public static PackageManager getPM() {
        return getCore().getPackageManager();
    }

    public static String getPermissionBroadcast() {
        return getCore().getHostPkg() + ".permission.VIRTUAL_BROADCAST";
    }

    public static String getReceiverAction(String str, String str2) {
        if (str2 != null && str2.startsWith(".")) {
            str2 = str + str2;
        }
        return String.format("%s.BRC_%s", getCore().getHostPkg(), str + "_" + str2);
    }

    public static ActivityThread mainThread() {
        return getCore().c;
    }

    public void addAppLifecycleCallback(e eVar) {
    }

    public void addLoadingPage(Intent intent, Activity activity) {
        if (activity != null) {
            addLoadingPage(intent, getActivityToken(activity));
        }
    }

    public AppInfo findApp(String str) {
        for (int i = 0; i < 2; i++) {
            try {
                IAppManager service = getService();
                if (service != null) {
                    return service.findAppInfo(str);
                }
                continue;
            } catch (RemoteException unused) {
                this.i = null;
                com.virtualapppubg.internal.v2.b.a();
            }
        }
        return null;
    }

    public List<AppInfo> getAllApps() {
        for (int i = 0; i < 2; i++) {
            try {
                IAppManager service = getService();
                if (service != null) {
                    return service.getAllApps();
                }
                continue;
            } catch (RemoteException unused) {
                this.i = null;
                com.virtualapppubg.internal.v2.b.a();
            }
        }
        return Collections.emptyList();
    }

    public int getAppCount() {
        int i = 0;
        for (int i2 = 0; i2 < 2; i2++) {
            try {
                IAppManager service = getService();
                if (service != null) {
                    return service.getAppCount();
                }
                continue;
            } catch (RemoteException unused) {
                this.i = null;
                com.virtualapppubg.internal.v2.b.a();
            }
        }
        return i;
    }

    public e getAppLifecycleCallback() {
        return null;
    }

    public Context getContext() {
        return this.d;
    }

    public int[] getGids() {
        return this.k.gids;
    }

    public String getHostPkg() {
        String str = this.b;
        if (str != null && !str.isEmpty()) {
            return this.b;
        }
        Context context = this.d;
        return context != null ? context.getPackageName() : "com.pubgm";
    }

    public PackageInfo getHostPkgInfo() {
        return this.k;
    }

    public Intent getLaunchIntent(String str) {
        Intent launchIntentForPackage;
        if (findApp(str) == null) {
            return null;
        }
        try {
            launchIntentForPackage = getPackageManager().getLaunchIntentForPackage(str);
        } catch (Throwable unused) {
            launchIntentForPackage = null;
        }
        if (launchIntentForPackage == null && getUnHookPackageManager() != null) {
            try {
                launchIntentForPackage = getUnHookPackageManager().getLaunchIntentForPackage(str);
            } catch (Throwable unused2) {
            }
        }
        if (launchIntentForPackage != null) {
            return launchIntentForPackage;
        }
        Intent intent = new Intent("android.intent.action.MAIN");
        intent.addCategory("android.intent.category.LAUNCHER");
        intent.setPackage(str);
        try {
            com.virtualapppubg.internal.u2.e eVar = com.virtualapppubg.internal.u2.e.d;
            List listD = eVar.d(intent, null, 0);
            if (listD == null || listD.isEmpty()) {
                intent.removeCategory("android.intent.category.LAUNCHER");
                intent.addCategory("android.intent.category.INFO");
                listD = eVar.d(intent, null, 0);
            }
            if (listD == null || listD.isEmpty() || ((ResolveInfo) listD.get(0)).activityInfo == null) {
                return launchIntentForPackage;
            }
            Intent intent2 = new Intent("android.intent.action.MAIN");
            try {
                intent2.addCategory("android.intent.category.LAUNCHER");
                intent2.setComponent(new ComponentName(str, ((ResolveInfo) listD.get(0)).activityInfo.name));
                intent2.setFlags(268435456);
            } catch (Throwable unused3) {
            }
            return intent2;
        } catch (Throwable unused4) {
            return launchIntentForPackage;
        }
    }

    public String getMainProcessName() {
        return this.f;
    }

    public PackageManager getPackageManager() {
        return this.d.getPackageManager();
    }

    public String getProcessName() {
        return this.g;
    }

    public Resources getResources(String str) {
        AppInfo appInfoFindApp = findApp(str);
        if (appInfoFindApp == null) {
            return null;
        }
        AssetManager assetManager;
        try {
            // AssetManager() and addAssetPath(String) are hidden framework APIs.
            assetManager = AssetManager.class.newInstance();
            AssetManager.class.getMethod("addAssetPath", String.class).invoke(assetManager, appInfoFindApp.apkPath);
        } catch (Throwable th) {
            return null;
        }
        Resources resources = this.d.getResources();
        return new Resources(assetManager, resources.getDisplayMetrics(), resources.getConfiguration());
    }

    public IAppManager getService() {
        Context context;
        if (!this.j && (context = this.d) != null) {
            try {
                startup(context);
            } catch (Throwable unused) {
            }
        }
        if (!a(this.i)) {
            synchronized (this) {
                for (int i = 0; i < 20; i++) {
                    if (a(this.i)) {
                        break;
                    }
                    IAppManager iAppManagerAsInterface = IAppManager.Stub.asInterface(com.virtualapppubg.internal.v2.b.b("app"));
                    this.i = iAppManagerAsInterface;
                    if (a(iAppManagerAsInterface)) {
                        break;
                    }
                    try {
                        Thread.sleep(100L);
                    } catch (InterruptedException unused2) {
                    }
                }
            }
        }
        return this.i;
    }

    public PackageManager getUnHookPackageManager() {
        return this.a;
    }

    public InstallResult installApp(String str, int i) {
        InstallResult installResult;
        for (int i2 = 0; i2 < 2; i2++) {
            try {
                IAppManager service = getService();
                if (service != null) {
                    return service.installApp(str, i);
                }
            } catch (RemoteException e) {
                this.i = null;
                com.virtualapppubg.internal.v2.b.a();
                if (i2 == 1) {
                    installResult = new InstallResult();
                    installResult.isSuccess = false;
                    installResult.error = e.toString();
                    return installResult;
                }
            }
        }
        installResult = new InstallResult();
        installResult.isSuccess = false;
        installResult.error = "Service not available";
        return installResult;
    }

    public void installGms() {
        String str;
        Context context;
        PackageManager unHookPackageManager = getUnHookPackageManager();
        if (unHookPackageManager == null && (context = getContext()) != null) {
            unHookPackageManager = context.getPackageManager();
        }
        if (unHookPackageManager == null) {
            return;
        }
        for (String str2 : GMS_PACKAGES) {
            try {
                ApplicationInfo applicationInfo = unHookPackageManager.getApplicationInfo(str2, 0);
                if (applicationInfo != null && (str = applicationInfo.sourceDir) != null) {
                    installApp(str, 34);
                }
            } catch (Throwable unused) {
            }
        }
    }

    public boolean isAppInstalled(String str) {
        String str2;
        Context context;
        if (str != null && (((str2 = this.b) == null || !str.equals(str2)) && ((context = this.d) == null || !str.equals(context.getPackageName())))) {
            for (int i = 0; i < 2; i++) {
                try {
                    IAppManager service = getService();
                    return service != null && service.isAppInstalled(str);
                } catch (RemoteException unused) {
                    this.i = null;
                    com.virtualapppubg.internal.v2.b.a();
                }
            }
        }
        return false;
    }

    public boolean isAppRunning(String str) {
        ActivityManager activityManager;
        List<ActivityManager.RunningAppProcessInfo> runningAppProcesses;
        String[] strArr;
        if (str == null) {
            return false;
        }
        try {
            Context context = this.d;
            if (context != null && (activityManager = (ActivityManager) context.getSystemService("activity")) != null && (runningAppProcesses = activityManager.getRunningAppProcesses()) != null) {
                for (ActivityManager.RunningAppProcessInfo runningAppProcessInfo : runningAppProcesses) {
                    if (runningAppProcessInfo != null && (strArr = runningAppProcessInfo.pkgList) != null) {
                        for (String str2 : strArr) {
                            if (str.equals(str2)) {
                                return true;
                            }
                        }
                    }
                }
            }
        } catch (Throwable unused) {
        }
        return false;
    }

    public boolean isChildProcess() {
        return 4 == this.h;
    }

    public boolean isHostPackageName(String str) {
        return TextUtils.equals(str, this.d.getPackageName());
    }

    public boolean isMainProcess() {
        return 3 == this.h;
    }

    public boolean isOutsideInstalled(String str) {
        try {
            return PackageManagerPatch.getHostApplicationInfo(str) != null;
        } catch (Throwable unused) {
            return false;
        }
    }

    public boolean isServiceProcess() {
        return 1 == this.h;
    }

    public boolean isStartup() {
        return this.j;
    }

    public boolean isVAppProcess() {
        return 2 == this.h;
    }

    public void killAllApps() {
        com.virtualapppubg.internal.u2.c cVar = com.virtualapppubg.internal.u2.c.c;
        try {
            cVar.h().killAllApps();
        } catch (RemoteException unused) {
        }
    }

    public void killApp(String str) {
        com.virtualapppubg.internal.u2.c cVar = com.virtualapppubg.internal.u2.c.c;
        try {
            cVar.h().killAppByPkg(str);
        } catch (RemoteException unused) {
        }
    }

    public void launchApp(String str) {
        ConcurrentHashMap concurrentHashMap = n;
        Intent launchIntent = (Intent) concurrentHashMap.get(str);
        if (launchIntent == null && (launchIntent = getLaunchIntent(str)) != null) {
            concurrentHashMap.put(str, launchIntent);
        }
        if (launchIntent == null) {
            throw new IllegalStateException("Cannot find launch intent for " + str);
        }
        launchIntent.addFlags(268435456);
        ConcurrentHashMap concurrentHashMap2 = o;
        ActivityInfo activityInfoResolveActivityInfo = (ActivityInfo) concurrentHashMap2.get(str);
        if (activityInfoResolveActivityInfo == null && (activityInfoResolveActivityInfo = resolveActivityInfo(launchIntent)) != null) {
            concurrentHashMap2.put(str, activityInfoResolveActivityInfo);
        }
        if (activityInfoResolveActivityInfo != null) {
            VRedirectActRequest vRedirectActRequest = new VRedirectActRequest(activityInfoResolveActivityInfo, launchIntent.getFlags() | 268435456);
            vRedirectActRequest.fromHost = true;
            vRedirectActRequest.cloneId = 0;
            VActRedirectResult vActRedirectResultN = com.virtualapppubg.internal.u2.c.c.n(vRedirectActRequest);
            if (vActRedirectResultN != null) {
                if (vActRedirectResultN.stubActInfo != null) {
                    Intent intent = new Intent();
                    ActivityInfo activityInfo = vActRedirectResultN.stubActInfo;
                    intent.setClassName(activityInfo.packageName, activityInfo.name);
                    intent.setFlags(268435456 | vActRedirectResultN.flags);
                    intent.putExtra("virtualapppubg_clone_id", 0);
                    intent.putExtra("V.Extra.TargetIntent", launchIntent);
                    intent.putExtra("V.Extra.StubActivityInfo", vActRedirectResultN.stubActInfo);
                    intent.putExtra("V.Extra.TargetActivityInfo", activityInfoResolveActivityInfo);
                    this.d.startActivity(intent);
                    return;
                }
                if (vActRedirectResultN.justReturn || vActRedirectResultN.newIntentToken != null || vActRedirectResultN.targetClient != null) {
                    return;
                }
            }
        }
        if (!isAppRunning(str)) {
            throw new IllegalStateException("Cannot launch " + str + ": virtual container allocation failed or framework locked.");
        }
    }

    public void preOpt(String str) {
        AppInfo appInfoFindApp = findApp(str);
        if (appInfoFindApp == null || appInfoFindApp.dependSystem) {
            return;
        }
        new com.virtualapppubg.internal.y2.a(appInfoFindApp.apkPath, appInfoFindApp.libDir, ClassLoader.getSystemClassLoader().getParent());
    }

    public void preloadAllApps() {
        try {
            IAppManager service = getService();
            if (service != null) {
                service.preloadAllApps();
            }
        } catch (RemoteException unused) {
        }
    }

    public synchronized ActivityInfo resolveActivityInfo(ComponentName componentName) {
        ActivityInfo activityInfo;
        activityInfo = (ActivityInfo) this.l.get(componentName);
        if (activityInfo == null) {
            com.virtualapppubg.internal.u2.e eVar = com.virtualapppubg.internal.u2.e.d;
            eVar.getClass();
            int i = 0;
            while (true) {
                if (i >= 2) {
                    activityInfo = null;
                    break;
                }
                try {
                    IPackageManager iPackageManagerB = eVar.b();
                    if (iPackageManagerB != null) {
                        activityInfo = iPackageManagerB.getActivityInfo(componentName, 0);
                        break;
                    }
                    continue;
                } catch (RemoteException unused) {
                    eVar.a = null;
                    com.virtualapppubg.internal.v2.b.a();
                }
                i++;
            }
            if (activityInfo != null) {
                this.l.put(componentName, activityInfo);
            }
        }
        return activityInfo;
    }

    public ServiceInfo resolveServiceInfo(Intent intent) {
        com.virtualapppubg.internal.u2.e eVar = com.virtualapppubg.internal.u2.e.d;
        String type = intent.getType();
        eVar.getClass();
        try {
            ResolveInfo resolveInfoResolveService = eVar.b().resolveService(intent, type, 0);
            if (resolveInfoResolveService != null) {
                return resolveInfoResolveService.serviceInfo;
            }
            return null;
        } catch (RemoteException e) {
            com.virtualapppubg.internal.p2.g.a(e);
            throw null;
        }
    }

    public void startup(Context context) {
        if (this.j) {
            return;
        }
        synchronized (this) {
            try {
                if (this.j) {
                    return;
                }
                com.virtualapppubg.internal.w2.c.t();
                if (Looper.myLooper() != Looper.getMainLooper()) {
                    Log.w("VirtualCore", "startup called on binder thread, proceeding safely.");
                }
                if (context != null && context.getApplicationContext() != null) {
                    context = context.getApplicationContext();
                }
                {
                    this.j = true;
                    com.virtualapppubg.internal.w2.c.j();
                    this.d = context;
                    ActivityThread activityThreadCurrentActivityThread = ActivityThread.currentActivityThread();
                    this.c = activityThreadCurrentActivityThread;
                    try {
                        this.e = com.virtualapppubg.internal.w2.b.a(activityThreadCurrentActivityThread);
                    } catch (Throwable unused) {
                    }
                    PackageManager packageManager = context.getPackageManager();
                    this.a = packageManager;
                    try {
                        this.k = packageManager.getPackageInfo(context.getPackageName(), 8);
                    } catch (Throwable unused2) {
                    }
                    this.b = context.getPackageName();
                    this.f = context.getApplicationInfo().processName;
                    ActivityThread activityThread = this.c;
                    if (activityThread != null) {
                        try {
                            this.g = activityThread.getProcessName();
                        } catch (Throwable unused3) {
                        }
                    }
                    if (this.g == null) {
                        this.g = com.virtualapppubg.internal.w2.c.i();
                    }
                    if (this.g == null) {
                        this.g = this.f;
                    }
                    if (this.g.equals(this.f)) {
                        this.h = 3;
                    } else if (this.g.endsWith(":x")) {
                        this.h = 1;
                    } else if (com.virtualapppubg.internal.u2.c.g().i(this.g)) {
                        this.h = 2;
                    } else {
                        this.h = 4;
                    }
                    if (this.h == 3) {
                        try {
                            VirtualStorage.prepareHost(context);
                        } catch (Throwable unused4) {
                        }
                    }
                    if (Build.VERSION.SDK_INT >= 30) {
                        try {
                            Class.forName("android.app.PropertyInvalidatedCache").getMethod("disableForTestMode", new Class[0]).invoke(null, new Object[0]);
                        } catch (Throwable unused5) {
                        }
                        try {
                            Class.forName("android.permission.PermissionManager").getMethod("disablePermissionCache", new Class[0]).invoke(null, new Object[0]);
                        } catch (Throwable unused6) {
                        }
                    }
                    try {
                        com.virtualapppubg.helper.compat.b.d();
                    } catch (Throwable unused7) {
                    }
                    com.virtualapppubg.internal.o2.d dVarD = com.virtualapppubg.internal.o2.d.d();
                    try {
                        dVarD.e();
                    } catch (Throwable th) {
                        Log.e("VirtualCore", "injectAll error", th);
                    }
                    try {
                        dVarD.c();
                    } catch (Throwable th2) {
                        Log.e("VirtualCore", "checkEnv error", th2);
                    }
                    try {
                        com.virtualapppubg.internal.q2.c.a(context);
                    } catch (Throwable th3) {
                        Log.e("VirtualCore", "fixContext error", th3);
                    }
                    this.j = true;
                    return;
                }
            } catch (Throwable th4) {
                throw th4;
            }
        }
    }

    public boolean uninstallApp(String str) {
        try {
            IAppManager service = getService();
            if (service != null) {
                return service.uninstallApp(str);
            }
            return false;
        } catch (RemoteException unused) {
            return false;
        }
    }

    public void addLoadingPage(Intent intent, IBinder iBinder) {
        if (iBinder != null) {
            Bundle bundle = new Bundle();
            com.virtualapppubg.internal.w2.c.r(bundle, iBinder);
            intent.putExtra("V.Extra.Sender", bundle);
        }
    }

    public synchronized ActivityInfo resolveActivityInfo(Intent intent) {
        ActivityInfo activityInfoResolveActivityInfo;
        ResolveInfo resolveInfoResolveIntent;
        ActivityInfo activityInfo;
        try {
            if (intent.getComponent() == null) {
                com.virtualapppubg.internal.u2.e eVar = com.virtualapppubg.internal.u2.e.d;
                String type = intent.getType();
                eVar.getClass();
                int i = 0;
                while (true) {
                    activityInfoResolveActivityInfo = null;
                    if (i >= 2) {
                        resolveInfoResolveIntent = null;
                        break;
                    }
                    try {
                        IPackageManager iPackageManagerB = eVar.b();
                        if (iPackageManagerB != null) {
                            resolveInfoResolveIntent = iPackageManagerB.resolveIntent(intent, type, 0);
                            break;
                        }
                        continue;
                    } catch (RemoteException unused) {
                        eVar.a = null;
                        com.virtualapppubg.internal.v2.b.a();
                    }
                    i++;
                }
                if (resolveInfoResolveIntent != null && (activityInfo = resolveInfoResolveIntent.activityInfo) != null) {
                    intent.setClassName(activityInfo.packageName, activityInfo.name);
                    this.l.put(intent.getComponent(), activityInfo);
                    activityInfoResolveActivityInfo = activityInfo;
                }
            } else {
                activityInfoResolveActivityInfo = resolveActivityInfo(intent.getComponent());
            }
        } catch (Throwable th) {
            throw th;
        }
        return activityInfoResolveActivityInfo;
    }
}
