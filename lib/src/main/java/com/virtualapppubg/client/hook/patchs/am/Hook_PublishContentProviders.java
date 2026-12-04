package com.virtualapppubg.client.hook.patchs.am;

import com.virtualapppubg.client.hook.base.Hook;
import java.lang.reflect.Method;

class Hook_PublishContentProviders extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "publishContentProviders";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean isEnable() {
        return isAppProcess();
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        return method.invoke(obj, objArr);
    }
}
