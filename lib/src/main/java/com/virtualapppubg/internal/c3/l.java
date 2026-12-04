package com.virtualapppubg.internal.c3;

import android.accounts.Account;
import android.accounts.IAccountManagerResponse;
import android.os.RemoteException;
import android.os.Bundle;
import com.virtualapppubg.service.account.VAccountManagerService;

/** Real name: AccountManagerService Session, UpdateCredentials. */

public final class l extends com.virtualapppubg.service.account.a {
    public final /* synthetic */ Account i;
    public final /* synthetic */ String j;
    public final /* synthetic */ Bundle k;

    
    public l(VAccountManagerService vAccountManagerService, IAccountManagerResponse iAccountManagerResponse, String str, boolean z, Account account, String str2, Bundle bundle) {
        super(vAccountManagerService, iAccountManagerResponse, str, z);
        this.i = account;
        this.j = str2;
        this.k = bundle;
    }

    @Override // com.virtualapppubg.service.account.a
    public final void e() throws RemoteException {
        this.e.updateCredentials(this, this.i, this.j, this.k);
    }

    @Override // com.virtualapppubg.service.account.a
    public final String f(long j) {
        Bundle bundle = this.k;
        if (bundle != null) {
            bundle.keySet();
        }
        return super.f(j) + ", updateCredentials, " + this.i + ", authTokenType " + this.j + ", loginOptions " + this.k;
    }
}
