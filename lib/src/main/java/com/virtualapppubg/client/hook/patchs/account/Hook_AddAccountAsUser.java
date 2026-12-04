package com.virtualapppubg.client.hook.patchs.account;

import android.accounts.IAccountManagerResponse;
import android.os.Bundle;
import android.util.Log;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.u2.b;
import java.lang.reflect.Method;
import java.util.Arrays;

public class Hook_AddAccountAsUser extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "addAccountAsUser";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        StringBuilder sb = new StringBuilder("Hook_AddAccountAsUser.onHook: args=");
        sb.append(objArr != null ? Arrays.toString(objArr) : "null");
        Log.e("VIRTUALAPPPUBG_ACC", sb.toString());
        int iIntValue = 0;
        IAccountManagerResponse iAccountManagerResponse = (IAccountManagerResponse) objArr[0];
        String str = (String) objArr[1];
        String str2 = (String) objArr[2];
        String[] strArr = (String[]) objArr[3];
        boolean zBooleanValue = ((Boolean) objArr[4]).booleanValue();
        Bundle bundle = (Bundle) objArr[5];
        if (objArr.length > 6) {
            Object obj2 = objArr[6];
            if (obj2 instanceof Integer) {
                iIntValue = ((Integer) obj2).intValue();
            }
        }
        b bVar = b.b;
        if (bundle == null) {
            bundle = new Bundle();
        }
        Bundle bundle2 = bundle;
        bundle2.putInt("userId", iIntValue);
        bundle2.putInt("android.intent.extra.USER_ID", iIntValue);
        bVar.b().addAcount(iAccountManagerResponse, str, str2, strArr, zBooleanValue, bundle2);
        return null;
    }
}
