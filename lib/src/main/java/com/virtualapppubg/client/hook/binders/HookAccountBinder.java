package com.virtualapppubg.client.hook.binders;

import android.accounts.Account;
import android.accounts.IAccountManager;
import android.accounts.IAccountManagerResponse;
import android.os.Bundle;
import android.os.IBinder;
import android.os.ServiceManager;
import android.util.Log;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.hook.base.HookBinder;
import com.virtualapppubg.internal.u2.b;
import com.virtualapppubg.internal.w2.c;
import com.virtualapppubg.internal.z2.a;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashMap;

public class HookAccountBinder extends HookBinder<IAccountManager> {
    private static final String TAG = "HookAccountBinder";

    private static Account[] getMergedAccounts(String str) {
        try {
            Account[] accountArrA = b.b.a(str);
            if (accountArrA != null) {
                return accountArrA;
            }
        } catch (Throwable unused) {
        }
        return new Account[0];
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    
    public IAccountManager mo0createInterface(IBinder iBinder) {
        return IAccountManager.Stub.asInterface(iBinder);
    }

    
    
    
    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public Object onInvoke(Object obj, Method method, Object[] objArr) throws Throwable {
        boolean zBooleanValue;
        Bundle bundle;
        String str;
        String strN;
        String name = method.getName();
        StringBuilder sb = new StringBuilder("HookAccountBinder.onInvoke: ");
        sb.append(name);
        sb.append(" args=");
        sb.append(objArr != null ? Arrays.toString(objArr) : "null");
        Log.e("VIRTUALAPPPUBG_ACC", sb.toString());
        boolean zEquals = "addAccountExplicitlyWithVisibility".equals(name);
        b bVar = b.b;
        zBooleanValue = false;
        boolean zBooleanValue2 = false;
        if (zEquals || "addAccountExplicitly".equals(name)) {
            return (objArr == null || objArr.length < 3) ? Boolean.FALSE : Boolean.valueOf(bVar.b().addAccount((Account) objArr[0], (String) objArr[1], (Bundle) objArr[2]));
        }
        String str2 = null;
        if ("getAccountsForPackage".equals(name)) {
            return getMergedAccounts(null);
        }
        if ("getAccountsByTypeForPackage".equals(name)) {
            if (objArr != null && objArr.length > 0) {
                str2 = (String) objArr[0];
            }
            return getMergedAccounts(str2);
        }
        if ("getAccountsAsUser".equals(name) || "getAccounts".equals(name)) {
            if (objArr != null && objArr.length > 0) {
                str2 = (String) objArr[0];
            }
            return getMergedAccounts(str2);
        }
        if ("getUserData".equals(name)) {
            if (objArr == null || objArr.length < 2) {
                return null;
            }
            Account account = (Account) objArr[0];
            String str3 = (String) objArr[1];
            String userData = bVar.b().getUserData(account, str3);
            if (userData != null || str3 == null) {
                return userData;
            }
            if ("GoogleUserId".equals(str3) && account != null && account.name != null) {
                return "1044" + Math.abs(account.name.hashCode()) + "4961";
            }
            if (str3.startsWith("SCOPES:")) {
                return "true";
            }
            if (str3.startsWith("EXP:")) {
                return String.valueOf(System.currentTimeMillis() + 2592000000L);
            }
            if ("failed_capabilities".equals(str3)) {
                return "";
            }
            return (str3.startsWith("perm.") || str3.startsWith("perm") || (account != null && "com.google".equals(account.type))) ? "1" : userData;
        }
        if ("setUserData".equals(name)) {
            if (objArr != null && objArr.length >= 3) {
                bVar.b().setUserData((Account) objArr[0], (String) objArr[1], (String) objArr[2]);
            }
            return null;
        }
        if ("peekAuthToken".equals(name)) {
            if (objArr == null || objArr.length < 2) {
                return null;
            }
            Account account2 = (Account) objArr[0];
            String str4 = (String) objArr[1];
            String strPeekAuthToken = bVar.b().peekAuthToken(account2, str4);
            if (strPeekAuthToken != null && !strPeekAuthToken.isEmpty() && (str4 == null || !str4.contains("audience:") || strPeekAuthToken.startsWith("eyJ"))) {
                return strPeekAuthToken;
            }
            if (str4 != null && str4.contains("audience:") && (strN = a.N(account2, str4)) != null) {
                try {
                    bVar.b().setAuthToken(account2, str4, strN);
                } catch (Throwable unused) {
                }
                return strN;
            }
            if (str4 != null && str4.contains("server:client_id:") && !str4.contains("audience:")) {
                StringBuilder sb2 = new StringBuilder("4/0A");
                sb2.append(Math.abs((account2 == null || (str = account2.name) == null) ? 12345 : str.hashCode()));
                sb2.append("_virtualapppubg_auth_code");
                strPeekAuthToken = sb2.toString();
                try {
                    bVar.b().setAuthToken(account2, str4, strPeekAuthToken);
                } catch (Throwable unused2) {
                }
            }
            return strPeekAuthToken;
        }
        if ("getAuthToken".equals(name)) {
            if (objArr != null && objArr.length >= 3) {
                IAccountManagerResponse iAccountManagerResponse = (IAccountManagerResponse) objArr[0];
                Account account3 = (Account) objArr[1];
                String str5 = (String) objArr[2];
                if (objArr.length > 3) {
                    Object objArr2 = objArr[3];
                    if (objArr2 instanceof Boolean) {
                        zBooleanValue = ((Boolean) objArr2).booleanValue();
                    } else {
                        zBooleanValue = false;
                    }
                } else {
                    zBooleanValue = false;
                }
                if (objArr.length > 4) {
                    Object objArr3 = objArr[4];
                    if (objArr3 instanceof Boolean) {
                        zBooleanValue2 = ((Boolean) objArr3).booleanValue();
                    }
                }
                boolean z = zBooleanValue2;
                if (objArr.length > 5) {
                    Object objArr4 = objArr[5];
                    if (objArr4 instanceof Bundle) {
                        bundle = (Bundle) objArr4;
                    } else {
                        bundle = null;
                    }
                } else {
                    bundle = null;
                }
                bVar.b().getAuthToken(iAccountManagerResponse, account3, str5, zBooleanValue, z, bundle);
            }
            return null;
        }
        if ("setAuthToken".equals(name)) {
            if (objArr != null && objArr.length >= 3) {
                bVar.b().setAuthToken((Account) objArr[0], (String) objArr[1], (String) objArr[2]);
            }
            return null;
        }
        if ("invalidateAuthToken".equals(name)) {
            if (objArr != null && objArr.length >= 2) {
                String str6 = (String) objArr[0];
                String str7 = (String) objArr[1];
                if (str7 != null && str7.startsWith("eyJ")) {
                    return null;
                }
                bVar.b().invalidateAuthToken(str6, str7);
            }
            return null;
        }
        if ("getPassword".equals(name)) {
            if (objArr == null || objArr.length < 1) {
                return null;
            }
            return bVar.b().getPassword((Account) objArr[0]);
        }
        if ("setPassword".equals(name)) {
            if (objArr != null && objArr.length >= 2) {
                bVar.b().setPassword((Account) objArr[0], (String) objArr[1]);
            }
            return null;
        }
        if ("clearPassword".equals(name)) {
            if (objArr != null && objArr.length >= 1) {
                bVar.b().clearPassword((Account) objArr[0]);
            }
            return null;
        }
        if ("getAuthenticatorTypes".equals(name) || "getAuthenticatorTypesAsUser".equals(name)) {
            return bVar.b().getAuthenticatorTypes();
        }
        if ("getAccountsAndVisibilityForPackage".equals(name)) {
            if (objArr != null && objArr.length > 1) {
                str2 = (String) objArr[1];
            }
            Account[] mergedAccounts = getMergedAccounts(str2);
            HashMap map = new HashMap();
            if (mergedAccounts != null) {
                for (Account account4 : mergedAccounts) {
                    map.put(account4, 1);
                }
            }
            return map;
        }
        if ("getPackagesAndVisibilityForAccount".equals(name)) {
            return new HashMap();
        }
        if ("setAccountVisibility".equals(name)) {
            return Boolean.TRUE;
        }
        if ("getAccountVisibility".equals(name)) {
            return 1;
        }
        if ("hasAccountAccess".equals(name)) {
            return Boolean.TRUE;
        }
        if ("someUserHasAccount".equals(name)) {
            if (objArr != null && objArr.length > 0) {
                Object objArr5 = objArr[0];
                if (objArr5 instanceof Account) {
                    Account account5 = (Account) objArr5;
                    Account[] accountArrA = bVar.a(account5.type);
                    if (accountArrA != null) {
                        for (Account account6 : accountArrA) {
                            String str8 = account6.name;
                            if (str8 != null && str8.equalsIgnoreCase(account5.name)) {
                                return Boolean.TRUE;
                            }
                        }
                    }
                }
            }
            return Boolean.FALSE;
        }
        if ("accountAuthenticated".equals(name)) {
            return Boolean.TRUE;
        }
        if ("registerAccountListener".equals(name) || "unregisterAccountListener".equals(name) || "onAccountAccessed".equals(name) || "updateAppPermission".equals(name)) {
            return null;
        }
        if (objArr != null) {
            String hostPkg = VirtualCore.getCore().getHostPkg();
            for (int i = 0; i < objArr.length; i++) {
                Object objArr6 = objArr[i];
                if (objArr6 instanceof String) {
                    String str9 = (String) objArr6;
                    if (VirtualCore.getCore().isAppInstalled(str9) && !hostPkg.equals(str9)) {
                        objArr[i] = hostPkg;
                    }
                }
            }
        }
        try {
            return super.onInvoke(obj, method, objArr);
        } catch (Throwable th) {
            Throwable cause = th instanceof InvocationTargetException ? th.getCause() : th;
            if (!(cause instanceof SecurityException) && !c.s(cause)) {
                if (cause != null) {
                    throw cause;
                }
                throw th;
            }
            if (cause.getMessage() != null) {
                cause.getMessage();
            }
            Class<?> returnType = method.getReturnType();
            if (returnType == Boolean.TYPE || returnType == Boolean.class) {
                return Boolean.FALSE;
            }
            if (returnType == Integer.TYPE || returnType == Integer.class) {
                return 0;
            }
            if (returnType == Account[].class) {
                return new Account[0];
            }
            return null;
        }
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public IBinder queryBaseBinder() {
        return ServiceManager.getService("account");
    }
}
