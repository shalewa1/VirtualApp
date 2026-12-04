package com.virtualapppubg.client.hook.patchs.account;

import android.accounts.Account;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.u2.b;
import java.lang.reflect.Method;

public class Hook_PeekAuthToken extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "peekAuthToken";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        return b.b.b().peekAuthToken((Account) objArr[0], (String) objArr[1]);
    }
}
