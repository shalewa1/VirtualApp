package com.virtualapppubg.client.hook.patchs.am;

import android.app.IServiceConnection;
import android.os.RemoteException;
import com.virtualapppubg.client.env.HackServiceConnection;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.p2.g;
import com.virtualapppubg.internal.u2.c;
import java.lang.reflect.Method;

class Hook_UnbindService extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "unbindService";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean isEnable() {
        return isAppProcess() || isServiceProcess();
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        if (objArr != null && objArr.length != 0) {
            Object obj2 = objArr[0];
            if (obj2 instanceof IServiceConnection) {
                IServiceConnection iServiceConnection = (IServiceConnection) obj2;
                HackServiceConnection hackServiceConnectionRemoveDelegate = HackServiceConnection.removeDelegate(iServiceConnection);
                if (hackServiceConnectionRemoveDelegate != null) {
                    iServiceConnection = hackServiceConnectionRemoveDelegate;
                }
                c cVar = c.c;
                cVar.getClass();
                try {
                    boolean zUnbindService = cVar.h().unbindService(iServiceConnection);
                    if (zUnbindService) {
                        return Boolean.valueOf(zUnbindService);
                    }
                    try {
                        objArr[0] = iServiceConnection;
                        return method.invoke(obj, objArr);
                    } catch (Throwable unused) {
                        return Boolean.FALSE;
                    }
                } catch (RemoteException e) {
                    g.a(e);
                    throw null;
                }
            }
        }
        return method.invoke(obj, objArr);
    }
}
