package com.virtualapppubg.client.hook.patchs.pm;

import android.content.ComponentName;
import android.content.pm.ActivityInfo;
import android.os.RemoteException;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.u2.e;
import com.virtualapppubg.internal.v2.b;
import com.virtualapppubg.service.IPackageManager;
import java.lang.reflect.Method;

class Hook_GetActivityInfo extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "getActivityInfo";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        ActivityInfo activityInfo;
        int i = 0;
        ComponentName componentName = (ComponentName) objArr[0];
        if (getHostPkg().equals(componentName.getPackageName())) {
            return method.invoke(obj, objArr);
        }
        Object obj2 = objArr[1];
        int iIntValue = obj2 instanceof Number ? ((Number) obj2).intValue() : 0;
        if ((iIntValue & 512) == 0) {
            iIntValue |= 512;
        }
        e eVar = e.d;
        eVar.getClass();
        while (true) {
            if (i >= 2) {
                activityInfo = null;
                break;
            }
            try {
                IPackageManager iPackageManagerB = eVar.b();
                if (iPackageManagerB != null) {
                    activityInfo = iPackageManagerB.getActivityInfo(componentName, iIntValue);
                    break;
                }
                continue;
            } catch (RemoteException unused) {
                eVar.a = null;
                b.a();
            }
            i++;
        }
        if (activityInfo != null) {
            com.virtualapppubg.internal.q2.b.d(activityInfo.applicationInfo);
            return activityInfo;
        }
        try {
            return method.invoke(obj, objArr);
        } catch (Throwable unused2) {
            return null;
        }
    }
}
