package com.virtualapppubg.client.hook.patchs.pm;

import android.content.pm.ApplicationInfo;
import android.os.RemoteException;
import com.virtualapppubg.client.VClientImpl;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.u2.e;
import com.virtualapppubg.internal.v2.b;
import com.virtualapppubg.internal.w2.h;
import com.virtualapppubg.service.IPackageManager;
import java.lang.reflect.Method;
import java.util.concurrent.ConcurrentHashMap;

class Hook_GetApplicationInfo extends Hook {
    private boolean isSystemOrHostPackage(String str) {
        if (str == null) {
            return false;
        }
        return "android".equals(str) || getHostPkg().equals(str) || h.t(str) || str.equals("com.google.android.webview") || str.equals("com.android.webview") || str.startsWith("com.google.android.trichromelibrary") || str.equals("com.google.android.play.games") || str.equals("com.android.chrome");
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "getApplicationInfo";
    }

    
    
    
    
    
    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        ApplicationInfo applicationInfo;
        IPackageManager iPackageManagerB;
        int i = 0;
        String str = (String) objArr[0];
        Object obj2 = objArr[1];
        int iIntValue = obj2 instanceof Number ? ((Number) obj2).intValue() : 0;
        if (PackageManagerPatch.isCallingHost()) {
            return method.invoke(obj, objArr);
        }
        if (isAppProcess() && getHostPkg().equals(str)) {
            VClientImpl client = VClientImpl.getClient();
            String currentPackage = client != null ? client.getCurrentPackage() : null;
            if (currentPackage != null && !currentPackage.isEmpty()) {
                objArr[0] = currentPackage;
                str = currentPackage;
            }
        } else if (getHostPkg().equals(str)) {
            return method.invoke(obj, objArr);
        }
        // VPackageManager.getApplicationInfo (inlined by R8): cache, then two attempts on the service.
        e eVar = e.d;
        ConcurrentHashMap concurrentHashMap = eVar.b;
        applicationInfo = null;
        if (str != null) {
            applicationInfo = (ApplicationInfo) concurrentHashMap.get(str + "#" + iIntValue);
        }
        if (applicationInfo == null) {
            for (i = 0; i < 2; i++) {
                try {
                    iPackageManagerB = eVar.b();
                    if (iPackageManagerB != null) {
                        applicationInfo = iPackageManagerB.getApplicationInfo(str, iIntValue);
                        if (applicationInfo != null && str != null) {
                            concurrentHashMap.put(str + "#" + iIntValue, applicationInfo);
                        }
                        break;
                    }
                } catch (RemoteException unused) {
                    eVar.a = null;
                    b.a();
                }
            }
        }
        if (applicationInfo != null) {
            com.virtualapppubg.internal.q2.b.d(applicationInfo);
            if (h.t(str) || "com.google.android.play.games".equals(str)) {
                applicationInfo.flags |= 1;
            }
            return applicationInfo;
        }
        if (isAppProcess() && !isSystemOrHostPackage(str)) {
            return null;
        }
        ApplicationInfo applicationInfo2 = (ApplicationInfo) method.invoke(obj, objArr);
        if (applicationInfo2 != null && (h.t(str) || "com.google.android.play.games".equals(str))) {
            applicationInfo2.flags |= 1;
        }
        if (isSystemOrHostPackage(str) || !(applicationInfo2 == null || (applicationInfo2.flags & 1) == 0)) {
            return applicationInfo2;
        }
        return null;
    }
}
