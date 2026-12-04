package com.virtualapppubg.service;

import android.accounts.Account;
import android.accounts.AuthenticatorDescription;
import android.accounts.IAccountManagerResponse;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;

public final class a implements IAccountManager {
    public IBinder a;

    @Override // com.virtualapppubg.service.IAccountManager
    public final boolean addAccount(Account account, String str, Bundle bundle) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IAccountManager.DESCRIPTOR);
            com.virtualapppubg.internal.z2.a.i(parcelObtain, account);
            parcelObtain.writeString(str);
            com.virtualapppubg.internal.z2.a.i(parcelObtain, bundle);
            this.a.transact(7, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return parcelObtain2.readInt() != 0;
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IAccountManager
    public final void addAcount(IAccountManagerResponse iAccountManagerResponse, String str, String str2, String[] strArr, boolean z, Bundle bundle) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IAccountManager.DESCRIPTOR);
            parcelObtain.writeStrongInterface(iAccountManagerResponse);
            parcelObtain.writeString(str);
            parcelObtain.writeString(str2);
            parcelObtain.writeStringArray(strArr);
            parcelObtain.writeInt(z ? 1 : 0);
            com.virtualapppubg.internal.z2.a.i(parcelObtain, bundle);
            this.a.transact(16, parcelObtain, parcelObtain2, 0);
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

    @Override // com.virtualapppubg.service.IAccountManager
    public final void clearPassword(Account account) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IAccountManager.DESCRIPTOR);
            com.virtualapppubg.internal.z2.a.i(parcelObtain, account);
            this.a.transact(13, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IAccountManager
    public final void confirmCredentials(IAccountManagerResponse iAccountManagerResponse, Account account, Bundle bundle, boolean z) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IAccountManager.DESCRIPTOR);
            parcelObtain.writeStrongInterface(iAccountManagerResponse);
            com.virtualapppubg.internal.z2.a.i(parcelObtain, account);
            com.virtualapppubg.internal.z2.a.i(parcelObtain, bundle);
            parcelObtain.writeInt(z ? 1 : 0);
            this.a.transact(19, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IAccountManager
    public final void editProperties(IAccountManagerResponse iAccountManagerResponse, String str, boolean z) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IAccountManager.DESCRIPTOR);
            parcelObtain.writeStrongInterface(iAccountManagerResponse);
            parcelObtain.writeString(str);
            parcelObtain.writeInt(z ? 1 : 0);
            this.a.transact(18, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IAccountManager
    public final Account[] getAccounts(String str) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IAccountManager.DESCRIPTOR);
            parcelObtain.writeString(str);
            this.a.transact(4, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return (Account[]) parcelObtain2.createTypedArray(Account.CREATOR);
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IAccountManager
    public final void getAccountsByFeatures(IAccountManagerResponse iAccountManagerResponse, String str, String[] strArr) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IAccountManager.DESCRIPTOR);
            parcelObtain.writeStrongInterface(iAccountManagerResponse);
            parcelObtain.writeString(str);
            parcelObtain.writeStringArray(strArr);
            this.a.transact(6, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IAccountManager
    public final void getAuthToken(IAccountManagerResponse iAccountManagerResponse, Account account, String str, boolean z, boolean z2, Bundle bundle) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IAccountManager.DESCRIPTOR);
            parcelObtain.writeStrongInterface(iAccountManagerResponse);
            com.virtualapppubg.internal.z2.a.i(parcelObtain, account);
            parcelObtain.writeString(str);
            parcelObtain.writeInt(z ? 1 : 0);
            parcelObtain.writeInt(z2 ? 1 : 0);
            com.virtualapppubg.internal.z2.a.i(parcelObtain, bundle);
            this.a.transact(15, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IAccountManager
    public final void getAuthTokenLabel(IAccountManagerResponse iAccountManagerResponse, String str, String str2) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IAccountManager.DESCRIPTOR);
            parcelObtain.writeStrongInterface(iAccountManagerResponse);
            parcelObtain.writeString(str);
            parcelObtain.writeString(str2);
            this.a.transact(20, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IAccountManager
    public final AuthenticatorDescription[] getAuthenticatorTypes() throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IAccountManager.DESCRIPTOR);
            this.a.transact(3, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return (AuthenticatorDescription[]) parcelObtain2.createTypedArray(AuthenticatorDescription.CREATOR);
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IAccountManager
    public final String getPassword(Account account) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IAccountManager.DESCRIPTOR);
            com.virtualapppubg.internal.z2.a.i(parcelObtain, account);
            this.a.transact(1, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return parcelObtain2.readString();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IAccountManager
    public final String getUserData(Account account, String str) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IAccountManager.DESCRIPTOR);
            com.virtualapppubg.internal.z2.a.i(parcelObtain, account);
            parcelObtain.writeString(str);
            this.a.transact(2, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return parcelObtain2.readString();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IAccountManager
    public final void hasFeatures(IAccountManagerResponse iAccountManagerResponse, Account account, String[] strArr) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IAccountManager.DESCRIPTOR);
            parcelObtain.writeStrongInterface(iAccountManagerResponse);
            com.virtualapppubg.internal.z2.a.i(parcelObtain, account);
            parcelObtain.writeStringArray(strArr);
            this.a.transact(5, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IAccountManager
    public final void invalidateAuthToken(String str, String str2) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IAccountManager.DESCRIPTOR);
            parcelObtain.writeString(str);
            parcelObtain.writeString(str2);
            this.a.transact(9, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IAccountManager
    public final String peekAuthToken(Account account, String str) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IAccountManager.DESCRIPTOR);
            com.virtualapppubg.internal.z2.a.i(parcelObtain, account);
            parcelObtain.writeString(str);
            this.a.transact(10, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
            return parcelObtain2.readString();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IAccountManager
    public final void removeAccount(IAccountManagerResponse iAccountManagerResponse, Account account) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IAccountManager.DESCRIPTOR);
            parcelObtain.writeStrongInterface(iAccountManagerResponse);
            com.virtualapppubg.internal.z2.a.i(parcelObtain, account);
            this.a.transact(8, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IAccountManager
    public final void setAuthToken(Account account, String str, String str2) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IAccountManager.DESCRIPTOR);
            com.virtualapppubg.internal.z2.a.i(parcelObtain, account);
            parcelObtain.writeString(str);
            parcelObtain.writeString(str2);
            this.a.transact(11, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IAccountManager
    public final void setPassword(Account account, String str) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IAccountManager.DESCRIPTOR);
            com.virtualapppubg.internal.z2.a.i(parcelObtain, account);
            parcelObtain.writeString(str);
            this.a.transact(12, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IAccountManager
    public final void setUserData(Account account, String str, String str2) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IAccountManager.DESCRIPTOR);
            com.virtualapppubg.internal.z2.a.i(parcelObtain, account);
            parcelObtain.writeString(str);
            parcelObtain.writeString(str2);
            this.a.transact(14, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }

    @Override // com.virtualapppubg.service.IAccountManager
    public final void updateCredentials(IAccountManagerResponse iAccountManagerResponse, Account account, String str, boolean z, Bundle bundle) throws RemoteException {
        Parcel parcelObtain = Parcel.obtain();
        Parcel parcelObtain2 = Parcel.obtain();
        try {
            parcelObtain.writeInterfaceToken(IAccountManager.DESCRIPTOR);
            parcelObtain.writeStrongInterface(iAccountManagerResponse);
            com.virtualapppubg.internal.z2.a.i(parcelObtain, account);
            parcelObtain.writeString(str);
            parcelObtain.writeInt(z ? 1 : 0);
            com.virtualapppubg.internal.z2.a.i(parcelObtain, bundle);
            this.a.transact(17, parcelObtain, parcelObtain2, 0);
            parcelObtain2.readException();
        } finally {
            parcelObtain2.recycle();
            parcelObtain.recycle();
        }
    }
}
