package com.virtualapppubg.client.hook.patchs.window;

import com.virtualapppubg.client.hook.base.Hook;
import java.lang.reflect.Method;

abstract class BaseHook_PatchSession extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        return method.invoke(obj, objArr);
    }
}
