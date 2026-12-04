package com.virtualapppubg.service.pm;

import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.net.Uri;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.util.DisplayMetrics;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.hook.patchs.pm.PackageManagerPatch;
import com.virtualapppubg.helper.proto.AppInfo;
import com.virtualapppubg.helper.proto.InstallResult;
import com.virtualapppubg.internal.b3.a;
import com.virtualapppubg.internal.e3.c;
import com.virtualapppubg.internal.e3.g;
import com.virtualapppubg.internal.e3.n;
import com.virtualapppubg.internal.e3.o;
import com.virtualapppubg.internal.w2.h;
import com.virtualapppubg.service.IAppManager;
import com.virtualapppubg.service.am.VActivityManagerService;
import com.virtualapppubg.service.interfaces.IAppObserver;
import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

public class VAppManagerService extends IAppManager.Stub {
    private static final String TAG = "VAppManagerService";
    private static final AtomicReference<VAppManagerService> gService = new AtomicReference<>();
    private RemoteCallbackList<IAppObserver> remoteCallbackList = new RemoteCallbackList<>();

    private boolean canUpdate(g gVar, g gVar2, int i) {
        if ((i & 8) == 0 || gVar.s >= gVar2.s) {
            return (i & 2) == 0 && (i & 4) != 0;
        }
        return true;
    }

    private static void ensureFoldersCreated(File... fileArr) {
        for (File file : fileArr) {
            if (!file.exists()) {
                file.mkdirs();
            }
        }
    }

    public static VAppManagerService getService() {
        return gService.get();
    }

    private synchronized InstallResult install(String str, int i, boolean z) {
        File[] fileArrListFiles;
        String[] strArr;
        String str2 = str;
        synchronized (this) {
            ApplicationInfo hostApplicationInfo = null;
            {
                if (str2 == null) {
                    return InstallResult.makeFailure("Not given the apk path.");
                }
                File file = new File(str2);
                if (file.exists() && file.isFile()) {
                    g gVar = parsePackage(file, 0);
                    if (gVar == null) {
                        return InstallResult.makeFailure("Unable to parse the package.");
                    }
                    InstallResult installResult = new InstallResult();
                    String str3 = gVar.k;
                    installResult.packageName = str3;
                    g gVar2 = (g) c.a.get(str3);
                    if (gVar2 != null) {
                        if ((i & 16) != 0) {
                            installResult.isUpdate = true;
                            return installResult;
                        }
                        if (!canUpdate(gVar2, gVar, i)) {
                            return InstallResult.makeFailure("Unable to update the Apk.");
                        }
                        installResult.isUpdate = true;
                    }
                    a aVar = a.a;
                    String str4 = gVar.k;
                    aVar.getClass();
                    File file2 = new File(a.a(str4), "lib");
                    boolean z2 = h.t(gVar.k) || "com.android.vending".equals(gVar.k) || "com.google.android.gsf".equals(gVar.k) || "com.google.android.play.games".equals(gVar.k);
                    boolean zIsOutsideInstalled = VirtualCore.getCore().isOutsideInstalled(gVar.k);
                    boolean z3 = !z2 && (zIsOutsideInstalled || (i & 32) != 0);
                    try {
                        hostApplicationInfo = PackageManagerPatch.getHostApplicationInfo(gVar.k);
                    } catch (Throwable unused) {
                    }
                    if (zIsOutsideInstalled && hostApplicationInfo != null && hostApplicationInfo.sourceDir != null) {
                        file = new File(hostApplicationInfo.sourceDir);
                        str2 = hostApplicationInfo.sourceDir;
                        String[] strArr2 = hostApplicationInfo.splitSourceDirs;
                        if (strArr2 != null && strArr2.length > 0) {
                            ApplicationInfo applicationInfo = gVar.a;
                            applicationInfo.splitSourceDirs = strArr2;
                            String[] strArr3 = hostApplicationInfo.splitPublicSourceDirs;
                            if (strArr3 == null) {
                                strArr3 = hostApplicationInfo.splitSourceDirs;
                            }
                            applicationInfo.splitPublicSourceDirs = strArr3;
                        }
                        ApplicationInfo applicationInfo2 = gVar.a;
                        applicationInfo2.sourceDir = str2;
                        String str5 = hostApplicationInfo.publicSourceDir;
                        if (str5 == null) {
                            str5 = hostApplicationInfo.sourceDir;
                        }
                        applicationInfo2.publicSourceDir = str5;
                    }
                    if (!z) {
                        if (installResult.isUpdate) {
                            com.virtualapppubg.internal.z2.a.B(file2);
                        }
                        if (!file2.exists() && !file2.mkdirs()) {
                            return InstallResult.makeFailure("Unable to create lib dir.");
                        }
                        com.virtualapppubg.internal.w2.c.e(new File(str2), file2, gVar.k);
                        if (z3) {
                            try {
                                a aVar2 = a.a;
                                String str6 = gVar.k;
                                aVar2.getClass();
                                File file3 = new File(a.a(str6), "apk/base.apk");
                                if (file3.exists()) {
                                    file3.delete();
                                }
                            } catch (Throwable unused2) {
                            }
                        } else {
                            a aVar3 = a.a;
                            String str7 = gVar.k;
                            aVar3.getClass();
                            File file4 = new File(a.a(str7), "apk/base.apk");
                            File parentFile = file4.getParentFile();
                            if ((parentFile.exists() || parentFile.mkdirs()) && file4.exists()) {
                                file4.delete();
                            }
                            com.virtualapppubg.internal.z2.a.v(file, file4);
                            gVar.a.sourceDir = file4.getPath();
                            gVar.a.publicSourceDir = file4.getPath();
                            File file5 = new File(str2);
                            File parentFile2 = file5.getParentFile();
                            ArrayList arrayList = new ArrayList();
                            if (hostApplicationInfo != null && (strArr = hostApplicationInfo.splitSourceDirs) != null && strArr.length > 0) {
                                for (String str8 : strArr) {
                                    File file6 = new File(str8);
                                    if (file6.exists()) {
                                        File file7 = new File(parentFile, file6.getName());
                                        com.virtualapppubg.internal.z2.a.v(file6, file7);
                                        arrayList.add(file7.getAbsolutePath());
                                        com.virtualapppubg.internal.w2.c.e(file7, file2, gVar.k);
                                    }
                                }
                            } else if (parentFile2 != null && parentFile2.exists() && (fileArrListFiles = parentFile2.listFiles(new o(file5.getName()))) != null && fileArrListFiles.length > 0) {
                                for (File file8 : fileArrListFiles) {
                                    File file9 = new File(parentFile, file8.getName());
                                    com.virtualapppubg.internal.z2.a.v(file8, file9);
                                    arrayList.add(file9.getAbsolutePath());
                                    com.virtualapppubg.internal.w2.c.e(file9, file2, gVar.k);
                                }
                            }
                            if (!arrayList.isEmpty()) {
                                gVar.a.splitSourceDirs = (String[]) arrayList.toArray(new String[0]);
                                ApplicationInfo applicationInfo3 = gVar.a;
                                applicationInfo3.splitPublicSourceDirs = applicationInfo3.splitSourceDirs;
                            }
                            file = file4;
                        }
                    }
                    if (gVar2 != null) {
                        c.b(gVar.k);
                    }
                    a aVar4 = a.a;
                    AppInfo appInfo = new AppInfo();
                    appInfo.dependSystem = z3;
                    appInfo.apkPath = file.getPath();
                    appInfo.packageName = gVar.k;
                    appInfo.setApplicationInfo(gVar.a);
                    String str9 = gVar.k;
                    aVar4.getClass();
                    File fileA = a.a(str9);
                    File file10 = new File(a.a(gVar.k), "lib");
                    File file11 = new File(a.a(gVar.k), "dalvik-cache");
                    File file12 = new File(a.a(gVar.k), "cache");
                    ensureFoldersCreated(fileA, file10, file11, file12);
                    appInfo.dataDir = fileA.getPath();
                    appInfo.libDir = file10.getPath();
                    appInfo.cacheDir = file12.getPath();
                    appInfo.odexDir = file11.getPath();
                    c.a(appInfo, gVar);
                    notifyAppInstalled(gVar.k);
                    installResult.isSuccess = true;
                    return installResult;
                }
                return InstallResult.makeFailure("APK File is not exist.");
            }
        }
    }

    private void notifyAppInstalled(String str) {
        int iBeginBroadcast = this.remoteCallbackList.beginBroadcast();
        while (true) {
            int i = iBeginBroadcast - 1;
            if (iBeginBroadcast <= 0) {
                this.remoteCallbackList.finishBroadcast();
                Intent intent = new Intent("Virtual.android.intent.action.PACKAGE_ADDED");
                intent.setData(Uri.fromParts("package", str, null));
                VirtualCore.getCore().getContext().sendBroadcast(intent);
                return;
            }
            try {
                ((IAppObserver) this.remoteCallbackList.getBroadcastItem(i)).onNewApp(str);
            } catch (RemoteException unused) {
            }
            iBeginBroadcast = i;
        }
    }

    private void notifyAppUninstalled(String str) {
        int iBeginBroadcast = this.remoteCallbackList.beginBroadcast();
        while (true) {
            int i = iBeginBroadcast - 1;
            if (iBeginBroadcast <= 0) {
                this.remoteCallbackList.finishBroadcast();
                Intent intent = new Intent("Virtual.android.intent.action.PACKAGE_REMOVED");
                intent.setData(Uri.fromParts("package", str, null));
                VirtualCore.getCore().getContext().sendBroadcast(intent);
                return;
            }
            try {
                ((IAppObserver) this.remoteCallbackList.getBroadcastItem(i)).onRemoveApp(str);
            } catch (RemoteException unused) {
            }
            iBeginBroadcast = i;
        }
    }

    private static g parsePackage(File file, int i) {
        String path = file.getPath();
        n nVar = new n();
        nVar.b = 1;
        nVar.a = path;
        DisplayMetrics displayMetrics = new DisplayMetrics();
        displayMetrics.setToDefaults();
        return nVar.t(file, file.getPath(), displayMetrics, i);
    }

    public static void systemReady() {
        VAppManagerService vAppManagerService = new VAppManagerService();
        gService.set(vAppManagerService);
        vAppManagerService.preloadAllApps();
    }

    @Override // com.virtualapppubg.service.IAppManager
    public AppInfo findAppInfo(String str) {
        synchronized (c.class) {
            try {
                if (str == null) {
                    return null;
                }
                return (AppInfo) c.b.get(str);
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // com.virtualapppubg.service.IAppManager
    public List<AppInfo> getAllApps() {
        return new ArrayList(c.b.values());
    }

    @Override // com.virtualapppubg.service.IAppManager
    public int getAppCount() {
        return c.b.size();
    }

    @Override // com.virtualapppubg.service.IAppManager
    public InstallResult installApp(String str, int i) {
        return install(str, i, false);
    }

    @Override // com.virtualapppubg.service.IAppManager
    public boolean isAppInstalled(String str) {
        return str != null && c.a.get(str) != null;
    }

    @Override // com.virtualapppubg.service.IAppManager
    public void preloadAllApps() {
        ArrayList<File> arrayList = new ArrayList<>(6);
        File[] fileArrListFiles = VirtualCore.getCore().getContext().getDir("VApps", 0).listFiles();
        if (fileArrListFiles != null) {
            for (File file : fileArrListFiles) {
                String name = file.getName();
                File file2 = new File(file, "apk/base.apk");
                if (file2.exists()) {
                    arrayList.add(file2);
                } else {
                    try {
                        ApplicationInfo hostApplicationInfo = PackageManagerPatch.getHostApplicationInfo(name);
                        if (hostApplicationInfo != null && hostApplicationInfo.sourceDir != null) {
                            arrayList.add(new File(hostApplicationInfo.sourceDir));
                        }
                    } catch (Throwable unused) {
                    }
                }
            }
        }
        for (File apk : arrayList) {
            try {
                install(apk.getPath(), 32, true);
            } catch (Throwable unused2) {
            }
        }
    }

    @Override // com.virtualapppubg.service.IAppManager
    public void registerObserver(IAppObserver iAppObserver) {
        try {
            this.remoteCallbackList.register(iAppObserver);
        } catch (Throwable unused) {
        }
    }

    @Override // com.virtualapppubg.service.IAppManager
    public boolean uninstallApp(String str) {
        synchronized (c.a) {
            try {
                if (!isAppInstalled(str)) {
                    return false;
                }
                VActivityManagerService.getService().killAppByPkg(str);
                a.a.getClass();
                com.virtualapppubg.internal.z2.a.B(a.a(str));
                c.b(str);
                notifyAppUninstalled(str);
                return true;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // com.virtualapppubg.service.IAppManager
    public void unregisterObserver(IAppObserver iAppObserver) {
        try {
            this.remoteCallbackList.unregister(iAppObserver);
        } catch (Throwable unused) {
        }
    }
}
