package com.virtualapppubg.client.hook.patchs.account;

import android.accounts.Account;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.u2.b;
import java.lang.reflect.Method;
import java.util.HashMap;

public class Hook_GetAccountsAndVisibilityForPackage extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "getAccountsAndVisibilityForPackage";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        Account[] accountArrA = b.b.a((objArr == null || objArr.length <= 1) ? null : (String) objArr[1]);
        HashMap map = new HashMap();
        if (accountArrA != null) {
            for (Account account : accountArrA) {
                map.put(account, 1);
            }
        }
        return map;
    }
}
