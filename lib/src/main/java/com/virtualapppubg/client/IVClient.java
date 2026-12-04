package com.virtualapppubg.client;

import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.ProviderInfo;
import android.content.pm.ServiceInfo;
import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import java.util.List;

public interface IVClient extends IInterface {
    public static final String DESCRIPTOR = "com.virtualapppubg.client.IVClient";

    public static abstract class Stub extends Binder implements IVClient {
        static final int TRANSACTION_bindApplication = 3;
        static final int TRANSACTION_getAppThread = 1;
        static final int TRANSACTION_getToken = 2;
        static final int TRANSACTION_scheduleBindService = 5;
        static final int TRANSACTION_scheduleCreateService = 4;
        static final int TRANSACTION_scheduleServiceArgs = 8;
        static final int TRANSACTION_scheduleStopService = 7;
        static final int TRANSACTION_scheduleUnbindService = 6;

        public Stub() {
            attachInterface(this, IVClient.DESCRIPTOR);
        }

        public static IVClient asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface(IVClient.DESCRIPTOR);
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof IVClient)) {
                return (IVClient) iInterfaceQueryLocalInterface;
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
            IBinder appThread;
            if (i >= IBinder.FIRST_CALL_TRANSACTION && i <= IBinder.LAST_CALL_TRANSACTION) {
                parcel.enforceInterface(IVClient.DESCRIPTOR);
            }
            if (i == IBinder.INTERFACE_TRANSACTION) {
                parcel2.writeString(IVClient.DESCRIPTOR);
                return true;
            }
            switch (i) {
                case TRANSACTION_getAppThread /* 1 */:
                    appThread = getAppThread();
                    parcel2.writeNoException();
                    parcel2.writeStrongBinder(appThread);
                    return true;
                case TRANSACTION_getToken /* 2 */:
                    appThread = getToken();
                    parcel2.writeNoException();
                    parcel2.writeStrongBinder(appThread);
                    return true;
                case TRANSACTION_bindApplication /* 3 */:
                    bindApplication(parcel.readString(), (ApplicationInfo) com.virtualapppubg.internal.z2.a.c(parcel, ApplicationInfo.CREATOR), parcel.createStringArrayList(), parcel.createTypedArrayList(ProviderInfo.CREATOR));
                    return true;
                case TRANSACTION_scheduleCreateService /* 4 */:
                    scheduleCreateService(parcel.readStrongBinder(), (ServiceInfo) com.virtualapppubg.internal.z2.a.c(parcel, ServiceInfo.CREATOR));
                    return true;
                case TRANSACTION_scheduleBindService /* 5 */:
                    scheduleBindService(parcel.readStrongBinder(), (Intent) com.virtualapppubg.internal.z2.a.c(parcel, Intent.CREATOR), parcel.readInt() != 0);
                    return true;
                case TRANSACTION_scheduleUnbindService /* 6 */:
                    scheduleUnbindService(parcel.readStrongBinder(), (Intent) com.virtualapppubg.internal.z2.a.c(parcel, Intent.CREATOR));
                    return true;
                case TRANSACTION_scheduleStopService /* 7 */:
                    scheduleStopService(parcel.readStrongBinder());
                    return true;
                case TRANSACTION_scheduleServiceArgs /* 8 */:
                    scheduleServiceArgs(parcel.readStrongBinder(), parcel.readInt() != 0, parcel.readInt(), parcel.readInt(), (Intent) com.virtualapppubg.internal.z2.a.c(parcel, Intent.CREATOR));
                    return true;
                default:
                    return super.onTransact(i, parcel, parcel2, i2);
            }
        }
    }

    void bindApplication(String str, ApplicationInfo applicationInfo, List<String> list, List<ProviderInfo> list2) throws RemoteException;

    IBinder getAppThread() throws RemoteException;

    IBinder getToken() throws RemoteException;

    void scheduleBindService(IBinder iBinder, Intent intent, boolean z) throws RemoteException;

    void scheduleCreateService(IBinder iBinder, ServiceInfo serviceInfo) throws RemoteException;

    void scheduleServiceArgs(IBinder iBinder, boolean z, int i, int i2, Intent intent) throws RemoteException;

    void scheduleStopService(IBinder iBinder) throws RemoteException;

    void scheduleUnbindService(IBinder iBinder, Intent intent) throws RemoteException;
}
