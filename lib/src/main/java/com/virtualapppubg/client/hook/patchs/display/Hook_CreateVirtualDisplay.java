package com.virtualapppubg.client.hook.patchs.display;

import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.client.hook.utils.HookUtils;
import java.lang.reflect.Method;

class Hook_CreateVirtualDisplay extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean beforeHook(Object obj, Method method, Object... objArr) {
        HookUtils.replaceFirstAppPkg(objArr);
        return super.beforeHook(obj, method, objArr);
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "createVirtualDisplay";
    }
}
