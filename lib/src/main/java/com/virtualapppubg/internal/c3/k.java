package com.virtualapppubg.internal.c3;

import android.accounts.Account;
import android.accounts.IAccountManagerResponse;
import android.os.RemoteException;
import android.os.Bundle;
import com.virtualapppubg.service.account.VAccountManagerService;

/** Real name: AccountManagerService Session, ConfirmCredentials. */

public final class k extends com.virtualapppubg.service.account.a {
    public final /* synthetic */ Account i;
    public final /* synthetic */ Bundle j;

    
    public k(VAccountManagerService vAccountManagerService, IAccountManagerResponse iAccountManagerResponse, String str, boolean z, Account account, Bundle bundle) {
        super(vAccountManagerService, iAccountManagerResponse, str, z);
        this.i = account;
        this.j = bundle;
    }

    @Override // com.virtualapppubg.service.account.a
    public final void e() throws RemoteException {
        this.e.confirmCredentials(this, this.i, this.j);
    }

    @Override // com.virtualapppubg.service.account.a
    public final String f(long j) {
        return super.f(j) + ", confirmCredentials, " + this.i;
    }
}
