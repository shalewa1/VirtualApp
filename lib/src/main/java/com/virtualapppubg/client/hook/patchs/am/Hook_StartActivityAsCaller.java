package com.virtualapppubg.client.hook.patchs.am;

import java.lang.reflect.Method;

class Hook_StartActivityAsCaller extends Hook_StartActivity {
    @Override // com.virtualapppubg.client.hook.patchs.am.Hook_StartActivity, com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "startActivityAsCaller";
    }

    @Override // com.virtualapppubg.client.hook.patchs.am.Hook_StartActivity, com.virtualapppubg.client.hook.patchs.am.Hook_BaseStartActivity, com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        return super.onHook(obj, method, objArr);
    }
}
