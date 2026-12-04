package com.virtualapppubg.internal.u2;

import android.accounts.Account;
import com.virtualapppubg.service.IAccountManager;

/** Real name: VAccountManager (client facade of the account service). */

public final class b {
    public static final b b = new b();
    public IAccountManager a;

    public final Account[] a(String str) throws android.os.RemoteException {
        return b().getAccounts(str);
    }

    public final IAccountManager b() {
        IAccountManager iAccountManager = this.a;
        if (iAccountManager == null || !iAccountManager.asBinder().isBinderAlive() || !this.a.asBinder().pingBinder()) {
            this.a = IAccountManager.Stub.asInterface(com.virtualapppubg.internal.v2.b.b("account"));
        }
        return this.a;
    }
}
