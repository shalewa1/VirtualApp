package com.virtualapppubg.internal.m1;

import android.app.ProgressDialog;
import com.virtualapppubg.app.MainActivity;

/** Error reporter on the UI thread: case 0 = OBB sync error, case 1 = add-app error. */

public final /* synthetic */ class e implements Runnable {
    public final /* synthetic */ int a;
    public final /* synthetic */ MainActivity b;
    public final /* synthetic */ ProgressDialog c;
    public final /* synthetic */ Throwable d;

    public /* synthetic */ e(MainActivity mainActivity, ProgressDialog progressDialog, Throwable th, int i) {
        this.a = i;
        this.b = mainActivity;
        this.c = progressDialog;
        this.d = th;
    }

    @Override // java.lang.Runnable
    public final void run() {
        MainActivity mainActivity = this.b;
        try {
            if (this.c.isShowing()) {
                this.c.dismiss();
            }
        } catch (Throwable unused) {
        }
        String message = this.a == 0 ? "OBB Sync Error: " + this.d.getMessage() : this.d.getMessage();
        mainActivity.runOnUiThread(new b(mainActivity, message, 1));
    }
}
