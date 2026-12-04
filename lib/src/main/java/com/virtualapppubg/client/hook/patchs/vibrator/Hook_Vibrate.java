package com.virtualapppubg.client.hook.patchs.vibrator;

import com.virtualapppubg.client.hook.base.Hook;
import java.lang.reflect.Method;

class Hook_Vibrate extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "vibrate";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        if (isAppPkg((String) objArr[1])) {
            objArr[1] = getHostPkg();
        }
        return method.invoke(obj, objArr);
    }
}
