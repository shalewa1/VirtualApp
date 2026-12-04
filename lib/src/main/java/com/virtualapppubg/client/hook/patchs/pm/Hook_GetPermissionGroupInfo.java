package com.virtualapppubg.client.hook.patchs.pm;

import android.content.pm.PermissionGroupInfo;
import android.os.RemoteException;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.p2.g;
import com.virtualapppubg.internal.u2.e;
import java.lang.reflect.Method;

public class Hook_GetPermissionGroupInfo extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "getPermissionGroupInfo";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean isEnable() {
        return isAppProcess();
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        String str = (String) objArr[0];
        Object obj2 = objArr[1];
        int iIntValue = obj2 instanceof Number ? ((Number) obj2).intValue() : 0;
        e eVar = e.d;
        eVar.getClass();
        try {
            PermissionGroupInfo permissionGroupInfo = eVar.b().getPermissionGroupInfo(str, iIntValue);
            return permissionGroupInfo != null ? permissionGroupInfo : super.onHook(obj, method, objArr);
        } catch (RemoteException e) {
            g.a(e);
            throw null;
        }
    }
}
