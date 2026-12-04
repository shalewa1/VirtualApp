package android.accounts;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;

/** Compile-time stub of the hidden framework interface {@code android.accounts.IAccountManager}. Not packaged. */
public interface IAccountManager extends IInterface {
    abstract class Stub extends Binder implements IAccountManager {
        public static IAccountManager asInterface(IBinder obj) {
            throw new RuntimeException("Stub!");
        }

        @Override
        public IBinder asBinder() {
            throw new RuntimeException("Stub!");
        }
    }
}
