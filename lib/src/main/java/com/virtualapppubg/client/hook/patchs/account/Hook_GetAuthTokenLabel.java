package com.virtualapppubg.client.hook.patchs.account;

import android.accounts.IAccountManagerResponse;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.u2.b;
import java.lang.reflect.Method;

public class Hook_GetAuthTokenLabel extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "getAuthTokenLabel";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        b.b.b().getAuthTokenLabel((IAccountManagerResponse) objArr[0], (String) objArr[1], (String) objArr[2]);
        return 0;
    }
}
