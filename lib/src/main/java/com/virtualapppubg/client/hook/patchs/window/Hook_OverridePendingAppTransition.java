package com.virtualapppubg.client.hook.patchs.window;

import java.lang.reflect.Method;

class Hook_OverridePendingAppTransition extends BaseHook_PatchSession {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "overridePendingAppTransition";
    }

    @Override // com.virtualapppubg.client.hook.patchs.window.BaseHook_PatchSession, com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        if (isAppPkg((String) objArr[0])) {
            objArr[0] = getHostPkg();
        }
        return super.onHook(obj, method, objArr);
    }
}
