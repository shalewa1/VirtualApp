package com.virtualapppubg.client.stub;

import android.accounts.Account;
import android.accounts.IAccountManagerResponse;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Parcelable;
import android.util.Log;
import com.virtualapppubg.helper.compat.a;
import com.virtualapppubg.internal.u2.b;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class GoogleLoginAccountActivity extends Activity {
    private static final int REQ_ADD_ACCOUNT = 1001;
    private static final String TAG = "GoogleLoginAccount";
    private int mCallingUserId = 0;
    private final Set<String> mInitialAccounts = new HashSet();

    private void runAddAccountForAuthenticator(String str) {
        Bundle bundle = new Bundle();
        bundle.putInt("user.id", this.mCallingUserId);
        try {
            b bVar = b.b;
            bVar.b().addAcount(new IAccountManagerResponse.Stub() { // from class: com.virtualapppubg.client.stub.GoogleLoginAccountActivity.1
                @Override // android.accounts.IAccountManagerResponse
                public void onError(int i, String str2) {
                    Log.e(GoogleLoginAccountActivity.TAG, "addAcount onError: code=" + i + ", msg=" + str2);
                    GoogleLoginAccountActivity.this.runOnUiThread(new Runnable() { // from class: com.virtualapppubg.client.stub.GoogleLoginAccountActivity.1.2
                        @Override // java.lang.Runnable
                        public void run() {
                            GoogleLoginAccountActivity.this.finish();
                        }
                    });
                }

                @Override // android.accounts.IAccountManagerResponse
                public void onResult(final Bundle bundle2) {
                    Objects.toString(bundle2);
                    GoogleLoginAccountActivity.this.runOnUiThread(new Runnable() { // from class: com.virtualapppubg.client.stub.GoogleLoginAccountActivity.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            try {
                                Intent intent = (bundle2 != null && bundle2.containsKey("intent")) ? (Intent) bundle2.getParcelable("intent") : null;
                                if (intent != null) {
                                    intent.toString();
                                    intent.setFlags(intent.getFlags() & (-268435457));
                                    GoogleLoginAccountActivity.this.startActivityForResult(intent, GoogleLoginAccountActivity.REQ_ADD_ACCOUNT);
                                } else {
                                    Log.w(GoogleLoginAccountActivity.TAG, "No valid intent returned from authenticator: " + bundle2);
                                    GoogleLoginAccountActivity.this.finish();
                                }
                            } catch (Throwable th) {
                                Log.e(GoogleLoginAccountActivity.TAG, "Failed to start auth intent", th);
                                GoogleLoginAccountActivity.this.finish();
                            }
                        }
                    });
                }
            }, str, null, null, true, bundle);
        } catch (Throwable th) {
            Log.e(TAG, "Error calling addAcount", th);
            finish();
        }
    }

    private void setResultAndFinish(String str, String str2) {
        Intent intent = new Intent();
        intent.putExtra("authAccount", str);
        intent.putExtra("accountType", str2);
        intent.putExtra("authAccount", str);
        intent.putExtra("accountType", str2);
        setResult(-1, intent);
        finish();
    }

    @Override // android.app.Activity
    public void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        a.b(this);
        if (i == REQ_ADD_ACCOUNT) {
            String stringExtra = (i2 != -1 || intent == null) ? null : intent.getStringExtra("authAccount");
            String stringExtra2 = (i2 != -1 || intent == null) ? "com.google" : intent.getStringExtra("accountType");
            if (stringExtra == null) {
                for (int i3 = 0; i3 < 5; i3++) {
                    try {
                        Account[] accountArrA = b.b.a("com.google");
                        if (accountArrA != null && accountArrA.length > 0) {
                            for (Account account : accountArrA) {
                                if (!this.mInitialAccounts.contains(account.name)) {
                                    stringExtra = account.name;
                                    break;
                                }
                            }
                            if (stringExtra == null && accountArrA.length > 0 && this.mInitialAccounts.isEmpty()) {
                                stringExtra = accountArrA[0].name;
                            }
                        }
                    } catch (Throwable unused) {
                    }
                    if (stringExtra != null) {
                        break;
                    }
                    try {
                        Thread.sleep(150L);
                    } catch (InterruptedException unused2) {
                    }
                }
            }
            if (stringExtra != null) {
                setResultAndFinish(stringExtra, stringExtra2 != null ? stringExtra2 : "com.google");
                return;
            }
            Log.w(TAG, "GoogleLoginAccountActivity.onActivityResult: unable to find added account, resultCode=" + i2);
        }
        setResult(0);
        finish();
    }

    @Override // android.app.Activity
    public void onCreate(Bundle bundle) {
        Intent intent;
        super.onCreate(bundle);
        Intent intent2 = getIntent();
        if (intent2 != null) {
            this.mCallingUserId = intent2.getIntExtra("user.id", 0);
        }
        try {
            Account[] accountArrA = b.b.a("com.google");
            if (accountArrA != null) {
                for (Account account : accountArrA) {
                    this.mInitialAccounts.add(account.name);
                }
            }
        } catch (Throwable th) {
            Log.e(TAG, "Error getting initial accounts", th);
        }
        synchronized (a.class) {
            intent = a.a;
            a.a = null;
        }
        if (intent != null) {
            intent.toString();
            try {
                intent.setFlags(intent.getFlags() & (-268435457));
                startActivityForResult(intent, REQ_ADD_ACCOUNT);
                a.b(this);
                return;
            } catch (Throwable th2) {
                Log.e(TAG, "Failed to start cached auth intent, falling back to standard flow", th2);
            }
        }
        runAddAccountForAuthenticator("com.google");
    }
}
