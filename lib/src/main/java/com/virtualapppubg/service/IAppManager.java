package com.virtualapppubg.service;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import android.os.Parcelable;
import com.virtualapppubg.helper.proto.AppInfo;
import com.virtualapppubg.helper.proto.InstallResult;
import com.virtualapppubg.service.interfaces.IAppObserver;
import java.util.List;

public interface IAppManager extends IInterface {
    public static final String DESCRIPTOR = "com.virtualapppubg.service.IAppManager";

    public static abstract class Stub extends Binder implements IAppManager {
        static final int TRANSACTION_findAppInfo = 2;
        static final int TRANSACTION_getAllApps = 5;
        static final int TRANSACTION_getAppCount = 6;
        static final int TRANSACTION_installApp = 3;
        static final int TRANSACTION_isAppInstalled = 7;
        static final int TRANSACTION_preloadAllApps = 1;
        static final int TRANSACTION_registerObserver = 8;
        static final int TRANSACTION_uninstallApp = 4;
        static final int TRANSACTION_unregisterObserver = 9;

        public Stub() {
            attachInterface(this, IAppManager.DESCRIPTOR);
        }

        public static IAppManager asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface(IAppManager.DESCRIPTOR);
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof IAppManager)) {
                return (IAppManager) iInterfaceQueryLocalInterface;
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
            Parcelable parcelableFindAppInfo;
            int appCount;
            if (i >= IBinder.FIRST_CALL_TRANSACTION && i <= IBinder.LAST_CALL_TRANSACTION) {
                parcel.enforceInterface(IAppManager.DESCRIPTOR);
            }
            if (i == IBinder.INTERFACE_TRANSACTION) {
                parcel2.writeString(IAppManager.DESCRIPTOR);
                return true;
            }
            switch (i) {
                case TRANSACTION_preloadAllApps /* 1 */:
                    preloadAllApps();
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_findAppInfo /* 2 */:
                    parcelableFindAppInfo = findAppInfo(parcel.readString());
                    parcel2.writeNoException();
                    com.virtualapppubg.internal.z2.a.j1(parcel2, parcelableFindAppInfo);
                    return true;
                case TRANSACTION_installApp /* 3 */:
                    parcelableFindAppInfo = installApp(parcel.readString(), parcel.readInt());
                    parcel2.writeNoException();
                    com.virtualapppubg.internal.z2.a.j1(parcel2, parcelableFindAppInfo);
                    return true;
                case TRANSACTION_uninstallApp /* 4 */:
                    boolean zUninstallApp = uninstallApp(parcel.readString());
                    parcel2.writeNoException();
                    parcel2.writeInt(zUninstallApp ? 1 : 0);
                    return true;
                case TRANSACTION_getAllApps /* 5 */:
                    List<AppInfo> allApps = getAllApps();
                    parcel2.writeNoException();
                    if (allApps == null) {
                        parcel2.writeInt(-1);
                    } else {
                        int size = allApps.size();
                        parcel2.writeInt(size);
                        for (int i3 = 0; i3 < size; i3++) {
                            com.virtualapppubg.internal.z2.a.j1(parcel2, allApps.get(i3));
                        }
                    }
                    return true;
                case TRANSACTION_getAppCount /* 6 */:
                    appCount = getAppCount();
                    parcel2.writeNoException();
                    parcel2.writeInt(appCount);
                    return true;
                case TRANSACTION_isAppInstalled /* 7 */:
                    boolean installed = isAppInstalled(parcel.readString());
                    parcel2.writeNoException();
                    parcel2.writeInt(installed ? 1 : 0);
                    return true;
                case TRANSACTION_registerObserver /* 8 */:
                    registerObserver(IAppObserver.Stub.asInterface(parcel.readStrongBinder()));
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_unregisterObserver /* 9 */:
                    unregisterObserver(IAppObserver.Stub.asInterface(parcel.readStrongBinder()));
                    parcel2.writeNoException();
                    return true;
                default:
                    return super.onTransact(i, parcel, parcel2, i2);
            }
        }
    }

    AppInfo findAppInfo(String str) throws RemoteException;

    List<AppInfo> getAllApps() throws RemoteException;

    int getAppCount() throws RemoteException;

    InstallResult installApp(String str, int i) throws RemoteException;

    boolean isAppInstalled(String str) throws RemoteException;

    void preloadAllApps() throws RemoteException;

    void registerObserver(IAppObserver iAppObserver) throws RemoteException;

    boolean uninstallApp(String str) throws RemoteException;

    void unregisterObserver(IAppObserver iAppObserver) throws RemoteException;
}
