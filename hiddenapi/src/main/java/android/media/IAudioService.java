package android.media;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;

/** Compile-time stub of the hidden framework interface {@code android.media.IAudioService}. Not packaged. */
public interface IAudioService extends IInterface {
    abstract class Stub extends Binder implements IAudioService {
        public static IAudioService asInterface(IBinder obj) {
            throw new RuntimeException("Stub!");
        }

        @Override
        public IBinder asBinder() {
            throw new RuntimeException("Stub!");
        }
    }
}
