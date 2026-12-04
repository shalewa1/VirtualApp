package com.virtualapppubg.internal.c3;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.accounts.IAccountManagerResponse;
import android.os.Bundle;
import android.os.RemoteException;
import android.text.TextUtils;
import com.virtualapppubg.service.account.VAccountManagerService;

/** Real name: AccountManagerService Session, TestFeatures. */

public final class r extends com.virtualapppubg.service.account.a {
    public final String[] i;
    public final Account j;

    public r(VAccountManagerService vAccountManagerService, IAccountManagerResponse iAccountManagerResponse, Account account, String[] strArr) {
        super(vAccountManagerService, iAccountManagerResponse, account.type, false);
        this.i = strArr;
        this.j = account;
    }

    /** Reports only KEY_BOOLEAN_RESULT (AOSP TestFeaturesSession). */
    @Override // com.virtualapppubg.service.account.a, android.accounts.IAccountAuthenticatorResponse
    public final void onResult(Bundle bundle) {
        IAccountManagerResponse response = c();
        if (response == null) {
            return;
        }
        try {
            if (bundle == null) {
                response.onError(AccountManager.ERROR_CODE_INVALID_RESPONSE, "null bundle");
                return;
            }
            Bundle result = new Bundle();
            result.putBoolean(AccountManager.KEY_BOOLEAN_RESULT, bundle.getBoolean(AccountManager.KEY_BOOLEAN_RESULT, false));
            response.onResult(result);
        } catch (RemoteException unused) {
        }
    }

    @Override // com.virtualapppubg.service.account.a
    public final void e() {
        try {
            this.e.hasFeatures(this, this.j, this.i);
        } catch (RemoteException unused) {
            d("remote exception");
        }
    }

    @Override // com.virtualapppubg.service.account.a
    public final String f(long j) {
        StringBuilder sb = new StringBuilder();
        sb.append(super.f(j));
        sb.append(", hasFeatures, ");
        sb.append(this.j);
        sb.append(", ");
        String[] strArr = this.i;
        sb.append(strArr != null ? TextUtils.join(",", strArr) : null);
        return sb.toString();
    }
}
