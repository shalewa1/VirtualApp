package com.virtualapppubg.internal.c3;

import android.accounts.IAccountManagerResponse;
import android.os.RemoteException;
import android.os.Bundle;
import android.text.TextUtils;
import com.virtualapppubg.service.account.VAccountManagerService;

/** Real name: AccountManagerService Session, AddAccount. */

public final class j extends com.virtualapppubg.service.account.a {
    public final /* synthetic */ String i;
    public final /* synthetic */ String[] j;
    public final /* synthetic */ Bundle k;
    public final /* synthetic */ String l;

    
    public j(VAccountManagerService vAccountManagerService, IAccountManagerResponse iAccountManagerResponse, String str, boolean z, String str2, String[] strArr, Bundle bundle, String str3) {
        super(vAccountManagerService, iAccountManagerResponse, str, z);
        this.i = str2;
        this.j = strArr;
        this.k = bundle;
        this.l = str3;
    }

    @Override // com.virtualapppubg.service.account.a
    public final void e() throws RemoteException {
        this.e.addAccount(this, this.a, this.i, this.j, this.k);
    }

    @Override // com.virtualapppubg.service.account.a
    public final String f(long j) {
        StringBuilder sb = new StringBuilder();
        sb.append(super.f(j));
        sb.append(", addAccount, accountType ");
        sb.append(this.l);
        sb.append(", requiredFeatures ");
        String[] strArr = this.j;
        sb.append(strArr != null ? TextUtils.join(",", strArr) : null);
        return sb.toString();
    }
}
