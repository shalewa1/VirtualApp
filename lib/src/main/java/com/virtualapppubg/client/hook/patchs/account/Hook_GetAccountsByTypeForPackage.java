package com.virtualapppubg.client.hook.patchs.account;

import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.u2.b;
import java.lang.reflect.Method;

public class Hook_GetAccountsByTypeForPackage extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "getAccountsByTypeForPackage";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        return b.b.a((objArr == null || objArr.length <= 0) ? null : (String) objArr[0]);
    }
}
