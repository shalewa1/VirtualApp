package com.virtualapppubg.client.hook.patchs.telephony_registry;

import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.client.hook.utils.HookUtils;
import java.lang.reflect.Method;

class Hook_RemoveOnSubscriptionsChangedListener extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "removeOnSubscriptionsChangedListener";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        HookUtils.replaceFirstAppPkg(objArr);
        return method.invoke(obj, objArr);
    }
}
