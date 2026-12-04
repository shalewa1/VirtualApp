package android.content;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;

/** Compile-time stub of the hidden framework interface {@code android.content.IClipboard}. Not packaged. */
public interface IClipboard extends IInterface {
    abstract class Stub extends Binder implements IClipboard {
        public static IClipboard asInterface(IBinder obj) {
            throw new RuntimeException("Stub!");
        }

        @Override
        public IBinder asBinder() {
            throw new RuntimeException("Stub!");
        }
    }
}
