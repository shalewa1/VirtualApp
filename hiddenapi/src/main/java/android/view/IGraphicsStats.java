package android.view;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;

/** Compile-time stub of the hidden framework interface {@code android.view.IGraphicsStats}. Not packaged. */
public interface IGraphicsStats extends IInterface {
    abstract class Stub extends Binder implements IGraphicsStats {
        public static IGraphicsStats asInterface(IBinder obj) {
            throw new RuntimeException("Stub!");
        }

        @Override
        public IBinder asBinder() {
            throw new RuntimeException("Stub!");
        }
    }
}
