package com.virtualapppubg.helper.compat;

import android.accounts.IAccountManagerResponse;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.internal.b.j;

public abstract class a {
    public static volatile Intent a = null;
    public static volatile boolean b = false;
    public static volatile long c;

    public static void a() {
        VirtualCore core = VirtualCore.getCore();
        if (core == null) {
            return;
        }
        try {
            if (!core.isAppInstalled("com.google.android.gms")) {
                core.installGms();
            }
        } catch (Throwable th) {
            Log.w("GmsPrewarmer", "installGms check failed", th);
        }
        if (!core.isAppInstalled("com.google.android.gms")) {
            Log.w("GmsPrewarmer", "GMS is not installed, cannot prewarm");
            return;
        }
        String[] strArr = {"com.google.android.gms.auth.account.authenticator.GoogleAccountAuthenticatorService", "com.google.android.gms.checkin.CheckinService", "com.google.android.gms.auth.AccountDataService"};
        for (int i = 0; i < 3; i++) {
            String str = strArr[i];
            try {
                Intent intent = new Intent();
                intent.setClassName("com.google.android.gms", str);
                com.virtualapppubg.internal.u2.c.c.p(null, intent, null);
            } catch (Throwable unused) {
            }
        }
        try {
            Bundle bundle = new Bundle();
            bundle.putInt("user.id", 0);
            com.virtualapppubg.internal.u2.b.b.b().addAcount(new IAccountManagerResponse.Stub() { // from class: com.virtualapppubg.helper.compat.GmsPrewarmer$2
                @Override // android.accounts.IAccountManagerResponse
                public void onError(int i2, String str2) {
                    com.virtualapppubg.helper.compat.a.b = false;
                    Log.w("GmsPrewarmer", "Pre-warm addAcount onError: code=" + i2 + ", msg=" + str2);
                }

                @Override // android.accounts.IAccountManagerResponse
                public void onResult(Bundle bundle2) {
                    Intent intent2;
                    com.virtualapppubg.helper.compat.a.b = false;
                    if (bundle2 != null && bundle2.containsKey("intent")) {
                        intent2 = (Intent) bundle2.getParcelable("intent");
                        if (intent2 == null) {
                            return;
                        }
                    } else if (bundle2 == null || !bundle2.containsKey("intent")) {
                        Log.w("GmsPrewarmer", "Pre-warm addAcount returned no intent: " + bundle2);
                        return;
                    } else {
                        intent2 = (Intent) bundle2.getParcelable("intent");
                        if (intent2 == null) {
                            return;
                        }
                    }
                    intent2.toString();
                    com.virtualapppubg.helper.compat.a.a = intent2;
                }
            }, "com.google", null, null, true, bundle);
        } catch (Throwable th2) {
            b = false;
            Log.e("GmsPrewarmer", "Pre-warm addAcount invocation failed", th2);
        }
    }

    public static void b(Context context) {
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (b) {
            return;
        }
        if (a == null || jCurrentTimeMillis - c >= 30000) {
            Thread thread = new Thread(new j(10, context), "GmsPrewarmer");
            thread.setDaemon(true);
            thread.setPriority(5);
            b = true;
            c = jCurrentTimeMillis;
            thread.start();
        }
    }
}
