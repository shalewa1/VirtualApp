package android.app;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;

/** Compile-time stub of the hidden framework interface {@code android.app.ISearchManager}. Not packaged. */
public interface ISearchManager extends IInterface {
    abstract class Stub extends Binder implements ISearchManager {
        public static ISearchManager asInterface(IBinder obj) {
            throw new RuntimeException("Stub!");
        }

        @Override
        public IBinder asBinder() {
            throw new RuntimeException("Stub!");
        }
    }
}
