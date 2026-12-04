package com.virtualapppubg.internal.b;

import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.ServiceInfo;
import android.os.Looper;
import android.util.Log;

/**
 * R8 switch-lambda of the APK (the library cases 0..8 belong to AndroidX/Material and are not
 * part of the engine). Engine cases:
 * <ul>
 *   <li>9  - CrashShield main-looper guard ({@code b} = previous default uncaught handler)</li>
 *   <li>10 - GmsPrewarmer background runner ({@code b} = Context, unused)</li>
 *   <li>11 - Play Store warm-up: start the first exported, permission-less, non-isolated service
 *            of com.android.vending inside the virtual environment</li>
 * </ul>
 */
public final class j implements Runnable {
    public final int a;
    public final Object b;

    public j(int i, Object obj) {
        this.a = i;
        this.b = obj;
    }

    @Override // java.lang.Runnable
    public final void run() {
        switch (this.a) {
            case 9:
                runShieldedMainLoop();
                return;
            case 10:
                try {
                    com.virtualapppubg.helper.compat.a.a();
                } catch (Throwable th) {
                    Log.e("GmsPrewarmer", "GmsPrewarmer background error", th);
                } finally {
                    com.virtualapppubg.helper.compat.a.b = false;
                }
                return;
            default:
                warmPlayStore();
                return;
        }
    }

    private void runShieldedMainLoop() {
        while (true) {
            try {
                Looper.loop();
                return;
            } catch (Throwable th) {
                if (com.virtualapppubg.internal.w2.c.s(th) || com.virtualapppubg.internal.w2.c.o()) {
                    Log.w("VIRTUALAPPPUBG_SHIELD", "Main looper caught and shielded crash: " + th, th);
                    continue;
                }
                try {
                    com.virtualapppubg.internal.z2.e.b(Looper.getMainLooper().getThread(), th, "CrashShield.Looper");
                } catch (Throwable unused) {
                }
                Log.e("VIRTUALAPPPUBG_CRASH", "FATAL UNCAUGHT EXCEPTION on main loop: " + th, th);
                Thread.UncaughtExceptionHandler handler = (Thread.UncaughtExceptionHandler) this.b;
                if (handler != null) {
                    handler.uncaughtException(Thread.currentThread(), th);
                }
                return;
            }
        }
    }

    private static void warmPlayStore() {
        try {
            PackageInfo packageInfo = com.virtualapppubg.internal.u2.e.d.c("com.android.vending", 4);
            if (packageInfo == null || packageInfo.services == null) {
                return;
            }
            for (ServiceInfo serviceInfo : packageInfo.services) {
                if (!serviceInfo.exported || serviceInfo.permission != null
                        || (serviceInfo.flags & ServiceInfo.FLAG_ISOLATED_PROCESS) != 0) {
                    continue;
                }
                if (serviceInfo.processName != null && !"com.android.vending".equals(serviceInfo.processName)) {
                    continue;
                }
                Intent intent = new Intent();
                intent.setClassName("com.android.vending", serviceInfo.name);
                com.virtualapppubg.internal.u2.c.c.p(null, intent, null);
                return;
            }
        } catch (Throwable unused) {
        }
    }
}
