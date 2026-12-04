package com.virtualapppubg.client.hook.patchs.pm;

import android.os.Process;
import com.virtualapppubg.client.hook.base.Hook;
import java.lang.reflect.Method;

class Hook_CheckUidPermission extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "checkUidPermission";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean isEnable() {
        return true;
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        if (objArr != null && objArr.length >= 2) {
            Object obj2 = objArr[0];
            String str = obj2 instanceof String ? (String) obj2 : null;
            Object obj3 = objArr[1];
            int iIntValue = obj3 instanceof Number ? ((Number) obj3).intValue() : -1;
            if (iIntValue == Process.myUid() || iIntValue == 1000 || iIntValue == 0) {
                return ("android.permission.INTERACT_ACROSS_USERS".equals(str) || "android.permission.INTERACT_ACROSS_USERS_FULL".equals(str)) ? -1 : 0;
            }
        }
        return method.invoke(obj, objArr);
    }
}
