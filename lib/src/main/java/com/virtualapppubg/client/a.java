package com.virtualapppubg.client;

import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.ServiceInfo;
import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;
import android.os.Parcelable;
import java.util.List;

public final class a implements IVClient {
    public IBinder a;

    @Override // android.os.IInterface
    public final IBinder asBinder() {
        return this.a;
    }

    @Override // com.virtualapppubg.client.IVClient
    public final void bindApplication(String str, ApplicationInfo applicationInfo, List list, List list2) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IVClient.DESCRIPTOR);
            parcelObtain.writeString(str);
            com.virtualapppubg.internal.z2.a.h1(parcelObtain, applicationInfo);
            parcelObtain.writeStringList(list);
            if (list2 == null) {
                parcelObtain.writeInt(-1);
            } else {
                int size = list2.size();
                parcelObtain.writeInt(size);
                for (int i = 0; i < size; i++) {
                    com.virtualapppubg.internal.z2.a.h1(parcelObtain, (Parcelable) list2.get(i));
                }
            }
            this.a.transact(3, parcelObtain, null, 1);
        } finally {
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.client.IVClient
    public final IBinder getAppThread() throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IVClient.DESCRIPTOR);
            this.a.transact(1, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return parcelObtain2.readStrongBinder();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.client.IVClient
    public final IBinder getToken() throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IVClient.DESCRIPTOR);
            this.a.transact(2, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return parcelObtain2.readStrongBinder();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.client.IVClient
    public final void scheduleBindService(IBinder iBinder, Intent intent, boolean z) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IVClient.DESCRIPTOR);
            parcelObtain.writeStrongBinder(iBinder);
            com.virtualapppubg.internal.z2.a.h1(parcelObtain, intent);
            parcelObtain.writeInt(z ? 1 : 0);
            this.a.transact(5, parcelObtain, null, 1);
        } finally {
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.client.IVClient
    public final void scheduleCreateService(IBinder iBinder, ServiceInfo serviceInfo) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IVClient.DESCRIPTOR);
            parcelObtain.writeStrongBinder(iBinder);
            com.virtualapppubg.internal.z2.a.h1(parcelObtain, serviceInfo);
            this.a.transact(4, parcelObtain, null, 1);
        } finally {
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.client.IVClient
    public final void scheduleServiceArgs(IBinder iBinder, boolean z, int i, int i2, Intent intent) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IVClient.DESCRIPTOR);
            parcelObtain.writeStrongBinder(iBinder);
            parcelObtain.writeInt(z ? 1 : 0);
            parcelObtain.writeInt(i);
            parcelObtain.writeInt(i2);
            com.virtualapppubg.internal.z2.a.h1(parcelObtain, intent);
            this.a.transact(8, parcelObtain, null, 1);
        } finally {
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.client.IVClient
    public final void scheduleStopService(IBinder iBinder) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IVClient.DESCRIPTOR);
            parcelObtain.writeStrongBinder(iBinder);
            this.a.transact(7, parcelObtain, null, 1);
        } finally {
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.client.IVClient
    public final void scheduleUnbindService(IBinder iBinder, Intent intent) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IVClient.DESCRIPTOR);
            parcelObtain.writeStrongBinder(iBinder);
            com.virtualapppubg.internal.z2.a.h1(parcelObtain, intent);
            this.a.transact(6, parcelObtain, null, 1);
        } finally {
            parcelObtain.recycle();
        }
    }
}
