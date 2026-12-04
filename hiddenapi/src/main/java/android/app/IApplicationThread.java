package android.app;

import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.content.res.CompatibilityInfo;
import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.RemoteException;

/** Compile-time stub of the hidden framework interface {@code android.app.IApplicationThread}. Not packaged. */
public interface IApplicationThread extends IInterface {
    void scheduleCreateService(IBinder token, ServiceInfo info, CompatibilityInfo compatInfo, int processState) throws RemoteException;

    void scheduleBindService(IBinder token, Intent intent, boolean rebind, int processState) throws RemoteException;

    void scheduleUnbindService(IBinder token, Intent intent) throws RemoteException;

    void scheduleStopService(IBinder token) throws RemoteException;

    abstract class Stub extends Binder implements IApplicationThread {
        public static IApplicationThread asInterface(IBinder obj) {
            throw new RuntimeException("Stub!");
        }

        @Override
        public IBinder asBinder() {
            throw new RuntimeException("Stub!");
        }
    }
}
