package com.virtualapppubg.client.hook.patchs.am;

import android.os.RemoteException;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.u2.c;
import java.lang.reflect.Method;

class Hook_ForceStopPackage extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "forceStopPackage";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean isEnable() {
        return isAppProcess();
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        if (objArr.length > 0) {
            Object obj2 = objArr[0];
            if (obj2 instanceof String) {
                String str = (String) obj2;
                if (isAppPkg(str)) {
                    c cVar = c.c;
                    cVar.getClass();
                    try {
                        cVar.h().killAppByPkg(str);
                    } catch (RemoteException unused) {
                    }
                    return 0;
                }
            }
        }
        return method.invoke(obj, objArr);
    }
}
