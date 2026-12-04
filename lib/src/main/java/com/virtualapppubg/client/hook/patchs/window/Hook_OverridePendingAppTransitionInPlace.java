package com.virtualapppubg.client.hook.patchs.window;

import com.virtualapppubg.client.hook.base.Hook;
import java.lang.reflect.Method;

class Hook_OverridePendingAppTransitionInPlace extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "overridePendingAppTransitionInPlace";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        if (isAppPkg((String) objArr[0])) {
            objArr[0] = getHostPkg();
        }
        return method.invoke(obj, objArr);
    }
}
