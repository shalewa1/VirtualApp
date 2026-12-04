package android.accounts;

import android.os.Bundle;
import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.RemoteException;

/** Compile-time stub of the hidden framework interface {@code android.accounts.IAccountAuthenticatorResponse}. Not packaged. */
public interface IAccountAuthenticatorResponse extends IInterface {
    void onResult(Bundle value) throws RemoteException;

    void onRequestContinued() throws RemoteException;

    void onError(int errorCode, String errorMessage) throws RemoteException;

    abstract class Stub extends Binder implements IAccountAuthenticatorResponse {
        public static IAccountAuthenticatorResponse asInterface(IBinder obj) {
            throw new RuntimeException("Stub!");
        }

        @Override
        public IBinder asBinder() {
            throw new RuntimeException("Stub!");
        }
    }
}
