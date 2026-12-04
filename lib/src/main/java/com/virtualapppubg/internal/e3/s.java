package com.virtualapppubg.internal.e3;

import android.content.IntentFilter;
import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
import com.virtualapppubg.service.pm.PackageParser$ServiceIntentInfo;
import com.virtualapppubg.service.pm.VPackageManagerService;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;

/** Real name: ServiceIntentResolver (PackageManagerService). */

public final class s extends b {
    public final HashMap h = new HashMap();
    public int i;

    
    
    
    
    
    
    
    @Override // com.virtualapppubg.internal.e3.b
    public final boolean c(IntentFilter intentFilter, ArrayList arrayList) {
        String str;
        String str2;
        ServiceInfo serviceInfo = ((PackageParser$ServiceIntentInfo) intentFilter).e.g;
        for (int size = arrayList.size() - 1; size >= 0; size--) {
            ServiceInfo serviceInfo2 = ((ResolveInfo) arrayList.get(size)).serviceInfo;
            String str3 = serviceInfo2.name;
            String str4 = serviceInfo.name;
            if (str3 == null) {
                if (str4 == null) {
                    str = serviceInfo2.packageName;
                    str2 = serviceInfo.packageName;
                    if (str == null) {
                        if (str2 == null) {
                            return false;
                        }
                    } else if (str.equals(str2)) {
                        return false;
                    }
                } else {
                    continue;
                }
            } else if (str3.equals(str4)) {
                str = serviceInfo2.packageName;
                str2 = serviceInfo.packageName;
                if (str == null) {
                    if (str2 == null) {
                        return false;
                    }
                } else if (str.equals(str2)) {
                    return false;
                }
            } else {
                continue;
            }
        }
        return true;
    }

    @Override // com.virtualapppubg.internal.e3.b
    public final /* bridge */ /* synthetic */ void e(IntentFilter intentFilter) {
    }

    @Override // com.virtualapppubg.internal.e3.b
    public final boolean f(IntentFilter intentFilter, String str) {
        return str.equals(((PackageParser$ServiceIntentInfo) intentFilter).e.a.k);
    }

    @Override // com.virtualapppubg.internal.e3.b
    public final IntentFilter[] g(int i) {
        return new PackageParser$ServiceIntentInfo[i];
    }

    @Override // com.virtualapppubg.internal.e3.b
    public final void n(ArrayList arrayList) {
        Collections.sort(arrayList, VPackageManagerService.mResolvePrioritySorter);
    }

    @Override // com.virtualapppubg.internal.e3.b
    
    public final ResolveInfo h(IntentFilter intentFilter, int i) {
        PackageParser$ServiceIntentInfo packageParser$ServiceIntentInfo = (PackageParser$ServiceIntentInfo) intentFilter;
        m mVar = packageParser$ServiceIntentInfo.e;
        ServiceInfo serviceInfoK = n.k(mVar, this.i);
        if (serviceInfoK == null) {
            return null;
        }
        ResolveInfo resolveInfo = new ResolveInfo();
        resolveInfo.serviceInfo = serviceInfoK;
        if ((this.i & 64) != 0) {
            resolveInfo.filter = packageParser$ServiceIntentInfo;
        }
        resolveInfo.priority = packageParser$ServiceIntentInfo.getPriority();
        mVar.a.getClass();
        resolveInfo.preferredOrder = 0;
        resolveInfo.match = i;
        resolveInfo.isDefault = packageParser$ServiceIntentInfo.a;
        resolveInfo.labelRes = packageParser$ServiceIntentInfo.b;
        resolveInfo.nonLocalizedLabel = packageParser$ServiceIntentInfo.c;
        resolveInfo.icon = packageParser$ServiceIntentInfo.d;
        p.d(resolveInfo, VPackageManagerService.isSystemApp(resolveInfo.serviceInfo.applicationInfo));
        return resolveInfo;
    }
}
