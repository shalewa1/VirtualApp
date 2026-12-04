package com.virtualapppubg.client.hook.patchs.pm;

import com.virtualapppubg.client.hook.base.Hook;
import java.lang.reflect.Method;

public class Hook_RemoveOnPermissionsChangeListener extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "removeOnPermissionsChangeListener";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        return 0;
    }
}
