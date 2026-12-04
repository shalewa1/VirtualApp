package com.virtualapppubg.internal.g;

import android.util.Log;

/**
 * CrashShield default uncaught-exception handler (R8 placed it in an AppCompat package bucket).
 * Stub processes are never torn down by an uncaught exception; benign framework/OEM crashes
 * classified by {@link com.virtualapppubg.internal.w2.c#s(Throwable)} are swallowed; everything else is
 * recorded locally and forwarded to the previous handler.
 */
public final class r implements Thread.UncaughtExceptionHandler {
    public final Thread.UncaughtExceptionHandler a;

    public r(Thread.UncaughtExceptionHandler uncaughtExceptionHandler) {
        this.a = uncaughtExceptionHandler;
    }

    @Override // java.lang.Thread.UncaughtExceptionHandler
    public final void uncaughtException(Thread thread, Throwable th) {
        if (th == null) {
            return;
        }
        if (com.virtualapppubg.internal.w2.c.o()) {
            Log.e("VIRTUALAPPPUBG_SHIELD", "Protected stub process from uncaught exception on " + thread.getName() + ": " + th, th);
            return;
        }
        if (com.virtualapppubg.internal.w2.c.s(th)) {
            Log.w("VIRTUALAPPPUBG_SHIELD", "Shielded uncaught exception on " + thread.getName() + ": " + th);
            return;
        }
        try {
            com.virtualapppubg.internal.z2.e.b(thread, th, "CrashShield.uncaughtException");
        } catch (Throwable unused) {
        }
        Log.e("VIRTUALAPPPUBG_CRASH", "FATAL UNCAUGHT EXCEPTION on " + thread.getName() + ": " + th, th);
        Thread.UncaughtExceptionHandler uncaughtExceptionHandler = this.a;
        if (uncaughtExceptionHandler != null) {
            uncaughtExceptionHandler.uncaughtException(thread, th);
        }
    }
}
