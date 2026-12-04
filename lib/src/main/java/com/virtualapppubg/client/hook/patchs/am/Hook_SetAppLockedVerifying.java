package com.virtualapppubg.client.hook.patchs.am;

import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.client.hook.utils.HookUtils;
import java.lang.reflect.Method;

public class Hook_SetAppLockedVerifying extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "setAppLockedVerifying";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        HookUtils.replaceAppPkg(objArr);
        return method.invoke(obj, objArr);
    }
}
