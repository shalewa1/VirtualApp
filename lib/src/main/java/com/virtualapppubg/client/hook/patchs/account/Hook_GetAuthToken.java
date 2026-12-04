package com.virtualapppubg.client.hook.patchs.account;

import android.accounts.Account;
import android.accounts.IAccountManagerResponse;
import android.os.Bundle;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.u2.b;
import java.lang.reflect.Method;

public class Hook_GetAuthToken extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "getAuthToken";
    }

    
    
    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        boolean zBooleanValue;
        Bundle bundle;
        boolean zBooleanValue2 = false;
        if (objArr != null && objArr.length >= 3) {
            IAccountManagerResponse iAccountManagerResponse = (IAccountManagerResponse) objArr[0];
            Account account = (Account) objArr[1];
            String str = (String) objArr[2];
            if (objArr.length > 3) {
                Object obj2 = objArr[3];
                if (obj2 instanceof Boolean) {
                    zBooleanValue = ((Boolean) obj2).booleanValue();
                } else {
                    zBooleanValue = false;
                }
            } else {
                zBooleanValue = false;
            }
            if (objArr.length > 4) {
                Object obj3 = objArr[4];
                if (obj3 instanceof Boolean) {
                    zBooleanValue2 = ((Boolean) obj3).booleanValue();
                }
            }
            boolean z = zBooleanValue2;
            if (objArr.length > 5) {
                Object obj4 = objArr[5];
                if (obj4 instanceof Bundle) {
                    bundle = (Bundle) obj4;
                } else {
                    bundle = null;
                }
            } else {
                bundle = null;
            }
            b.b.b().getAuthToken(iAccountManagerResponse, account, str, zBooleanValue, z, bundle);
        }
        return 0;
    }
}
