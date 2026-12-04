package com.virtualapppubg.service;

import android.app.IServiceConnection;
import android.app.Notification;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import android.os.Parcelable;
import com.virtualapppubg.helper.proto.AppTaskInfo;
import com.virtualapppubg.helper.proto.VActRedirectResult;
import com.virtualapppubg.helper.proto.VParceledListSlice;
import com.virtualapppubg.helper.proto.VRedirectActRequest;
import com.virtualapppubg.service.interfaces.IProcessObserver;
import java.util.List;

public interface IActivityManager extends IInterface {
    public static final String DESCRIPTOR = "com.virtualapppubg.service.IActivityManager";

    public static abstract class Stub extends Binder implements IActivityManager {
        static final int TRANSACTION_appDoneExecuting = 14;
        static final int TRANSACTION_attachClient = 1;
        static final int TRANSACTION_bindService = 27;
        static final int TRANSACTION_dump = 9;
        static final int TRANSACTION_ensureAppBound = 36;
        static final int TRANSACTION_getActivityInfo = 22;
        static final int TRANSACTION_getAppProcessName = 4;
        static final int TRANSACTION_getCallingActivity = 19;
        static final int TRANSACTION_getContentProvider = 35;
        static final int TRANSACTION_getInitialPackage = 12;
        static final int TRANSACTION_getPackageForToken = 21;
        static final int TRANSACTION_getProcessPkgList = 5;
        static final int TRANSACTION_getServices = 33;
        static final int TRANSACTION_getTaskIdForPackage = 38;
        static final int TRANSACTION_getTaskInfo = 20;
        static final int TRANSACTION_handleApplicationCrash = 13;
        static final int TRANSACTION_isAppPid = 3;
        static final int TRANSACTION_isAppProcess = 2;
        static final int TRANSACTION_killAllApps = 6;
        static final int TRANSACTION_killAppByPkg = 7;
        static final int TRANSACTION_killApplicationProcess = 8;
        static final int TRANSACTION_onActivityCreated = 16;
        static final int TRANSACTION_onActivityDestroyed = 18;
        static final int TRANSACTION_onActivityResumed = 17;
        static final int TRANSACTION_peekService = 31;
        static final int TRANSACTION_publishContentProviders = 34;
        static final int TRANSACTION_publishService = 32;
        static final int TRANSACTION_redirectTargetActivity = 15;
        static final int TRANSACTION_registerProcessObserver = 10;
        static final int TRANSACTION_serviceDoneExecuting = 30;
        static final int TRANSACTION_setLastPendingCaller = 37;
        static final int TRANSACTION_setServiceForeground = 26;
        static final int TRANSACTION_startService = 23;
        static final int TRANSACTION_stopService = 24;
        static final int TRANSACTION_stopServiceToken = 25;
        static final int TRANSACTION_unbindFinished = 29;
        static final int TRANSACTION_unbindService = 28;
        static final int TRANSACTION_unregisterProcessObserver = 11;

        public Stub() {
            attachInterface(this, IActivityManager.DESCRIPTOR);
        }

        public static IActivityManager asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface(IActivityManager.DESCRIPTOR);
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof IActivityManager)) {
                return (IActivityManager) iInterfaceQueryLocalInterface;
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
            String appProcessName;
            Parcelable parcelableRedirectTargetActivity;
            int iResult;
            if (i >= IBinder.FIRST_CALL_TRANSACTION && i <= IBinder.LAST_CALL_TRANSACTION) {
                parcel.enforceInterface(IActivityManager.DESCRIPTOR);
            }
            if (i == IBinder.INTERFACE_TRANSACTION) {
                parcel2.writeString(IActivityManager.DESCRIPTOR);
                return true;
            }
            switch (i) {
                case TRANSACTION_attachClient /* 1 */:
                    attachClient(parcel.readStrongBinder());
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_isAppProcess /* 2 */:
                    boolean isAppProcess = isAppProcess(parcel.readString());
                    parcel2.writeNoException();
                    parcel2.writeInt(isAppProcess ? 1 : 0);
                    return true;
                case TRANSACTION_isAppPid /* 3 */:
                    boolean isAppPid = isAppPid(parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeInt(isAppPid ? 1 : 0);
                    return true;
                case TRANSACTION_getAppProcessName /* 4 */:
                    appProcessName = getAppProcessName(parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeString(appProcessName);
                    return true;
                case TRANSACTION_getProcessPkgList /* 5 */:
                    List<String> processPkgList = getProcessPkgList(parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeStringList(processPkgList);
                    return true;
                case TRANSACTION_killAllApps /* 6 */:
                    killAllApps();
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_killAppByPkg /* 7 */:
                    killAppByPkg(parcel.readString());
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_killApplicationProcess /* 8 */:
                    killApplicationProcess(parcel.readString(), parcel.readInt());
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_dump /* 9 */:
                    dump();
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_registerProcessObserver /* 10 */:
                    registerProcessObserver(IProcessObserver.Stub.asInterface(parcel.readStrongBinder()));
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_unregisterProcessObserver /* 11 */:
                    unregisterProcessObserver(IProcessObserver.Stub.asInterface(parcel.readStrongBinder()));
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_getInitialPackage /* 12 */:
                    appProcessName = getInitialPackage(parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeString(appProcessName);
                    return true;
                case TRANSACTION_handleApplicationCrash /* 13 */:
                    handleApplicationCrash();
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_appDoneExecuting /* 14 */:
                    appDoneExecuting();
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_redirectTargetActivity /* 15 */:
                    parcelableRedirectTargetActivity = redirectTargetActivity((VRedirectActRequest) com.virtualapppubg.internal.z2.a.f(parcel, VRedirectActRequest.CREATOR));
                    parcel2.writeNoException();
                    com.virtualapppubg.internal.z2.a.i1(parcel2, parcelableRedirectTargetActivity, Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
                    return true;
                case TRANSACTION_onActivityCreated /* 16 */:
                    IBinder strongBinder = parcel.readStrongBinder();
                    Parcelable.Creator creator = ActivityInfo.CREATOR;
                    onActivityCreated(strongBinder, (ActivityInfo) com.virtualapppubg.internal.z2.a.f(parcel, creator), (ActivityInfo) com.virtualapppubg.internal.z2.a.f(parcel, creator), parcel.readInt());
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_onActivityResumed /* 17 */:
                    onActivityResumed(parcel.readStrongBinder());
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_onActivityDestroyed /* 18 */:
                    onActivityDestroyed(parcel.readStrongBinder());
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_getCallingActivity /* 19 */:
                    parcelableRedirectTargetActivity = getCallingActivity(parcel.readStrongBinder());
                    parcel2.writeNoException();
                    com.virtualapppubg.internal.z2.a.i1(parcel2, parcelableRedirectTargetActivity, Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
                    return true;
                case TRANSACTION_getTaskInfo /* 20 */:
                    parcelableRedirectTargetActivity = getTaskInfo(parcel.readInt());
                    parcel2.writeNoException();
                    com.virtualapppubg.internal.z2.a.i1(parcel2, parcelableRedirectTargetActivity, Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
                    return true;
                case TRANSACTION_getPackageForToken /* 21 */:
                    appProcessName = getPackageForToken(parcel.readStrongBinder());
                    parcel2.writeNoException();
                    parcel2.writeString(appProcessName);
                    return true;
                case TRANSACTION_getActivityInfo /* 22 */:
                    parcelableRedirectTargetActivity = getActivityInfo(parcel.readStrongBinder());
                    parcel2.writeNoException();
                    com.virtualapppubg.internal.z2.a.i1(parcel2, parcelableRedirectTargetActivity, Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
                    return true;
                case TRANSACTION_startService /* 23 */:
                    parcelableRedirectTargetActivity = startService(parcel.readStrongBinder(), (Intent) com.virtualapppubg.internal.z2.a.f(parcel, Intent.CREATOR), parcel.readString());
                    parcel2.writeNoException();
                    com.virtualapppubg.internal.z2.a.i1(parcel2, parcelableRedirectTargetActivity, Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
                    return true;
                case TRANSACTION_stopService /* 24 */:
                    iResult = stopService(parcel.readStrongBinder(), (Intent) com.virtualapppubg.internal.z2.a.f(parcel, Intent.CREATOR), parcel.readString());
                    parcel2.writeNoException();
                    parcel2.writeInt(iResult);
                    return true;
                case TRANSACTION_stopServiceToken /* 25 */:
                    boolean stopped = stopServiceToken((ComponentName) com.virtualapppubg.internal.z2.a.f(parcel, ComponentName.CREATOR), parcel.readStrongBinder(), parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeInt(stopped ? 1 : 0);
                    return true;
                case TRANSACTION_setServiceForeground /* 26 */:
                    setServiceForeground((ComponentName) com.virtualapppubg.internal.z2.a.f(parcel, ComponentName.CREATOR), parcel.readStrongBinder(), parcel.readInt(), (Notification) com.virtualapppubg.internal.z2.a.f(parcel, Notification.CREATOR), parcel.readInt() != 0);
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_bindService /* 27 */:
                    iResult = bindService(parcel.readStrongBinder(), parcel.readStrongBinder(), (Intent) com.virtualapppubg.internal.z2.a.f(parcel, Intent.CREATOR), parcel.readString(), IServiceConnection.Stub.asInterface(parcel.readStrongBinder()), parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeInt(iResult);
                    return true;
                case TRANSACTION_unbindService /* 28 */:
                    boolean unbound = unbindService(IServiceConnection.Stub.asInterface(parcel.readStrongBinder()));
                    parcel2.writeNoException();
                    parcel2.writeInt(unbound ? 1 : 0);
                    return true;
                case TRANSACTION_unbindFinished /* 29 */:
                    unbindFinished(parcel.readStrongBinder(), (Intent) com.virtualapppubg.internal.z2.a.f(parcel, Intent.CREATOR), parcel.readInt() != 0);
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_serviceDoneExecuting /* 30 */:
                    serviceDoneExecuting(parcel.readStrongBinder(), parcel.readInt(), parcel.readInt(), parcel.readInt());
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_peekService /* 31 */:
                    IBinder iBinderPeekService = peekService((Intent) com.virtualapppubg.internal.z2.a.f(parcel, Intent.CREATOR), parcel.readString());
                    parcel2.writeNoException();
                    parcel2.writeStrongBinder(iBinderPeekService);
                    return true;
                case TRANSACTION_publishService /* 32 */:
                    publishService(parcel.readStrongBinder(), (Intent) com.virtualapppubg.internal.z2.a.f(parcel, Intent.CREATOR), parcel.readStrongBinder());
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_getServices /* 33 */:
                    parcelableRedirectTargetActivity = getServices(parcel.readInt(), parcel.readInt());
                    parcel2.writeNoException();
                    com.virtualapppubg.internal.z2.a.i1(parcel2, parcelableRedirectTargetActivity, Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
                    return true;
                case TRANSACTION_publishContentProviders /* 34 */:
                    publishContentProviders(parcel.createTypedArrayList(android.app.IActivityManager.ContentProviderHolder.CREATOR));
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_getContentProvider /* 35 */:
                    parcelableRedirectTargetActivity = getContentProvider(parcel.readString());
                    parcel2.writeNoException();
                    com.virtualapppubg.internal.z2.a.i1(parcel2, parcelableRedirectTargetActivity, Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
                    return true;
                case TRANSACTION_ensureAppBound /* 36 */:
                    ensureAppBound(parcel.readString(), (ApplicationInfo) com.virtualapppubg.internal.z2.a.f(parcel, ApplicationInfo.CREATOR));
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_setLastPendingCaller /* 37 */:
                    setLastPendingCaller(parcel.readString());
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_getTaskIdForPackage /* 38 */:
                    int taskIdForPackage = getTaskIdForPackage(parcel.readString(), parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeInt(taskIdForPackage);
                    return true;
                default:
                    return super.onTransact(i, parcel, parcel2, i2);
            }
        }
    }

    void appDoneExecuting() throws RemoteException;

    void attachClient(IBinder iBinder) throws RemoteException;

    int bindService(IBinder iBinder, IBinder iBinder2, Intent intent, String str, IServiceConnection iServiceConnection, int i) throws RemoteException;

    void dump() throws RemoteException;

    void ensureAppBound(String str, ApplicationInfo applicationInfo) throws RemoteException;

    ActivityInfo getActivityInfo(IBinder iBinder) throws RemoteException;

    String getAppProcessName(int i) throws RemoteException;

    ActivityInfo getCallingActivity(IBinder iBinder) throws RemoteException;

    android.app.IActivityManager.ContentProviderHolder getContentProvider(String str) throws RemoteException;

    String getInitialPackage(int i) throws RemoteException;

    String getPackageForToken(IBinder iBinder) throws RemoteException;

    List<String> getProcessPkgList(int i) throws RemoteException;

    VParceledListSlice getServices(int i, int i2) throws RemoteException;

    int getTaskIdForPackage(String str, int i) throws RemoteException;

    AppTaskInfo getTaskInfo(int i) throws RemoteException;

    void handleApplicationCrash() throws RemoteException;

    boolean isAppPid(int i) throws RemoteException;

    boolean isAppProcess(String str) throws RemoteException;

    void killAllApps() throws RemoteException;

    void killAppByPkg(String str) throws RemoteException;

    void killApplicationProcess(String str, int i) throws RemoteException;

    void onActivityCreated(IBinder iBinder, ActivityInfo activityInfo, ActivityInfo activityInfo2, int i) throws RemoteException;

    void onActivityDestroyed(IBinder iBinder) throws RemoteException;

    void onActivityResumed(IBinder iBinder) throws RemoteException;

    IBinder peekService(Intent intent, String str) throws RemoteException;

    void publishContentProviders(List<android.app.IActivityManager.ContentProviderHolder> list) throws RemoteException;

    void publishService(IBinder iBinder, Intent intent, IBinder iBinder2) throws RemoteException;

    VActRedirectResult redirectTargetActivity(VRedirectActRequest vRedirectActRequest) throws RemoteException;

    void registerProcessObserver(IProcessObserver iProcessObserver) throws RemoteException;

    void serviceDoneExecuting(IBinder iBinder, int i, int i2, int i3) throws RemoteException;

    void setLastPendingCaller(String str) throws RemoteException;

    void setServiceForeground(ComponentName componentName, IBinder iBinder, int i, Notification notification, boolean z) throws RemoteException;

    ComponentName startService(IBinder iBinder, Intent intent, String str) throws RemoteException;

    int stopService(IBinder iBinder, Intent intent, String str) throws RemoteException;

    boolean stopServiceToken(ComponentName componentName, IBinder iBinder, int i) throws RemoteException;

    void unbindFinished(IBinder iBinder, Intent intent, boolean z) throws RemoteException;

    boolean unbindService(IServiceConnection iServiceConnection) throws RemoteException;

    void unregisterProcessObserver(IProcessObserver iProcessObserver) throws RemoteException;
}
