package com.virtualapppubg.client.hook.patchs.account;

import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.u2.b;
import java.lang.reflect.Method;

public class Hook_InvalidateAuthToken extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "invalidateAuthToken";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        b.b.b().invalidateAuthToken((String) objArr[0], (String) objArr[1]);
        return 0;
    }
}
