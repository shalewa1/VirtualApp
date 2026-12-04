package com.virtualapppubg.internal.u2;

import android.app.Activity;
import android.app.IServiceConnection;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.IBinder;
import android.os.RemoteException;
import com.virtualapppubg.helper.proto.VActRedirectResult;
import com.virtualapppubg.helper.proto.VRedirectActRequest;
import com.virtualapppubg.internal.p2.g;
import com.virtualapppubg.service.IActivityManager;
import java.util.ArrayList;
import java.util.HashMap;

/** Real name: VActivityManager (client facade of the activity service). */

public final class c {
    public static final c c;
    public IActivityManager a;
    public HashMap b;

    static {
        c cVar = new c();
        cVar.b = new HashMap(6);
        c = cVar;
    }

    public static c g() {
        return c;
    }

    public final void a() {
        try {
            h().appDoneExecuting();
        } catch (RemoteException unused) {
        }
    }

    public final int b(IBinder iBinder, IBinder iBinder2, Intent intent, String str, IServiceConnection.Stub stub, int i) {
        try {
            return h().bindService(iBinder, iBinder2, intent, str, stub, i);
        } catch (RemoteException e) {
            g.a(e);
            throw null;
        }
    }

    public final ActivityInfo c(IBinder iBinder) {
        try {
            return h().getActivityInfo(iBinder);
        } catch (RemoteException e) {
            g.a(e);
            throw null;
        }
    }

    public final a d(IBinder iBinder) {
        if (iBinder == null) {
            return null;
        }
        return (a) this.b.get(iBinder);
    }

    public final ActivityInfo e(IBinder iBinder) {
        try {
            return h().getCallingActivity(iBinder);
        } catch (RemoteException e) {
            g.a(e);
            throw null;
        }
    }

    public final android.app.IActivityManager.ContentProviderHolder f(String str) {
        try {
            return h().getContentProvider(str);
        } catch (RemoteException e) {
            g.a(e);
            throw null;
        }
    }

    public final IActivityManager h() {
        IBinder iBinderAsBinder;
        IBinder iBinderAsBinder2;
        IActivityManager iActivityManager = this.a;
        if (iActivityManager == null || (iBinderAsBinder2 = iActivityManager.asBinder()) == null || !iBinderAsBinder2.isBinderAlive()) {
            synchronized (c.class) {
                IActivityManager iActivityManager2 = this.a;
                if (iActivityManager2 == null || (iBinderAsBinder = iActivityManager2.asBinder()) == null || !iBinderAsBinder.isBinderAlive()) {
                    this.a = IActivityManager.Stub.asInterface(com.virtualapppubg.internal.v2.b.b("activity"));
                }
            }
        }
        return this.a;
    }

    public final boolean i(String str) {
        try {
            return h().isAppProcess(str);
        } catch (RemoteException e) {
            g.a(e);
            throw null;
        }
    }

    public final a j(Activity activity) {
        Intent intent = activity.getIntent();
        if (intent == null) {
            return null;
        }
        ActivityInfo activityInfo = (ActivityInfo) intent.getParcelableExtra("V.Extra.TargetActivityInfo");
        ActivityInfo activityInfo2 = (ActivityInfo) intent.getParcelableExtra("V.Extra.Caller");
        if (activityInfo == null) {
            try {
                activityInfo = (ActivityInfo) com.virtualapppubg.internal.z2.b.i(activity).f("mActivityInfo");
            } catch (Exception unused) {
            }
        }
        IBinder activityToken = activityToken(activity);
        a aVar = new a();
        aVar.a = activityInfo;
        aVar.b = intent;
        this.b.put(activityToken, aVar);
        try {
            h().onActivityCreated(activityToken(activity), activityInfo, activityInfo2, activity.getTaskId());
        } catch (RemoteException unused2) {
        }
        return aVar;
    }

    public final void k(Activity activity) {
        IBinder activityToken = activityToken(activity);
        this.b.remove(activityToken);
        try {
            h().onActivityDestroyed(activityToken);
        } catch (RemoteException unused) {
        }
    }

    public final void l(Activity activity) {
        try {
            h().onActivityResumed(activityToken(activity));
        } catch (RemoteException unused) {
        }
    }

    public final void m(ArrayList arrayList) {
        try {
            h().publishContentProviders(arrayList);
        } catch (RemoteException unused) {
        }
    }

    public final VActRedirectResult n(VRedirectActRequest vRedirectActRequest) {
        for (int i = 0; i < 2; i++) {
            try {
                IActivityManager iActivityManagerH = h();
                if (iActivityManagerH != null) {
                    return iActivityManagerH.redirectTargetActivity(vRedirectActRequest);
                }
                continue;
            } catch (RemoteException e) {
                this.a = null;
                com.virtualapppubg.internal.v2.b.a();
                if (i == 1) {
                    g.a(e);
                    throw null;
                }
            }
        }
        return null;
    }

    public final void o(String str) {
        try {
            h().setLastPendingCaller(str);
        } catch (Throwable unused) {
        }
    }

    public final ComponentName p(IBinder iBinder, Intent intent, String str) {
        try {
            return h().startService(iBinder, intent, str);
        } catch (RemoteException e) {
            g.a(e);
            throw null;
        }
    }

    public final int q(IBinder iBinder, Intent intent, String str) {
        try {
            return h().stopService(iBinder, intent, str);
        } catch (RemoteException e) {
            g.a(e);
            throw null;
        }
    }

    /** Activity.getActivityToken() is a hidden framework API. */
    private static IBinder activityToken(Activity activity) {
        try {
            return (IBinder) Activity.class.getMethod("getActivityToken").invoke(activity);
        } catch (Throwable th) {
            return null;
        }
    }
}
