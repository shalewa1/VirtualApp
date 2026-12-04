package com.virtualapppubg.service.interfaces;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

public interface IAppObserver extends IInterface {
    public static final String DESCRIPTOR = "com.virtualapppubg.service.interfaces.IAppObserver";

    public static abstract class Stub extends Binder implements IAppObserver {
        static final int TRANSACTION_onNewApp = 1;
        static final int TRANSACTION_onRemoveApp = 2;

        public Stub() {
            attachInterface(this, IAppObserver.DESCRIPTOR);
        }

        public static IAppObserver asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface(IAppObserver.DESCRIPTOR);
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof IAppObserver)) {
                return (IAppObserver) iInterfaceQueryLocalInterface;
            }
            a aVar = new a();
            aVar.a = iBinder;
            return aVar;
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) throws RemoteException {
            if (i >= IBinder.FIRST_CALL_TRANSACTION && i <= IBinder.LAST_CALL_TRANSACTION) {
                parcel.enforceInterface(IAppObserver.DESCRIPTOR);
            }
            if (i == IBinder.INTERFACE_TRANSACTION) {
                parcel2.writeString(IAppObserver.DESCRIPTOR);
                return true;
            }
            if (i == TRANSACTION_onNewApp) {
                onNewApp(parcel.readString());
            } else {
                if (i != TRANSACTION_onRemoveApp) {
                    return super.onTransact(i, parcel, parcel2, i2);
                }
                onRemoveApp(parcel.readString());
            }
            parcel2.writeNoException();
            return true;
        }
    }

    void onNewApp(String str) throws RemoteException;

    void onRemoveApp(String str) throws RemoteException;
}
