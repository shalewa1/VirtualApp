package android.app;

import android.content.ComponentName;
import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

public interface IServiceConnection extends IInterface {

    public static abstract class Stub extends Binder implements IServiceConnection {
        public static final String DESCRIPTOR = "android.app.IServiceConnection";
        static final int TRANSACTION_connected = 1;

        public Stub() {
            attachInterface(this, DESCRIPTOR);
        }

        public static IServiceConnection asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface(DESCRIPTOR);
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof IServiceConnection)) {
                return (IServiceConnection) iInterfaceQueryLocalInterface;
            }
            b bVar = new b();
            bVar.a = iBinder;
            return bVar;
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) throws RemoteException {
            if (i >= IBinder.FIRST_CALL_TRANSACTION && i <= IBinder.LAST_CALL_TRANSACTION) {
                parcel.enforceInterface(DESCRIPTOR);
            }
            if (i == IBinder.INTERFACE_TRANSACTION) {
                parcel2.writeString(DESCRIPTOR);
                return true;
            }
            if (i != TRANSACTION_connected) {
                return super.onTransact(i, parcel, parcel2, i2);
            }
            connected((ComponentName) (parcel.readInt() != 0 ? ComponentName.CREATOR.createFromParcel(parcel) : null), parcel.readStrongBinder(), parcel.readInt() != 0);
            parcel2.writeNoException();
            return true;
        }
    }

    void connected(ComponentName componentName, IBinder iBinder, boolean z) throws RemoteException;
}
