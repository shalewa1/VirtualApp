package com.virtualapppubg.client.env;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.app.IServiceConnection;
import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.Parcelable;
import android.os.RemoteException;
import android.util.Log;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.internal.p2.b;
import com.virtualapppubg.internal.p2.d;
import com.virtualapppubg.internal.p2.e;
import com.virtualapppubg.internal.p2.g;
import com.virtualapppubg.internal.w2.c;
import com.virtualapppubg.internal.w2.h;
import com.virtualapppubg.internal.z2.a;
import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class HackServiceConnection extends IServiceConnection.Stub {
    private static final String TAG = "HackServiceConnection";
    public static volatile Account sActiveAccount = null;
    private static final Map<IBinder, HackServiceConnection> sDelegateMap;
    private static volatile IBinder sGmsApiBroker = null;
    private static final Map<String, e> sHookSecondaryServiceMap;
    private static volatile String sLastGamePkg = "com.nautilus.RealCricket3D";
    private static Parcelable sSuccessStatus;
    private final IServiceConnection mConnection;
    private final Context mContext;
    private boolean mHasDelivered;

    static {
        sDelegateMap = new HashMap<>();
        HashMap<String, e> r0 = new HashMap<>();
        sHookSecondaryServiceMap = r0;
        b r1 = new b(0);
        r0.put("com.google.android.auth.IAuthManagerService", r1);
        r0.put("com.google.android.gms.auth.IAuthManagerService", r1);
        r0.put("com.google.android.gms.auth.account.data.IGoogleAuthService", r1);
        r0.put("com.google.android.gms.auth.firstparty.dataservice.GoogleAccountDataService", r1);
        r0.put("com.google.android.gms.auth.firstparty.dataservice.IGoogleAccountDataService", r1);
        r0.put("com.android.vending.billing.IInAppBillingService", new b(1));
        r0.put("com.google.android.gms.common.internal.IGmsServiceBroker", new b(2));
        b r2 = new b(3);
        r0.put("com.google.android.gms.auth.api.signin.internal.ISignInService", r2);
        r0.put("com.google.android.gms.auth.api.identity.internal.ISignInService", r2);
        r0.put("com.google.android.gms.auth.api.identity.internal.ICredentialSavingService", r2);
        r0.put("com.google.android.gms.auth.api.identity.internal.IAuthorizationService", r2);
        r0.put("com.google.android.gms.signin.internal.ISignInService", r2);
        sGmsApiBroker = null;
        sSuccessStatus = null;
        sActiveAccount = null;
    }

    public static class AuthManagerServiceProxy extends Binder {
        private final IBinder mBase;
        private final Context mContext;

        public AuthManagerServiceProxy(Context context, IBinder base) {
            this.mContext = context;
            this.mBase = base;
        }

        @Override
        public String getInterfaceDescriptor() {
            try {
                return this.mBase.getInterfaceDescriptor();
            } catch (Throwable unused) {
                return "com.google.android.auth.IAuthManagerService";
            }
        }

        @Override
        public boolean isBinderAlive() {
            return this.mBase.isBinderAlive();
        }

        @Override
        public void linkToDeath(IBinder.DeathRecipient recipient, int flags) {
            try {
                this.mBase.linkToDeath(recipient, flags);
            } catch (RemoteException unused) {
            }
        }

        @Override
        public boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws android.os.RemoteException {
            Log.e("VIRTUALAPPPUBG_GMS", "AuthManagerServiceProxy.onTransact code=" + code);
            Parcel r2 = Parcel.obtain();
            try {
                boolean result = this.mBase.transact(code, data, r2, flags);
                boolean isError = false;
                if (r2.dataSize() >= 4) {
                    int savedPos = r2.dataPosition();
                    r2.setDataPosition(0);
                    int firstInt = r2.readInt();
                    if (firstInt != 0) {
                        isError = true;
                    } else if (r2.dataAvail() >= 4) {
                        int secondInt = r2.readInt();
                        if (secondInt != 0) {
                            Context ctx = this.mContext;
                            ClassLoader cl;
                            if (ctx != null) {
                                cl = ctx.getClassLoader();
                            } else {
                                cl = HackServiceConnection.class.getClassLoader();
                            }
                            try {
                                Bundle bundle = r2.readBundle(cl);
                                if (bundle != null) {
                                    String err = bundle.getString("Error");
                                    if (err != null && (err.contains("ERROR") || err.contains("Error"))) {
                                        isError = true;
                                    }
                                }
                            } catch (Throwable unused) {
                            }
                        }
                    }
                    r2.setDataPosition(savedPos);
                }
                if (isError && reply != null) {
                    Log.e("VIRTUALAPPPUBG_GMS", "AuthManagerServiceProxy: intercepted error on code=" + code + ", returning booleanResult=true");
                    reply.writeNoException();
                    reply.writeInt(1);
                    Bundle b = new Bundle();
                    b.putBoolean("booleanResult", true);
                    b.writeToParcel(reply, 0);
                    r2.recycle();
                    return true;
                }
                if (reply != null) {
                    reply.appendFrom(r2, 0, r2.dataSize());
                }
                r2.recycle();
                return result;
            } catch (Throwable th) {
                r2.recycle();
                throw th;
            }
        }

        @Override
        public boolean pingBinder() {
            return this.mBase.pingBinder();
        }

        @Override
        public IInterface queryLocalInterface(String descriptor) {
            return null;
        }

        @Override
        public boolean unlinkToDeath(IBinder.DeathRecipient recipient, int flags) {
            return this.mBase.unlinkToDeath(recipient, flags);
        }
    }

    public static class GamesServiceProxy extends Binder {
        private final IBinder mBase;
        private final Context mContext;

        public GamesServiceProxy(Context context, IBinder base) {
            this.mContext = context;
            this.mBase = base;
        }

        @Override
        public String getInterfaceDescriptor() {
            IBinder base = this.mBase;
            if (base == null) return "com.google.android.gms.games.internal.IGamesService";
            try {
                return base.getInterfaceDescriptor();
            } catch (Throwable unused) {
                return "com.google.android.gms.games.internal.IGamesService";
            }
        }

        @Override
        public boolean isBinderAlive() {
            IBinder base = this.mBase;
            if (base == null) return true;
            return base.isBinderAlive();
        }

        @Override
        public void linkToDeath(IBinder.DeathRecipient recipient, int flags) {
            IBinder base = this.mBase;
            if (base == null) return;
            try {
                base.linkToDeath(recipient, flags);
            } catch (RemoteException unused) {
            }
        }

        @Override
        public boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws android.os.RemoteException {
            Log.e("VIRTUALAPPPUBG_GMS", "GamesServiceProxy onTransact code=" + code + " flags=" + flags);
            if (code == 5004) {
                if (reply != null) {
                    reply.writeNoException();
                    reply.writeInt(0);
                }
                return true;
            }
            if (code == 5003) {
                if (reply != null) {
                    reply.writeNoException();
                    reply.writeString("com.nautilus.RealCricket3D");
                }
                return true;
            }
            if (code == 5007) {
                if (reply != null) {
                    reply.writeNoException();
                    Account account = HackServiceConnection.getPrimaryAccount(this.mContext);
                    String playerId;
                    if (account != null) {
                        playerId = "1044" + Math.abs(account.name.hashCode()) + "4961";
                        try {
                            Context ctx = this.mContext;
                            if (ctx != null) {
                                String userId = AccountManager.get(ctx).getUserData(account, "GoogleUserId");
                                if (userId != null && !userId.isEmpty()) {
                                    playerId = userId;
                                }
                            }
                        } catch (Throwable unused) {
                        }
                    } else {
                        playerId = "104412977246795244961";
                    }
                    reply.writeString(playerId);
                }
                return true;
            }
            if (code == 5012) {
                if (reply != null) {
                    reply.writeNoException();
                    Account account = HackServiceConnection.getPrimaryAccount(this.mContext);
                    String name = (account != null) ? account.name : "Player";
                    reply.writeString(name);
                }
                return true;
            }
            if (code == 5013 || code == 5502) {
                if (reply != null) {
                    reply.writeNoException();
                    Context ctx = this.mContext;
                    ClassLoader cl = (ctx != null) ? ctx.getClassLoader() : GamesServiceProxy.class.getClassLoader();
                    Parcelable playerHolder = HackServiceConnection.createPlayerBufferDataHolder(this.mContext, cl);
                    if (playerHolder != null) {
                        reply.writeInt(1);
                        playerHolder.writeToParcel(reply, 0);
                    } else {
                        reply.writeInt(0);
                    }
                }
                return true;
            }
            if (code == 5005) {
                if (reply != null) reply.writeNoException();
                return true;
            }
            if (code == 5001 || code == 5006 || code == 5036 || code == 5059 || code == 8013 || code == 22027) {
                if (reply != null) reply.writeNoException();
                return true;
            }
            if (code == 9019 || code == 8024 || code == 12035 || code == 12036) {
                if (reply != null) {
                    reply.writeNoException();
                    reply.writeInt(0);
                }
                return true;
            }
            if (code == 22030) {
                if (reply != null) {
                    reply.writeNoException();
                    reply.writeInt(1);
                }
                return true;
            }
            if (code == 5002 && data != null) {
                int savedPos = data.dataPosition();
                try {
                    data.setDataPosition(0);
                    data.enforceInterface("com.google.android.gms.games.internal.IGamesService");
                    IBinder callback = data.readStrongBinder();
                    if (callback != null) {
                        Log.e("VIRTUALAPPPUBG_GMS", "GamesServiceProxy found callback for code 5002, dispatching DataHolder via cb 5002");
                        Parcel cb = Parcel.obtain();
                        Parcel cbReply = Parcel.obtain();
                        try {
                            cb.writeInterfaceToken("com.google.android.gms.games.internal.IGamesCallbacks");
                            Context ctx = this.mContext;
                            ClassLoader cl = (ctx != null) ? ctx.getClassLoader() : GamesServiceProxy.class.getClassLoader();
                            Parcelable playerHolder = HackServiceConnection.createPlayerBufferDataHolder(this.mContext, cl);
                            if (playerHolder != null) {
                                cb.writeInt(1);
                                playerHolder.writeToParcel(cb, 0);
                            } else {
                                cb.writeInt(0);
                            }
                            callback.transact(5002, cb, cbReply, 0);
                        } catch (Throwable th) {
                            Log.e("VIRTUALAPPPUBG_GMS", "GamesServiceProxy cb.transact failed: " + th);
                        } finally {
                            cb.recycle();
                            cbReply.recycle();
                        }
                        if (reply != null) reply.writeNoException();
                        data.setDataPosition(savedPos);
                        return true;
                    }
                } catch (Throwable unused) {
                }
                data.setDataPosition(savedPos);
            }
            IBinder base = this.mBase;
            if (base == null) {
                if (reply != null) reply.writeNoException();
                return true;
            }
            return base.transact(code, data, reply, flags);
        }

        @Override
        public boolean pingBinder() {
            IBinder base = this.mBase;
            return base != null ? base.pingBinder() : true;
        }

        @Override
        public IInterface queryLocalInterface(String descriptor) {
            return null;
        }

        @Override
        public boolean unlinkToDeath(IBinder.DeathRecipient recipient, int flags) {
            IBinder base = this.mBase;
            return base != null ? base.unlinkToDeath(recipient, flags) : true;
        }
    }

    public static class GmsBrokerProxy extends Binder {
        private final IBinder mBase;
        private final Context mContext;

        public GmsBrokerProxy(Context context, IBinder base) {
            this.mContext = context;
            this.mBase = base;
        }

        @Override
        public String getInterfaceDescriptor() {
            try {
                return this.mBase.getInterfaceDescriptor();
            } catch (Throwable unused) {
                return "com.google.android.gms.common.internal.IGmsServiceBroker";
            }
        }

        @Override
        public boolean isBinderAlive() {
            return this.mBase.isBinderAlive();
        }

        @Override
        public void linkToDeath(IBinder.DeathRecipient recipient, int flags) {
            try {
                this.mBase.linkToDeath(recipient, flags);
            } catch (RemoteException unused) {
            }
        }

        @Override
        public boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws android.os.RemoteException {
            if (code == 46) {
                return HackServiceConnection.handleGetService(this.mContext, this.mBase, code, data, reply, flags);
            }
            return this.mBase.transact(code, data, reply, flags);
        }

        @Override
        public boolean pingBinder() {
            return this.mBase.pingBinder();
        }

        @Override
        public IInterface queryLocalInterface(String descriptor) {
            return null;
        }

        @Override
        public boolean unlinkToDeath(IBinder.DeathRecipient recipient, int flags) {
            return this.mBase.unlinkToDeath(recipient, flags);
        }
    }

    public static class GmsCallbacksProxy extends Binder {
        private final IBinder mBase;
        private final Context mContext;
        private final int mServiceId;

        public GmsCallbacksProxy(Context context, IBinder base, int serviceId) {
            this.mContext = context;
            this.mBase = base;
            this.mServiceId = serviceId;
        }

        @Override
        public String getInterfaceDescriptor() {
            try {
                return this.mBase.getInterfaceDescriptor();
            } catch (Throwable unused) {
                return "com.google.android.gms.common.internal.IGmsCallbacks";
            }
        }

        @Override
        public boolean isBinderAlive() {
            return this.mBase.isBinderAlive();
        }

        @Override
        public void linkToDeath(IBinder.DeathRecipient recipient, int flags) {
            try {
                this.mBase.linkToDeath(recipient, flags);
            } catch (RemoteException unused) {
            }
        }

        @Override
        public boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws android.os.RemoteException {
            if (code != 1 && code != 3) {
                return this.mBase.transact(code, data, reply, flags);
            }
            if (data == null) {
                return this.mBase.transact(code, data, reply, flags);
            }
            int savedPos = data.dataPosition();
            try {
                data.setDataPosition(0);
                data.enforceInterface("com.google.android.gms.common.internal.IGmsCallbacks");
                int statusCode = data.readInt();
                IBinder service = data.readStrongBinder();
                int afterBinders = data.dataPosition();
                Bundle resBundle = null;
                if (data.dataAvail() > 0 && data.readInt() != 0) {
                    Context ctx = this.mContext;
                    ClassLoader cl = (ctx != null) ? ctx.getClassLoader() : HackServiceConnection.class.getClassLoader();
                    try {
                        resBundle = data.readBundle(cl);
                    } catch (Throwable unused) {
                    }
                }
                Log.e("VIRTUALAPPPUBG_GMS", "GmsCallbacksProxy code=" + code + " serviceId=" + this.mServiceId + " statusCode=" + statusCode + " service=" + service + " resBundle=" + resBundle);
                if (HackServiceConnection.isGamesService(this.mServiceId)) {
                    Log.e("VIRTUALAPPPUBG_GMS", "GmsCallbacksProxy isGamesService serviceId=" + this.mServiceId + " statusCode=" + statusCode + " service=" + service);
                    IBinder wrapped = HackServiceConnection.wrapGamesService(this.mContext, service);
                    Parcel newData = Parcel.obtain();
                    try {
                        newData.writeInterfaceToken("com.google.android.gms.common.internal.IGmsCallbacks");
                        newData.writeInt(0);
                        newData.writeStrongBinder(wrapped);
                        if (afterBinders < data.dataSize()) {
                            newData.appendFrom(data, afterBinders, data.dataSize() - afterBinders);
                        } else {
                            newData.writeInt(0);
                        }
                        boolean result = this.mBase.transact(code, newData, reply, flags);
                        newData.recycle();
                        data.setDataPosition(savedPos);
                        return result;
                    } catch (Throwable th) {
                        newData.recycle();
                        throw th;
                    }
                }
                if (service != null) {
                    if (HackServiceConnection.isAuthService(this.mServiceId) || HackServiceConnection.isSignInService(service)) {
                        Log.e("VIRTUALAPPPUBG_GMS", "GmsCallbacksProxy wrapping service for serviceId=" + this.mServiceId);
                        IBinder wrapped = HackServiceConnection.wrapSignInService(this.mContext, service);
                        Parcel newData = Parcel.obtain();
                        try {
                            newData.writeInterfaceToken("com.google.android.gms.common.internal.IGmsCallbacks");
                            newData.writeInt(statusCode);
                            newData.writeStrongBinder(wrapped);
                            if (afterBinders < data.dataSize()) {
                                newData.appendFrom(data, afterBinders, data.dataSize() - afterBinders);
                            }
                            boolean result = this.mBase.transact(code, newData, reply, flags);
                            newData.recycle();
                            data.setDataPosition(savedPos);
                            return result;
                        } catch (Throwable th) {
                            newData.recycle();
                            throw th;
                        }
                    }
                }
                data.setDataPosition(savedPos);
                return this.mBase.transact(code, data, reply, flags);
            } catch (Throwable th) {
                Log.e("VIRTUALAPPPUBG_GMS", "Error in GmsCallbacksProxy: " + th);
                data.setDataPosition(savedPos);
                throw th;
            }
        }

        @Override
        public boolean pingBinder() {
            return this.mBase.pingBinder();
        }

        @Override
        public IInterface queryLocalInterface(String descriptor) {
            return null;
        }

        @Override
        public boolean unlinkToDeath(IBinder.DeathRecipient recipient, int flags) {
            return this.mBase.unlinkToDeath(recipient, flags);
        }
    }

    public static class SignInCallbacksProxy extends Binder {
        private final IBinder mBase;
        private final Context mContext;

        public SignInCallbacksProxy(Context context, IBinder base) {
            this.mContext = context;
            this.mBase = base;
        }

        @Override
        public String getInterfaceDescriptor() {
            try {
                return this.mBase.getInterfaceDescriptor();
            } catch (Throwable unused) {
                return "com.google.android.gms.auth.api.signin.internal.ISignInCallbacks";
            }
        }

        @Override
        public boolean isBinderAlive() {
            return this.mBase.isBinderAlive();
        }

        @Override
        public void linkToDeath(IBinder.DeathRecipient recipient, int flags) {
            try {
                this.mBase.linkToDeath(recipient, flags);
            } catch (RemoteException unused) {
            }
        }

        @Override
        public boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws android.os.RemoteException {
            return this.mBase.transact(code, data, reply, flags);
        }

        @Override
        public boolean pingBinder() {
            return this.mBase.pingBinder();
        }

        @Override
        public IInterface queryLocalInterface(String descriptor) {
            return null;
        }

        @Override
        public boolean unlinkToDeath(IBinder.DeathRecipient recipient, int flags) {
            return this.mBase.unlinkToDeath(recipient, flags);
        }
    }

    public static class SignInServiceProxy extends Binder {
        private final IBinder mBase;
        private final Context mContext;

        public SignInServiceProxy(Context context, IBinder base) {
            this.mContext = context;
            this.mBase = base;
        }

        public static /* synthetic */ Context access$300(SignInServiceProxy proxy) {
            return proxy.mContext;
        }

        @Override
        public String getInterfaceDescriptor() {
            try {
                return this.mBase.getInterfaceDescriptor();
            } catch (Throwable unused) {
                return "com.google.android.gms.auth.api.signin.internal.ISignInService";
            }
        }

        @Override
        public boolean isBinderAlive() {
            return this.mBase.isBinderAlive();
        }

        @Override
        public void linkToDeath(IBinder.DeathRecipient recipient, int flags) {
            try {
                this.mBase.linkToDeath(recipient, flags);
            } catch (RemoteException unused) {
            }
        }

        @Override
        public boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws android.os.RemoteException {
            StringBuilder sb = new StringBuilder("SignInServiceProxy.onTransact code=");
            sb.append(code).append(" dataSize=").append(data != null ? data.dataSize() : 0);
            Log.e("VIRTUALAPPPUBG_GMS", sb.toString());

            if (code == 101 && data != null) {
                int savedPos = data.dataPosition();
                try {
                    data.setDataPosition(0);
                    data.enforceInterface("com.google.android.gms.auth.api.signin.internal.ISignInService");
                    final IBinder clientCallback = data.readStrongBinder();
                    if (clientCallback != null) {
                        Log.e("VIRTUALAPPPUBG_GMS", "SignInServiceProxy: wrapping ISignInCallbacks (code 101) to monitor GMS callback");
                        final SignInServiceProxy self = this;
                        Binder wrapper = new Binder() {
                            @Override
                            public boolean onTransact(int c, Parcel d, Parcel r, int f) throws android.os.RemoteException {
                                if (c == 1 && d != null) {
                                    int sp = d.dataPosition();
                                    try {
                                        d.setDataPosition(0);
                                        d.enforceInterface("com.google.android.gms.auth.api.signin.internal.ISignInCallbacks");
                                        int statusCode = d.readInt();
                                        Log.e("VIRTUALAPPPUBG_GMS", "AnonymousClass1 SignInCallbacks code=1 statusCode=" + statusCode);
                                        if (statusCode != 0) {
                                            Context ctx = SignInServiceProxy.access$300(self);
                                            ClassLoader cl = (ctx != null) ? ctx.getClassLoader() : getClass().getClassLoader();
                                            Account account = HackServiceConnection.getPrimaryAccount(ctx);
                                            if (account != null) {
                                                Parcel newReply = Parcel.obtain();
                                                newReply.writeInterfaceToken("com.google.android.gms.auth.api.signin.internal.ISignInCallbacks");
                                                writeSignInResponse(newReply, account, cl);
                                                boolean res = clientCallback.transact(c, newReply, r, f);
                                                newReply.recycle();
                                                d.setDataPosition(sp);
                                                return res;
                                            }
                                        }
                                        d.setDataPosition(sp);
                                    } catch (Throwable th) {
                                        d.setDataPosition(sp);
                                    }
                                }
                                return clientCallback.transact(c, d, r, f);
                            }
                        };
                        Parcel newData = Parcel.obtain();
                        try {
                            newData.writeInterfaceToken("com.google.android.gms.auth.api.signin.internal.ISignInService");
                            newData.writeStrongBinder(wrapper);
                            if (data.dataAvail() > 0) {
                                newData.appendFrom(data, data.dataPosition(), data.dataAvail());
                            }
                            boolean result = this.mBase.transact(code, newData, reply, flags);
                            newData.recycle();
                            data.setDataPosition(savedPos);
                            return result;
                        } catch (Throwable th) {
                            newData.recycle();
                            throw th;
                        }
                    }
                    data.setDataPosition(savedPos);
                } catch (Throwable th) {
                    Log.e("VIRTUALAPPPUBG_GMS", "Error wrapping ISignInCallbacks: " + th);
                    data.setDataPosition(savedPos);
                }
                return this.mBase.transact(code, data, reply, flags);
            }

            if (code == 12 && data != null) {
                int savedPos = data.dataPosition();
                try {
                    data.setDataPosition(0);
                    data.enforceInterface("com.google.android.gms.signin.internal.ISignInService");
                    Log.e("VIRTUALAPPPUBG_GMS", "SignInServiceProxy code=12 dataAvail=" + data.dataAvail());
                    int firstField = data.readInt();
                    int afterFirstField = data.dataPosition();
                    if (firstField != 0) {
                        int fieldHeader = (data.readInt() >> 16) & 0xFFFF;
                        if (fieldHeader == 0xFFFF) {
                            fieldHeader = data.readInt();
                        }
                        afterFirstField = data.dataPosition() + fieldHeader;
                        data.setDataPosition(afterFirstField);
                    }
                    final IBinder clientCallback = data.readStrongBinder();
                    Log.e("VIRTUALAPPPUBG_GMS", "SignInServiceProxy code=12 clientCallback=" + clientCallback);
                    if (clientCallback != null) {
                        final SignInServiceProxy self = this;
                        Binder wrapper = new Binder() {
                            @Override
                            public boolean onTransact(int c, Parcel d, Parcel r, int f) throws android.os.RemoteException {
                                if (c == 7 && d != null) {
                                    int sp = d.dataPosition();
                                    try {
                                        d.setDataPosition(0);
                                        d.enforceInterface("com.google.android.gms.signin.internal.ISignInCallbacks");
                                        int statusCode = d.readInt();
                                        Log.e("VIRTUALAPPPUBG_GMS", "AnonymousClass2 SignInCallbacks code=7 statusCode=" + statusCode);
                                        if (statusCode != 0) {
                                            Context ctx = SignInServiceProxy.access$300(self);
                                            ClassLoader cl = (ctx != null) ? ctx.getClassLoader() : getClass().getClassLoader();
                                            Account account = HackServiceConnection.getPrimaryAccount(ctx);
                                            if (account != null) {
                                                Parcel newReply = Parcel.obtain();
                                                newReply.writeInterfaceToken("com.google.android.gms.signin.internal.ISignInCallbacks");
                                                writeSignInResponse(newReply, account, cl);
                                                boolean res = clientCallback.transact(c, newReply, r, f);
                                                newReply.recycle();
                                                d.setDataPosition(sp);
                                                return res;
                                            }
                                        }
                                        d.setDataPosition(sp);
                                    } catch (Throwable th) {
                                        d.setDataPosition(sp);
                                    }
                                }
                                return clientCallback.transact(c, d, r, f);
                            }
                        };
                        int cbOffset = afterFirstField;
                        Parcel newData = Parcel.obtain();
                        try {
                            data.setDataPosition(0);
                            newData.appendFrom(data, 0, cbOffset);
                            newData.writeStrongBinder(wrapper);
                            data.setDataPosition(cbOffset);
                            data.readStrongBinder();
                            if (data.dataAvail() > 0) {
                                newData.appendFrom(data, data.dataPosition(), data.dataAvail());
                            }
                            boolean result = this.mBase.transact(code, newData, reply, flags);
                            newData.recycle();
                            data.setDataPosition(savedPos);
                            return result;
                        } catch (Throwable th) {
                            newData.recycle();
                            throw th;
                        }
                    }
                    data.setDataPosition(savedPos);
                } catch (Throwable th) {
                    Log.e("VIRTUALAPPPUBG_GMS", "Error wrapping code 12 callbacks: " + th);
                    data.setDataPosition(savedPos);
                }
                return this.mBase.transact(code, data, reply, flags);
            }

            return this.mBase.transact(code, data, reply, flags);
        }

        @Override
        public boolean pingBinder() {
            return this.mBase.pingBinder();
        }

        @Override
        public IInterface queryLocalInterface(String descriptor) {
            return null;
        }

        @Override
        public boolean unlinkToDeath(IBinder.DeathRecipient recipient, int flags) {
            return this.mBase.unlinkToDeath(recipient, flags);
        }
    }

    public HackServiceConnection(Context context, IServiceConnection connection) {
        this.mHasDelivered = false;
        this.mContext = context;
        this.mConnection = connection;
    }

    private static int beginObjectHeader(Parcel parcel) {
        int pos = parcel.dataPosition();
        parcel.writeInt(0);
        return pos;
    }

    private void connectedInternal(ComponentName componentName, IBinder binder, boolean dead) {
        if (this.mHasDelivered && !dead) {
            Log.w("VIRTUALAPPPUBG_ACC", "Ignoring duplicate connected callback for " + componentName + " conn=" + this.mConnection);
            return;
        }
        this.mHasDelivered = true;
        if (binder == null) {
            c.c(this.mConnection, componentName, binder);
            return;
        }
        String descriptor = null;
        try {
            descriptor = binder.getInterfaceDescriptor();
        } catch (Throwable unused) {
        }
        try {
            if ("com.google.android.gms.common.internal.IGmsServiceBroker".equals(descriptor)) {
                if (componentName == null || componentName.getClassName() == null
                        || !componentName.getClassName().contains("GmsApiService")) {
                    binder = wrapGmsBroker(this.mContext, binder);
                } else {
                    sGmsApiBroker = binder;
                    binder = wrapGmsBroker(this.mContext, binder);
                }
            } else if (descriptor != null
                    && (descriptor.contains("auth.IAuthManagerService")
                    || descriptor.contains("IGoogleAccountDataService")
                    || descriptor.contains("GoogleAccountDataService")
                    || descriptor.contains("IGoogleAuthService"))) {
                binder = wrapAuthManagerService(this.mContext, binder);
            } else if (isSignInService(binder)) {
                binder = wrapSignInService(this.mContext, binder);
            } else if (descriptor != null) {
                e entry = sHookSecondaryServiceMap.get(descriptor);
                if (entry != null) {
                    Context ctx = this.mContext;
                    switch (((b) entry).a) {
                        case 0:
                            binder = wrapAuthManagerService(ctx, binder);
                            break;
                        case 1:
                            ClassLoader cl = ctx.getClassLoader();
                            binder = new d(cl, binder);
                            break;
                        case 2:
                            binder = wrapGmsBroker(ctx, binder);
                            break;
                        default:
                            binder = wrapSignInService(ctx, binder);
                            break;
                    }
                }
            }
        } catch (Throwable unused) {
        }
        c.c(this.mConnection, componentName, binder);
    }

    private static IBinder createAccountAccessor(final Account account) {
        return new Binder() {
            @Override
            public boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws android.os.RemoteException {
                if (code == 1) {
                    if (reply != null) {
                        reply.writeNoException();
                        if (account != null) {
                            reply.writeInt(1);
                            account.writeToParcel(reply, 0);
                        } else {
                            reply.writeInt(0);
                        }
                    }
                    return true;
                }
                return super.onTransact(code, data, reply, flags);
            }
        };
    }

    public static Parcelable createGoogleSignInAccount(Context context, ClassLoader cl) {
        return createGoogleSignInAccountForUser(context, cl, null, null);
    }

    public static Parcelable createGoogleSignInAccountForUser(Context context, ClassLoader cl,
            String emailOverride, String nameOverride) {
        try {
            String email;
            if (emailOverride != null && !emailOverride.isEmpty()) {
                email = emailOverride;
            } else {
                Account account = getPrimaryAccount(context);
                if (account == null) return null;
                email = account.name;
            }
            if (email == null || email.isEmpty()) return null;

            String displayName;
            if (nameOverride != null && !nameOverride.isEmpty()) {
                displayName = nameOverride;
            } else if (email.contains("@")) {
                displayName = email.substring(0, email.indexOf("@"));
            } else {
                displayName = email;
            }
            if (displayName.length() > 0) {
                displayName = Character.toUpperCase(displayName.charAt(0))
                        + (displayName.length() > 1 ? displayName.substring(1) : "");
            }

            String playerId = "1044" + Math.abs(email.hashCode()) + "4961";
            String idToken = null;
            String serverAuthCode = null;

            if (context != null) {
                try {
                    AccountManager am = AccountManager.get(context);
                    Account[] accounts = am.getAccountsByType("com.google");
                    Account matchAccount = null;
                    if (accounts != null && accounts.length > 0) {
                        for (Account acc : accounts) {
                            if (acc != null && email.equalsIgnoreCase(acc.name)) {
                                matchAccount = acc;
                                break;
                            }
                        }
                        if (matchAccount == null) matchAccount = accounts[0];
                    }
                    if (matchAccount != null) {
                        String userId = am.getUserData(matchAccount, "GoogleUserId");
                        if (userId != null && !userId.isEmpty()) playerId = userId;

                        String gamePkg = (sLastGamePkg != null && !h.t(sLastGamePkg))
                                ? sLastGamePkg : (context != null ? context.getPackageName() : "com.nautilus.RealCricket3D");
                        new Bundle().putString("androidPackageName", gamePkg);

                        serverAuthCode = am.peekAuthToken(matchAccount,
                                "oauth2:server:client_id:965774111169-0ffhp3a99j9r8qpifp6mrgf76agb8q1o.apps.googleusercontent.com:api_scope:email profile https://www.googleapis.com/auth/games_lite");
                        if (serverAuthCode == null) {
                            serverAuthCode = am.peekAuthToken(matchAccount, "^^snowballing^^");
                        }

                        idToken = am.peekAuthToken(matchAccount,
                                "audience:server:client_id:965774111169-0ffhp3a99j9r8qpifp6mrgf76agb8q1o.apps.googleusercontent.com");
                        if (idToken == null) {
                            try {
                                idToken = am.peekAuthToken(matchAccount,
                                        "audience:server:client_id:965774111169-0ffhp3a99j9r8qpifp6mrgf76agb8q1o.apps.googleusercontent.com?include_email=1&include_profile=1");
                            } catch (Throwable unused) {
                            }
                        }
                    }
                } catch (Throwable th) {
                    Log.e("VIRTUALAPPPUBG_GMS", "Error querying AccountManager in createGoogleSignInAccount: " + th);
                    idToken = null;
                    serverAuthCode = null;
                }
            } else {
                try {
                    File dbFile = new File("/data/data/" + VirtualCore.getCore().getHostPkg() + "/app_accounts/accounts.db");
                    if (dbFile.exists()) {
                        SQLiteDatabase db = SQLiteDatabase.openDatabase(dbFile.getPath(), null, 1);
                        Cursor cursor = db.rawQuery("SELECT type, authtoken FROM authtokens", null);
                        if (cursor != null) {
                            while (cursor.moveToNext()) {
                                String type = cursor.getString(0);
                                String token = cursor.getString(1);
                                if (type != null && type.contains("audience:server:client_id")) {
                                    idToken = token;
                                }
                                if (type != null && type.contains("^^snowballing^^")) {
                                    serverAuthCode = token;
                                }
                            }
                            cursor.close();
                        }
                        db.close();
                    }
                } catch (Throwable th) {
                    Log.e("VIRTUALAPPPUBG_GMS", "Error reading authtokens db: " + th);
                }
            }

            if (idToken == null || idToken.isEmpty()) {
                String pkg = (sLastGamePkg != null && !h.t(sLastGamePkg)) ? sLastGamePkg
                        : (context != null ? context.getPackageName() : "");
                if (pkg != null && !h.t(pkg)) {
                    idToken = a.O(email, null);
                }
            }
            if (serverAuthCode == null || serverAuthCode.isEmpty()) {
                serverAuthCode = "4/0A" + playerId + "_virtualapppubg_auth_code";
            }

            JSONObject json = new JSONObject();
            json.put("id", playerId);
            if (idToken != null) json.put("tokenId", idToken);
            json.put("email", email);
            json.put("displayName", displayName);
            json.put("givenName", displayName);
            json.put("familyName", "");
            json.put("photoUrl", JSONObject.NULL);
            if (serverAuthCode != null) json.put("serverAuthCode", serverAuthCode);
            json.put("expirationTime", (System.currentTimeMillis() / 1000) + 86400);
            json.put("obfuscatedIdentifier", playerId);
            JSONArray scopes = new JSONArray();
            scopes.put("openid");
            scopes.put("profile");
            scopes.put("email");
            scopes.put("https://www.googleapis.com/auth/games");
            scopes.put("https://www.googleapis.com/auth/games_lite");
            json.put("grantedScopes", scopes);

            Class<?> accountClass = Class.forName("com.google.android.gms.auth.api.signin.GoogleSignInAccount", true, cl);
            Method zabMethod = accountClass.getDeclaredMethod("zab", new Class[]{String.class});
            zabMethod.setAccessible(true);
            Parcelable result = (Parcelable) zabMethod.invoke(null, new Object[]{json.toString()});

            if (context != null && idToken != null && !idToken.isEmpty()) {
                try {
                    Class<?> storageClass = Class.forName("com.google.android.gms.auth.api.signin.internal.Storage", true, cl);
                    Object storage = storageClass.getMethod("getInstance", new Class[]{Context.class}).invoke(null, new Object[]{context});
                    Class<?> optionsClass = Class.forName("com.google.android.gms.auth.api.signin.GoogleSignInOptions", true, cl);
                    storageClass.getMethod("saveDefaultGoogleSignInAccount", new Class[]{accountClass, optionsClass})
                            .invoke(storage, new Object[]{result, optionsClass.getField("DEFAULT_GAMES_SIGN_IN").get(null)});
                    Log.e("VIRTUALAPPPUBG_GMS", "Saved default GoogleSignInAccount to Storage successfully");
                } catch (Throwable th) {
                    Log.e("VIRTUALAPPPUBG_GMS", "Error saving to Storage: " + th);
                }
            }
            return result;
        } catch (Throwable th) {
            Log.e("VIRTUALAPPPUBG_GMS", "Error in createGoogleSignInAccount: " + th);
            return null;
        }
    }

    static Parcelable createPlayerBufferDataHolder(Context context, ClassLoader cl) {
        try {
            Account account = getPrimaryAccount(context);
            String displayName = "Player";
            String playerId = "104412977246795244961";

            if (account != null) {
                displayName = account.name;
                if (account.name.contains("@")) {
                    displayName = account.name.substring(0, account.name.indexOf("@"));
                }
                if (displayName.length() > 0) {
                    displayName = Character.toUpperCase(displayName.charAt(0))
                            + (displayName.length() > 1 ? displayName.substring(1) : "");
                }
                playerId = "1044" + Math.abs(account.name.hashCode()) + "4961";
                if (context != null) {
                    try {
                        String userId = AccountManager.get(context).getUserData(account, "GoogleUserId");
                        if (userId != null && !userId.isEmpty()) playerId = userId;
                    } catch (Throwable unused) {
                    }
                }
            }

            Method builderMethod = Class.forName("com.google.android.gms.common.data.DataHolder", true, cl)
                    .getMethod("builder", new Class[]{String[].class});

            String[] columns = null;
            try {
                columns = (String[]) Class.forName("com.google.android.gms.games.internal.zze", true, cl)
                        .getField("zzgt").get(null);
            } catch (Throwable unused) {
            }
            if (columns == null || columns.length == 0) {
                columns = new String[]{"external_player_id", "profile_icon_image_id",
                        "profile_hi_res_image_id", "profile_icon_image_uri", "profile_icon_image_url",
                        "profile_hi_res_image_uri", "profile_hi_res_image_url", "profile_name",
                        "last_updated", "is_in_circles", "has_all_public_acls", "has_debug_access",
                        "is_profile_visible", "current_xp_total", "current_level",
                        "current_level_min_xp", "current_level_max_xp", "next_level",
                        "next_level_max_xp", "last_level_up_timestamp", "player_title",
                        "most_recent_external_game_id", "most_recent_game_name",
                        "most_recent_activity_timestamp", "most_recent_game_icon_id",
                        "most_recent_game_icon_uri", "most_recent_game_hi_res_id",
                        "most_recent_game_hi_res_uri", "most_recent_game_featured_id",
                        "most_recent_game_featured_uri", "gamer_tag", "real_name",
                        "banner_image_landscape_id", "banner_image_landscape_uri",
                        "banner_image_landscape_url", "banner_image_portrait_id",
                        "banner_image_portrait_uri", "banner_image_portrait_url",
                        "gamer_friend_status", "gamer_friend_update_timestamp", "is_muted",
                        "total_unlocked_achievements", "played_with_timestamp"};
            }

            Object builder = builderMethod.invoke(null, new Object[]{columns});
            long now = System.currentTimeMillis();
            ContentValues cv = new ContentValues();
            cv.put("external_player_id", playerId);
            cv.put("profile_icon_image_id", 0L);
            cv.put("profile_hi_res_image_id", 0L);
            cv.putNull("profile_icon_image_uri");
            cv.put("profile_icon_image_url", "");
            cv.putNull("profile_hi_res_image_uri");
            cv.put("profile_hi_res_image_url", "");
            cv.put("profile_name", displayName);
            cv.put("last_updated", now);
            cv.put("is_in_circles", 0);
            cv.put("has_all_public_acls", 1);
            cv.put("has_debug_access", 0);
            cv.put("is_profile_visible", 1);
            cv.put("played_with_timestamp", now);
            cv.put("current_xp_total", 0L);
            cv.put("current_level", 1);
            cv.put("current_level_min_xp", 0L);
            cv.put("current_level_max_xp", 1000L);
            cv.put("next_level", 2);
            cv.put("next_level_max_xp", 2000L);
            cv.put("last_level_up_timestamp", now);
            cv.put("player_title", "Player");
            cv.put("most_recent_external_game_id", "com.nautilus.RealCricket3D");
            cv.put("most_recent_game_name", "Real Cricket 20");
            cv.put("most_recent_activity_timestamp", now);
            cv.put("most_recent_game_icon_id", 0L);
            cv.putNull("most_recent_game_icon_uri");
            cv.put("most_recent_game_hi_res_id", 0L);
            cv.putNull("most_recent_game_hi_res_uri");
            cv.put("most_recent_game_featured_id", 0L);
            cv.putNull("most_recent_game_featured_uri");
            cv.put("gamer_tag", displayName);
            cv.put("real_name", displayName);
            cv.put("banner_image_landscape_id", 0L);
            cv.putNull("banner_image_landscape_uri");
            cv.put("banner_image_landscape_url", "");
            cv.put("banner_image_portrait_id", 0L);
            cv.putNull("banner_image_portrait_uri");
            cv.put("banner_image_portrait_url", "");
            cv.put("gamer_friend_status", 0);
            cv.put("gamer_friend_update_timestamp", now);
            cv.put("is_muted", 0);
            cv.put("total_unlocked_achievements", 0);
            builder.getClass().getMethod("withRow", new Class[]{ContentValues.class})
                    .invoke(builder, new Object[]{cv});
            return (Parcelable) builder.getClass().getMethod("build", new Class[]{Integer.TYPE})
                    .invoke(builder, new Object[]{0});
        } catch (Throwable th) {
            Log.e("VIRTUALAPPPUBG_GMS", "createPlayerBufferDataHolder failed: " + th, th);
            return null;
        }
    }

    public static void dumpCallingInfo(boolean debug, Method method, Object[] args) {
        if (!debug) return;
        StringBuilder sb = new StringBuilder(method.getDeclaringClass().getName())
                .append('.').append(method.getName()).append('(');
        if (args != null) {
            for (int i = 0; i < args.length; i++) {
                if (i > 0) sb.append(", ");
                sb.append(args[i]);
            }
        }
        Log.d(TAG, sb.append(')').toString());
    }

    private static void finishObjectHeader(Parcel parcel, int headerPos) {
        int endPos = parcel.dataPosition();
        parcel.setDataPosition(headerPos);
        parcel.writeInt(((endPos - (headerPos + 4)) << 16) | 20293);
        parcel.setDataPosition(endPos);
    }

    public static HackServiceConnection getDelegate(Context context, IServiceConnection conn) {
        if (conn == null) return null;
        if (conn instanceof HackServiceConnection) return (HackServiceConnection) conn;
        IBinder binder = conn.asBinder();
        synchronized (sDelegateMap) {
            HackServiceConnection delegate = sDelegateMap.get(binder);
            if (delegate == null) {
                delegate = new HackServiceConnection(context, conn);
                sDelegateMap.put(binder, delegate);
            }
            return delegate;
        }
    }

    public static IBinder getGmsApiBroker(Context context) {
        if (sGmsApiBroker != null && sGmsApiBroker.isBinderAlive()) {
            return sGmsApiBroker;
        }
        try {
            Intent intent = new Intent();
            intent.setClassName("com.google.android.gms", "com.google.android.gms.chimera.GmsApiService");
            com.virtualapppubg.internal.u2.c manager = com.virtualapppubg.internal.u2.c.c;
            IBinder binder = manager.h().peekService(intent, null);
            if (binder != null && binder.isBinderAlive()) {
                sGmsApiBroker = binder;
                return binder;
            }
        } catch (RemoteException e) {
            g.a(e);
        } catch (Throwable unused) {
        }
        return null;
    }

    public static String getLastGamePkg() {
        return sLastGamePkg;
    }

    public static Account getPrimaryAccount(Context context) {
        if (sActiveAccount != null) return sActiveAccount;
        try {
            Account[] accounts = com.virtualapppubg.internal.u2.b.b.a("com.google");
            if (accounts != null && accounts.length > 0 && accounts[0] != null && accounts[0].name != null) {
                return accounts[0];
            }
        } catch (Throwable unused) {
        }
        if (context == null) {
            context = VirtualCore.getCore().getContext();
        }
        if (context == null) return null;
        try {
            Account[] accounts = AccountManager.get(context).getAccountsByType("com.google");
            if (accounts != null && accounts.length > 0 && accounts[0] != null && accounts[0].name != null) {
                return accounts[0];
            }
        } catch (Throwable unused) {
        }
        return null;
    }

    public static Parcelable getSuccessStatus(ClassLoader cl) {
        Parcelable cached = sSuccessStatus;
        if (cached != null) return cached;
        try {
            Parcelable status = (Parcelable) Class.forName("com.google.android.gms.common.api.Status", true, cl)
                    .getField("RESULT_SUCCESS").get(null);
            sSuccessStatus = status;
            return status;
        } catch (Throwable th) {
            Log.e("VIRTUALAPPPUBG_GMS", "Error getting Status.RESULT_SUCCESS: " + th);
            try {
                Parcelable status = (Parcelable) Class.forName("com.google.android.gms.common.api.Status", true, cl)
                        .getConstructor(new Class[]{Integer.TYPE}).newInstance(new Object[]{0});
                sSuccessStatus = status;
                return status;
            } catch (Throwable th2) {
                Log.e("VIRTUALAPPPUBG_GMS", "Error instantiating Status(0): " + th2);
                return null;
            }
        }
    }

    static boolean handleGetService(Context context, IBinder base, int code, Parcel data,
            Parcel reply, int flags) {
        if (data == null) {
            try { return base.transact(code, data, reply, flags); } catch (RemoteException e) { return false; }
        }
        // First pass: extract serviceId
        int serviceId = -1;
        try {
            int savedPos0 = data.dataPosition();
            data.setDataPosition(0);
            data.enforceInterface("com.google.android.gms.common.internal.IGmsServiceBroker");
            data.readStrongBinder();
            if (data.readInt() != 0) {
                int fieldHeader = (data.readInt() >> 16) & 0xFFFF;
                if (fieldHeader == 0xFFFF) data.readInt();
                data.readInt();
                data.readInt();
                data.readInt();
                serviceId = data.readInt();
            }
            data.setDataPosition(savedPos0);
        } catch (Throwable unused) {
        }

        // Second pass: parse SafeParcel object
        int savedPos = data.dataPosition();
        try {
            data.setDataPosition(0);
            data.enforceInterface("com.google.android.gms.common.internal.IGmsServiceBroker");
            IBinder callbacks = data.readStrongBinder();
            if (data.readInt() == 0) {
                data.setDataPosition(savedPos);
                return base.transact(code, data, reply, flags);
            }
            int objectHeader = data.readInt();
            if ((objectHeader & 0xFFFF) != 20293) {
                data.setDataPosition(savedPos);
                return base.transact(code, data, reply, flags);
            }
            int objectLen = (objectHeader >> 16) & 0xFFFF;
            if (objectLen == 0xFFFF) objectLen = data.readInt();
            int objectEnd = data.dataPosition() + objectLen;

            String hostPkg = VirtualCore.getCore().getHostPkg();
            String callerPkg = (context != null) ? context.getPackageName() : null;

            Parcel newData = Parcel.obtain();
            try {
                newData.writeInterfaceToken("com.google.android.gms.common.internal.IGmsServiceBroker");
                newData.writeStrongBinder(wrapGmsCallbacks(context, callbacks, serviceId));
                newData.writeInt(1);
                int newObjectHeaderPos = newData.dataPosition();
                newData.writeInt(-45243); // placeholder
                newData.writeInt(0);
                int newObjectStart = newData.dataPosition();

                String rewrittenCallerPkg = null;

                // Walk SafeParcel fields
                while (data.dataPosition() < objectEnd && data.dataPosition() < data.dataSize()) {
                    int fieldPos = data.dataPosition();
                    int fieldHeader = data.readInt();
                    int fieldId = fieldHeader & 0xFFFF;
                    int fieldLen = (fieldHeader >> 16) & 0xFFFF;
                    if (fieldLen == 0xFFFF) fieldLen = data.readInt();
                    int valueStart = data.dataPosition();
                    int valueEnd = valueStart + fieldLen;
                    if (valueEnd > objectEnd || valueEnd > data.dataSize()) break;

                    if (fieldId == 4) {
                        // callingPackage field
                        data.setDataPosition(valueStart);
                        String callingPkg = data.readString();
                        Log.e("VIRTUALAPPPUBG_GMS", "handleGetService serviceId=" + serviceId
                                + " appPkg=" + callerPkg + " origCallingPkg=" + callingPkg);
                        if (callingPkg != null && !h.t(callingPkg)) {
                            sLastGamePkg = callingPkg;
                        }
                        // Rewrite for Games service
                        String pkgToWrite = callingPkg;
                        if (isGamesService(serviceId)) {
                            if (pkgToWrite == null || h.t(pkgToWrite)) {
                                String best = sLastGamePkg;
                                if (best != null && !h.t(best)) {
                                    pkgToWrite = best;
                                } else if (callerPkg != null && !h.t(callerPkg)) {
                                    pkgToWrite = callerPkg;
                                }
                                if (pkgToWrite != null && !pkgToWrite.equals(callingPkg)) {
                                    Log.e("VIRTUALAPPPUBG_GMS", "Rewrote Games serviceId=" + serviceId + " callingPackage to: " + pkgToWrite);
                                }
                            } else if (callingPkg.equals("com.google.android.gms")
                                    || callingPkg.equals("com.android.vending")
                                    || callingPkg.startsWith("com.google.android.")) {
                                // keep as-is
                            } else if (isAuthOrGamesService(serviceId)) {
                                // keep as-is
                            }
                        }
                        // Check other package rewrites
                        if (pkgToWrite != null) {
                            if (!pkgToWrite.equals("com.google.android.gms")
                                    && !pkgToWrite.equals("com.android.vending")
                                    && !pkgToWrite.startsWith("com.google.android.")
                                    && !isAuthOrGamesService(serviceId)
                                    && VirtualCore.getCore().isAppInstalled(pkgToWrite)) {
                                pkgToWrite = hostPkg;
                            }
                        }
                        rewrittenCallerPkg = pkgToWrite;
                        writeSafeParcelString(newData, 4, pkgToWrite);
                        if (isAuthOrGamesService(serviceId) && pkgToWrite != null
                                && !h.t(pkgToWrite) && !VirtualCore.getCore().isAppInstalled(pkgToWrite)) {
                            com.virtualapppubg.internal.u2.c.c.o(pkgToWrite);
                        }
                    } else if (fieldId == 7) {
                        // extraArgs bundle
                        data.setDataPosition(valueStart);
                        ClassLoader loader = (context != null) ? context.getClassLoader() : HackServiceConnection.class.getClassLoader();
                        Bundle extraArgs = data.readBundle(loader);
                        if (isGamesService(serviceId) && callerPkg != null && !h.t(callerPkg)) {
                            if (extraArgs == null) extraArgs = new Bundle();
                            String gamePackageName = extraArgs.getString("com.google.android.gms.games.key.gamePackageName");
                            if (gamePackageName == null || gamePackageName.isEmpty()) {
                                String gamePkg;
                                if (sLastGamePkg != null && !h.t(sLastGamePkg)) {
                                    gamePkg = sLastGamePkg;
                                } else if (rewrittenCallerPkg != null && !h.t(rewrittenCallerPkg)) {
                                    gamePkg = rewrittenCallerPkg;
                                } else if (!h.t(callerPkg)) {
                                    gamePkg = callerPkg;
                                } else {
                                    gamePkg = "com.nautilus.RealCricket3D";
                                }
                                extraArgs.putString("com.google.android.gms.games.key.gamePackageName", gamePkg);
                                Log.e("VIRTUALAPPPUBG_GMS", "Injected gamePackageName=" + gamePkg + " into extraArgs for serviceId=" + serviceId);
                            }
                        }
                        if (!isAuthOrGamesService(serviceId) && callerPkg != null
                                && !callerPkg.startsWith("com.google.android.")
                                && !callerPkg.equals("com.android.vending")) {
                            sanitizeBundle(extraArgs, hostPkg, callerPkg);
                        }
                        if (extraArgs != null) {
                            writeSafeParcelBundle(newData, 7, extraArgs);
                        } else {
                            newData.appendFrom(data, fieldPos, valueEnd - fieldPos);
                        }
                    } else if (fieldId == 8 && isGamesService(serviceId)) {
                        // account field
                        data.setDataPosition(valueStart);
                        Account account = null;
                        if (data.dataPosition() < valueEnd) {
                            account = Account.CREATOR.createFromParcel(data);
                        }
                        if (account == null) {
                            Account primaryAccount = getPrimaryAccount(context);
                            writeSafeParcelAccount(newData, 8, primaryAccount);
                            if (primaryAccount != null) {
                                Log.e("VIRTUALAPPPUBG_GMS", "Injected Account " + primaryAccount.name + " into Games serviceId=" + serviceId);
                            }
                        } else {
                            newData.appendFrom(data, fieldPos, valueEnd - fieldPos);
                        }
                    } else if (fieldId == 14) {
                        // callerPackage2 field
                        data.setDataPosition(valueStart);
                        String pkg2 = data.readString();
                        if (pkg2 != null && !pkg2.equals("com.google.android.gms")
                                && !pkg2.equals("com.android.vending")
                                && !pkg2.startsWith("com.google.android.")
                                && !isAuthOrGamesService(serviceId)
                                && (callerPkg == null || (!callerPkg.startsWith("com.google.android.") && !callerPkg.equals("com.android.vending")))
                                && VirtualCore.getCore().isAppInstalled(pkg2)) {
                            writeSafeParcelString(newData, 14, hostPkg);
                        } else if (pkg2 != null && callerPkg != null && pkg2.equals(callerPkg)) {
                            writeSafeParcelString(newData, 14, hostPkg);
                        } else {
                            writeSafeParcelString(newData, 14, pkg2);
                        }
                    } else {
                        // copy field verbatim
                        data.setDataPosition(fieldPos);
                        newData.appendFrom(data, fieldPos, valueEnd - fieldPos);
                    }
                    data.setDataPosition(valueEnd);
                }

                // Fill trailing data beyond object
                int newObjectEnd = newData.dataPosition();
                newData.setDataPosition(newObjectHeaderPos + 4);
                newData.writeInt(newObjectEnd - newObjectStart);
                newData.setDataPosition(newObjectEnd);

                if (data.dataPosition() < data.dataSize()) {
                    newData.appendFrom(data, data.dataPosition(), data.dataSize() - data.dataPosition());
                }

                // Send to real binder
                Parcel tmpReply = Parcel.obtain();
                boolean result = base.transact(code, newData, tmpReply, flags);
                boolean hasError = false;
                if (tmpReply.dataSize() >= 4) {
                    int tp = tmpReply.dataPosition();
                    tmpReply.setDataPosition(0);
                    int firstInt = tmpReply.readInt();
                    hasError = (firstInt != 0);
                    tmpReply.setDataPosition(tp);
                }
                if (result && hasError) {
                    IBinder apibroker = getGmsApiBroker(context);
                    if (apibroker != null && apibroker != base) {
                        newData.setDataPosition(0);
                        boolean r2 = apibroker.transact(code, newData, reply, flags);
                        tmpReply.recycle();
                        newData.recycle();
                        data.setDataPosition(savedPos);
                        return r2;
                    }
                }
                if (reply != null) {
                    reply.appendFrom(tmpReply, 0, tmpReply.dataSize());
                }
                tmpReply.recycle();
                newData.recycle();
                data.setDataPosition(savedPos);
                return result;
            } catch (Throwable th) {
                newData.recycle();
                throw th;
            }
        } catch (Throwable unused) {
            data.setDataPosition(savedPos);
            try { return base.transact(code, data, reply, flags); } catch (RemoteException e) { return false; }
        }
    }

    public static boolean isAuthOrGamesService(int serviceId) {
        return isAuthService(serviceId) || isGamesService(serviceId);
    }

    public static boolean isAuthService(int serviceId) {
        switch (serviceId) {
            case 2: case 9: case 14: case 32: case 40: case 44: case 55: case 91:
            case 124: case 153: case 167: case 179: case 212: case 213: case 215:
            case 224: case 253: case 258: case 267: case 363:
                return true;
            default:
                return false;
        }
    }

    public static boolean isGamesService(int serviceId) {
        return serviceId == 1 || serviceId == 155 || serviceId == 156 || serviceId == 167;
    }

    public static boolean isSignInService(IBinder binder) {
        if (binder == null) return false;
        try {
            String descriptor = binder.getInterfaceDescriptor();
            if (descriptor == null) return false;
            String lower = descriptor.toLowerCase();
            return lower.contains("signin") || lower.contains("identity") || lower.contains("credential");
        } catch (Throwable unused) {
            return false;
        }
    }

    public static HackServiceConnection removeDelegate(IServiceConnection conn) {
        if (conn == null) return null;
        synchronized (sDelegateMap) {
            if (!(conn instanceof HackServiceConnection)) {
                return sDelegateMap.remove(conn.asBinder());
            }
            HackServiceConnection delegate = (HackServiceConnection) conn;
            if (delegate.mConnection != null) {
                sDelegateMap.remove(delegate.mConnection.asBinder());
            }
            return delegate;
        }
    }

    private static void sanitizeBundle(Bundle bundle, String hostPkg, String callerPkg) {
        if (bundle == null) return;
        for (String key : new ArrayList<>(bundle.keySet())) {
            Object value = bundle.get(key);
            if (!(value instanceof String)) continue;
            String strVal = (String) value;
            if ("androidPackageName".equals(key) || "clientPackageName".equals(key)
                    || "api_package".equals(key) || "pkg".equals(key)) {
                bundle.putString(key, hostPkg);
            } else if (callerPkg != null && callerPkg.equals(strVal)) {
                bundle.putString(key, hostPkg);
            } else if (VirtualCore.getCore().isAppInstalled(strVal)) {
                bundle.putString(key, hostPkg);
            }
        }
    }

    public static void setActiveAccount(Account account) {
        sActiveAccount = account;
    }

    public static void setLastGamePkg(String pkg) {
        if (pkg == null || h.t(pkg)) return;
        sLastGamePkg = pkg;
    }

    public static IBinder wrapAuthManagerService(Context context, IBinder binder) {
        if (binder == null) return binder;
        if (binder instanceof AuthManagerServiceProxy) return binder;
        return new AuthManagerServiceProxy(context, binder);
    }

    public static IBinder wrapGamesService(Context context, IBinder binder) {
        if (binder instanceof GamesServiceProxy) return binder;
        return new GamesServiceProxy(context, binder);
    }

    public static IBinder wrapGmsBroker(Context context, IBinder binder) {
        if (binder == null) return binder;
        if (binder instanceof GmsBrokerProxy) return binder;
        return new GmsBrokerProxy(context, binder);
    }

    public static IBinder wrapGmsCallbacks(Context context, IBinder binder, int serviceId) {
        if (binder == null) return binder;
        if (binder instanceof GmsCallbacksProxy) return binder;
        return new GmsCallbacksProxy(context, binder, serviceId);
    }

    public static IBinder wrapSignInCallbacks(Context context, IBinder binder) {
        if (binder == null) return binder;
        if (binder instanceof SignInCallbacksProxy) return binder;
        return new SignInCallbacksProxy(context, binder);
    }

    public static IBinder wrapSignInService(Context context, IBinder binder) {
        if (binder == null) return binder;
        if (binder instanceof SignInServiceProxy) return binder;
        return new SignInServiceProxy(context, binder);
    }

    private static void writeBinderField(Parcel parcel, int fieldId, IBinder binder) {
        int headerPos = parcel.dataPosition();
        parcel.writeInt(0);
        int valueStart = parcel.dataPosition();
        parcel.writeStrongBinder(binder);
        int valueEnd = parcel.dataPosition();
        parcel.setDataPosition(headerPos);
        parcel.writeInt(fieldId | ((valueEnd - valueStart) << 16));
        parcel.setDataPosition(valueEnd);
    }

    private static void writeBooleanField(Parcel parcel, int fieldId, boolean value) {
        parcel.writeInt(fieldId | 262144);
        parcel.writeInt(value ? 1 : 0);
    }

    private static void writeConnectionResultDirect(Parcel parcel, int statusCode) {
        int headerPos = beginObjectHeader(parcel);
        writeIntField(parcel, 1, 1);
        writeIntField(parcel, 2, statusCode);
        finishObjectHeader(parcel, headerPos);
    }

    private static void writeIntField(Parcel parcel, int fieldId, int value) {
        parcel.writeInt(fieldId | 262144);
        parcel.writeInt(value);
    }

    private static void writeResolveAccountResponseDirect(Parcel parcel, IBinder accountAccessor) {
        int headerPos = beginObjectHeader(parcel);
        writeIntField(parcel, 1, 1);
        writeBinderField(parcel, 2, accountAccessor);
        int connResultHeaderPos = parcel.dataPosition();
        parcel.writeInt(0);
        int connResultStart = parcel.dataPosition();
        writeConnectionResultDirect(parcel, 0);
        int connResultEnd = parcel.dataPosition();
        parcel.setDataPosition(connResultHeaderPos);
        parcel.writeInt(((connResultEnd - connResultStart) << 16) | 3);
        parcel.setDataPosition(connResultEnd);
        writeBooleanField(parcel, 4, false);
        writeBooleanField(parcel, 5, false);
        finishObjectHeader(parcel, headerPos);
    }

    private static void writeSafeParcelAccount(Parcel parcel, int fieldId, Account account) {
        if (account == null) return;
        parcel.writeInt(fieldId | (-65536));
        int lenPos = parcel.dataPosition();
        parcel.writeInt(0);
        int valueStart = parcel.dataPosition();
        account.writeToParcel(parcel, 0);
        int valueEnd = parcel.dataPosition();
        parcel.setDataPosition(lenPos);
        parcel.writeInt(valueEnd - valueStart);
        parcel.setDataPosition(valueEnd);
    }

    private static void writeSafeParcelBundle(Parcel parcel, int fieldId, Bundle bundle) {
        if (bundle == null) return;
        parcel.writeInt(fieldId | (-65536));
        int lenPos = parcel.dataPosition();
        parcel.writeInt(0);
        int valueStart = parcel.dataPosition();
        parcel.writeBundle(bundle);
        int valueEnd = parcel.dataPosition();
        parcel.setDataPosition(lenPos);
        parcel.writeInt(valueEnd - valueStart);
        parcel.setDataPosition(valueEnd);
    }

    private static void writeSafeParcelString(Parcel parcel, int fieldId, String str) {
        if (str == null) return;
        parcel.writeInt(fieldId | (-65536));
        int lenPos = parcel.dataPosition();
        parcel.writeInt(0);
        int valueStart = parcel.dataPosition();
        parcel.writeString(str);
        int valueEnd = parcel.dataPosition();
        parcel.setDataPosition(lenPos);
        parcel.writeInt(valueEnd - valueStart);
        parcel.setDataPosition(valueEnd);
    }

    static boolean writeSignInResponse(Parcel parcel, Account account, ClassLoader cl) {
        try {
            Class<?> connResultClass = Class.forName("com.google.android.gms.common.ConnectionResult", true, cl);
            Object successResult = null;
            try {
                successResult = connResultClass.getField("RESULT_SUCCESS").get(null);
            } catch (Throwable unused) {
            }
            if (successResult == null) {
                for (Constructor<?> ctor : connResultClass.getDeclaredConstructors()) {
                    Class<?>[] params = ctor.getParameterTypes();
                    if (params.length == 1 && params[0] == Integer.TYPE) {
                        ctor.setAccessible(true);
                        successResult = ctor.newInstance(0);
                        break;
                    }
                    if (params.length == 2 && params[0] == Integer.TYPE && params[1] == PendingIntent.class) {
                        ctor.setAccessible(true);
                        successResult = ctor.newInstance(0, null);
                        break;
                    }
                    if (params.length == 3 && params[0] == Integer.TYPE && params[1] == PendingIntent.class && params[2] == String.class) {
                        ctor.setAccessible(true);
                        successResult = ctor.newInstance(0, null, null);
                        break;
                    }
                }
            }
            if (successResult != null) {
                IBinder accountAccessor = createAccountAccessor(account);
                Class<?> zavClass = Class.forName("com.google.android.gms.common.internal.zav", true, cl);
                Constructor<?> zavCtor = zavClass.getDeclaredConstructor(
                        Integer.TYPE, IBinder.class, connResultClass, Boolean.TYPE, Boolean.TYPE);
                zavCtor.setAccessible(true);
                Object resolveAccountResponse = zavCtor.newInstance(1, accountAccessor, successResult, Boolean.FALSE, Boolean.FALSE);
                Constructor<?> zakCtor = Class.forName("com.google.android.gms.signin.internal.zak", true, cl)
                        .getDeclaredConstructor(Integer.TYPE, connResultClass, zavClass);
                zakCtor.setAccessible(true);
                Parcelable signInResult = (Parcelable) zakCtor.newInstance(1, successResult, resolveAccountResponse);
                parcel.writeInt(1);
                signInResult.writeToParcel(parcel, 0);
                return true;
            }
        } catch (Throwable th) {
            Log.e("VIRTUALAPPPUBG_GMS", "Reflection writeSignInResponse failed, using direct wire: " + th);
        }
        try {
            writeSignInResponseDirect(parcel, account);
            Log.e("VIRTUALAPPPUBG_GMS", "Successfully wrote SignInResponse via direct wire format!");
            return true;
        } catch (Throwable th) {
            Log.e("VIRTUALAPPPUBG_GMS", "Direct wire writeSignInResponse failed: " + th);
            return false;
        }
    }

    private static void writeSignInResponseDirect(Parcel parcel, Account account) {
        parcel.writeInt(1);
        int objectHeaderPos = beginObjectHeader(parcel);
        writeIntField(parcel, 1, 1);
        int connResultHeaderPos = parcel.dataPosition();
        parcel.writeInt(0);
        int connResultStart = parcel.dataPosition();
        writeConnectionResultDirect(parcel, 0);
        int connResultEnd = parcel.dataPosition();
        parcel.setDataPosition(connResultHeaderPos);
        parcel.writeInt(((connResultEnd - connResultStart) << 16) | 2);
        parcel.setDataPosition(connResultEnd);
        int resolveHeaderPos = parcel.dataPosition();
        parcel.writeInt(0);
        int resolveStart = parcel.dataPosition();
        writeResolveAccountResponseDirect(parcel, createAccountAccessor(account));
        int resolveEnd = parcel.dataPosition();
        parcel.setDataPosition(resolveHeaderPos);
        parcel.writeInt(((resolveEnd - resolveStart) << 16) | 3);
        parcel.setDataPosition(resolveEnd);
        finishObjectHeader(parcel, objectHeaderPos);
    }

    static void writeStatusDirect(Parcel parcel, int statusCode) {
        int headerPos = beginObjectHeader(parcel);
        writeIntField(parcel, 1, 1);
        writeIntField(parcel, 2, statusCode);
        finishObjectHeader(parcel, headerPos);
    }

    public void connected(ComponentName componentName, IBinder binder) {
        connectedInternal(componentName, binder, false);
    }

    public IServiceConnection getBaseConnection() {
        return this.mConnection;
    }

    @Override
    public boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
        if (code == IBinder.FIRST_CALL_TRANSACTION) {
            try {
                data.enforceInterface(IServiceConnection.Stub.DESCRIPTOR);
                ComponentName componentName = data.readInt() != 0
                        ? ComponentName.CREATOR.createFromParcel(data) : null;
                IBinder service = data.readStrongBinder();
                if (c.k()) {
                    data.readStrongBinder();
                }
                connectedInternal(componentName, service, data.dataAvail() > 0 && data.readInt() != 0);
                return true;
            } catch (Throwable unused) {
            }
        }
        return super.onTransact(code, data, reply, flags);
    }

    public void connected(ComponentName componentName, IBinder binder, Object extra, boolean dead) {
        connectedInternal(componentName, binder, dead);
    }

    @Override
    public void connected(ComponentName componentName, IBinder binder, boolean dead) {
        connectedInternal(componentName, binder, dead);
    }
}
