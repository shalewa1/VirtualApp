package android.media.session;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;

/** Compile-time stub of the hidden framework interface {@code android.media.session.ISessionManager}. Not packaged. */
public interface ISessionManager extends IInterface {
    abstract class Stub extends Binder implements ISessionManager {
        public static ISessionManager asInterface(IBinder obj) {
            throw new RuntimeException("Stub!");
        }

        @Override
        public IBinder asBinder() {
            throw new RuntimeException("Stub!");
        }
    }
}
