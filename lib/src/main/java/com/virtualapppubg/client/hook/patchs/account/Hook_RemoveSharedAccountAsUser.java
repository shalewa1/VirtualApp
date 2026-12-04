package com.virtualapppubg.client.hook.patchs.account;

import com.virtualapppubg.client.hook.base.Hook;
import java.lang.reflect.Method;

public class Hook_RemoveSharedAccountAsUser extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "removeSharedAccountAsUser";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        return Boolean.FALSE;
    }
}
