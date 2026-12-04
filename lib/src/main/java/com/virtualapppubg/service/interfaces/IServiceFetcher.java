package com.virtualapppubg.service.interfaces;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

public interface IServiceFetcher extends IInterface {
    public static final String DESCRIPTOR = "com.virtualapppubg.service.interfaces.IServiceFetcher";

    public static abstract class Stub extends Binder implements IServiceFetcher {
        static final int TRANSACTION_addService = 2;
        static final int TRANSACTION_getService = 1;
        static final int TRANSACTION_removeService = 3;

        public Stub() {
            attachInterface(this, IServiceFetcher.DESCRIPTOR);
        }

        public static IServiceFetcher asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface(IServiceFetcher.DESCRIPTOR);
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof IServiceFetcher)) {
                return (IServiceFetcher) iInterfaceQueryLocalInterface;
            }
            d dVar = new d();
            dVar.a = iBinder;
            return dVar;
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) throws RemoteException {
            if (i >= IBinder.FIRST_CALL_TRANSACTION && i <= IBinder.LAST_CALL_TRANSACTION) {
                parcel.enforceInterface(IServiceFetcher.DESCRIPTOR);
            }
            if (i == IBinder.INTERFACE_TRANSACTION) {
                parcel2.writeString(IServiceFetcher.DESCRIPTOR);
                return true;
            }
            if (i != TRANSACTION_getService) {
                if (i == TRANSACTION_addService) {
                    addService(parcel.readString(), parcel.readStrongBinder());
                } else {
                    if (i != TRANSACTION_removeService) {
                        return super.onTransact(i, parcel, parcel2, i2);
                    }
                    removeService(parcel.readString());
                }
                parcel2.writeNoException();
            } else {
                IBinder service = getService(parcel.readString());
                parcel2.writeNoException();
                parcel2.writeStrongBinder(service);
            }
            return true;
        }
    }

    void addService(String str, IBinder iBinder) throws RemoteException;

    IBinder getService(String str) throws RemoteException;

    void removeService(String str) throws RemoteException;
}
