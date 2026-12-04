package com.virtualapppubg.client.hook.patchs.pm;

import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.Signature;
import android.os.Build;
import com.virtualapppubg.client.VClientImpl;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.q2.b;
import com.virtualapppubg.internal.u2.e;
import com.virtualapppubg.internal.w2.h;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

public final class Hook_GetPackageInfo extends Hook {
    private static final long GMS_MIN_VERSION = 269999999;

    public static final class SplitEntry implements Comparable<SplitEntry> {
        public final String a;
        public final String b;
        public final String c;

        public SplitEntry(String str, String str2, String str3) {
            this.a = str;
            this.b = str2;
            this.c = str3;
        }

        @Override // java.lang.Comparable
        public int compareTo(SplitEntry splitEntry) {
            return this.a.compareTo(splitEntry.a);
        }
    }

    private void fixGmsVersionIfNeeded(PackageInfo packageInfo, String str) {
        if (!"com.google.android.gms".equals(str) || packageInfo == null) {
            return;
        }
        if (!"com.google.android.gms".equals(VClientImpl.getClient() != null ? VClientImpl.getClient().getCurrentPackage() : null) && packageInfo.versionCode < GMS_MIN_VERSION) {
            packageInfo.versionCode = 269999999;
            if (Build.VERSION.SDK_INT >= 28) {
                try {
                    PackageInfo.class.getMethod("setLongVersionCode", Long.TYPE).invoke(packageInfo, Long.valueOf(GMS_MIN_VERSION));
                } catch (Throwable unused) {
                }
            }
        }
    }

    private void fixRequestedPermissions(PackageInfo packageInfo, String str, int i) {
        String[] strArr;
        if ((i & 4096) != 0) {
            String[] strArr2 = packageInfo.requestedPermissions;
            if (strArr2 == null || strArr2.length == 0) {
                try {
                    PackageInfo hostPackageInfo = PackageManagerPatch.getHostPackageInfo(str, i | 4096);
                    if (hostPackageInfo != null && (strArr = hostPackageInfo.requestedPermissions) != null) {
                        packageInfo.requestedPermissions = strArr;
                        packageInfo.requestedPermissionsFlags = hostPackageInfo.requestedPermissionsFlags;
                    }
                } catch (Throwable unused) {
                }
            }
            String[] strArr3 = packageInfo.requestedPermissions;
            if (strArr3 == null) {
                packageInfo.requestedPermissions = new String[0];
                packageInfo.requestedPermissionsFlags = new int[0];
                return;
            }
            int[] iArr = packageInfo.requestedPermissionsFlags;
            if (iArr == null || iArr.length != strArr3.length) {
                int[] iArr2 = new int[strArr3.length];
                packageInfo.requestedPermissionsFlags = iArr2;
                Arrays.fill(iArr2, 2);
            }
        }
    }

    
    private void fixSignaturesAndSigningInfo(PackageInfo packageInfo, String str, int i) {
        Signature[] signatureArr;
        PackageInfo packageArchiveInfo;
        Object signingInfo;
        Object signingInfo2;
        boolean z = h.t(str) || "com.google.android.play.games".equals(str);
        int i2 = i & 64;
        boolean z2 = !(i2 == 0 && (i & 134217728) == 0 && !z) && ((signatureArr = packageInfo.signatures) == null || signatureArr.length == 0 || z);
        int i3 = Build.VERSION.SDK_INT;
        boolean z3 = i3 >= 28 && !((134217728 & i) == 0 && i2 == 0 && !z) && getSigningInfo(packageInfo) == null;
        if (z2 || z3) {
            int i4 = i | 64;
            if (i3 >= 28) {
                i4 = 134217792 | i;
            }
            try {
                PackageInfo hostPackageInfo = PackageManagerPatch.getHostPackageInfo(str, i4);
                if (hostPackageInfo != null) {
                    Signature[] signatureArr2 = hostPackageInfo.signatures;
                    if (signatureArr2 != null && signatureArr2.length > 0) {
                        packageInfo.signatures = signatureArr2;
                    }
                    if (i3 >= 28 && (signingInfo = getSigningInfo(hostPackageInfo)) != null) {
                        setSigningInfo(packageInfo, signingInfo);
                    }
                } else {
                    ApplicationInfo applicationInfo = packageInfo.applicationInfo;
                    if (applicationInfo != null && applicationInfo.sourceDir != null && (packageArchiveInfo = VirtualCore.getCore().getContext().getPackageManager().getPackageArchiveInfo(packageInfo.applicationInfo.sourceDir, i4)) != null) {
                        Signature[] signatureArr3 = packageArchiveInfo.signatures;
                        if (signatureArr3 != null && signatureArr3.length > 0) {
                            packageInfo.signatures = signatureArr3;
                        }
                        if (i3 >= 28 && (signingInfo = getSigningInfo(packageArchiveInfo)) != null) {
                            setSigningInfo(packageInfo, signingInfo);
                        }
                    }
                }
            } catch (Throwable unused) {
            }
        }
        int i5 = Build.VERSION.SDK_INT;
        if (i5 >= 28 && getSigningInfo(packageInfo) == null) {
            tryConstructSigningInfo(packageInfo);
        }
        if (i5 >= 28) {
            Signature[] signatureArr4 = packageInfo.signatures;
            if ((signatureArr4 == null || signatureArr4.length == 0) && (signingInfo2 = getSigningInfo(packageInfo)) != null) {
                try {
                    packageInfo.signatures = (Signature[]) signingInfo2.getClass().getMethod("getApkContentsSigners", new Class[0]).invoke(signingInfo2, new Object[0]);
                } catch (Throwable unused2) {
                }
            }
        }
    }

    private void fixSplits(PackageInfo packageInfo, String str) {
        String[] strArr;
        ApplicationInfo applicationInfo;
        String[] strArr2;
        if (packageInfo == null || str == null) {
            return;
        }
        try {
            String[] strArr3 = packageInfo.splitNames;
            int i = 0;
            if (strArr3 != null && strArr3.length != 0) {
                if (strArr3 == null || strArr3.length <= 1 || (applicationInfo = packageInfo.applicationInfo) == null || (strArr2 = applicationInfo.splitSourceDirs) == null || strArr2.length != strArr3.length) {
                    return;
                }
                int length = strArr3.length;
                ArrayList arrayList = new ArrayList(length);
                int i2 = 0;
                while (i2 < length) {
                    String str2 = packageInfo.splitNames[i2];
                    ApplicationInfo applicationInfo2 = packageInfo.applicationInfo;
                    String str3 = applicationInfo2.splitSourceDirs[i2];
                    String[] strArr4 = applicationInfo2.splitPublicSourceDirs;
                    arrayList.add(new SplitEntry(str2, str3, (strArr4 == null || i2 >= strArr4.length) ? str3 : strArr4[i2]));
                    i2++;
                }
                Collections.sort(arrayList);
                String[] strArr5 = new String[length];
                String[] strArr6 = new String[length];
                String[] strArr7 = new String[length];
                while (i < length) {
                    strArr5[i] = ((SplitEntry) arrayList.get(i)).a;
                    strArr6[i] = ((SplitEntry) arrayList.get(i)).b;
                    strArr7[i] = ((SplitEntry) arrayList.get(i)).c;
                    i++;
                }
                packageInfo.splitNames = strArr5;
                ApplicationInfo applicationInfo3 = packageInfo.applicationInfo;
                applicationInfo3.splitSourceDirs = strArr6;
                applicationInfo3.splitPublicSourceDirs = strArr7;
                if (Build.VERSION.SDK_INT >= 26) {
                    ApplicationInfo.class.getField("splitNames").set(packageInfo.applicationInfo, strArr5);
                    return;
                }
                return;
            }
            PackageInfo hostPackageInfo = PackageManagerPatch.getHostPackageInfo(str, 0);
            if (hostPackageInfo == null || (strArr = hostPackageInfo.splitNames) == null || strArr.length <= 0) {
                return;
            }
            ApplicationInfo applicationInfo4 = hostPackageInfo.applicationInfo;
            String[] strArr8 = applicationInfo4 != null ? applicationInfo4.splitSourceDirs : null;
            String[] strArr9 = applicationInfo4 != null ? applicationInfo4.splitPublicSourceDirs : null;
            if (strArr == null || strArr8 == null || strArr.length != strArr8.length) {
                packageInfo.splitNames = strArr;
                ApplicationInfo applicationInfo5 = packageInfo.applicationInfo;
                if (applicationInfo5 == null || applicationInfo4 == null) {
                    return;
                }
                applicationInfo5.splitSourceDirs = applicationInfo4.splitSourceDirs;
                applicationInfo5.splitPublicSourceDirs = applicationInfo4.splitPublicSourceDirs;
                return;
            }
            int length2 = strArr.length;
            ArrayList arrayList2 = new ArrayList(length2);
            int i3 = 0;
            while (i3 < length2) {
                String str4 = strArr[i3];
                String str5 = strArr8[i3];
                arrayList2.add(new SplitEntry(str4, str5, (strArr9 == null || i3 >= strArr9.length) ? str5 : strArr9[i3]));
                i3++;
            }
            Collections.sort(arrayList2);
            String[] strArr10 = new String[length2];
            String[] strArr11 = new String[length2];
            String[] strArr12 = new String[length2];
            while (i < length2) {
                strArr10[i] = ((SplitEntry) arrayList2.get(i)).a;
                strArr11[i] = ((SplitEntry) arrayList2.get(i)).b;
                strArr12[i] = ((SplitEntry) arrayList2.get(i)).c;
                i++;
            }
            packageInfo.splitNames = strArr10;
            ApplicationInfo applicationInfo6 = packageInfo.applicationInfo;
            if (applicationInfo6 != null) {
                applicationInfo6.splitSourceDirs = strArr11;
                applicationInfo6.splitPublicSourceDirs = strArr12;
                if (Build.VERSION.SDK_INT >= 26) {
                    ApplicationInfo.class.getField("splitNames").set(packageInfo.applicationInfo, strArr10);
                }
            }
        } catch (Throwable unused) {
        }
    }

    private static Object getSigningInfo(PackageInfo packageInfo) {
        if (Build.VERSION.SDK_INT < 28) {
            return null;
        }
        try {
            return PackageInfo.class.getField("signingInfo").get(packageInfo);
        } catch (Throwable unused) {
            return null;
        }
    }

    private boolean isSystemOrHostPackage(String str) {
        if (str == null) {
            return false;
        }
        return "android".equals(str) || getHostPkg().equals(str) || h.t(str) || str.equals("com.google.android.webview") || str.equals("com.android.webview") || str.startsWith("com.google.android.trichromelibrary") || str.equals("com.google.android.play.games") || str.equals("com.android.chrome");
    }

    private static void setSigningInfo(PackageInfo packageInfo, Object obj) {
        if (Build.VERSION.SDK_INT >= 28) {
            try {
                PackageInfo.class.getField("signingInfo").set(packageInfo, obj);
            } catch (Throwable unused) {
            }
        }
    }

    private static void tryConstructSigningInfo(PackageInfo packageInfo) {
        Signature[] signatureArr;
        Class<?> cls;
        if (Build.VERSION.SDK_INT < 28 || (signatureArr = packageInfo.signatures) == null || signatureArr.length <= 0) {
            return;
        }
        try {
            try {
                cls = Class.forName("android.content.pm.SigningDetails");
            } catch (Throwable unused) {
                cls = Class.forName("android.content.pm.PackageParser$SigningDetails");
            }
            Constructor<?> declaredConstructor = cls.getDeclaredConstructor(Signature[].class, Integer.TYPE);
            declaredConstructor.setAccessible(true);
            Object objNewInstance = declaredConstructor.newInstance(packageInfo.signatures, 1);
            Constructor<?> declaredConstructor2 = Class.forName("android.content.pm.SigningInfo").getDeclaredConstructor(cls);
            declaredConstructor2.setAccessible(true);
            setSigningInfo(packageInfo, declaredConstructor2.newInstance(objNewInstance));
        } catch (Throwable unused2) {
        }
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean beforeHook(Object obj, Method method, Object... objArr) {
        return (objArr == null || objArr.length < 2 || objArr[0] == null) ? false : true;
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "getPackageInfo";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        PackageInfo packageInfoC;
        if (PackageManagerPatch.isCallingHost()) {
            return method.invoke(obj, objArr);
        }
        int iIntValue = 0;
        String str = (String) objArr[0];
        if (isAppProcess() && getHostPkg().equals(str)) {
            VClientImpl client = VClientImpl.getClient();
            String currentPackage = client != null ? client.getCurrentPackage() : null;
            if (currentPackage != null && !currentPackage.isEmpty()) {
                objArr[0] = currentPackage;
                str = currentPackage;
            }
        }
        Object obj2 = objArr[1];
        if (obj2 instanceof Integer) {
            iIntValue = ((Integer) obj2).intValue();
        } else if (obj2 instanceof Long) {
            iIntValue = ((Long) obj2).intValue();
        }
        try {
            packageInfoC = e.d.c(str, iIntValue);
        } catch (Throwable unused) {
            packageInfoC = null;
        }
        if (packageInfoC != null) {
            b.d(packageInfoC.applicationInfo);
            if (packageInfoC.applicationInfo != null && (h.t(str) || "com.google.android.play.games".equals(str))) {
                packageInfoC.applicationInfo.flags |= 1;
            }
            fixSignaturesAndSigningInfo(packageInfoC, str, iIntValue);
            fixSplits(packageInfoC, str);
            fixRequestedPermissions(packageInfoC, str, iIntValue);
            fixGmsVersionIfNeeded(packageInfoC, str);
            return packageInfoC;
        }
        if (isAppProcess() && !isSystemOrHostPackage(str)) {
            return null;
        }
        try {
            PackageInfo packageInfo = (PackageInfo) method.invoke(obj, objArr);
            if (packageInfo != null) {
                if (isAppProcess() && !isSystemOrHostPackage(str)) {
                    return null;
                }
                if (packageInfo.applicationInfo != null && (h.t(str) || "com.google.android.play.games".equals(str))) {
                    packageInfo.applicationInfo.flags |= 1;
                }
                fixSignaturesAndSigningInfo(packageInfo, str, iIntValue);
                fixSplits(packageInfo, str);
                fixRequestedPermissions(packageInfo, str, iIntValue);
                fixGmsVersionIfNeeded(packageInfo, str);
            }
            return packageInfo;
        } catch (Throwable unused2) {
            return null;
        }
    }
}
