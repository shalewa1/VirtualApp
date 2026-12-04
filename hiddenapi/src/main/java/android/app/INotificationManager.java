package android.app;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;

/** Compile-time stub of the hidden framework interface {@code android.app.INotificationManager}. Not packaged. */
public interface INotificationManager extends IInterface {
    abstract class Stub extends Binder implements INotificationManager {
        public static INotificationManager asInterface(IBinder obj) {
            throw new RuntimeException("Stub!");
        }

        @Override
        public IBinder asBinder() {
            throw new RuntimeException("Stub!");
        }
    }
}
