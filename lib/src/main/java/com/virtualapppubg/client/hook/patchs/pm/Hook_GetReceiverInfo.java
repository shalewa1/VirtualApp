package com.virtualapppubg.client.hook.patchs.pm;

import android.content.ComponentName;
import android.content.pm.ActivityInfo;
import android.os.RemoteException;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.p2.g;
import com.virtualapppubg.internal.q2.b;
import com.virtualapppubg.internal.u2.e;
import java.lang.reflect.Method;

class Hook_GetReceiverInfo extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "getReceiverInfo";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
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
        try {
            ActivityInfo receiverInfo = eVar.b().getReceiverInfo(componentName, iIntValue);
            if (receiverInfo != null) {
                b.d(receiverInfo.applicationInfo);
                return receiverInfo;
            }
            try {
                return method.invoke(obj, objArr);
            } catch (Throwable unused) {
                return null;
            }
        } catch (RemoteException e) {
            g.a(e);
            throw null;
        }
    }
}
