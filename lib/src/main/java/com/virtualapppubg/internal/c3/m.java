package com.virtualapppubg.internal.c3;

import android.accounts.IAccountManagerResponse;
import android.os.RemoteException;
import com.virtualapppubg.service.account.VAccountManagerService;

/** Real name: AccountManagerService Session, EditProperties. */

public final class m extends com.virtualapppubg.service.account.a {
    public final /* synthetic */ String i;

    
    public m(VAccountManagerService vAccountManagerService, IAccountManagerResponse iAccountManagerResponse, String str, boolean z, String str2) {
        super(vAccountManagerService, iAccountManagerResponse, str, z);
        this.i = str2;
    }

    @Override // com.virtualapppubg.service.account.a
    public final void e() throws RemoteException {
        this.e.editProperties(this, this.a);
    }

    @Override // com.virtualapppubg.service.account.a
    public final String f(long j) {
        return super.f(j) + ", editProperties, accountType " + this.i;
    }
}
