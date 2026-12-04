package com.virtualapppubg.internal.c3;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.accounts.IAccountAuthenticator;
import android.accounts.IAccountManagerResponse;
import android.os.Bundle;
import android.os.RemoteException;
import android.text.TextUtils;
import com.virtualapppubg.service.account.VAccountManagerService;
import java.util.ArrayList;

/**
 * GetAccountsByTypeAndFeatures session (R8 name {@code c3.o}). The APK only ever tested the first
 * account because R8 constant-folded the cursor once onResult was dropped; the AOSP iteration over
 * all accounts of the type ({@link #m}) is restored.
 */

public final class o extends com.virtualapppubg.service.account.a {
    /** Requested features. */
    public final String[] i;
    /** Accounts of the type. */
    public volatile Account[] j;
    /** Accounts that have all features. */
    public volatile ArrayList<Account> k;
    public final /* synthetic */ VAccountManagerService l;
    /** Index of the account currently being tested. */
    public volatile int m;

    public o(VAccountManagerService vAccountManagerService, IAccountManagerResponse iAccountManagerResponse, String str, String[] strArr) {
        super(vAccountManagerService, iAccountManagerResponse, str, false);
        this.l = vAccountManagerService;
        this.j = null;
        this.k = null;
        this.m = 0;
        this.i = strArr;
    }

    @Override // com.virtualapppubg.service.account.a
    public final void e() {
        synchronized (this.l.mCacheLock) {
            this.j = this.l.getAccountsFromCacheLocked(this.a);
        }
        this.k = new ArrayList<>(this.j.length);
        this.m = 0;
        g();
    }

    @Override // com.virtualapppubg.service.account.a
    public final String f(long j) {
        StringBuilder sb = new StringBuilder();
        sb.append(super.f(j));
        sb.append(", getAccountsByTypeAndFeatures, ");
        String[] strArr = this.i;
        sb.append(strArr != null ? TextUtils.join(",", strArr) : null);
        return sb.toString();
    }

    /** checkAccount(). */
    public final void g() {
        if (this.m < this.j.length) {
            IAccountAuthenticator iAccountAuthenticator = this.e;
            if (iAccountAuthenticator == null) {
                return;
            }
            try {
                iAccountAuthenticator.hasFeatures(this, this.j[this.m], this.i);
                return;
            } catch (RemoteException unused) {
                d("remote exception");
                return;
            }
        }
        IAccountManagerResponse iAccountManagerResponseC = c();
        if (iAccountManagerResponseC != null) {
            try {
                int size = this.k.size();
                Account[] accountArr = new Account[size];
                for (int i = 0; i < size; i++) {
                    accountArr[i] = this.k.get(i);
                }
                Bundle bundle = new Bundle();
                bundle.putParcelableArray(AccountManager.KEY_ACCOUNTS, accountArr);
                iAccountManagerResponseC.onResult(bundle);
            } catch (RemoteException unused2) {
            }
        }
    }

    @Override // com.virtualapppubg.service.account.a, android.accounts.IAccountAuthenticatorResponse
    public final void onResult(Bundle bundle) {
        this.numResults++;
        if (bundle == null) {
            onError(AccountManager.ERROR_CODE_INVALID_RESPONSE, "null bundle");
            return;
        }
        if (bundle.getBoolean(AccountManager.KEY_BOOLEAN_RESULT, false)) {
            this.k.add(this.j[this.m]);
        }
        this.m++;
        g();
    }
}
