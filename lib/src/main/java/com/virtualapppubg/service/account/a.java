package com.virtualapppubg.service.account;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.accounts.IAccountAuthenticator;
import android.accounts.IAccountAuthenticatorResponse;
import android.accounts.IAccountManagerResponse;
import android.app.IServiceConnection;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.Log;
import com.virtualapppubg.internal.c3.e;

/**
 * VAccountManagerService.Session (R8 name {@code com.virtualapppubg.service.account.a}).
 *
 * <p>The shipped APK extends the hidden framework class IAccountAuthenticatorResponse.Stub, but R8
 * had no definition of that interface and dropped onResult/onRequestContinued/onError, so any
 * authenticator callback ended in an AbstractMethodError inside the :x process. The three callbacks
 * are restored here with their AOSP AccountManagerService.Session semantics; the remaining members
 */

public abstract class a extends IAccountAuthenticatorResponse.Stub implements IBinder.DeathRecipient, ServiceConnection {
    /** Account type. */
    public final String a;
    /** expectActivityLaunch. */
    public final boolean b;
    /** Creation time (elapsedRealtime). */
    public final long c;
    /** Caller response; null once closed. */
    public IAccountManagerResponse d;
    /** Bound authenticator. */
    public IAccountAuthenticator e = null;
    /** Number of errors. */
    public int f = 0;
    /** Virtual service connection used when the authenticator was bound inside the virtual space. */
    public IServiceConnection g;
    public final /* synthetic */ VAccountManagerService h;
    /** Number of results / request-continued callbacks (constant-folded away in the APK). */
    public int numResults = 0;
    public int numRequestContinued = 0;

    public a(VAccountManagerService vAccountManagerService, IAccountManagerResponse iAccountManagerResponse, String str, boolean z) {
        this.h = vAccountManagerService;
        if (iAccountManagerResponse == null) {
            throw new IllegalArgumentException("response is null");
        }
        if (str == null) {
            throw new IllegalArgumentException("accountType is null");
        }
        this.d = iAccountManagerResponse;
        this.a = str;
        this.b = z;
        this.c = SystemClock.elapsedRealtime();
        synchronized (vAccountManagerService.mSessions) {
            vAccountManagerService.mSessions.put(toString(), this);
        }
        try {
            iAccountManagerResponse.asBinder().linkToDeath(this, 0);
        } catch (RemoteException unused) {
            this.d = null;
            binderDied();
        }
    }

    /** bind(): binds the authenticator inside the virtual space first, then falls back to the host. */
    public final void a() {
        Log.e("VIRTUALAPPPUBG_ACC", "Session.bind called for " + this.a);
        String str = this.a;
        Log.e("VIRTUALAPPPUBG_ACC", "bindToAuthenticator for: " + str);
        e authenticatorInfo = this.h.getAuthenticatorInfo(str);
        StringBuilder sb = new StringBuilder("bindToAuthenticator: info=");
        sb.append(authenticatorInfo != null ? authenticatorInfo.b : "null");
        Log.e("VIRTUALAPPPUBG_ACC", sb.toString());
        if (authenticatorInfo != null) {
            Intent intent = new Intent();
            intent.setAction("android.accounts.AccountAuthenticator");
            intent.setComponent(authenticatorInfo.b);
            Log.e("VIRTUALAPPPUBG_ACC", "bindToAuthenticator: intent=" + intent);
            try {
                IServiceConnection.Stub stub = new IServiceConnection.Stub() { // from class: com.virtualapppubg.service.account.VAccountManagerService$Session$1
                    public void connected(ComponentName componentName, IBinder iBinder) {
                        Log.e("VIRTUALAPPPUBG_ACC", "vConn.connected: " + componentName + " service=" + iBinder);
                        a.this.onServiceConnected(componentName, iBinder);
                    }

                    @Override // android.app.IServiceConnection.Stub, android.os.Binder
                    public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) throws RemoteException {
                        if (i != 1) {
                            return super.onTransact(i, parcel, parcel2, i2);
                        }
                        parcel.enforceInterface(IServiceConnection.Stub.DESCRIPTOR);
                        ComponentName componentName = parcel.readInt() != 0 ? ComponentName.CREATOR.createFromParcel(parcel) : null;
                        IBinder strongBinder = parcel.readStrongBinder();
                        Log.e("VIRTUALAPPPUBG_ACC", "vConn.onTransact: " + componentName + " service=" + strongBinder);
                        a.this.onServiceConnected(componentName, strongBinder);
                        if (parcel2 != null) {
                            parcel2.writeNoException();
                        }
                        return true;
                    }

                    public void connected(ComponentName componentName, IBinder iBinder, Object obj, boolean z) {
                        Log.e("VIRTUALAPPPUBG_ACC", "vConn.connected(4args): " + componentName + " service=" + iBinder);
                        a.this.onServiceConnected(componentName, iBinder);
                    }

                    @Override // android.app.IServiceConnection
                    public void connected(ComponentName componentName, IBinder iBinder, boolean z) {
                        Log.e("VIRTUALAPPPUBG_ACC", "vConn.connected(3args): " + componentName + " service=" + iBinder);
                        a.this.onServiceConnected(componentName, iBinder);
                    }
                };
                int iB = com.virtualapppubg.internal.u2.c.c.b(null, null, intent, null, stub, 1);
                Log.e("VIRTUALAPPPUBG_ACC", "bindToAuthenticator: VActivityManager.bindService res=" + iB);
                if (iB != 0) {
                    this.g = stub;
                    return;
                }
            } catch (Throwable th) {
                Log.e("VIRTUALAPPPUBG_ACC", "bindToAuthenticator: VActivityManager.bindService exception", th);
            }
            boolean zBindService = this.h.mContext.bindService(intent, this, 1);
            Log.e("VIRTUALAPPPUBG_ACC", "bindToAuthenticator: host bindService res=" + zBindService);
            if (zBindService) {
                return;
            }
        }
        Log.e("VIRTUALAPPPUBG_ACC", "Session.bind failed to bindToAuthenticator: " + this.a);
        d("bind failure");
    }

    /** close(). */
    public final void b() {
        synchronized (this.h.mSessions) {
            if (this.h.mSessions.remove(toString()) == null) {
                return;
            }
            IAccountManagerResponse iAccountManagerResponse = this.d;
            if (iAccountManagerResponse != null) {
                iAccountManagerResponse.asBinder().unlinkToDeath(this, 0);
                this.d = null;
            }
            this.h.mMessageHandler.removeMessages(3, this);
            IServiceConnection iServiceConnection = this.g;
            if (iServiceConnection != null) {
                try {
                    com.virtualapppubg.internal.u2.c cVar = com.virtualapppubg.internal.u2.c.c;
                    try {
                        cVar.h().unbindService(iServiceConnection);
                        this.g = null;
                    } catch (RemoteException remoteException) {
                        com.virtualapppubg.internal.p2.g.a(remoteException);
                    }
                } catch (Throwable unused) {
                }
            }
            if (this.e != null) {
                this.e = null;
                try {
                    this.h.mContext.unbindService(this);
                } catch (Throwable unused2) {
                }
            }
        }
    }

    @Override // android.os.IBinder.DeathRecipient
    public final void binderDied() {
        this.d = null;
        b();
    }

    /** getResponseAndClose(). */
    public final IAccountManagerResponse c() {
        IAccountManagerResponse iAccountManagerResponse = this.d;
        if (iAccountManagerResponse == null) {
            return null;
        }
        b();
        return iAccountManagerResponse;
    }

    /** onError(ERROR_CODE_REMOTE_EXCEPTION, message) as inlined by the APK. */
    public final void d(String str) {
        onError(AccountManager.ERROR_CODE_REMOTE_EXCEPTION, str);
    }

    /** run(): issues the authenticator call of this session. */
    public abstract void e() throws RemoteException;

    /** toDebugString(now). */
    public String f(long j) {
        StringBuilder sb = new StringBuilder("Session: expectLaunch ");
        sb.append(this.b);
        sb.append(", connected ");
        sb.append(this.e != null);
        sb.append(", stats (");
        sb.append(this.numResults);
        sb.append("/");
        sb.append(this.numRequestContinued);
        sb.append("/");
        sb.append(this.f);
        sb.append("), lifetime ");
        sb.append((j - this.c) / 1000.0d);
        return sb.toString();
    }

    @Override // android.accounts.IAccountAuthenticatorResponse
    public void onResult(Bundle bundle) {
        this.numResults++;
        if (bundle != null && !TextUtils.isEmpty(bundle.getString(AccountManager.KEY_AUTHTOKEN))) {
            String accountName = bundle.getString(AccountManager.KEY_ACCOUNT_NAME);
            String accountType = bundle.getString(AccountManager.KEY_ACCOUNT_TYPE);
            if (!TextUtils.isEmpty(accountName) && !TextUtils.isEmpty(accountType)) {
                Account account = new Account(accountName, accountType);
                this.h.cancelNotification(this.h.getSigninRequiredNotificationId(account).intValue());
            }
        }
        IAccountManagerResponse response;
        if (this.b && bundle != null && bundle.containsKey(AccountManager.KEY_INTENT)) {
            response = this.d;
        } else {
            response = c();
        }
        if (response != null) {
            try {
                if (bundle == null) {
                    response.onError(AccountManager.ERROR_CODE_INVALID_RESPONSE, "null bundle returned");
                } else {
                    response.onResult(bundle);
                }
            } catch (RemoteException unused) {
            }
        }
    }

    @Override // android.accounts.IAccountAuthenticatorResponse
    public void onRequestContinued() {
        this.numRequestContinued++;
    }

    @Override // android.accounts.IAccountAuthenticatorResponse
    public void onError(int i, String str) {
        Log.e("VIRTUALAPPPUBG_ACC", "Session.onError: code=" + i + " msg=" + str);
        this.f++;
        IAccountManagerResponse iAccountManagerResponseC = c();
        if (iAccountManagerResponseC != null) {
            try {
                iAccountManagerResponseC.onError(i, str);
            } catch (RemoteException unused) {
            }
        }
    }

    @Override // android.content.ServiceConnection
    public final void onServiceConnected(ComponentName componentName, IBinder iBinder) {
        Log.e("VIRTUALAPPPUBG_ACC", "Session.onServiceConnected: " + componentName + " service=" + iBinder);
        this.e = IAccountAuthenticator.Stub.asInterface(iBinder);
        try {
            e();
        } catch (RemoteException e) {
            Log.e("VIRTUALAPPPUBG_ACC", "Session.onServiceConnected: run() failed", e);
            d("remote exception");
        }
    }

    @Override // android.content.ServiceConnection
    public final void onServiceDisconnected(ComponentName componentName) {
        Log.e("VIRTUALAPPPUBG_ACC", "Session.onServiceDisconnected: " + componentName);
        this.e = null;
        IAccountManagerResponse iAccountManagerResponseC = c();
        if (iAccountManagerResponseC != null) {
            try {
                iAccountManagerResponseC.onError(AccountManager.ERROR_CODE_REMOTE_EXCEPTION, "disconnected");
            } catch (RemoteException unused) {
            }
        }
    }
}
