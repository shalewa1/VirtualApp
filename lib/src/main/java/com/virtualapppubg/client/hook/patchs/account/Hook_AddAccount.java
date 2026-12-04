package com.virtualapppubg.client.hook.patchs.account;

import android.accounts.Account;
import android.accounts.IAccountManagerResponse;
import android.os.Bundle;
import android.util.Log;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.u2.b;
import java.lang.reflect.Method;
import java.util.Arrays;

public class Hook_AddAccount extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "addAccount";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        StringBuilder sb = new StringBuilder("Hook_AddAccount.onHook: args=");
        sb.append(objArr != null ? Arrays.toString(objArr) : "null");
        Log.e("VIRTUALAPPPUBG_ACC", sb.toString());
        Object obj2 = objArr[0];
        boolean z = obj2 instanceof Account;
        b bVar = b.b;
        if (z) {
            return Boolean.valueOf(bVar.b().addAccount((Account) obj2, (String) objArr[1], (Bundle) objArr[2]));
        }
        bVar.b().addAcount((IAccountManagerResponse) obj2, (String) objArr[1], (String) objArr[2], (String[]) objArr[3], ((Boolean) objArr[4]).booleanValue(), (Bundle) objArr[5]);
        return null;
    }
}
