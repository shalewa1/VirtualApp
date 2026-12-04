package com.virtualapppubg.internal.t0;

import android.content.Intent;
import com.virtualapppubg.client.core.VirtualCore;

/**
 * R8 switch-lambda of the APK; case 0 is EmojiCompat library code. Engine case 1 ("VirtualapppubgWarm"
 * thread started by {@link com.virtualapppubg.internal.w2.c#u()}): starts the GMS/Play background services
 * listed in {@link com.virtualapppubg.internal.w2.c#e} inside the virtual environment.
 */
public final class o implements Runnable {
    public final int a;

    public o(int i) {
        this.a = i;
    }

    @Override // java.lang.Runnable
    public final void run() {
        try {
            for (String[] component : com.virtualapppubg.internal.w2.c.e) {
                String pkg = component[0];
                String cls = component[1];
                try {
                    if (VirtualCore.getCore() != null && VirtualCore.getCore().isAppInstalled(pkg)) {
                        Intent intent = new Intent();
                        intent.setClassName(pkg, cls);
                        com.virtualapppubg.internal.u2.c.c.p(null, intent, null);
                    }
                } catch (Throwable unused) {
                }
            }
        } catch (Throwable unused2) {
        }
        com.virtualapppubg.internal.w2.c.d = false;
    }
}
