package com.virtualapppubg.client.hook.patchs.am;

import android.content.ComponentName;
import android.os.IBinder;
import android.os.RemoteException;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.p2.g;
import com.virtualapppubg.internal.u2.c;
import java.lang.reflect.Method;

class Hook_StopServiceToken extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "stopServiceToken";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean isEnable() {
        return isAppProcess() || isServiceProcess();
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        ComponentName componentName = (ComponentName) objArr[0];
        IBinder iBinder = (IBinder) objArr[1];
        Object obj2 = objArr[2];
        int iIntValue = obj2 instanceof Number ? ((Number) obj2).intValue() : 0;
        if (componentName == null || !isAppPkg(componentName.getPackageName())) {
            return method.invoke(obj, objArr);
        }
        c cVar = c.c;
        cVar.getClass();
        try {
            return Boolean.valueOf(cVar.h().stopServiceToken(componentName, iBinder, iIntValue));
        } catch (RemoteException e) {
            g.a(e);
            throw null;
        }
    }
}
