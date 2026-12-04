package com.virtualapppubg.internal.c3;

import android.accounts.AccountManager;
import android.accounts.IAccountManagerResponse;
import android.os.Bundle;
import android.os.RemoteException;
import com.virtualapppubg.service.account.VAccountManagerService;

/** Real name: AccountManagerService Session, GetAuthTokenLabel. */

public final class h extends com.virtualapppubg.service.account.a {
    public final /* synthetic */ String i;
    public final /* synthetic */ String j;

    
    public h(VAccountManagerService vAccountManagerService, IAccountManagerResponse iAccountManagerResponse, String str, String str2, String str3) {
        super(vAccountManagerService, iAccountManagerResponse, str, false);
        this.i = str2;
        this.j = str3;
    }

    /** Only the label is returned to the caller (AOSP getAuthTokenLabel session). */
    @Override // com.virtualapppubg.service.account.a, android.accounts.IAccountAuthenticatorResponse
    public final void onResult(Bundle bundle) {
        if (bundle == null) {
            super.onResult(null);
            return;
        }
        Bundle result = new Bundle();
        result.putString(AccountManager.KEY_AUTH_TOKEN_LABEL, bundle.getString(AccountManager.KEY_AUTH_TOKEN_LABEL));
        super.onResult(result);
    }

    @Override // com.virtualapppubg.service.account.a
    public final void e() throws RemoteException {
        this.e.getAuthTokenLabel(this, this.j);
    }

    @Override // com.virtualapppubg.service.account.a
    public final String f(long j) {
        return super.f(j) + ", getAuthTokenLabel, " + this.i + ", authTokenType " + this.j;
    }
}
