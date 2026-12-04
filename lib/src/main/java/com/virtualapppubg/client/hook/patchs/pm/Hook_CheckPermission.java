package com.virtualapppubg.client.hook.patchs.pm;

import android.os.RemoteException;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.p2.g;
import com.virtualapppubg.internal.u2.e;
import java.lang.reflect.Method;

class Hook_CheckPermission extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "checkPermission";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean isEnable() {
        return true;
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        String str = (String) objArr[0];
        String str2 = (String) objArr[1];
        if ("android.permission.INTERACT_ACROSS_USERS".equals(str) || "android.permission.INTERACT_ACROSS_USERS_FULL".equals(str)) {
            return -1;
        }
        if (str2 != null && (str2.equals("com.android.vending") || str2.startsWith("com.google.android.gms") || str2.startsWith("com.google.android.gsf") || isAppPkg(str2))) {
            return 0;
        }
        e eVar = e.d;
        eVar.getClass();
        try {
            if (eVar.b().checkPermission(str, str2) == 0) {
                return 0;
            }
            return method.invoke(obj, objArr);
        } catch (RemoteException e) {
            g.a(e);
            throw null;
        }
    }
}
