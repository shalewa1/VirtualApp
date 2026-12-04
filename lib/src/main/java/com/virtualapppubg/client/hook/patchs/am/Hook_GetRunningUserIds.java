package com.virtualapppubg.client.hook.patchs.am;

import com.virtualapppubg.client.hook.base.Hook;
import java.lang.reflect.Method;

public class Hook_GetRunningUserIds extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "getRunningUserIds";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean isEnable() {
        return true;
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        return new int[]{0};
    }
}
