package com.virtualapppubg.client.hook.patchs.account;

import android.accounts.Account;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.u2.b;
import java.lang.reflect.Method;

public class Hook_GetUserData extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "getUserData";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        Account account = (Account) objArr[0];
        String str = (String) objArr[1];
        String userData = b.b.b().getUserData(account, str);
        if (userData != null || str == null || account == null || !"com.google".equals(account.type)) {
            return userData;
        }
        if ("GoogleUserId".equals(str) && account.name != null) {
            return "1044" + Math.abs(account.name.hashCode()) + "4961";
        }
        if (str.startsWith("SCOPES:")) {
            return "true";
        }
        if (str.startsWith("EXP:")) {
            return String.valueOf(System.currentTimeMillis() + 2592000000L);
        }
        if ("failed_capabilities".equals(str)) {
            return "";
        }
        if (str.startsWith("perm.")) {
            return "1";
        }
        str.startsWith("perm");
        return "1";
    }
}
