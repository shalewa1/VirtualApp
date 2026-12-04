package com.virtualapppubg.service;

import android.app.IServiceConnection;
import android.app.Notification;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;
import android.os.Parcelable;
import com.virtualapppubg.helper.proto.AppTaskInfo;
import com.virtualapppubg.helper.proto.VActRedirectResult;
import com.virtualapppubg.helper.proto.VParceledListSlice;
import com.virtualapppubg.helper.proto.VRedirectActRequest;
import com.virtualapppubg.service.interfaces.IProcessObserver;
import java.util.List;

public final class b implements IActivityManager {
    public IBinder a;

    @Override // com.virtualapppubg.service.IActivityManager
    public final void appDoneExecuting() throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IActivityManager.DESCRIPTOR);
            this.a.transact(14, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // android.os.IInterface
    public final IBinder asBinder() {
        return this.a;
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public final void attachClient(IBinder iBinder) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IActivityManager.DESCRIPTOR);
            parcelObtain.writeStrongBinder(iBinder);
            this.a.transact(1, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public final int bindService(IBinder iBinder, IBinder iBinder2, Intent intent, String str, IServiceConnection iServiceConnection, int i) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IActivityManager.DESCRIPTOR);
            parcelObtain.writeStrongBinder(iBinder);
            parcelObtain.writeStrongBinder(iBinder2);
            com.virtualapppubg.internal.z2.a.i1(parcelObtain, intent, 0);
            parcelObtain.writeString(str);
            parcelObtain.writeStrongInterface(iServiceConnection);
            parcelObtain.writeInt(i);
            this.a.transact(27, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return parcelObtain2.readInt();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public final void dump() throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IActivityManager.DESCRIPTOR);
            this.a.transact(9, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public final void ensureAppBound(String str, ApplicationInfo applicationInfo) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IActivityManager.DESCRIPTOR);
            parcelObtain.writeString(str);
            com.virtualapppubg.internal.z2.a.i1(parcelObtain, applicationInfo, 0);
            this.a.transact(36, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public final ActivityInfo getActivityInfo(IBinder iBinder) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IActivityManager.DESCRIPTOR);
            parcelObtain.writeStrongBinder(iBinder);
            this.a.transact(22, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return (ActivityInfo) com.virtualapppubg.internal.z2.a.f(parcelObtain2, ActivityInfo.CREATOR);
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public final String getAppProcessName(int i) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IActivityManager.DESCRIPTOR);
            parcelObtain.writeInt(i);
            this.a.transact(4, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return parcelObtain2.readString();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public final ActivityInfo getCallingActivity(IBinder iBinder) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IActivityManager.DESCRIPTOR);
            parcelObtain.writeStrongBinder(iBinder);
            this.a.transact(19, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return (ActivityInfo) com.virtualapppubg.internal.z2.a.f(parcelObtain2, ActivityInfo.CREATOR);
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public final android.app.IActivityManager.ContentProviderHolder getContentProvider(String str) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IActivityManager.DESCRIPTOR);
            parcelObtain.writeString(str);
            this.a.transact(35, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return (android.app.IActivityManager.ContentProviderHolder) com.virtualapppubg.internal.z2.a.f(parcelObtain2, android.app.IActivityManager.ContentProviderHolder.CREATOR);
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public final String getInitialPackage(int i) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IActivityManager.DESCRIPTOR);
            parcelObtain.writeInt(i);
            this.a.transact(12, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return parcelObtain2.readString();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public final String getPackageForToken(IBinder iBinder) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IActivityManager.DESCRIPTOR);
            parcelObtain.writeStrongBinder(iBinder);
            this.a.transact(21, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return parcelObtain2.readString();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public final List getProcessPkgList(int i) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IActivityManager.DESCRIPTOR);
            parcelObtain.writeInt(i);
            this.a.transact(5, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return parcelObtain2.createStringArrayList();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public final VParceledListSlice getServices(int i, int i2) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IActivityManager.DESCRIPTOR);
            parcelObtain.writeInt(i);
            parcelObtain.writeInt(i2);
            this.a.transact(33, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return (VParceledListSlice) com.virtualapppubg.internal.z2.a.f(parcelObtain2, VParceledListSlice.CREATOR);
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public final int getTaskIdForPackage(String str, int i) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IActivityManager.DESCRIPTOR);
            parcelObtain.writeString(str);
            parcelObtain.writeInt(i);
            this.a.transact(38, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return parcelObtain2.readInt();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public final AppTaskInfo getTaskInfo(int i) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IActivityManager.DESCRIPTOR);
            parcelObtain.writeInt(i);
            this.a.transact(20, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return (AppTaskInfo) com.virtualapppubg.internal.z2.a.f(parcelObtain2, AppTaskInfo.CREATOR);
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public final void handleApplicationCrash() throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IActivityManager.DESCRIPTOR);
            this.a.transact(13, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public final boolean isAppPid(int i) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IActivityManager.DESCRIPTOR);
            parcelObtain.writeInt(i);
            this.a.transact(3, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return parcelObtain2.readInt() != 0;
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public final boolean isAppProcess(String str) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IActivityManager.DESCRIPTOR);
            parcelObtain.writeString(str);
            this.a.transact(2, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return parcelObtain2.readInt() != 0;
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public final void killAllApps() throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IActivityManager.DESCRIPTOR);
            this.a.transact(6, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public final void killAppByPkg(String str) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IActivityManager.DESCRIPTOR);
            parcelObtain.writeString(str);
            this.a.transact(7, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public final void killApplicationProcess(String str, int i) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IActivityManager.DESCRIPTOR);
            parcelObtain.writeString(str);
            parcelObtain.writeInt(i);
            this.a.transact(8, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public final void onActivityCreated(IBinder iBinder, ActivityInfo activityInfo, ActivityInfo activityInfo2, int i) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IActivityManager.DESCRIPTOR);
            parcelObtain.writeStrongBinder(iBinder);
            com.virtualapppubg.internal.z2.a.i1(parcelObtain, activityInfo, 0);
            com.virtualapppubg.internal.z2.a.i1(parcelObtain, activityInfo2, 0);
            parcelObtain.writeInt(i);
            this.a.transact(16, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public final void onActivityDestroyed(IBinder iBinder) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IActivityManager.DESCRIPTOR);
            parcelObtain.writeStrongBinder(iBinder);
            this.a.transact(18, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public final void onActivityResumed(IBinder iBinder) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IActivityManager.DESCRIPTOR);
            parcelObtain.writeStrongBinder(iBinder);
            this.a.transact(17, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public final IBinder peekService(Intent intent, String str) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IActivityManager.DESCRIPTOR);
            com.virtualapppubg.internal.z2.a.i1(parcelObtain, intent, 0);
            parcelObtain.writeString(str);
            this.a.transact(31, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return parcelObtain2.readStrongBinder();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public final void publishContentProviders(List list) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IActivityManager.DESCRIPTOR);
            if (list == null) {
                parcelObtain.writeInt(-1);
            } else {
                int size = list.size();
                parcelObtain.writeInt(size);
                for (int i = 0; i < size; i++) {
                    com.virtualapppubg.internal.z2.a.i1(parcelObtain, (Parcelable) list.get(i), 0);
                }
            }
            this.a.transact(34, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public final void publishService(IBinder iBinder, Intent intent, IBinder iBinder2) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IActivityManager.DESCRIPTOR);
            parcelObtain.writeStrongBinder(iBinder);
            com.virtualapppubg.internal.z2.a.i1(parcelObtain, intent, 0);
            parcelObtain.writeStrongBinder(iBinder2);
            this.a.transact(32, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public final VActRedirectResult redirectTargetActivity(VRedirectActRequest vRedirectActRequest) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IActivityManager.DESCRIPTOR);
            com.virtualapppubg.internal.z2.a.i1(parcelObtain, vRedirectActRequest, 0);
            this.a.transact(15, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return (VActRedirectResult) com.virtualapppubg.internal.z2.a.f(parcelObtain2, VActRedirectResult.CREATOR);
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public final void registerProcessObserver(IProcessObserver iProcessObserver) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IActivityManager.DESCRIPTOR);
            parcelObtain.writeStrongInterface(iProcessObserver);
            this.a.transact(10, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public final void serviceDoneExecuting(IBinder iBinder, int i, int i2, int i3) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IActivityManager.DESCRIPTOR);
            parcelObtain.writeStrongBinder(iBinder);
            parcelObtain.writeInt(i);
            parcelObtain.writeInt(i2);
            parcelObtain.writeInt(i3);
            this.a.transact(30, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public final void setLastPendingCaller(String str) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IActivityManager.DESCRIPTOR);
            parcelObtain.writeString(str);
            this.a.transact(37, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public final void setServiceForeground(ComponentName componentName, IBinder iBinder, int i, Notification notification, boolean z) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IActivityManager.DESCRIPTOR);
            com.virtualapppubg.internal.z2.a.i1(parcelObtain, componentName, 0);
            parcelObtain.writeStrongBinder(iBinder);
            parcelObtain.writeInt(i);
            com.virtualapppubg.internal.z2.a.i1(parcelObtain, notification, 0);
            parcelObtain.writeInt(z ? 1 : 0);
            this.a.transact(26, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public final ComponentName startService(IBinder iBinder, Intent intent, String str) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IActivityManager.DESCRIPTOR);
            parcelObtain.writeStrongBinder(iBinder);
            com.virtualapppubg.internal.z2.a.i1(parcelObtain, intent, 0);
            parcelObtain.writeString(str);
            this.a.transact(23, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return (ComponentName) com.virtualapppubg.internal.z2.a.f(parcelObtain2, ComponentName.CREATOR);
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public final int stopService(IBinder iBinder, Intent intent, String str) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IActivityManager.DESCRIPTOR);
            parcelObtain.writeStrongBinder(iBinder);
            com.virtualapppubg.internal.z2.a.i1(parcelObtain, intent, 0);
            parcelObtain.writeString(str);
            this.a.transact(24, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return parcelObtain2.readInt();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public final boolean stopServiceToken(ComponentName componentName, IBinder iBinder, int i) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IActivityManager.DESCRIPTOR);
            com.virtualapppubg.internal.z2.a.i1(parcelObtain, componentName, 0);
            parcelObtain.writeStrongBinder(iBinder);
            parcelObtain.writeInt(i);
            this.a.transact(25, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return parcelObtain2.readInt() != 0;
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public final void unbindFinished(IBinder iBinder, Intent intent, boolean z) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IActivityManager.DESCRIPTOR);
            parcelObtain.writeStrongBinder(iBinder);
            com.virtualapppubg.internal.z2.a.i1(parcelObtain, intent, 0);
            parcelObtain.writeInt(z ? 1 : 0);
            this.a.transact(29, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public final boolean unbindService(IServiceConnection iServiceConnection) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IActivityManager.DESCRIPTOR);
            parcelObtain.writeStrongInterface(iServiceConnection);
            this.a.transact(28, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return parcelObtain2.readInt() != 0;
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public final void unregisterProcessObserver(IProcessObserver iProcessObserver) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IActivityManager.DESCRIPTOR);
            parcelObtain.writeStrongInterface(iProcessObserver);
            this.a.transact(11, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }
}
