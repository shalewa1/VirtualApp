package com.virtualapppubg.client.hook.patchs.am;

import com.virtualapppubg.client.hook.base.Hook;
import java.lang.reflect.Method;

public class Hook_UnstableProviderDied extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "unstableProviderDied";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        if (objArr[0] == null) {
            return 0;
        }
        return method.invoke(obj, objArr);
    }
}
