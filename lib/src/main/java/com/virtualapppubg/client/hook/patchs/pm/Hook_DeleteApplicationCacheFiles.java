package com.virtualapppubg.client.hook.patchs.pm;

import com.virtualapppubg.client.hook.base.Hook;
import java.lang.reflect.Method;

class Hook_DeleteApplicationCacheFiles extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "deleteApplicationCacheFiles";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        return method.invoke(obj, objArr);
    }
}
