package android.app;

import android.os.Binder;
import android.os.IBinder;

/** Compile-time stub of the hidden framework class (not packaged). */
public abstract class ActivityManagerNative extends Binder implements IActivityManager {
    public static IActivityManager asInterface(IBinder obj) {
        throw new RuntimeException("Stub!");
    }

    public static IActivityManager getDefault() {
        throw new RuntimeException("Stub!");
    }
}
