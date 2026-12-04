package com.virtualapppubg.internal.e3;

import android.content.IntentFilter;
import android.content.pm.ProviderInfo;
import android.content.pm.ResolveInfo;
import com.virtualapppubg.service.pm.PackageParser$ProviderIntentInfo;
import com.virtualapppubg.service.pm.VPackageManagerService;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;

/** Real name: ProviderIntentResolver (PackageManagerService). */

public final class r extends b {
    public final HashMap h = new HashMap();
    public int i;

    
    
    
    
    
    
    
    @Override // com.virtualapppubg.internal.e3.b
    public final boolean c(IntentFilter intentFilter, ArrayList arrayList) {
        String str;
        String str2;
        ProviderInfo providerInfo = ((PackageParser$ProviderIntentInfo) intentFilter).e.g;
        for (int size = arrayList.size() - 1; size >= 0; size--) {
            ProviderInfo providerInfo2 = ((ResolveInfo) arrayList.get(size)).providerInfo;
            String str3 = providerInfo2.name;
            String str4 = providerInfo.name;
            if (str3 == null) {
                if (str4 == null) {
                    str = providerInfo2.packageName;
                    str2 = providerInfo.packageName;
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
                str = providerInfo2.packageName;
                str2 = providerInfo.packageName;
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
        return str.equals(((PackageParser$ProviderIntentInfo) intentFilter).e.a.k);
    }

    @Override // com.virtualapppubg.internal.e3.b
    public final IntentFilter[] g(int i) {
        return new PackageParser$ProviderIntentInfo[i];
    }

    @Override // com.virtualapppubg.internal.e3.b
    public final void n(ArrayList arrayList) {
        Collections.sort(arrayList, VPackageManagerService.mResolvePrioritySorter);
    }

    @Override // com.virtualapppubg.internal.e3.b
    
    public final ResolveInfo h(IntentFilter intentFilter, int i) {
        PackageParser$ProviderIntentInfo packageParser$ProviderIntentInfo = (PackageParser$ProviderIntentInfo) intentFilter;
        l lVar = packageParser$ProviderIntentInfo.e;
        ProviderInfo providerInfoJ = n.j(lVar, this.i);
        if (providerInfoJ == null) {
            return null;
        }
        ResolveInfo resolveInfo = new ResolveInfo();
        resolveInfo.providerInfo = providerInfoJ;
        if ((this.i & 64) != 0) {
            resolveInfo.filter = packageParser$ProviderIntentInfo;
        }
        resolveInfo.priority = packageParser$ProviderIntentInfo.getPriority();
        lVar.a.getClass();
        resolveInfo.preferredOrder = 0;
        resolveInfo.match = i;
        resolveInfo.isDefault = packageParser$ProviderIntentInfo.a;
        resolveInfo.labelRes = packageParser$ProviderIntentInfo.b;
        resolveInfo.nonLocalizedLabel = packageParser$ProviderIntentInfo.c;
        resolveInfo.icon = packageParser$ProviderIntentInfo.d;
        p.d(resolveInfo, VPackageManagerService.isSystemApp(resolveInfo.providerInfo.applicationInfo));
        return resolveInfo;
    }
}
