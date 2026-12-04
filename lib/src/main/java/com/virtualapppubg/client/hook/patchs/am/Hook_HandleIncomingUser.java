package com.virtualapppubg.client.hook.patchs.am;

import com.virtualapppubg.client.hook.base.Hook;
import java.lang.reflect.Method;

class Hook_HandleIncomingUser extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "handleIncomingUser";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean isEnable() {
        return isAppProcess();
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        int length = objArr.length - 1;
        Object obj2 = objArr[length];
        if ((obj2 instanceof String) && isAppPkg((String) obj2)) {
            objArr[length] = getHostPkg();
        }
        return method.invoke(obj, objArr);
    }
}
