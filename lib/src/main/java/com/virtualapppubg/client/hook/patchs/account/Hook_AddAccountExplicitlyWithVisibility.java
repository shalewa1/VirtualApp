package com.virtualapppubg.client.hook.patchs.account;

import android.accounts.Account;
import android.os.Bundle;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.u2.b;
import java.lang.reflect.Method;

public class Hook_AddAccountExplicitlyWithVisibility extends Hook {
    private static final String TAG = "Hook_AddAccountWithVis";

    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "addAccountExplicitlyWithVisibility";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        if (objArr == null || objArr.length < 3) {
            return Boolean.FALSE;
        }
        return Boolean.valueOf(b.b.b().addAccount((Account) objArr[0], (String) objArr[1], (Bundle) objArr[2]));
    }
}
