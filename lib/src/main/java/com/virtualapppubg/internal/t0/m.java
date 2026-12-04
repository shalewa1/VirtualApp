package com.virtualapppubg.internal.t0;

import android.app.ProgressDialog;
import android.widget.Toast;
import com.virtualapppubg.app.MainActivity;
import com.virtualapppubg.helper.storage.VirtualStorage;

/**
 * Runnable (app cases of the R8 switch-lambda class t0.m): case 1 = "Sync / Copy OBB Data" worker,
 * case 2 = result toast on the UI thread. Case 0 (EmojiCompat font loading) is library code.
 */

public final /* synthetic */ class m implements Runnable {
    public final /* synthetic */ int a;
    public final /* synthetic */ Object b;
    public final /* synthetic */ Object c;
    public final /* synthetic */ Object d;

    public /* synthetic */ m(Object obj, Object obj2, Object obj3, int i) {
        this.a = i;
        this.b = obj;
        this.c = obj2;
        this.d = obj3;
    }

    @Override // java.lang.Runnable
    public final void run() {
        if (this.a == 1) {
            MainActivity mainActivity = (MainActivity) this.b;
            String str = (String) this.c;
            ProgressDialog progressDialog = (ProgressDialog) this.d;
            try {
                VirtualStorage.ensureTree(str);
                mainActivity.runOnUiThread(new m(mainActivity, progressDialog, com.virtualapppubg.internal.m1.o.a(mainActivity, str, new com.virtualapppubg.internal.m1.d(mainActivity, progressDialog, 0)), 2));
            } catch (Throwable th) {
                mainActivity.runOnUiThread(new com.virtualapppubg.internal.m1.e(mainActivity, progressDialog, th, 0));
            }
            return;
        }
        if (this.a == 2) {
            MainActivity mainActivity2 = (MainActivity) this.b;
            ProgressDialog progressDialog2 = (ProgressDialog) this.c;
            com.virtualapppubg.internal.m1.n nVar = (com.virtualapppubg.internal.m1.n) this.d;
            try {
                if (progressDialog2.isShowing()) {
                    progressDialog2.dismiss();
                }
            } catch (Throwable unused) {
            }
            Toast.makeText(mainActivity2, nVar != null ? nVar.a : "Sync complete", Toast.LENGTH_LONG).show();
        }
    }
}
