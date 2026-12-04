package com.virtualapppubg.client.hook.patchs.account;

import android.accounts.Account;
import android.accounts.IAccountManagerResponse;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.u2.b;
import java.lang.reflect.Method;

public class Hook_HasFeatures extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "hasFeatures";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        b.b.b().hasFeatures((IAccountManagerResponse) objArr[0], (Account) objArr[1], (String[]) objArr[2]);
        return 0;
    }
}
