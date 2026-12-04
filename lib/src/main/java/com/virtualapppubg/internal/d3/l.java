package com.virtualapppubg.internal.d3;

import android.app.IApplicationThread;
import android.app.IServiceConnection;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Binder;
import android.os.IBinder;
import com.virtualapppubg.client.IVClient;
import java.util.ArrayList;
import java.util.HashMap;

/** Real name: ServiceRecord. */

public final class l {
    public long b;
    public long c;
    public int d;
    public ServiceInfo e;
    public Binder f;
    public int g;
    public IBinder h;
    public IApplicationThread i;
    public IVClient j;
    public final ArrayList<k> a = new ArrayList<>();
    public boolean k = false;
    public boolean l = false;
    public final HashMap m = new HashMap();

    public final void a(Intent intent, IServiceConnection iServiceConnection) {
        if (intent == null) {
            return;
        }
        k kVarB = b(intent);
        if (kVarB != null) {
            if (iServiceConnection == null || !iServiceConnection.asBinder().isBinderAlive()) {
                return;
            }
            kVarB.a(iServiceConnection);
            return;
        }
        k kVar = new k();
        kVar.a = new ArrayList();
        kVar.b = intent;
        if (iServiceConnection != null && iServiceConnection.asBinder().isBinderAlive()) {
            kVar.a(iServiceConnection);
        }
        synchronized (this.a) {
            this.a.add(kVar);
        }
    }

    public final k b(Intent intent) {
        if (intent == null) {
            return null;
        }
        synchronized (this.a) {
            try {
                for (k kVar : this.a) {
                    Intent intent2 = kVar.b;
                    if (intent2 != null && intent2.filterEquals(intent)) {
                        return kVar;
                    }
                }
                return null;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public final ArrayList c() {
        ArrayList arrayList = new ArrayList();
        synchronized (this.a) {
            try {
                for (k kVar : this.a) {
                    if (kVar.a.size() > 0) {
                        arrayList.addAll(kVar.a);
                    }
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        return arrayList;
    }

    public final ArrayList d(Intent intent) {
        ArrayList arrayList = new ArrayList();
        synchronized (this.a) {
            try {
                k kVarB = b(intent);
                if (kVarB == null && this.a.size() == 1) {
                    kVarB = (k) this.a.get(0);
                }
                if (kVarB != null) {
                    arrayList.addAll(kVarB.a);
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        return arrayList;
    }

    public final IBinder e(Intent intent) {
        if (intent == null) {
            return null;
        }
        synchronized (this.m) {
            try {
                IBinder iBinder = (IBinder) this.m.get(new Intent.FilterComparison(intent));
                if (iBinder == null || iBinder.isBinderAlive()) {
                    return iBinder;
                }
                this.m.remove(new Intent.FilterComparison(intent));
                return null;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public final Intent f(IServiceConnection iServiceConnection) {
        Intent intent;
        synchronized (this.a) {
            try {
                ArrayList arrayList = new ArrayList();
                intent = null;
                for (k kVar : this.a) {
                    if (kVar.b(iServiceConnection)) {
                        kVar.c(iServiceConnection);
                        intent = kVar.b;
                    }
                    if (kVar.a.size() <= 0) {
                        arrayList.add(kVar);
                    }
                }
                this.a.removeAll(arrayList);
            } catch (Throwable th) {
                throw th;
            }
        }
        return intent;
    }

    public final void g(Intent intent, IBinder iBinder) {
        if (intent == null) {
            return;
        }
        synchronized (this.m) {
            try {
                if (iBinder == null) {
                    this.m.remove(new Intent.FilterComparison(intent));
                } else {
                    this.m.put(new Intent.FilterComparison(intent), iBinder);
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }
}
