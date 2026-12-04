package com.virtualapppubg.internal.c3;

import android.accounts.Account;
import android.accounts.AccountAuthenticatorResponse;
import android.accounts.AccountManager;
import android.accounts.IAccountManagerResponse;
import android.content.Intent;
import android.os.Binder;
import android.os.Bundle;
import android.os.Parcel;
import android.os.RemoteException;
import android.text.TextUtils;
import com.virtualapppubg.service.account.VAccountManagerService;

/**
 * getAuthToken session (R8 name {@code c3.i}). The onResult handling (token caching, sign-in
 * notification, grant intent) was dropped by R8 together with the base callbacks; it is restored
 * with AOSP semantics. {@link #n} (customTokens) was a captured local of that code.
 */

public final class i extends com.virtualapppubg.service.account.a {
    /** Account. */
    public final /* synthetic */ Account i;
    /** authTokenType. */
    public final /* synthetic */ String j;
    /** loginOptions. */
    public final /* synthetic */ Bundle k;
    /** notifyOnAuthFailure. */
    public final /* synthetic */ boolean l;
    /** permissionGranted. */
    public final /* synthetic */ boolean m;
    /** customTokens. */
    public final boolean n;
    /** Caller uid captured when the session was created. */
    public final int o;

    public i(VAccountManagerService vAccountManagerService, IAccountManagerResponse iAccountManagerResponse, String str, boolean z, Account account, String str2, Bundle bundle, boolean z2, boolean z3, boolean z4) {
        super(vAccountManagerService, iAccountManagerResponse, str, z);
        this.i = account;
        this.j = str2;
        this.k = bundle;
        this.l = z2;
        this.m = z3;
        this.n = z4;
        this.o = Binder.getCallingUid();
    }

    @Override // com.virtualapppubg.service.account.a
    public final void e() throws RemoteException {
        if (this.m) {
            this.e.getAuthToken(this, this.i, this.j, this.k);
        } else {
            this.e.getAuthTokenLabel(this, this.j);
        }
    }

    @Override // com.virtualapppubg.service.account.a
    public final String f(long j) {
        return super.f(j) + ", getAuthToken, " + this.i + ", authTokenType " + this.j + ", loginOptions " + this.k + ", notifyOnAuthFailure " + this.l;
    }

    @Override // com.virtualapppubg.service.account.a, android.accounts.IAccountAuthenticatorResponse
    public final void onResult(Bundle bundle) {
        if (bundle != null) {
            if (bundle.containsKey(AccountManager.KEY_AUTH_TOKEN_LABEL)) {
                Intent intent = this.h.newGrantCredentialsPermissionIntent(this.i, this.o, newResponse(), this.j, bundle.getString(AccountManager.KEY_AUTH_TOKEN_LABEL));
                Bundle result = new Bundle();
                result.putParcelable(AccountManager.KEY_INTENT, intent);
                onResult(result);
                return;
            }
            String authToken = bundle.getString(AccountManager.KEY_AUTHTOKEN);
            if (authToken != null) {
                String name = bundle.getString(AccountManager.KEY_ACCOUNT_NAME);
                String type = bundle.getString(AccountManager.KEY_ACCOUNT_TYPE);
                if (TextUtils.isEmpty(type) || TextUtils.isEmpty(name)) {
                    onError(AccountManager.ERROR_CODE_INVALID_RESPONSE, "the type and name should not be empty");
                    return;
                }
                if (!this.n) {
                    this.h.saveAuthTokenToDatabase(new Account(name, type), this.j, authToken);
                }
            }
            Intent intent2 = bundle.getParcelable(AccountManager.KEY_INTENT);
            if (intent2 != null && this.l && !this.n) {
                this.h.doNotification(this.i, bundle.getString(AccountManager.KEY_AUTH_FAILED_MESSAGE), intent2);
            }
        }
        super.onResult(bundle);
    }

    /** new AccountAuthenticatorResponse(this) through its public Parcel constructor. */
    private AccountAuthenticatorResponse newResponse() {
        Parcel parcel = Parcel.obtain();
        try {
            parcel.writeStrongBinder(asBinder());
            parcel.setDataPosition(0);
            return AccountAuthenticatorResponse.CREATOR.createFromParcel(parcel);
        } finally {
            parcel.recycle();
        }
    }
}
