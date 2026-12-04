package android.app.backup;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;

/** Compile-time stub of the hidden framework interface {@code android.app.backup.IBackupManager}. Not packaged. */
public interface IBackupManager extends IInterface {
    abstract class Stub extends Binder implements IBackupManager {
        public static IBackupManager asInterface(IBinder obj) {
            throw new RuntimeException("Stub!");
        }

        @Override
        public IBinder asBinder() {
            throw new RuntimeException("Stub!");
        }
    }
}
