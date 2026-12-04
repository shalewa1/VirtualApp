package com.virtualapppubg.internal.m1;

import android.widget.Toast;
import com.virtualapppubg.app.MainActivity;
import com.virtualapppubg.client.core.VirtualCore;

/** Runnable (R8 switch-lambda): case 0 = launch an app (worker thread), case 1 = error toast. */

public final /* synthetic */ class b implements Runnable {
    public final /* synthetic */ int a;
    public final /* synthetic */ MainActivity b;
    public final /* synthetic */ String c;

    public /* synthetic */ b(MainActivity mainActivity, String str, int i) {
        this.a = i;
        this.b = mainActivity;
        this.c = str;
    }

    @Override // java.lang.Runnable
    public final void run() {
        String str = this.c;
        MainActivity mainActivity = this.b;
        if (this.a == 0) {
            try {
                VirtualCore.getCore().launchApp(str);
            } catch (Throwable th) {
                if (VirtualCore.getCore().isAppRunning(str)) {
                    return;
                }
                mainActivity.runOnUiThread(new b(mainActivity, th.getMessage(), 1));
            }
            return;
        }
        if (str == null || str.trim().isEmpty()) {
            str = "Operation failed";
        }
        Toast.makeText(mainActivity, str, Toast.LENGTH_SHORT).show();
    }
}
