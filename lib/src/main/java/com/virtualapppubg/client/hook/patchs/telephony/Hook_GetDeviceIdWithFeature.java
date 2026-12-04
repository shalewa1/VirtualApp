package com.virtualapppubg.client.hook.patchs.telephony;

import com.virtualapppubg.client.hook.base.Hook;
import java.lang.reflect.Method;

class Hook_GetDeviceIdWithFeature extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "getDeviceIdWithFeature";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        return null;
    }
}
