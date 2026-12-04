package android.app;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;

/** Compile-time stub of the hidden framework interface {@code android.app.IAlarmManager}. Not packaged. */
public interface IAlarmManager extends IInterface {
    abstract class Stub extends Binder implements IAlarmManager {
        public static IAlarmManager asInterface(IBinder obj) {
            throw new RuntimeException("Stub!");
        }

        @Override
        public IBinder asBinder() {
            throw new RuntimeException("Stub!");
        }
    }
}
