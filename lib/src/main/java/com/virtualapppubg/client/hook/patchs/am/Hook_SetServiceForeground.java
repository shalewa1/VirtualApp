package com.virtualapppubg.client.hook.patchs.am;

import android.app.Notification;
import android.content.ComponentName;
import android.os.IBinder;
import android.os.RemoteException;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.u2.c;
import java.lang.reflect.Method;

class Hook_SetServiceForeground extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "setServiceForeground";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean isEnable() {
        return isAppProcess();
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        try {
            ComponentName componentName = (ComponentName) objArr[0];
            IBinder iBinder = (IBinder) objArr[1];
            Object obj2 = objArr[2];
            int iIntValue = obj2 instanceof Number ? ((Number) obj2).intValue() : 0;
            Notification notification = (Notification) objArr[3];
            // objArr[4] (a boolean or int flag, depending on the framework version), as in the
            // smali. A Boolean is used as is, and a Number means value != 0. Any other type, or a

            // into true.
            boolean z = false;
            if (objArr.length > 4) {
                Object obj3 = objArr[4];
                if (obj3 instanceof Boolean) {
                    z = ((Boolean) obj3).booleanValue();
                } else if (obj3 instanceof Number) {
                    z = ((Number) obj3).intValue() != 0;
                }
            }
            c cVar = c.c;
            cVar.getClass();
            try {
                cVar.h().setServiceForeground(componentName, iBinder, iIntValue, notification, z);
            } catch (RemoteException unused) {
            }
            return 0;
        } catch (Throwable unused2) {
            return method.invoke(obj, objArr);
        }
    }
}
