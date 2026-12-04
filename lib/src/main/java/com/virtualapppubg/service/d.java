package com.virtualapppubg.service;

import android.content.ComponentName;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PermissionGroupInfo;
import android.content.pm.PermissionInfo;
import android.content.pm.ProviderInfo;
import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;
import com.virtualapppubg.helper.proto.ReceiverInfo;
import com.virtualapppubg.helper.proto.VParceledListSlice;
import java.util.List;

public final class d implements IPackageManager {
    public IBinder a;

    @Override // com.virtualapppubg.service.IPackageManager
    public final boolean activitySupportsIntent(ComponentName componentName, Intent intent, String str) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IPackageManager.DESCRIPTOR);
            com.virtualapppubg.internal.z2.a.k1(parcelObtain, componentName, 0);
            com.virtualapppubg.internal.z2.a.k1(parcelObtain, intent, 0);
            parcelObtain.writeString(str);
            this.a.transact(4, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return parcelObtain2.readInt() != 0;
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // android.os.IInterface
    public final IBinder asBinder() {
        return this.a;
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public final int checkPermission(String str, String str2) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IPackageManager.DESCRIPTOR);
            parcelObtain.writeString(str);
            parcelObtain.writeString(str2);
            this.a.transact(1, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return parcelObtain2.readInt();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public final ActivityInfo getActivityInfo(ComponentName componentName, int i) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IPackageManager.DESCRIPTOR);
            com.virtualapppubg.internal.z2.a.k1(parcelObtain, componentName, 0);
            parcelObtain.writeInt(i);
            this.a.transact(3, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return (ActivityInfo) com.virtualapppubg.internal.z2.a.g(parcelObtain2, ActivityInfo.CREATOR);
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public final List getAllPermissionGroups(int i) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IPackageManager.DESCRIPTOR);
            parcelObtain.writeInt(i);
            this.a.transact(19, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return parcelObtain2.createTypedArrayList(PermissionGroupInfo.CREATOR);
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public final ApplicationInfo getApplicationInfo(String str, int i) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IPackageManager.DESCRIPTOR);
            parcelObtain.writeString(str);
            parcelObtain.writeInt(i);
            this.a.transact(21, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return (ApplicationInfo) com.virtualapppubg.internal.z2.a.g(parcelObtain2, ApplicationInfo.CREATOR);
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public final VParceledListSlice getInstalledApplications(int i) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IPackageManager.DESCRIPTOR);
            parcelObtain.writeInt(i);
            this.a.transact(15, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return (VParceledListSlice) com.virtualapppubg.internal.z2.a.g(parcelObtain2, VParceledListSlice.CREATOR);
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public final VParceledListSlice getInstalledPackages(int i) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IPackageManager.DESCRIPTOR);
            parcelObtain.writeInt(i);
            this.a.transact(14, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return (VParceledListSlice) com.virtualapppubg.internal.z2.a.g(parcelObtain2, VParceledListSlice.CREATOR);
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public final PackageInfo getPackageInfo(String str, int i) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IPackageManager.DESCRIPTOR);
            parcelObtain.writeString(str);
            parcelObtain.writeInt(i);
            this.a.transact(2, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return (PackageInfo) com.virtualapppubg.internal.z2.a.g(parcelObtain2, PackageInfo.CREATOR);
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public final PermissionGroupInfo getPermissionGroupInfo(String str, int i) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IPackageManager.DESCRIPTOR);
            parcelObtain.writeString(str);
            parcelObtain.writeInt(i);
            this.a.transact(18, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return (PermissionGroupInfo) com.virtualapppubg.internal.z2.a.g(parcelObtain2, PermissionGroupInfo.CREATOR);
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public final PermissionInfo getPermissionInfo(String str, int i) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IPackageManager.DESCRIPTOR);
            parcelObtain.writeString(str);
            parcelObtain.writeInt(i);
            this.a.transact(16, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return (PermissionInfo) com.virtualapppubg.internal.z2.a.g(parcelObtain2, PermissionInfo.CREATOR);
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public final ProviderInfo getProviderInfo(ComponentName componentName, int i) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IPackageManager.DESCRIPTOR);
            com.virtualapppubg.internal.z2.a.k1(parcelObtain, componentName, 0);
            parcelObtain.writeInt(i);
            this.a.transact(7, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return (ProviderInfo) com.virtualapppubg.internal.z2.a.g(parcelObtain2, ProviderInfo.CREATOR);
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public final ActivityInfo getReceiverInfo(ComponentName componentName, int i) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IPackageManager.DESCRIPTOR);
            com.virtualapppubg.internal.z2.a.k1(parcelObtain, componentName, 0);
            parcelObtain.writeInt(i);
            this.a.transact(5, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return (ActivityInfo) com.virtualapppubg.internal.z2.a.g(parcelObtain2, ActivityInfo.CREATOR);
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public final List getReceiverIntentFilter(ActivityInfo activityInfo) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IPackageManager.DESCRIPTOR);
            com.virtualapppubg.internal.z2.a.k1(parcelObtain, activityInfo, 0);
            this.a.transact(25, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return parcelObtain2.createTypedArrayList(IntentFilter.CREATOR);
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public final ServiceInfo getServiceInfo(ComponentName componentName, int i) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IPackageManager.DESCRIPTOR);
            com.virtualapppubg.internal.z2.a.k1(parcelObtain, componentName, 0);
            parcelObtain.writeInt(i);
            this.a.transact(6, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return (ServiceInfo) com.virtualapppubg.internal.z2.a.g(parcelObtain2, ServiceInfo.CREATOR);
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public final VParceledListSlice queryContentProviders(String str, int i) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IPackageManager.DESCRIPTOR);
            parcelObtain.writeString(str);
            parcelObtain.writeInt(i);
            this.a.transact(22, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return (VParceledListSlice) com.virtualapppubg.internal.z2.a.g(parcelObtain2, VParceledListSlice.CREATOR);
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public final List queryIntentActivities(Intent intent, String str, int i) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IPackageManager.DESCRIPTOR);
            com.virtualapppubg.internal.z2.a.k1(parcelObtain, intent, 0);
            parcelObtain.writeString(str);
            parcelObtain.writeInt(i);
            this.a.transact(9, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return parcelObtain2.createTypedArrayList(ResolveInfo.CREATOR);
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public final List queryIntentContentProviders(Intent intent, String str, int i) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IPackageManager.DESCRIPTOR);
            com.virtualapppubg.internal.z2.a.k1(parcelObtain, intent, 0);
            parcelObtain.writeString(str);
            parcelObtain.writeInt(i);
            this.a.transact(13, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return parcelObtain2.createTypedArrayList(ResolveInfo.CREATOR);
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public final List queryIntentReceivers(Intent intent, String str, int i) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IPackageManager.DESCRIPTOR);
            com.virtualapppubg.internal.z2.a.k1(parcelObtain, intent, 0);
            parcelObtain.writeString(str);
            parcelObtain.writeInt(i);
            this.a.transact(10, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return parcelObtain2.createTypedArrayList(ResolveInfo.CREATOR);
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public final List queryIntentServices(Intent intent, String str, int i) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IPackageManager.DESCRIPTOR);
            com.virtualapppubg.internal.z2.a.k1(parcelObtain, intent, 0);
            parcelObtain.writeString(str);
            parcelObtain.writeInt(i);
            this.a.transact(12, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return parcelObtain2.createTypedArrayList(ResolveInfo.CREATOR);
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public final List queryPermissionsByGroup(String str, int i) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IPackageManager.DESCRIPTOR);
            parcelObtain.writeString(str);
            parcelObtain.writeInt(i);
            this.a.transact(17, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return parcelObtain2.createTypedArrayList(PermissionInfo.CREATOR);
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public final List queryReceivers(String str, int i) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IPackageManager.DESCRIPTOR);
            parcelObtain.writeString(str);
            parcelObtain.writeInt(i);
            this.a.transact(23, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return parcelObtain2.createTypedArrayList(ReceiverInfo.CREATOR);
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public final List querySharedPackages(String str) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IPackageManager.DESCRIPTOR);
            parcelObtain.writeString(str);
            this.a.transact(24, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return parcelObtain2.createStringArrayList();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public final ProviderInfo resolveContentProvider(String str, int i) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IPackageManager.DESCRIPTOR);
            parcelObtain.writeString(str);
            parcelObtain.writeInt(i);
            this.a.transact(20, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return (ProviderInfo) com.virtualapppubg.internal.z2.a.g(parcelObtain2, ProviderInfo.CREATOR);
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public final ResolveInfo resolveIntent(Intent intent, String str, int i) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IPackageManager.DESCRIPTOR);
            com.virtualapppubg.internal.z2.a.k1(parcelObtain, intent, 0);
            parcelObtain.writeString(str);
            parcelObtain.writeInt(i);
            this.a.transact(8, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return (ResolveInfo) com.virtualapppubg.internal.z2.a.g(parcelObtain2, ResolveInfo.CREATOR);
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IPackageManager
    public final ResolveInfo resolveService(Intent intent, String str, int i) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IPackageManager.DESCRIPTOR);
            com.virtualapppubg.internal.z2.a.k1(parcelObtain, intent, 0);
            parcelObtain.writeString(str);
            parcelObtain.writeInt(i);
            this.a.transact(11, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return (ResolveInfo) com.virtualapppubg.internal.z2.a.g(parcelObtain2, ResolveInfo.CREATOR);
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }
}
