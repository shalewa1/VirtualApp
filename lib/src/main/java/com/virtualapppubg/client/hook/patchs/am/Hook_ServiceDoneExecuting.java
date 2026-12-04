package com.virtualapppubg.client.hook.patchs.am;

import android.os.IBinder;
import android.os.RemoteException;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.u2.c;
import java.lang.reflect.Method;

class Hook_ServiceDoneExecuting extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "serviceDoneExecuting";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean isEnable() {
        return isAppProcess();
    }

    
    
    
    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        IBinder iBinder;
        int iIntValue;
        int iIntValue2;
        int iIntValue3 = 0;
        if (objArr == null || objArr.length <= 0) {
            iBinder = null;
        } else {
            Object obj2 = objArr[0];
            if (obj2 instanceof IBinder) {
                iBinder = (IBinder) obj2;
            } else {
                iBinder = null;
            }
        }
        if (objArr == null || objArr.length <= 1) {
            iIntValue = 0;
        } else {
            Object obj3 = objArr[1];
            if (obj3 instanceof Number) {
                iIntValue = ((Number) obj3).intValue();
            } else {
                iIntValue = 0;
            }
        }
        if (objArr == null || objArr.length <= 2) {
            iIntValue2 = 0;
        } else {
            Object obj4 = objArr[2];
            if (obj4 instanceof Number) {
                iIntValue2 = ((Number) obj4).intValue();
            } else {
                iIntValue2 = 0;
            }
        }
        if (objArr != null && objArr.length > 3) {
            Object obj5 = objArr[3];
            if (obj5 instanceof Number) {
                iIntValue3 = ((Number) obj5).intValue();
            }
        }
        c cVar = c.c;
        cVar.getClass();
        try {
            cVar.h().serviceDoneExecuting(iBinder, iIntValue, iIntValue2, iIntValue3);
        } catch (RemoteException unused) {
        }
        return null;
    }
}
