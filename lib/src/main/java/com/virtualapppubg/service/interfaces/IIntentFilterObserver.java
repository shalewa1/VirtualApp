package com.virtualapppubg.service.interfaces;

import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

public interface IIntentFilterObserver extends IInterface {
    public static final String DESCRIPTOR = "com.virtualapppubg.service.interfaces.IIntentFilterObserver";

    public static abstract class Stub extends Binder implements IIntentFilterObserver {
        static final int TRANSACTION_filter = 1;
        static final int TRANSACTION_getCallBack = 3;
        static final int TRANSACTION_setCallBack = 2;

        public Stub() {
            attachInterface(this, IIntentFilterObserver.DESCRIPTOR);
        }

        public static IIntentFilterObserver asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface(IIntentFilterObserver.DESCRIPTOR);
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof IIntentFilterObserver)) {
                return (IIntentFilterObserver) iInterfaceQueryLocalInterface;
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
                parcel.enforceInterface(IIntentFilterObserver.DESCRIPTOR);
            }
            if (i == IBinder.INTERFACE_TRANSACTION) {
                parcel2.writeString(IIntentFilterObserver.DESCRIPTOR);
                return true;
            }
            if (i == TRANSACTION_filter) {
                Intent intentFilter = filter((Intent) (parcel.readInt() != 0 ? Intent.CREATOR.createFromParcel(parcel) : null));
                parcel2.writeNoException();
                if (intentFilter != null) {
                    parcel2.writeInt(TRANSACTION_filter);
                    intentFilter.writeToParcel(parcel2, TRANSACTION_filter);
                } else {
                    parcel2.writeInt(0);
                }
            } else if (i == TRANSACTION_setCallBack) {
                setCallBack(parcel.readStrongBinder());
                parcel2.writeNoException();
            } else {
                if (i != TRANSACTION_getCallBack) {
                    return super.onTransact(i, parcel, parcel2, i2);
                }
                IBinder callBack = getCallBack();
                parcel2.writeNoException();
                parcel2.writeStrongBinder(callBack);
            }
            return true;
        }
    }

    Intent filter(Intent intent) throws RemoteException;

    IBinder getCallBack() throws RemoteException;

    void setCallBack(IBinder iBinder) throws RemoteException;
}
