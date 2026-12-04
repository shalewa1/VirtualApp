package android.os;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;

/** Compile-time stub of the hidden framework interface {@code android.os.IVibratorService}. Not packaged. */
public interface IVibratorService extends IInterface {
    abstract class Stub extends Binder implements IVibratorService {
        public static IVibratorService asInterface(IBinder obj) {
            throw new RuntimeException("Stub!");
        }

        @Override
        public IBinder asBinder() {
            throw new RuntimeException("Stub!");
        }
    }
}
