package com.virtualapppubg.internal.c3;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.accounts.IAccountManagerResponse;
import android.os.Bundle;
import android.os.RemoteException;
import com.virtualapppubg.service.account.VAccountManagerService;

/** Real name: AccountManagerService Session, RemoveAccount. */

public final class q extends com.virtualapppubg.service.account.a {
    public final Account i;

    public q(VAccountManagerService vAccountManagerService, IAccountManagerResponse iAccountManagerResponse, Account account) {
        super(vAccountManagerService, iAccountManagerResponse, account.type, false);
        this.i = account;
    }

    /** Removes the account when the authenticator allows it (AOSP RemoveAccountSession). */
    @Override // com.virtualapppubg.service.account.a, android.accounts.IAccountAuthenticatorResponse
    public final void onResult(Bundle bundle) {
        if (bundle != null && bundle.containsKey(AccountManager.KEY_BOOLEAN_RESULT) && !bundle.containsKey(AccountManager.KEY_INTENT)) {
            boolean removalAllowed = bundle.getBoolean(AccountManager.KEY_BOOLEAN_RESULT);
            if (removalAllowed) {
                this.h.removeAccountInternal(this.i);
            }
            IAccountManagerResponse response = c();
            if (response != null) {
                Bundle result = new Bundle();
                result.putBoolean(AccountManager.KEY_BOOLEAN_RESULT, removalAllowed);
                try {
                    response.onResult(result);
                } catch (RemoteException unused) {
                }
            }
        }
        super.onResult(bundle);
    }

    @Override // com.virtualapppubg.service.account.a
    public final void e() throws RemoteException {
        this.e.getAccountRemovalAllowed(this, this.i);
    }

    @Override // com.virtualapppubg.service.account.a
    public final String f(long j) {
        return super.f(j) + ", removeAccount, account " + this.i;
    }
}
