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
import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import android.os.Parcelable;
import com.virtualapppubg.helper.proto.ReceiverInfo;
import com.virtualapppubg.helper.proto.VParceledListSlice;
import java.util.List;

public interface IPackageManager extends IInterface {
    public static final String DESCRIPTOR = "com.virtualapppubg.service.IPackageManager";

    public static abstract class Stub extends Binder implements IPackageManager {
        static final int TRANSACTION_activitySupportsIntent = 4;
        static final int TRANSACTION_checkPermission = 1;
        static final int TRANSACTION_getActivityInfo = 3;
        static final int TRANSACTION_getAllPermissionGroups = 19;
        static final int TRANSACTION_getApplicationInfo = 21;
        static final int TRANSACTION_getInstalledApplications = 15;
        static final int TRANSACTION_getInstalledPackages = 14;
        static final int TRANSACTION_getPackageInfo = 2;
        static final int TRANSACTION_getPermissionGroupInfo = 18;
        static final int TRANSACTION_getPermissionInfo = 16;
        static final int TRANSACTION_getProviderInfo = 7;
        static final int TRANSACTION_getReceiverInfo = 5;
        static final int TRANSACTION_getReceiverIntentFilter = 25;
        static final int TRANSACTION_getServiceInfo = 6;
        static final int TRANSACTION_queryContentProviders = 22;
        static final int TRANSACTION_queryIntentActivities = 9;
        static final int TRANSACTION_queryIntentContentProviders = 13;
        static final int TRANSACTION_queryIntentReceivers = 10;
        static final int TRANSACTION_queryIntentServices = 12;
        static final int TRANSACTION_queryPermissionsByGroup = 17;
        static final int TRANSACTION_queryReceivers = 23;
        static final int TRANSACTION_querySharedPackages = 24;
        static final int TRANSACTION_resolveContentProvider = 20;
        static final int TRANSACTION_resolveIntent = 8;
        static final int TRANSACTION_resolveService = 11;

        public Stub() {
            attachInterface(this, IPackageManager.DESCRIPTOR);
        }

        public static IPackageManager asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface(IPackageManager.DESCRIPTOR);
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof IPackageManager)) {
                return (IPackageManager) iInterfaceQueryLocalInterface;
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
            Parcelable packageInfo;
            int iCheckPermission;
            List listQueryIntentActivities;
            List listQueryReceivers;
            if (i >= IBinder.FIRST_CALL_TRANSACTION && i <= IBinder.LAST_CALL_TRANSACTION) {
                parcel.enforceInterface(IPackageManager.DESCRIPTOR);
            }
            if (i == IBinder.INTERFACE_TRANSACTION) {
                parcel2.writeString(IPackageManager.DESCRIPTOR);
                return true;
            }
            switch (i) {
                case TRANSACTION_checkPermission /* 1 */:
                    iCheckPermission = checkPermission(parcel.readString(), parcel.readString());
                    parcel2.writeNoException();
                    parcel2.writeInt(iCheckPermission);
                    return true;
                case TRANSACTION_getPackageInfo /* 2 */:
                    packageInfo = getPackageInfo(parcel.readString(), parcel.readInt());
                    parcel2.writeNoException();
                    com.virtualapppubg.internal.z2.a.k1(parcel2, packageInfo, Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
                    return true;
                case TRANSACTION_getActivityInfo /* 3 */:
                    packageInfo = getActivityInfo((ComponentName) com.virtualapppubg.internal.z2.a.g(parcel, ComponentName.CREATOR), parcel.readInt());
                    parcel2.writeNoException();
                    com.virtualapppubg.internal.z2.a.k1(parcel2, packageInfo, Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
                    return true;
                case TRANSACTION_activitySupportsIntent /* 4 */:
                    boolean supports = activitySupportsIntent((ComponentName) com.virtualapppubg.internal.z2.a.g(parcel, ComponentName.CREATOR), (Intent) com.virtualapppubg.internal.z2.a.g(parcel, Intent.CREATOR), parcel.readString());
                    parcel2.writeNoException();
                    parcel2.writeInt(supports ? 1 : 0);
                    return true;
                case TRANSACTION_getReceiverInfo /* 5 */:
                    packageInfo = getReceiverInfo((ComponentName) com.virtualapppubg.internal.z2.a.g(parcel, ComponentName.CREATOR), parcel.readInt());
                    parcel2.writeNoException();
                    com.virtualapppubg.internal.z2.a.k1(parcel2, packageInfo, Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
                    return true;
                case TRANSACTION_getServiceInfo /* 6 */:
                    packageInfo = getServiceInfo((ComponentName) com.virtualapppubg.internal.z2.a.g(parcel, ComponentName.CREATOR), parcel.readInt());
                    parcel2.writeNoException();
                    com.virtualapppubg.internal.z2.a.k1(parcel2, packageInfo, Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
                    return true;
                case TRANSACTION_getProviderInfo /* 7 */:
                    packageInfo = getProviderInfo((ComponentName) com.virtualapppubg.internal.z2.a.g(parcel, ComponentName.CREATOR), parcel.readInt());
                    parcel2.writeNoException();
                    com.virtualapppubg.internal.z2.a.k1(parcel2, packageInfo, Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
                    return true;
                case TRANSACTION_resolveIntent /* 8 */:
                    packageInfo = resolveIntent((Intent) com.virtualapppubg.internal.z2.a.g(parcel, Intent.CREATOR), parcel.readString(), parcel.readInt());
                    parcel2.writeNoException();
                    com.virtualapppubg.internal.z2.a.k1(parcel2, packageInfo, Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
                    return true;
                case TRANSACTION_queryIntentActivities /* 9 */:
                    listQueryIntentActivities = queryIntentActivities((Intent) com.virtualapppubg.internal.z2.a.g(parcel, Intent.CREATOR), parcel.readString(), parcel.readInt());
                    parcel2.writeNoException();
                    com.virtualapppubg.internal.z2.a.j(parcel2, listQueryIntentActivities);
                    return true;
                case TRANSACTION_queryIntentReceivers /* 10 */:
                    listQueryIntentActivities = queryIntentReceivers((Intent) com.virtualapppubg.internal.z2.a.g(parcel, Intent.CREATOR), parcel.readString(), parcel.readInt());
                    parcel2.writeNoException();
                    com.virtualapppubg.internal.z2.a.j(parcel2, listQueryIntentActivities);
                    return true;
                case TRANSACTION_resolveService /* 11 */:
                    packageInfo = resolveService((Intent) com.virtualapppubg.internal.z2.a.g(parcel, Intent.CREATOR), parcel.readString(), parcel.readInt());
                    parcel2.writeNoException();
                    com.virtualapppubg.internal.z2.a.k1(parcel2, packageInfo, Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
                    return true;
                case TRANSACTION_queryIntentServices /* 12 */:
                    listQueryIntentActivities = queryIntentServices((Intent) com.virtualapppubg.internal.z2.a.g(parcel, Intent.CREATOR), parcel.readString(), parcel.readInt());
                    parcel2.writeNoException();
                    com.virtualapppubg.internal.z2.a.j(parcel2, listQueryIntentActivities);
                    return true;
                case TRANSACTION_queryIntentContentProviders /* 13 */:
                    listQueryIntentActivities = queryIntentContentProviders((Intent) com.virtualapppubg.internal.z2.a.g(parcel, Intent.CREATOR), parcel.readString(), parcel.readInt());
                    parcel2.writeNoException();
                    com.virtualapppubg.internal.z2.a.j(parcel2, listQueryIntentActivities);
                    return true;
                case TRANSACTION_getInstalledPackages /* 14 */:
                    packageInfo = getInstalledPackages(parcel.readInt());
                    parcel2.writeNoException();
                    com.virtualapppubg.internal.z2.a.k1(parcel2, packageInfo, Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
                    return true;
                case TRANSACTION_getInstalledApplications /* 15 */:
                    packageInfo = getInstalledApplications(parcel.readInt());
                    parcel2.writeNoException();
                    com.virtualapppubg.internal.z2.a.k1(parcel2, packageInfo, Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
                    return true;
                case TRANSACTION_getPermissionInfo /* 16 */:
                    packageInfo = getPermissionInfo(parcel.readString(), parcel.readInt());
                    parcel2.writeNoException();
                    com.virtualapppubg.internal.z2.a.k1(parcel2, packageInfo, Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
                    return true;
                case TRANSACTION_queryPermissionsByGroup /* 17 */:
                    listQueryIntentActivities = queryPermissionsByGroup(parcel.readString(), parcel.readInt());
                    parcel2.writeNoException();
                    com.virtualapppubg.internal.z2.a.j(parcel2, listQueryIntentActivities);
                    return true;
                case TRANSACTION_getPermissionGroupInfo /* 18 */:
                    packageInfo = getPermissionGroupInfo(parcel.readString(), parcel.readInt());
                    parcel2.writeNoException();
                    com.virtualapppubg.internal.z2.a.k1(parcel2, packageInfo, Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
                    return true;
                case TRANSACTION_getAllPermissionGroups /* 19 */:
                    listQueryIntentActivities = getAllPermissionGroups(parcel.readInt());
                    parcel2.writeNoException();
                    com.virtualapppubg.internal.z2.a.j(parcel2, listQueryIntentActivities);
                    return true;
                case TRANSACTION_resolveContentProvider /* 20 */:
                    packageInfo = resolveContentProvider(parcel.readString(), parcel.readInt());
                    parcel2.writeNoException();
                    com.virtualapppubg.internal.z2.a.k1(parcel2, packageInfo, Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
                    return true;
                case TRANSACTION_getApplicationInfo /* 21 */:
                    packageInfo = getApplicationInfo(parcel.readString(), parcel.readInt());
                    parcel2.writeNoException();
                    com.virtualapppubg.internal.z2.a.k1(parcel2, packageInfo, Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
                    return true;
                case TRANSACTION_queryContentProviders /* 22 */:
                    packageInfo = queryContentProviders(parcel.readString(), parcel.readInt());
                    parcel2.writeNoException();
                    com.virtualapppubg.internal.z2.a.k1(parcel2, packageInfo, Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
                    return true;
                case TRANSACTION_queryReceivers /* 23 */:
                    listQueryReceivers = queryReceivers(parcel.readString(), parcel.readInt());
                    parcel2.writeNoException();
                    com.virtualapppubg.internal.z2.a.j(parcel2, listQueryReceivers);
                    return true;
                case TRANSACTION_querySharedPackages /* 24 */:
                    List<String> listQuerySharedPackages = querySharedPackages(parcel.readString());
                    parcel2.writeNoException();
                    parcel2.writeStringList(listQuerySharedPackages);
                    return true;
                case TRANSACTION_getReceiverIntentFilter /* 25 */:
                    listQueryReceivers = getReceiverIntentFilter((ActivityInfo) com.virtualapppubg.internal.z2.a.g(parcel, ActivityInfo.CREATOR));
                    parcel2.writeNoException();
                    com.virtualapppubg.internal.z2.a.j(parcel2, listQueryReceivers);
                    return true;
                default:
                    return super.onTransact(i, parcel, parcel2, i2);
            }
        }
    }

    boolean activitySupportsIntent(ComponentName componentName, Intent intent, String str) throws RemoteException;

    int checkPermission(String str, String str2) throws RemoteException;

    ActivityInfo getActivityInfo(ComponentName componentName, int i) throws RemoteException;

    List<PermissionGroupInfo> getAllPermissionGroups(int i) throws RemoteException;

    ApplicationInfo getApplicationInfo(String str, int i) throws RemoteException;

    VParceledListSlice getInstalledApplications(int i) throws RemoteException;

    VParceledListSlice getInstalledPackages(int i) throws RemoteException;

    PackageInfo getPackageInfo(String str, int i) throws RemoteException;

    PermissionGroupInfo getPermissionGroupInfo(String str, int i) throws RemoteException;

    PermissionInfo getPermissionInfo(String str, int i) throws RemoteException;

    ProviderInfo getProviderInfo(ComponentName componentName, int i) throws RemoteException;

    ActivityInfo getReceiverInfo(ComponentName componentName, int i) throws RemoteException;

    List<IntentFilter> getReceiverIntentFilter(ActivityInfo activityInfo) throws RemoteException;

    ServiceInfo getServiceInfo(ComponentName componentName, int i) throws RemoteException;

    VParceledListSlice queryContentProviders(String str, int i) throws RemoteException;

    List<ResolveInfo> queryIntentActivities(Intent intent, String str, int i) throws RemoteException;

    List<ResolveInfo> queryIntentContentProviders(Intent intent, String str, int i) throws RemoteException;

    List<ResolveInfo> queryIntentReceivers(Intent intent, String str, int i) throws RemoteException;

    List<ResolveInfo> queryIntentServices(Intent intent, String str, int i) throws RemoteException;

    List<PermissionInfo> queryPermissionsByGroup(String str, int i) throws RemoteException;

    List<ReceiverInfo> queryReceivers(String str, int i) throws RemoteException;

    List<String> querySharedPackages(String str) throws RemoteException;

    ProviderInfo resolveContentProvider(String str, int i) throws RemoteException;

    ResolveInfo resolveIntent(Intent intent, String str, int i) throws RemoteException;

    ResolveInfo resolveService(Intent intent, String str, int i) throws RemoteException;
}
