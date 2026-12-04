package com.virtualapppubg.client.hook.patchs.pm;

import android.annotation.TargetApi;
import com.virtualapppubg.client.hook.base.Hook;
import java.lang.reflect.Method;

@TargetApi(17)
class Hook_GetPermissionFlags extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "getPermissionFlags";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        return 32;
    }
}
