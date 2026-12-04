package com.virtualapppubg.client.hook.patchs.job;

import android.annotation.TargetApi;
import com.virtualapppubg.client.hook.base.Hook;
import java.lang.reflect.Method;

@TargetApi(21)
class Hook_Schedule extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "schedule";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        return 0;
    }
}
