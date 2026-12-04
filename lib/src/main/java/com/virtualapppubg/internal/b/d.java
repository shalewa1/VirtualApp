package com.virtualapppubg.internal.b;

import android.app.ProgressDialog;

/**
 * UI-thread runnable (app case 6 of the R8 switch-lambda class b.d): "Finalizing installation..."
 * progress message. The library cases are not reproduced.
 */

public final /* synthetic */ class d implements Runnable {
    public final /* synthetic */ int a;
    public final /* synthetic */ Object b;

    public /* synthetic */ d(int i, Object obj) {
        this.a = i;
        this.b = obj;
    }

    @Override // java.lang.Runnable
    public final void run() {
        if (this.a == 6) {
            ((ProgressDialog) this.b).setMessage("Finalizing installation...");
        }
    }
}
