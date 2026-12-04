package android.accounts;

import android.accounts.Account;
import android.os.Bundle;
import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.RemoteException;

/** Compile-time stub of the hidden framework interface {@code android.accounts.IAccountAuthenticator}. Not packaged. */
public interface IAccountAuthenticator extends IInterface {
    void addAccount(IAccountAuthenticatorResponse response, String accountType, String authTokenType, String[] requiredFeatures, Bundle options) throws RemoteException;

    void confirmCredentials(IAccountAuthenticatorResponse response, Account account, Bundle options) throws RemoteException;

    void getAuthToken(IAccountAuthenticatorResponse response, Account account, String authTokenType, Bundle options) throws RemoteException;

    void getAuthTokenLabel(IAccountAuthenticatorResponse response, String authTokenType) throws RemoteException;

    void updateCredentials(IAccountAuthenticatorResponse response, Account account, String authTokenType, Bundle options) throws RemoteException;

    void editProperties(IAccountAuthenticatorResponse response, String accountType) throws RemoteException;

    void hasFeatures(IAccountAuthenticatorResponse response, Account account, String[] features) throws RemoteException;

    void getAccountRemovalAllowed(IAccountAuthenticatorResponse response, Account account) throws RemoteException;

    abstract class Stub extends Binder implements IAccountAuthenticator {
        public static IAccountAuthenticator asInterface(IBinder obj) {
            throw new RuntimeException("Stub!");
        }

        @Override
        public IBinder asBinder() {
            throw new RuntimeException("Stub!");
        }
    }
}
