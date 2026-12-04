package com.virtualapppubg.service.pm;

import android.annotation.TargetApi;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.ComponentInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.PermissionGroupInfo;
import android.content.pm.PermissionInfo;
import android.content.pm.ProviderInfo;
import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
import android.content.pm.Signature;
import android.os.Build;
import android.os.Bundle;
import android.os.Parcel;
import android.text.TextUtils;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.hook.patchs.pm.PackageManagerPatch;
import com.virtualapppubg.helper.proto.AppInfo;
import com.virtualapppubg.helper.proto.ReceiverInfo;
import com.virtualapppubg.helper.proto.VParceledListSlice;
import com.virtualapppubg.internal.e3.c;
import com.virtualapppubg.internal.e3.d;
import com.virtualapppubg.internal.e3.g;
import com.virtualapppubg.internal.e3.j;
import com.virtualapppubg.internal.e3.k;
import com.virtualapppubg.internal.e3.l;
import com.virtualapppubg.internal.e3.m;
import com.virtualapppubg.internal.e3.n;
import com.virtualapppubg.internal.e3.p;
import com.virtualapppubg.internal.e3.q;
import com.virtualapppubg.internal.e3.r;
import com.virtualapppubg.internal.e3.s;
import com.virtualapppubg.internal.q2.b;
import com.virtualapppubg.internal.w2.h;
import com.virtualapppubg.service.IPackageManager;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

public class VPackageManagerService extends IPackageManager.Stub {
    private static final boolean DEBUG_SHOW_INFO = false;
    static final String TAG = "PackageManager";
    private int[] mGids;
    private static final AtomicReference<VPackageManagerService> gService = new AtomicReference<>();
    public static final Comparator<ResolveInfo> mResolvePrioritySorter = new p();
    /** Providers with a higher android:initOrder are installed first. */
    private static final Comparator<ProviderInfo> mProviderInitOrderSorter = new Comparator<ProviderInfo>() {
        @Override
        public int compare(ProviderInfo providerInfo, ProviderInfo providerInfo2) {
            int i = providerInfo.initOrder;
            int i2 = providerInfo2.initOrder;
            if (i > i2) {
                return -1;
            }
            return i < i2 ? 1 : 0;
        }
    };
    final q mActivities = new q();
    final s mServices = new s();
    final q mReceivers = new q();
    final r mProviders = new r();
    final HashMap<ComponentName, l> mProvidersByComponent = new HashMap<>();
    final HashMap<String, j> mPermissions = new HashMap<>();
    final HashMap<String, k> mPermissionGroups = new HashMap<>();
    final HashMap<String, l> mProvidersByAuthority = new HashMap<>();
    private final Map<String, g> mPackages = c.a;
    private final Map<String, AppInfo> mAppInfos = c.b;

    public VPackageManagerService(int[] iArr) {
        this.mGids = iArr;
    }

    private ResolveInfo chooseBestActivity(Intent intent, String str, int i, List<ResolveInfo> list) {
        if (list == null) {
            return null;
        }
        int size = list.size();
        if (size != 1) {
            if (size <= 1) {
                return null;
            }
            ResolveInfo resolveInfo = list.get(0);
            ResolveInfo resolveInfo2 = list.get(1);
            if (resolveInfo.priority == resolveInfo2.priority && resolveInfo.preferredOrder == resolveInfo2.preferredOrder) {
                boolean z = resolveInfo.isDefault;
                boolean z2 = resolveInfo2.isDefault;
            }
        }
        return list.get(0);
    }

    private Context getContext() {
        return VirtualCore.getCore().getContext();
    }

    private long getFirstInstallTime(String str) {
        return 0L;
    }

    private long getLastInstallTime(String str) {
        return 0L;
    }

    private VAppManagerService getPMS() {
        return VAppManagerService.getService();
    }

    public static VPackageManagerService getService() {
        return gService.get();
    }

    
    public static boolean isSystemApp(ApplicationInfo applicationInfo) {
        return (applicationInfo == null || (applicationInfo.flags & 1) == 0) ? false : true;
    }

    public static void systemReady() {
        gService.set(new VPackageManagerService(VirtualCore.getCore().getGids()));
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public boolean activitySupportsIntent(ComponentName componentName, Intent intent, String str) {
        synchronized (this.mPackages) {
            try {
                d dVar = (d) this.mActivities.h.get(componentName);
                if (dVar == null) {
                    return false;
                }
                for (int i = 0; i < dVar.b.size(); i++) {
                    if (((PackageParser$ActivityIntentInfo) dVar.b.get(i)).match(intent.getAction(), str, intent.getScheme(), intent.getData(), intent.getCategories(), TAG) >= 0) {
                        return true;
                    }
                }
                return false;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public void analyzePackageLocked(AppInfo appInfo, g gVar) {
        int size = gVar.d.size();
        for (int i = 0; i < size; i++) {
            d dVar = (d) gVar.d.get(i);
            b.c(appInfo, dVar.g);
            this.mActivities.p(dVar, "activity");
        }
        ArrayList arrayList = gVar.g;
        int size2 = arrayList.size();
        for (int i2 = 0; i2 < size2; i2++) {
            m mVar = (m) arrayList.get(i2);
            b.c(appInfo, mVar.g);
            s sVar = this.mServices;
            sVar.h.put(mVar.b(), mVar);
            ArrayList arrayList2 = mVar.b;
            int size3 = arrayList2.size();
            for (int i3 = 0; i3 < size3; i3++) {
                sVar.a((PackageParser$ServiceIntentInfo) arrayList2.get(i3));
            }
        }
        ArrayList arrayList3 = gVar.e;
        int size4 = arrayList3.size();
        for (int i4 = 0; i4 < size4; i4++) {
            d dVar2 = (d) arrayList3.get(i4);
            b.c(appInfo, dVar2.g);
            this.mReceivers.p(dVar2, "receiver");
        }
        ArrayList arrayList4 = gVar.f;
        int size5 = arrayList4.size();
        for (int i5 = 0; i5 < size5; i5++) {
            l lVar = (l) arrayList4.get(i5);
            b.c(appInfo, lVar.g);
            r rVar = this.mProviders;
            HashMap map = rVar.h;
            if (!map.containsKey(lVar.b())) {
                map.put(lVar.b(), lVar);
                ArrayList arrayList5 = lVar.b;
                int size6 = arrayList5.size();
                for (int i6 = 0; i6 < size6; i6++) {
                    rVar.a((PackageParser$ProviderIntentInfo) arrayList5.get(i6));
                }
            }
            for (String str : lVar.g.authority.split(";")) {
                if (!this.mProvidersByAuthority.containsKey(str)) {
                    this.mProvidersByAuthority.put(str, lVar);
                }
            }
            this.mProvidersByComponent.put(lVar.b(), lVar);
        }
        ArrayList arrayList6 = gVar.b;
        int size7 = arrayList6.size();
        for (int i7 = 0; i7 < size7; i7++) {
            j jVar = (j) arrayList6.get(i7);
            this.mPermissions.put(jVar.c, jVar);
        }
        ArrayList arrayList7 = gVar.c;
        int size8 = arrayList7.size();
        for (int i8 = 0; i8 < size8; i8++) {
            k kVar = (k) arrayList7.get(i8);
            this.mPermissionGroups.put(kVar.c, kVar);
        }
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public int checkPermission(String str, String str2) {
        return ("android.permission.INTERACT_ACROSS_USERS".equals(str) || "android.permission.INTERACT_ACROSS_USERS_FULL".equals(str)) ? -1 : 0;
    }

    public void deletePackageLocked(String str) {
        g gVar = this.mPackages.get(str);
        if (gVar == null) {
            return;
        }
        ArrayList arrayList = gVar.d;
        int size = arrayList.size();
        for (int i = 0; i < size; i++) {
            this.mActivities.s((d) arrayList.get(i));
        }
        ArrayList arrayList2 = gVar.g;
        int size2 = arrayList2.size();
        for (int i2 = 0; i2 < size2; i2++) {
            m mVar = (m) arrayList2.get(i2);
            s sVar = this.mServices;
            sVar.h.remove(mVar.b());
            ArrayList arrayList3 = mVar.b;
            int size3 = arrayList3.size();
            for (int i3 = 0; i3 < size3; i3++) {
                sVar.l((PackageParser$ServiceIntentInfo) arrayList3.get(i3));
            }
        }
        ArrayList arrayList4 = gVar.e;
        int size4 = arrayList4.size();
        for (int i4 = 0; i4 < size4; i4++) {
            this.mReceivers.s((d) arrayList4.get(i4));
        }
        ArrayList arrayList5 = gVar.f;
        int size5 = arrayList5.size();
        for (int i5 = 0; i5 < size5; i5++) {
            l lVar = (l) arrayList5.get(i5);
            r rVar = this.mProviders;
            rVar.h.remove(lVar.b());
            ArrayList arrayList6 = lVar.b;
            int size6 = arrayList6.size();
            for (int i6 = 0; i6 < size6; i6++) {
                rVar.l((PackageParser$ProviderIntentInfo) arrayList6.get(i6));
            }
            for (String str2 : lVar.g.authority.split(";")) {
                this.mProvidersByAuthority.remove(str2);
            }
            this.mProvidersByComponent.remove(lVar.b());
        }
        ArrayList arrayList7 = gVar.b;
        int size7 = arrayList7.size();
        for (int i7 = 0; i7 < size7; i7++) {
            this.mPermissions.remove(((j) arrayList7.get(i7)).c);
        }
        ArrayList arrayList8 = gVar.c;
        int size8 = arrayList8.size();
        for (int i8 = 0; i8 < size8; i8++) {
            this.mPermissionGroups.remove(((k) arrayList8.get(i8)).c);
        }
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public ActivityInfo getActivityInfo(ComponentName componentName, int i) {
        ActivityInfo activityInfo;
        synchronized (this.mPackages) {
            try {
                d dVar = (d) this.mActivities.h.get(componentName);
                if (dVar != null) {
                    ActivityInfo activityInfoG = n.g(dVar, i);
                    b.c(this.mAppInfos.get(activityInfoG.packageName), activityInfoG);
                    return activityInfoG;
                }
                if (componentName != null && this.mPackages.containsKey(componentName.getPackageName())) {
                    try {
                        PackageManager unHookPackageManager = VirtualCore.getCore().getUnHookPackageManager();
                        if (unHookPackageManager != null && (activityInfo = unHookPackageManager.getActivityInfo(componentName, i)) != null) {
                            b.c(this.mAppInfos.get(activityInfo.packageName), activityInfo);
                            return activityInfo;
                        }
                    } catch (Throwable unused) {
                    }
                }
                return null;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public List<PermissionGroupInfo> getAllPermissionGroups(int i) {
        ArrayList arrayList;
        PermissionGroupInfo permissionGroupInfo;
        synchronized (this.mPackages) {
            try {
                arrayList = new ArrayList(this.mPermissionGroups.size());
                for (k kVar : this.mPermissionGroups.values()) {
                    if (kVar == null) {
                        permissionGroupInfo = null;
                    } else {
                        int i2 = i & 128;
                        PermissionGroupInfo permissionGroupInfo2 = kVar.g;
                        if (i2 == 0) {
                            permissionGroupInfo = permissionGroupInfo2;
                        } else {
                            PermissionGroupInfo permissionGroupInfo3 = new PermissionGroupInfo(permissionGroupInfo2);
                            permissionGroupInfo3.metaData = kVar.d;
                            permissionGroupInfo = permissionGroupInfo3;
                        }
                    }
                    arrayList.add(permissionGroupInfo);
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        return arrayList;
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public ApplicationInfo getApplicationInfo(String str, int i) {
        synchronized (this.mPackages) {
            try {
                g gVar = this.mPackages.get(str);
                if (gVar == null) {
                    return null;
                }
                ApplicationInfo applicationInfoH = n.h(gVar, i);
                b.b(this.mAppInfos.get(applicationInfoH.packageName), applicationInfoH);
                return applicationInfoH;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public VParceledListSlice<ApplicationInfo> getInstalledApplications(int i) {
        ArrayList arrayList = new ArrayList(this.mPackages.size());
        synchronized (this.mPackages) {
            try {
                Iterator<g> it = this.mPackages.values().iterator();
                while (it.hasNext()) {
                    arrayList.add(getApplicationInfo(it.next().k, i));
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        return new VParceledListSlice<>(arrayList);
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public VParceledListSlice<PackageInfo> getInstalledPackages(int i) {
        ArrayList arrayList = new ArrayList(this.mPackages.size());
        synchronized (this.mPackages) {
            try {
                Iterator<g> it = this.mPackages.values().iterator();
                while (it.hasNext()) {
                    arrayList.add(getPackageInfo(it.next().k, i));
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        return new VParceledListSlice<>(arrayList);
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public PackageInfo getPackageInfo(String str, int i) {
        Signature[] signatureArr;
        PackageInfo packageArchiveInfo;
        Signature[] signatureArr2;
        Signature[] signatureArr3;
        PackageInfo packageInfo;
        String[] strArr;
        Signature[] signatureArr4;
        Class<?> cls;
        Signature[] signatureArr5;
        String[] strArr2;
        synchronized (this.mPackages) {
            try {
                g gVar = this.mPackages.get(str);
                PackageInfo hostPackageInfo = null;
                if (gVar == null) {
                    return null;
                }
                boolean zT = h.t(str);
                boolean z = (i & 64) != 0 || zT;
                int i2 = Build.VERSION.SDK_INT;
                boolean z2 = i2 >= 28 && ((134217728 & i) != 0 || zT);
                if ((z || z2) && ((signatureArr = gVar.w) == null || signatureArr.length == 0)) {
                    Bundle bundle = gVar.q;
                    if (bundle == null || !bundle.containsKey("fake-signature")) {
                        int i3 = i | 64;
                        if (i2 >= 28) {
                            i3 = 134217792 | i;
                        }
                        try {
                            hostPackageInfo = PackageManagerPatch.getHostPackageInfo(str, i3);
                            if (hostPackageInfo == null || (signatureArr3 = hostPackageInfo.signatures) == null) {
                                String str2 = gVar.r;
                                if (str2 == null) {
                                    str2 = gVar.x;
                                }
                                if (str2 != null && (packageArchiveInfo = VirtualCore.getCore().getContext().getPackageManager().getPackageArchiveInfo(str2, i3)) != null && (signatureArr2 = packageArchiveInfo.signatures) != null) {
                                    gVar.w = signatureArr2;
                                }
                            } else {
                                gVar.w = signatureArr3;
                            }
                        } catch (Throwable unused) {
                        }
                    } else {
                        String string = gVar.q.getString("fake-signature");
                        if (string != null) {
                            gVar.w = new Signature[]{new Signature(string)};
                        }
                    }
                }
                PackageInfo hostPackageInfo2 = hostPackageInfo;
                PackageInfo packageInfoI = n.i(gVar, this.mGids, i, getFirstInstallTime(str), getLastInstallTime(str));
                b.b(this.mAppInfos.get(str), packageInfoI.applicationInfo);
                if (packageInfoI.splitNames == null) {
                    if (hostPackageInfo2 == null) {
                        try {
                            hostPackageInfo2 = PackageManagerPatch.getHostPackageInfo(str, 0);
                        } catch (Throwable unused2) {
                        }
                    }
                    packageInfo = hostPackageInfo2;
                    if (packageInfo != null && (strArr2 = packageInfo.splitNames) != null) {
                        packageInfoI.splitNames = strArr2;
                    }
                } else {
                    packageInfo = hostPackageInfo2;
                }
                if (z) {
                    if (packageInfo == null || (signatureArr5 = packageInfo.signatures) == null) {
                        Signature[] signatureArr6 = gVar.w;
                        if (signatureArr6 != null) {
                            packageInfoI.signatures = signatureArr6;
                        }
                    } else {
                        packageInfoI.signatures = signatureArr5;
                    }
                }
                if (z2 && Build.VERSION.SDK_INT >= 28) {
                    if (packageInfo != null) {
                        try {
                            Field field = PackageInfo.class.getField("signingInfo");
                            Object obj = field.get(packageInfo);
                            if (obj != null) {
                                field.set(packageInfoI, obj);
                            }
                        } catch (Throwable unused3) {
                        }
                    }
                    try {
                        Field field2 = PackageInfo.class.getField("signingInfo");
                        if (field2.get(packageInfoI) == null && (signatureArr4 = packageInfoI.signatures) != null && signatureArr4.length > 0) {
                            try {
                                cls = Class.forName("android.content.pm.SigningDetails");
                            } catch (Throwable unused4) {
                                cls = Class.forName("android.content.pm.PackageParser$SigningDetails");
                            }
                            Constructor<?> declaredConstructor = cls.getDeclaredConstructor(Signature[].class, Integer.TYPE);
                            declaredConstructor.setAccessible(true);
                            Object objNewInstance = declaredConstructor.newInstance(packageInfoI.signatures, 1);
                            Constructor<?> declaredConstructor2 = Class.forName("android.content.pm.SigningInfo").getDeclaredConstructor(cls);
                            declaredConstructor2.setAccessible(true);
                            field2.set(packageInfoI, declaredConstructor2.newInstance(objNewInstance));
                        }
                    } catch (Throwable unused5) {
                    }
                }
                if ((i & 4096) != 0) {
                    String[] strArr3 = packageInfoI.requestedPermissions;
                    if (strArr3 == null || strArr3.length == 0) {
                        if (packageInfo == null) {
                            try {
                                packageInfo = VirtualCore.getCore().getContext().getPackageManager().getPackageInfo(str, i | 4096);
                            } catch (Throwable unused6) {
                            }
                        }
                        if (packageInfo != null && (strArr = packageInfo.requestedPermissions) != null) {
                            packageInfoI.requestedPermissions = strArr;
                            packageInfoI.requestedPermissionsFlags = packageInfo.requestedPermissionsFlags;
                        }
                    }
                    String[] strArr4 = packageInfoI.requestedPermissions;
                    if (strArr4 == null) {
                        packageInfoI.requestedPermissions = new String[0];
                        packageInfoI.requestedPermissionsFlags = new int[0];
                    } else {
                        int[] iArr = packageInfoI.requestedPermissionsFlags;
                        if (iArr == null || iArr.length != strArr4.length) {
                            int[] iArr2 = new int[strArr4.length];
                            packageInfoI.requestedPermissionsFlags = iArr2;
                            Arrays.fill(iArr2, 2);
                        }
                    }
                }
                return packageInfoI;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public PermissionGroupInfo getPermissionGroupInfo(String str, int i) {
        synchronized (this.mPackages) {
            try {
                k kVar = this.mPermissionGroups.get(str);
                if (kVar == null) {
                    return null;
                }
                int i2 = i & 128;
                PermissionGroupInfo permissionGroupInfo = kVar.g;
                if (i2 != 0) {
                    PermissionGroupInfo permissionGroupInfo2 = new PermissionGroupInfo(permissionGroupInfo);
                    permissionGroupInfo2.metaData = kVar.d;
                    permissionGroupInfo = permissionGroupInfo2;
                }
                return permissionGroupInfo;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public PermissionInfo getPermissionInfo(String str, int i) {
        synchronized (this.mPackages) {
            try {
                j jVar = this.mPermissions.get(str);
                if (jVar == null) {
                    return null;
                }
                int i2 = i & 128;
                PermissionInfo permissionInfo = jVar.g;
                if (i2 != 0) {
                    PermissionInfo permissionInfo2 = new PermissionInfo(permissionInfo);
                    permissionInfo2.metaData = jVar.d;
                    permissionInfo = permissionInfo2;
                }
                return permissionInfo;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public ProviderInfo getProviderInfo(ComponentName componentName, int i) {
        synchronized (this.mPackages) {
            try {
                l lVar = this.mProvidersByComponent.get(componentName);
                if (lVar == null) {
                    return null;
                }
                ProviderInfo providerInfoJ = n.j(lVar, i);
                b.c(this.mAppInfos.get(providerInfoJ.packageName), providerInfoJ);
                return providerInfoJ;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public ActivityInfo getReceiverInfo(ComponentName componentName, int i) {
        synchronized (this.mPackages) {
            try {
                d dVar = (d) this.mReceivers.h.get(componentName);
                if (dVar == null) {
                    return null;
                }
                ActivityInfo activityInfoG = n.g(dVar, i);
                b.c(this.mAppInfos.get(activityInfoG.packageName), activityInfoG);
                return activityInfoG;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public List<IntentFilter> getReceiverIntentFilter(ActivityInfo activityInfo) {
        synchronized (this.mPackages) {
            try {
                d dVar = (d) this.mReceivers.h.get(new ComponentName(activityInfo.packageName, activityInfo.name));
                if (dVar == null) {
                    return null;
                }
                ArrayList arrayList = new ArrayList(dVar.b.size());
                Iterator it = dVar.b.iterator();
                while (it.hasNext()) {
                    arrayList.add((PackageParser$ActivityIntentInfo) it.next());
                }
                return arrayList;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public ServiceInfo getServiceInfo(ComponentName componentName, int i) {
        synchronized (this.mPackages) {
            try {
                m mVar = (m) this.mServices.h.get(componentName);
                if (mVar == null) {
                    return null;
                }
                ServiceInfo serviceInfoK = n.k(mVar, i);
                b.c(this.mAppInfos.get(serviceInfoK.packageName), serviceInfoK);
                return serviceInfoK;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // com.virtualapppubg.service.IPackageManager.Stub, android.os.Binder
    public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) throws android.os.RemoteException {
        return super.onTransact(i, parcel, parcel2, i2);
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public VParceledListSlice<ProviderInfo> queryContentProviders(String str, int i) {
        ArrayList arrayList = new ArrayList(3);
        synchronized (this.mPackages) {
            try {
                for (l lVar : this.mProvidersByComponent.values()) {
                    if (lVar.g.processName.equals(str)) {
                        arrayList.add(n.j(lVar, i));
                    }
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        if (!arrayList.isEmpty()) {
            Collections.sort(arrayList, mProviderInitOrderSorter);
        }
        return new VParceledListSlice<>(arrayList);
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public List<ResolveInfo> queryIntentActivities(Intent intent, String str, int i) {
        ComponentName component = intent.getComponent();
        if (component == null && intent.getSelector() != null) {
            intent = intent.getSelector();
            component = intent.getComponent();
        }
        boolean z = true;
        if (component != null) {
            ArrayList arrayList = new ArrayList(1);
            ActivityInfo activityInfo = getActivityInfo(component, i);
            if (activityInfo != null) {
                ResolveInfo resolveInfo = new ResolveInfo();
                resolveInfo.activityInfo = activityInfo;
                arrayList.add(resolveInfo);
            }
            return arrayList;
        }
        synchronized (this.mPackages) {
            try {
                String str2 = intent.getPackage();
                if (str2 == null) {
                    q qVar = this.mActivities;
                    qVar.i = i;
                    if ((i & 65536) == 0) {
                        z = false;
                    }
                    return qVar.i(intent, str, z);
                }
                g gVar = this.mPackages.get(str2);
                if (gVar != null) {
                    return this.mActivities.r(intent, str, i, gVar.d);
                }
                return new ArrayList();
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // com.virtualapppubg.service.IPackageManager
    @TargetApi(19)
    public List<ResolveInfo> queryIntentContentProviders(Intent intent, String str, int i) {
        ComponentName component = intent.getComponent();
        if (component == null && intent.getSelector() != null) {
            intent = intent.getSelector();
            component = intent.getComponent();
        }
        boolean z = true;
        if (component != null) {
            ArrayList arrayList = new ArrayList(1);
            ProviderInfo providerInfo = getProviderInfo(component, i);
            if (providerInfo != null) {
                ResolveInfo resolveInfo = new ResolveInfo();
                resolveInfo.providerInfo = providerInfo;
                arrayList.add(resolveInfo);
            }
            return arrayList;
        }
        synchronized (this.mPackages) {
            try {
                String str2 = intent.getPackage();
                if (str2 == null) {
                    r rVar = this.mProviders;
                    rVar.i = i;
                    if ((i & 65536) == 0) {
                        z = false;
                    }
                    return rVar.i(intent, str, z);
                }
                g gVar = this.mPackages.get(str2);
                ArrayList arrayListJ = null;
                if (gVar == null) {
                    return null;
                }
                r rVar2 = this.mProviders;
                ArrayList arrayList2 = gVar.f;
                if (arrayList2 == null) {
                    rVar2.getClass();
                } else {
                    rVar2.i = i;
                    if ((i & 65536) == 0) {
                        z = false;
                    }
                    int size = arrayList2.size();
                    ArrayList arrayList3 = new ArrayList(size);
                    for (int i2 = 0; i2 < size; i2++) {
                        ArrayList arrayList4 = ((l) arrayList2.get(i2)).b;
                        if (arrayList4 != null && arrayList4.size() > 0) {
                            PackageParser$ProviderIntentInfo[] packageParser$ProviderIntentInfoArr = new PackageParser$ProviderIntentInfo[arrayList4.size()];
                            arrayList4.toArray(packageParser$ProviderIntentInfoArr);
                            arrayList3.add(packageParser$ProviderIntentInfoArr);
                        }
                    }
                    arrayListJ = rVar2.j(intent, str, z, arrayList3);
                }
                return arrayListJ;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public List<ResolveInfo> queryIntentReceivers(Intent intent, String str, int i) {
        ComponentName component = intent.getComponent();
        if (component == null && intent.getSelector() != null) {
            intent = intent.getSelector();
            component = intent.getComponent();
        }
        boolean z = true;
        if (component != null) {
            ArrayList arrayList = new ArrayList(1);
            ActivityInfo receiverInfo = getReceiverInfo(component, i);
            if (receiverInfo != null) {
                ResolveInfo resolveInfo = new ResolveInfo();
                resolveInfo.activityInfo = receiverInfo;
                arrayList.add(resolveInfo);
            }
            return arrayList;
        }
        synchronized (this.mPackages) {
            try {
                String str2 = intent.getPackage();
                if (str2 != null) {
                    g gVar = this.mPackages.get(str2);
                    if (gVar == null) {
                        return null;
                    }
                    return this.mReceivers.r(intent, str, i, gVar.e);
                }
                q qVar = this.mReceivers;
                qVar.i = i;
                if ((i & 65536) == 0) {
                    z = false;
                }
                return qVar.i(intent, str, z);
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public List<ResolveInfo> queryIntentServices(Intent intent, String str, int i) {
        ComponentName component = intent.getComponent();
        if (component == null && intent.getSelector() != null) {
            intent = intent.getSelector();
            component = intent.getComponent();
        }
        boolean z = true;
        if (component != null) {
            ArrayList arrayList = new ArrayList(1);
            ServiceInfo serviceInfo = getServiceInfo(component, i);
            if (serviceInfo != null) {
                ResolveInfo resolveInfo = new ResolveInfo();
                resolveInfo.serviceInfo = serviceInfo;
                arrayList.add(resolveInfo);
            }
            return arrayList;
        }
        synchronized (this.mPackages) {
            try {
                String str2 = intent.getPackage();
                if (str2 == null) {
                    s sVar = this.mServices;
                    sVar.i = i;
                    if ((i & 65536) == 0) {
                        z = false;
                    }
                    return sVar.i(intent, str, z);
                }
                g gVar = this.mPackages.get(str2);
                ArrayList arrayListJ = null;
                if (gVar == null) {
                    return null;
                }
                s sVar2 = this.mServices;
                ArrayList arrayList2 = gVar.g;
                if (arrayList2 == null) {
                    sVar2.getClass();
                } else {
                    sVar2.i = i;
                    if ((i & 65536) == 0) {
                        z = false;
                    }
                    int size = arrayList2.size();
                    ArrayList arrayList3 = new ArrayList(size);
                    for (int i2 = 0; i2 < size; i2++) {
                        ArrayList arrayList4 = ((m) arrayList2.get(i2)).b;
                        if (arrayList4 != null && arrayList4.size() > 0) {
                            PackageParser$ServiceIntentInfo[] packageParser$ServiceIntentInfoArr = new PackageParser$ServiceIntentInfo[arrayList4.size()];
                            arrayList4.toArray(packageParser$ServiceIntentInfoArr);
                            arrayList3.add(packageParser$ServiceIntentInfoArr);
                        }
                    }
                    arrayListJ = sVar2.j(intent, str, z, arrayList3);
                }
                return arrayListJ;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public List<PermissionInfo> queryPermissionsByGroup(String str, int i) {
        synchronized (this.mPackages) {
        }
        return null;
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public List<ReceiverInfo> queryReceivers(String str, int i) {
        ActivityInfo activityInfoG;
        ArrayList arrayList = new ArrayList(3);
        synchronized (this.mPackages) {
            try {
                for (Object receiver : this.mReceivers.h.values()) {
                    d dVar = (d) receiver;
                    if (dVar.g.processName.equals(str) && (activityInfoG = n.g(dVar, i)) != null) {
                        ComponentName componentName = new ComponentName(((ComponentInfo) activityInfoG).packageName, ((ComponentInfo) activityInfoG).name);
                        ArrayList arrayList2 = dVar.b;
                        arrayList.add(new ReceiverInfo(componentName, arrayList2 != null ? (IntentFilter[]) arrayList2.toArray(new IntentFilter[arrayList2.size()]) : null, activityInfoG.permission));
                    }
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        return arrayList;
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public List<String> querySharedPackages(String str) {
        synchronized (this.mPackages) {
            try {
                g gVar = this.mPackages.get(str);
                if (gVar != null && gVar.u != null) {
                    ArrayList arrayList = new ArrayList();
                    for (g gVar2 : this.mPackages.values()) {
                        if (TextUtils.equals(gVar2.u, gVar.u)) {
                            arrayList.add(gVar2.k);
                        }
                    }
                    return arrayList;
                }
                return Collections.EMPTY_LIST;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public ProviderInfo resolveContentProvider(String str, int i) {
        synchronized (this.mPackages) {
            try {
                l lVar = this.mProvidersByAuthority.get(str);
                if (lVar == null) {
                    return null;
                }
                ProviderInfo providerInfoJ = n.j(lVar, i);
                b.c(this.mAppInfos.get(providerInfoJ.packageName), providerInfoJ);
                return providerInfoJ;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public ResolveInfo resolveIntent(Intent intent, String str, int i) {
        return chooseBestActivity(intent, str, i, queryIntentActivities(intent, str, i));
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public ResolveInfo resolveService(Intent intent, String str, int i) {
        List<ResolveInfo> listQueryIntentServices = queryIntentServices(intent, str, i);
        if (listQueryIntentServices == null || listQueryIntentServices.size() < 1) {
            return null;
        }
        return listQueryIntentServices.get(0);
    }
}
