package com.virtualapppubg.internal.m1;

import android.app.ProgressDialog;
import com.virtualapppubg.app.MainActivity;

/** OBB copy progress callback (both R8 cases post the same progress message). */

public final /* synthetic */ class d {
    public final /* synthetic */ int a;
    public final /* synthetic */ MainActivity b;
    public final /* synthetic */ ProgressDialog c;

    public /* synthetic */ d(MainActivity mainActivity, ProgressDialog progressDialog, int i) {
        this.a = i;
        this.b = mainActivity;
        this.c = progressDialog;
    }

    public final void a(final int i, final int i2, final String str) {
        final ProgressDialog progressDialog = this.c;
        this.b.runOnUiThread(new Runnable() { // from class: com.virtualapppubg.internal.m1.f
            @Override // java.lang.Runnable
            public final void run() {
                if (i2 > 0) {
                    progressDialog.setMessage("Copying OBB (" + i + "/" + i2 + "): " + str);
                }
            }
        });
    }
}
