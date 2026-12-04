package com.virtualapppubg.client.hook.patchs.am;

import com.virtualapppubg.client.hook.base.Hook;
import java.lang.reflect.Method;

class Hook_SetPackageAskScreenCompat extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "setPackageAskScreenCompat";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean isEnable() {
        return isAppProcess();
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        if (objArr.length > 0) {
            Object obj2 = objArr[0];
            if ((obj2 instanceof String) && isAppPkg((String) obj2)) {
                objArr[0] = getHostPkg();
            }
        }
        return method.invoke(obj, objArr);
    }
}
