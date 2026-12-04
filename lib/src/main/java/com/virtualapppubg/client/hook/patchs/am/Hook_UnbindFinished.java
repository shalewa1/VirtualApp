package com.virtualapppubg.client.hook.patchs.am;

import android.content.Intent;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.u2.c;
import java.lang.reflect.Method;
import java.util.Arrays;

class Hook_UnbindFinished extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "unbindFinished";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean isEnable() {
        return isAppProcess();
    }

    
    
    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        IBinder iBinder;
        Intent intent;
        Log.e("VIRTUALAPPPUBG_ACC", "Hook_UnbindFinished.onHook args=" + Arrays.toString(objArr));
        boolean zBooleanValue = true;
        if (objArr != null) {
            if (objArr.length > 0) {
                Object obj2 = objArr[0];
                if (obj2 instanceof IBinder) {
                    iBinder = (IBinder) obj2;
                } else {
                    iBinder = null;
                }
            } else {
                iBinder = null;
            }
            if (objArr.length > 1) {
                Object obj3 = objArr[1];
                if (obj3 instanceof Intent) {
                    intent = (Intent) obj3;
                } else {
                    intent = null;
                }
            } else {
                intent = null;
            }
            if (objArr.length > 2) {
                Object obj4 = objArr[2];
                if (obj4 instanceof Boolean) {
                    zBooleanValue = ((Boolean) obj4).booleanValue();
                }
            }
        } else {
            iBinder = null;
            intent = null;
        }
        c cVar = c.c;
        cVar.getClass();
        try {
            cVar.h().unbindFinished(iBinder, intent, zBooleanValue);
        } catch (RemoteException unused) {
        }
        return null;
    }
}
