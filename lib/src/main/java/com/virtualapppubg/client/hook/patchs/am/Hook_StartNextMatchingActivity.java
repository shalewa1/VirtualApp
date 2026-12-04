package com.virtualapppubg.client.hook.patchs.am;

import java.lang.reflect.Method;

public class Hook_StartNextMatchingActivity extends Hook_BaseStartActivity {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object afterHook(Object obj, Method method, Object[] objArr, Object obj2) throws Throwable {
        return super.afterHook(obj, method, objArr, obj2);
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "startNextMatchingActivity";
    }
}
