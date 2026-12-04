package com.virtualapppubg.client.hook.patchs.camera;

import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.client.hook.utils.HookUtils;
import java.lang.reflect.Method;

public class Hook_ConnectLegacy extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean beforeHook(Object obj, Method method, Object... objArr) {
        HookUtils.replaceAppPkg(objArr);
        return super.beforeHook(obj, method, objArr);
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "connectLegacy";
    }
}
