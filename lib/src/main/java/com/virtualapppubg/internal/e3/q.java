package com.virtualapppubg.internal.e3;

import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.content.pm.ResolveInfo;
import com.virtualapppubg.service.pm.PackageParser$ActivityIntentInfo;
import com.virtualapppubg.service.pm.VPackageManagerService;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

/** Real name: ActivityIntentResolver (PackageManagerService). */

public final class q extends b {
    public final HashMap h = new HashMap();
    public int i;

    @Override // com.virtualapppubg.internal.e3.b
    public final boolean c(IntentFilter intentFilter, ArrayList arrayList) {
        ActivityInfo activityInfo = ((PackageParser$ActivityIntentInfo) intentFilter).e.g;
        for (int size = arrayList.size() - 1; size >= 0; size--) {
            ActivityInfo activityInfo2 = ((ResolveInfo) arrayList.get(size)).activityInfo;
            if (activityInfo2.name == activityInfo.name && activityInfo2.packageName == activityInfo.packageName) {
                return false;
            }
        }
        return true;
    }

    @Override // com.virtualapppubg.internal.e3.b
    public final /* bridge */ /* synthetic */ void e(IntentFilter intentFilter) {
    }

    @Override // com.virtualapppubg.internal.e3.b
    public final boolean f(IntentFilter intentFilter, String str) {
        return str.equals(((PackageParser$ActivityIntentInfo) intentFilter).e.a.k);
    }

    @Override // com.virtualapppubg.internal.e3.b
    public final IntentFilter[] g(int i) {
        return new PackageParser$ActivityIntentInfo[i];
    }

    @Override // com.virtualapppubg.internal.e3.b
    public final void n(ArrayList arrayList) {
        Collections.sort(arrayList, VPackageManagerService.mResolvePrioritySorter);
    }

    public final void p(d dVar, String str) {
        boolean zIsSystemApp = VPackageManagerService.isSystemApp(dVar.g.applicationInfo);
        this.h.put(dVar.b(), dVar);
        ArrayList arrayList = dVar.b;
        int size = arrayList.size();
        for (int i = 0; i < size; i++) {
            PackageParser$ActivityIntentInfo packageParser$ActivityIntentInfo = (PackageParser$ActivityIntentInfo) arrayList.get(i);
            if (!zIsSystemApp && packageParser$ActivityIntentInfo.getPriority() > 0 && "activity".equals(str)) {
                packageParser$ActivityIntentInfo.setPriority(0);
            }
            a(packageParser$ActivityIntentInfo);
        }
    }

    @Override // com.virtualapppubg.internal.e3.b
    public final ResolveInfo h(IntentFilter intentFilter, int i) {
        PackageParser$ActivityIntentInfo packageParser$ActivityIntentInfo = (PackageParser$ActivityIntentInfo) intentFilter;
        d dVar = packageParser$ActivityIntentInfo.e;
        ActivityInfo activityInfoG = n.g(dVar, this.i);
        if (activityInfoG == null) {
            return null;
        }
        ResolveInfo resolveInfo = new ResolveInfo();
        resolveInfo.activityInfo = activityInfoG;
        if ((this.i & 64) != 0) {
            resolveInfo.filter = packageParser$ActivityIntentInfo;
        }
        resolveInfo.priority = packageParser$ActivityIntentInfo.getPriority();
        dVar.a.getClass();
        resolveInfo.preferredOrder = 0;
        resolveInfo.match = i;
        resolveInfo.isDefault = packageParser$ActivityIntentInfo.a;
        resolveInfo.labelRes = packageParser$ActivityIntentInfo.b;
        resolveInfo.nonLocalizedLabel = packageParser$ActivityIntentInfo.c;
        resolveInfo.icon = packageParser$ActivityIntentInfo.d;
        p.d(resolveInfo, VPackageManagerService.isSystemApp(resolveInfo.activityInfo.applicationInfo));
        return resolveInfo;
    }

    public final List r(Intent intent, String str, int i, ArrayList arrayList) {
        if (arrayList == null) {
            return null;
        }
        this.i = i;
        boolean z = (i & 65536) != 0;
        int size = arrayList.size();
        ArrayList arrayList2 = new ArrayList(size);
        for (int i2 = 0; i2 < size; i2++) {
            ArrayList arrayList3 = ((d) arrayList.get(i2)).b;
            if (arrayList3 != null && arrayList3.size() > 0) {
                PackageParser$ActivityIntentInfo[] packageParser$ActivityIntentInfoArr = new PackageParser$ActivityIntentInfo[arrayList3.size()];
                arrayList3.toArray(packageParser$ActivityIntentInfoArr);
                arrayList2.add(packageParser$ActivityIntentInfoArr);
            }
        }
        return j(intent, str, z, arrayList2);
    }

    public final void s(d dVar) {
        this.h.remove(dVar.b());
        ArrayList arrayList = dVar.b;
        int size = arrayList.size();
        for (int i = 0; i < size; i++) {
            l((PackageParser$ActivityIntentInfo) arrayList.get(i));
        }
    }
}
