package com.virtualapppubg.service;

import android.accounts.Account;
import android.accounts.AuthenticatorDescription;
import android.accounts.IAccountManagerResponse;
import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

public interface IAccountManager extends IInterface {
    public static final String DESCRIPTOR = "com.virtualapppubg.service.IAccountManager";

    public static abstract class Stub extends Binder implements IAccountManager {
        static final int TRANSACTION_addAccount = 7;
        static final int TRANSACTION_addAcount = 16;
        static final int TRANSACTION_clearPassword = 13;
        static final int TRANSACTION_confirmCredentials = 19;
        static final int TRANSACTION_editProperties = 18;
        static final int TRANSACTION_getAccounts = 4;
        static final int TRANSACTION_getAccountsByFeatures = 6;
        static final int TRANSACTION_getAuthToken = 15;
        static final int TRANSACTION_getAuthTokenLabel = 20;
        static final int TRANSACTION_getAuthenticatorTypes = 3;
        static final int TRANSACTION_getPassword = 1;
        static final int TRANSACTION_getUserData = 2;
        static final int TRANSACTION_hasFeatures = 5;
        static final int TRANSACTION_invalidateAuthToken = 9;
        static final int TRANSACTION_peekAuthToken = 10;
        static final int TRANSACTION_removeAccount = 8;
        static final int TRANSACTION_setAuthToken = 11;
        static final int TRANSACTION_setPassword = 12;
        static final int TRANSACTION_setUserData = 14;
        static final int TRANSACTION_updateCredentials = 17;

        public Stub() {
            attachInterface(this, IAccountManager.DESCRIPTOR);
        }

        public static IAccountManager asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface(IAccountManager.DESCRIPTOR);
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof IAccountManager)) {
                return (IAccountManager) iInterfaceQueryLocalInterface;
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
            String password;
            if (i >= IBinder.FIRST_CALL_TRANSACTION && i <= IBinder.LAST_CALL_TRANSACTION) {
                parcel.enforceInterface(IAccountManager.DESCRIPTOR);
            }
            if (i == IBinder.INTERFACE_TRANSACTION) {
                parcel2.writeString(IAccountManager.DESCRIPTOR);
                return true;
            }
            switch (i) {
                case TRANSACTION_getPassword /* 1 */:
                    password = getPassword((Account) com.virtualapppubg.internal.z2.a.d(parcel, Account.CREATOR));
                    parcel2.writeNoException();
                    parcel2.writeString(password);
                    return true;
                case TRANSACTION_getUserData /* 2 */:
                    password = getUserData((Account) com.virtualapppubg.internal.z2.a.d(parcel, Account.CREATOR), parcel.readString());
                    parcel2.writeNoException();
                    parcel2.writeString(password);
                    return true;
                case TRANSACTION_getAuthenticatorTypes /* 3 */:
                    AuthenticatorDescription[] authenticatorTypes = getAuthenticatorTypes();
                    parcel2.writeNoException();
                    parcel2.writeTypedArray(authenticatorTypes, TRANSACTION_getPassword);
                    return true;
                case TRANSACTION_getAccounts /* 4 */:
                    Account[] accounts = getAccounts(parcel.readString());
                    parcel2.writeNoException();
                    parcel2.writeTypedArray(accounts, TRANSACTION_getPassword);
                    return true;
                case TRANSACTION_hasFeatures /* 5 */:
                    hasFeatures(IAccountManagerResponse.Stub.asInterface(parcel.readStrongBinder()), (Account) com.virtualapppubg.internal.z2.a.d(parcel, Account.CREATOR), parcel.createStringArray());
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_getAccountsByFeatures /* 6 */:
                    getAccountsByFeatures(IAccountManagerResponse.Stub.asInterface(parcel.readStrongBinder()), parcel.readString(), parcel.createStringArray());
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_addAccount /* 7 */:
                    boolean zAddAccount = addAccount((Account) com.virtualapppubg.internal.z2.a.d(parcel, Account.CREATOR), parcel.readString(), (Bundle) com.virtualapppubg.internal.z2.a.d(parcel, Bundle.CREATOR));
                    parcel2.writeNoException();
                    parcel2.writeInt(zAddAccount ? 1 : 0);
                    return true;
                case TRANSACTION_removeAccount /* 8 */:
                    removeAccount(IAccountManagerResponse.Stub.asInterface(parcel.readStrongBinder()), (Account) com.virtualapppubg.internal.z2.a.d(parcel, Account.CREATOR));
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_invalidateAuthToken /* 9 */:
                    invalidateAuthToken(parcel.readString(), parcel.readString());
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_peekAuthToken /* 10 */:
                    password = peekAuthToken((Account) com.virtualapppubg.internal.z2.a.d(parcel, Account.CREATOR), parcel.readString());
                    parcel2.writeNoException();
                    parcel2.writeString(password);
                    return true;
                case TRANSACTION_setAuthToken /* 11 */:
                    setAuthToken((Account) com.virtualapppubg.internal.z2.a.d(parcel, Account.CREATOR), parcel.readString(), parcel.readString());
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_setPassword /* 12 */:
                    setPassword((Account) com.virtualapppubg.internal.z2.a.d(parcel, Account.CREATOR), parcel.readString());
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_clearPassword /* 13 */:
                    clearPassword((Account) com.virtualapppubg.internal.z2.a.d(parcel, Account.CREATOR));
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_setUserData /* 14 */:
                    setUserData((Account) com.virtualapppubg.internal.z2.a.d(parcel, Account.CREATOR), parcel.readString(), parcel.readString());
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_getAuthToken /* 15 */:
                    getAuthToken(IAccountManagerResponse.Stub.asInterface(parcel.readStrongBinder()), (Account) com.virtualapppubg.internal.z2.a.d(parcel, Account.CREATOR), parcel.readString(), parcel.readInt() != 0, parcel.readInt() != 0, (Bundle) com.virtualapppubg.internal.z2.a.d(parcel, Bundle.CREATOR));
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_addAcount /* 16 */:
                    addAcount(IAccountManagerResponse.Stub.asInterface(parcel.readStrongBinder()), parcel.readString(), parcel.readString(), parcel.createStringArray(), parcel.readInt() != 0, (Bundle) com.virtualapppubg.internal.z2.a.d(parcel, Bundle.CREATOR));
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_updateCredentials /* 17 */:
                    updateCredentials(IAccountManagerResponse.Stub.asInterface(parcel.readStrongBinder()), (Account) com.virtualapppubg.internal.z2.a.d(parcel, Account.CREATOR), parcel.readString(), parcel.readInt() != 0, (Bundle) com.virtualapppubg.internal.z2.a.d(parcel, Bundle.CREATOR));
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_editProperties /* 18 */:
                    editProperties(IAccountManagerResponse.Stub.asInterface(parcel.readStrongBinder()), parcel.readString(), parcel.readInt() != 0);
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_confirmCredentials /* 19 */:
                    confirmCredentials(IAccountManagerResponse.Stub.asInterface(parcel.readStrongBinder()), (Account) com.virtualapppubg.internal.z2.a.d(parcel, Account.CREATOR), (Bundle) com.virtualapppubg.internal.z2.a.d(parcel, Bundle.CREATOR), parcel.readInt() != 0);
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_getAuthTokenLabel /* 20 */:
                    getAuthTokenLabel(IAccountManagerResponse.Stub.asInterface(parcel.readStrongBinder()), parcel.readString(), parcel.readString());
                    parcel2.writeNoException();
                    return true;
                default:
                    return super.onTransact(i, parcel, parcel2, i2);
            }
        }
    }

    boolean addAccount(Account account, String str, Bundle bundle) throws RemoteException;

    void addAcount(IAccountManagerResponse iAccountManagerResponse, String str, String str2, String[] strArr, boolean z, Bundle bundle) throws RemoteException;

    void clearPassword(Account account) throws RemoteException;

    void confirmCredentials(IAccountManagerResponse iAccountManagerResponse, Account account, Bundle bundle, boolean z) throws RemoteException;

    void editProperties(IAccountManagerResponse iAccountManagerResponse, String str, boolean z) throws RemoteException;

    Account[] getAccounts(String str) throws RemoteException;

    void getAccountsByFeatures(IAccountManagerResponse iAccountManagerResponse, String str, String[] strArr) throws RemoteException;

    void getAuthToken(IAccountManagerResponse iAccountManagerResponse, Account account, String str, boolean z, boolean z2, Bundle bundle) throws RemoteException;

    void getAuthTokenLabel(IAccountManagerResponse iAccountManagerResponse, String str, String str2) throws RemoteException;

    AuthenticatorDescription[] getAuthenticatorTypes() throws RemoteException;

    String getPassword(Account account) throws RemoteException;

    String getUserData(Account account, String str) throws RemoteException;

    void hasFeatures(IAccountManagerResponse iAccountManagerResponse, Account account, String[] strArr) throws RemoteException;

    void invalidateAuthToken(String str, String str2) throws RemoteException;

    String peekAuthToken(Account account, String str) throws RemoteException;

    void removeAccount(IAccountManagerResponse iAccountManagerResponse, Account account) throws RemoteException;

    void setAuthToken(Account account, String str, String str2) throws RemoteException;

    void setPassword(Account account, String str) throws RemoteException;

    void setUserData(Account account, String str, String str2) throws RemoteException;

    void updateCredentials(IAccountManagerResponse iAccountManagerResponse, Account account, String str, boolean z, Bundle bundle) throws RemoteException;
}
