package android.content;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;

/** Compile-time stub of the hidden framework interface {@code android.content.IRestrictionsManager}. Not packaged. */
public interface IRestrictionsManager extends IInterface {
    abstract class Stub extends Binder implements IRestrictionsManager {
        public static IRestrictionsManager asInterface(IBinder obj) {
            throw new RuntimeException("Stub!");
        }

        @Override
        public IBinder asBinder() {
            throw new RuntimeException("Stub!");
        }
    }
}
