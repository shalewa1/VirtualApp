package com.virtualapppubg.client.hook.patchs.pm;

import com.virtualapppubg.client.VClientImpl;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.helper.proto.AppInfo;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

class Hook_GetPackagesForUid extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean beforeHook(Object obj, Method method, Object... objArr) {
        // Always intercept: onHook returns the full guest+host package list regardless of which
        // UID is queried. The original gate (== myUid || 1000 || 0) missed guest-process UIDs
        // and any UID GMS uses when verifying the calling package identity.
        return true;
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "getPackagesForUid";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean isEnable() {
        return true;
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        String str;
        ArrayList arrayList = new ArrayList();
        VClientImpl client = VClientImpl.getClient();
        String currentPackage = client != null ? client.getCurrentPackage() : null;
        if (currentPackage != null) {
            arrayList.add(currentPackage);
        }
        List<String> sharedPackages = client != null ? client.getSharedPackages() : null;
        if (sharedPackages != null) {
            for (String str2 : sharedPackages) {
                if (str2 != null && !arrayList.contains(str2)) {
                    arrayList.add(str2);
                }
            }
        }
        try {
            List<AppInfo> allApps = VirtualCore.getCore().getAllApps();
            if (allApps != null) {
                for (AppInfo appInfo : allApps) {
                    if (appInfo != null && (str = appInfo.packageName) != null && !arrayList.contains(str)) {
                        arrayList.add(appInfo.packageName);
                    }
                }
            }
        } catch (Throwable unused) {
        }
        String[] strArr = {"com.android.vending", "com.google.android.gms", "com.google.android.gsf", "com.google.android.gsf.login", "com.google.android.play.games"};
        for (int i = 0; i < 5; i++) {
            String str3 = strArr[i];
            if (!arrayList.contains(str3)) {
                arrayList.add(str3);
            }
        }
        return arrayList.toArray(new String[arrayList.size()]);
    }
}
