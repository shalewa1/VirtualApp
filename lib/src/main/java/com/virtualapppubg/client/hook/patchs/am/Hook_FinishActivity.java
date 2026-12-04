package com.virtualapppubg.client.hook.patchs.am;

import com.virtualapppubg.client.hook.base.Hook;
import java.lang.reflect.Method;

public class Hook_FinishActivity extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object afterHook(Object obj, Method method, Object[] objArr, Object obj2) throws Throwable {
        return obj2;
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "finishActivity";
    }
}
