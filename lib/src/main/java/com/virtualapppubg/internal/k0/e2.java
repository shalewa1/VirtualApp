package com.virtualapppubg.internal.k0;

import android.view.View;

/**
 * Animation end action (app case 1 of the R8 switch-lambda class k0.e2): restores the scale of a
 * pressed grid tile. The library cases are not reproduced.
 */

public final /* synthetic */ class e2 implements Runnable {
    public final /* synthetic */ View a;
    public final /* synthetic */ int b;

    public /* synthetic */ e2(View view, int i) {
        this.a = view;
        this.b = i;
    }

    @Override // java.lang.Runnable
    public final void run() {
        if (this.b == 1) {
            this.a.animate().scaleX(1.0f).scaleY(1.0f).setDuration(60L).start();
        }
    }
}
