package android.app;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;

/** Compile-time stub of the hidden framework interface {@code android.app.IAppTask}. Not packaged. */
public interface IAppTask extends IInterface {
    abstract class Stub extends Binder implements IAppTask {
        public static IAppTask asInterface(IBinder obj) {
            throw new RuntimeException("Stub!");
        }

        @Override
        public IBinder asBinder() {
            throw new RuntimeException("Stub!");
        }
    }
}
