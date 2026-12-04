package android.hardware.display;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;

/** Compile-time stub of the hidden framework interface {@code android.hardware.display.IDisplayManager}. Not packaged. */
public interface IDisplayManager extends IInterface {
    abstract class Stub extends Binder implements IDisplayManager {
        public static IDisplayManager asInterface(IBinder obj) {
            throw new RuntimeException("Stub!");
        }

        @Override
        public IBinder asBinder() {
            throw new RuntimeException("Stub!");
        }
    }
}
