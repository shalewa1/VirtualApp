package com.virtualapppubg.client.hook.patchs.account;

import android.accounts.Account;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.u2.b;
import java.lang.reflect.Method;

public class Hook_SetPassword extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "setPassword";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        b.b.b().setPassword((Account) objArr[0], (String) objArr[1]);
        return 0;
    }
}
