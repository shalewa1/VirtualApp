package com.virtualapppubg.client.hook.patchs.am;

import java.lang.reflect.Method;

public class Hook_StartActivityWithConfig extends Hook_BaseStartActivity {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "startActivityWithConfig";
    }

    @Override // com.virtualapppubg.client.hook.patchs.am.Hook_BaseStartActivity, com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        return super.onHook(obj, method, objArr);
    }
}
