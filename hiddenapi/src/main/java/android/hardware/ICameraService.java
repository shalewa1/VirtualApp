package android.hardware;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;

/** Compile-time stub of the hidden framework interface {@code android.hardware.ICameraService}. Not packaged. */
public interface ICameraService extends IInterface {
    abstract class Stub extends Binder implements ICameraService {
        public static ICameraService asInterface(IBinder obj) {
            throw new RuntimeException("Stub!");
        }

        @Override
        public IBinder asBinder() {
            throw new RuntimeException("Stub!");
        }
    }
}
