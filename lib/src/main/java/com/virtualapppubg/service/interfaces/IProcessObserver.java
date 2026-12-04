package com.virtualapppubg.service.interfaces;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

public interface IProcessObserver extends IInterface {
    public static final String DESCRIPTOR = "com.virtualapppubg.service.interfaces.IProcessObserver";

    public static abstract class Stub extends Binder implements IProcessObserver {
        static final int TRANSACTION_onProcessCreated = 1;
        static final int TRANSACTION_onProcessDied = 2;

        public Stub() {
            attachInterface(this, IProcessObserver.DESCRIPTOR);
        }

        public static IProcessObserver asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface(IProcessObserver.DESCRIPTOR);
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof IProcessObserver)) {
                return (IProcessObserver) iInterfaceQueryLocalInterface;
            }
            c cVar = new c();
            cVar.a = iBinder;
            return cVar;
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) throws RemoteException {
            if (i >= IBinder.FIRST_CALL_TRANSACTION && i <= IBinder.LAST_CALL_TRANSACTION) {
                parcel.enforceInterface(IProcessObserver.DESCRIPTOR);
            }
            if (i == IBinder.INTERFACE_TRANSACTION) {
                parcel2.writeString(IProcessObserver.DESCRIPTOR);
                return true;
            }
            if (i == TRANSACTION_onProcessCreated) {
                onProcessCreated(parcel.readString(), parcel.readString());
            } else {
                if (i != TRANSACTION_onProcessDied) {
                    return super.onTransact(i, parcel, parcel2, i2);
                }
                onProcessDied(parcel.readString(), parcel.readString());
            }
            parcel2.writeNoException();
            return true;
        }
    }

    void onProcessCreated(String str, String str2) throws RemoteException;

    void onProcessDied(String str, String str2) throws RemoteException;
}
