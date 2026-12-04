package com.virtualapppubg.client.hook.patchs.account;

import android.accounts.IAccountManagerResponse;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.u2.b;
import java.lang.reflect.Method;

public class Hook_EditProperties extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "editProperties";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        b.b.b().editProperties((IAccountManagerResponse) objArr[0], (String) objArr[1], ((Boolean) objArr[2]).booleanValue());
        return 0;
    }
}
