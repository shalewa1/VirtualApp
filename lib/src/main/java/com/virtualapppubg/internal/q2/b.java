package com.virtualapppubg.internal.q2;

import android.content.pm.ApplicationInfo;
import android.content.pm.ComponentInfo;
import android.os.Build;
import android.os.Process;
import android.text.TextUtils;
import com.virtualapppubg.client.hook.patchs.pm.PackageManagerPatch;
import com.virtualapppubg.helper.proto.AppInfo;
import java.lang.reflect.Field;

public abstract class b {
    public static void a(String str, ApplicationInfo applicationInfo) {
        if (applicationInfo == null || str == null) {
            return;
        }
        try {
            Field declaredField = ApplicationInfo.class.getDeclaredField("deviceProtectedDataDir");
            declaredField.setAccessible(true);
            if (declaredField.get(applicationInfo) == null) {
                declaredField.set(applicationInfo, str);
            }
        } catch (Throwable unused) {
        }
        try {
            Field declaredField2 = ApplicationInfo.class.getDeclaredField("credentialProtectedDataDir");
            declaredField2.setAccessible(true);
            if (declaredField2.get(applicationInfo) == null) {
                declaredField2.set(applicationInfo, str);
            }
        } catch (Throwable unused2) {
        }
    }

    public static void b(AppInfo appInfo, ApplicationInfo applicationInfo) {
        String[] strArr;
        Field field;
        Object obj;
        if (TextUtils.isEmpty(applicationInfo.processName)) {
            applicationInfo.processName = applicationInfo.packageName;
        }
        String str = appInfo.packageName;
        String strF = applicationInfo.name;
        if (strF == null) {
            strF = null;
        } else if (strF.charAt(0) == '.') {
            strF = str + strF;
        }
        applicationInfo.name = strF;
        applicationInfo.publicSourceDir = appInfo.apkPath;
        int i = Build.VERSION.SDK_INT;
        applicationInfo.flags &= -2097152;
        if (com.virtualapppubg.internal.w2.h.t(applicationInfo.packageName)) {
            applicationInfo.flags |= 1;
        }
        try {
            String[] strArr2 = applicationInfo.splitSourceDirs;
            if (strArr2 == null || strArr2.length == 0) {
                if (appInfo.getApplicationInfo() == null || appInfo.getApplicationInfo().splitSourceDirs == null || appInfo.getApplicationInfo().splitSourceDirs.length <= 0) {
                    try {
                        ApplicationInfo hostApplicationInfo = PackageManagerPatch.getHostApplicationInfo(appInfo.packageName);
                        if (hostApplicationInfo != null && (strArr = hostApplicationInfo.splitSourceDirs) != null && strArr.length > 0) {
                            applicationInfo.splitSourceDirs = strArr;
                            String[] strArr3 = hostApplicationInfo.splitPublicSourceDirs;
                            if (strArr3 == null) {
                                strArr3 = hostApplicationInfo.splitSourceDirs;
                            }
                            applicationInfo.splitPublicSourceDirs = strArr3;
                            if (i >= 26 && (obj = (field = ApplicationInfo.class.getField("splitNames")).get(hostApplicationInfo)) != null) {
                                field.set(applicationInfo, obj);
                            }
                        }
                    } catch (Throwable unused) {
                    }
                } else {
                    applicationInfo.splitSourceDirs = appInfo.getApplicationInfo().splitSourceDirs;
                    applicationInfo.splitPublicSourceDirs = appInfo.getApplicationInfo().splitPublicSourceDirs != null ? appInfo.getApplicationInfo().splitPublicSourceDirs : appInfo.getApplicationInfo().splitSourceDirs;
                }
            }
            String[] strArr4 = applicationInfo.splitSourceDirs;
            if (strArr4 == null || strArr4.length == 0) {
                String[] strArr5 = {appInfo.apkPath};
                applicationInfo.splitSourceDirs = strArr5;
                applicationInfo.splitPublicSourceDirs = strArr5;
            }
        } catch (Throwable unused2) {
        }
        try {
            // ApplicationInfo.scanSourceDir / scanPublicSourceDir are hidden framework fields.
            java.lang.reflect.Field scanSourceDir = ApplicationInfo.class.getDeclaredField("scanSourceDir");
            scanSourceDir.setAccessible(true);
            scanSourceDir.set(applicationInfo, applicationInfo.dataDir);
            java.lang.reflect.Field scanPublicSourceDir = ApplicationInfo.class.getDeclaredField("scanPublicSourceDir");
            scanPublicSourceDir.setAccessible(true);
            scanPublicSourceDir.set(applicationInfo, applicationInfo.dataDir);
        } catch (Throwable unused3) {
        }
        applicationInfo.sourceDir = appInfo.apkPath;
        String str2 = appInfo.dataDir;
        applicationInfo.dataDir = str2;
        a(str2, applicationInfo);
        applicationInfo.enabled = true;
        applicationInfo.nativeLibraryDir = appInfo.libDir;
        applicationInfo.uid = Process.myUid();
    }

    public static void c(AppInfo appInfo, ComponentInfo componentInfo) {
        if (componentInfo != null) {
            if (TextUtils.isEmpty(componentInfo.processName)) {
                componentInfo.processName = componentInfo.packageName;
            }
            b(appInfo, componentInfo.applicationInfo);
            String str = componentInfo.packageName;
            String strF = componentInfo.name;
            if (strF == null) {
                strF = null;
            } else if (strF.charAt(0) == '.') {
                strF = str + strF;
            }
            componentInfo.name = strF;
        }
    }

    public static void d(ApplicationInfo applicationInfo) {
        String[] strArr;
        Field field;
        Object obj;
        if (applicationInfo != null) {
            applicationInfo.uid = Process.myUid();
            a(applicationInfo.dataDir, applicationInfo);
            if (com.virtualapppubg.internal.w2.h.t(applicationInfo.packageName)) {
                applicationInfo.flags |= 1;
            }
            int i = Build.VERSION.SDK_INT;
            String[] strArr2 = applicationInfo.splitSourceDirs;
            if (strArr2 == null || strArr2.length <= 1) {
                try {
                    ApplicationInfo hostApplicationInfo = PackageManagerPatch.getHostApplicationInfo(applicationInfo.packageName);
                    if (hostApplicationInfo == null || (strArr = hostApplicationInfo.splitSourceDirs) == null || strArr.length <= 0) {
                        return;
                    }
                    applicationInfo.splitSourceDirs = strArr;
                    String[] strArr3 = hostApplicationInfo.splitPublicSourceDirs;
                    if (strArr3 == null) {
                        strArr3 = hostApplicationInfo.splitSourceDirs;
                    }
                    applicationInfo.splitPublicSourceDirs = strArr3;
                    if (i < 26 || (obj = (field = ApplicationInfo.class.getField("splitNames")).get(hostApplicationInfo)) == null) {
                        return;
                    }
                    field.set(applicationInfo, obj);
                } catch (Throwable unused) {
                }
            }
        }
    }
}
