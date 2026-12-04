package com.virtualapppubg.client.hook.patchs.telephony;

import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.hook.base.Hook;
import java.lang.reflect.Method;

class Hook_GetLine1NumberForDisplay extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "getLine1NumberForDisplay";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        if (objArr.length > 0 && (objArr[objArr.length - 1] instanceof String) && isAppPkg(objArr[objArr.length - 1].toString())) {
            objArr[objArr.length - 1] = VirtualCore.getCore().getHostPkg();
        }
        return method.invoke(obj, objArr);
    }
}
