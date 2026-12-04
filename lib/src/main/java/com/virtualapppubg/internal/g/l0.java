package com.virtualapppubg.internal.g;

import android.app.ProgressDialog;
import android.widget.Toast;
import com.virtualapppubg.app.MainActivity;

/**
 * UI-thread runnable (app cases of the R8 switch-lambda class g.l0): case 3 = "Copying OBB files
 * for ..." progress message, case 4 = "OBB ready" toast. The library cases are not reproduced.
 */

public final /* synthetic */ class l0 implements Runnable {
    public final /* synthetic */ int a;
    public final /* synthetic */ Object b;
    public final /* synthetic */ Object c;

    public /* synthetic */ l0(Object obj, int i, Object obj2) {
        this.a = i;
        this.b = obj;
        this.c = obj2;
    }

    @Override // java.lang.Runnable
    public final void run() {
        if (this.a == 3) {
            ((ProgressDialog) this.b).setMessage("Copying OBB files for " + ((String) this.c) + "...");
            return;
        }
        MainActivity mainActivity = (MainActivity) this.b;
        Toast.makeText(mainActivity, "OBB ready: " + ((com.virtualapppubg.internal.m1.n) this.c).b + " file(s) copied", Toast.LENGTH_SHORT).show();
    }
}
