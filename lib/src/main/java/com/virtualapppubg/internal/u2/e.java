package com.virtualapppubg.internal.u2;

import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.ProviderInfo;
import android.os.IBinder;
import android.os.RemoteException;
import com.virtualapppubg.internal.p2.g;
import com.virtualapppubg.service.IPackageManager;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/** Real name: VPackageManager (client facade of the package service). */

public final class e {
    public static final e d = new e();
    public IPackageManager a;
    public final ConcurrentHashMap b = new ConcurrentHashMap();
    public final ConcurrentHashMap c = new ConcurrentHashMap();

    public static e a() {
        return d;
    }

    public final synchronized IPackageManager b() {
        IBinder iBinderAsBinder;
        IBinder iBinderAsBinder2;
        IPackageManager iPackageManager = this.a;
        if (iPackageManager == null || (iBinderAsBinder = iPackageManager.asBinder()) == null || !iBinderAsBinder.isBinderAlive()) {
            synchronized (e.class) {
                IPackageManager iPackageManager2 = this.a;
                if (iPackageManager2 == null || (iBinderAsBinder2 = iPackageManager2.asBinder()) == null || !iBinderAsBinder2.isBinderAlive()) {
                    this.a = IPackageManager.Stub.asInterface(com.virtualapppubg.internal.v2.b.b("package"));
                }
            }
        }
        return this.a;
    }

    public final PackageInfo c(String str, int i) {
        ConcurrentHashMap concurrentHashMap = this.c;
        if (str != null) {
            PackageInfo packageInfo = (PackageInfo) concurrentHashMap.get(str + "#" + i);
            if (packageInfo != null) {
                return packageInfo;
            }
        }
        for (int i2 = 0; i2 < 2; i2++) {
            try {
                IPackageManager iPackageManagerB = b();
                if (iPackageManagerB != null) {
                    PackageInfo packageInfo2 = iPackageManagerB.getPackageInfo(str, i);
                    if (packageInfo2 != null && str != null) {
                        concurrentHashMap.put(str + "#" + i, packageInfo2);
                    }
                    return packageInfo2;
                }
                continue;
            } catch (RemoteException unused) {
                this.a = null;
                com.virtualapppubg.internal.v2.b.a();
            }
        }
        return null;
    }

    public final List d(Intent intent, String str, int i) {
        for (int i2 = 0; i2 < 2; i2++) {
            try {
                IPackageManager iPackageManagerB = b();
                if (iPackageManagerB != null) {
                    return iPackageManagerB.queryIntentActivities(intent, str, i);
                }
                continue;
            } catch (RemoteException unused) {
                this.a = null;
                com.virtualapppubg.internal.v2.b.a();
            }
        }
        return Collections.emptyList();
    }

    public final List e(String str) {
        try {
            return b().queryReceivers(str, 0);
        } catch (RemoteException e) {
            g.a(e);
            throw null;
        }
    }

    public final ProviderInfo f(String str, int i) {
        try {
            return b().resolveContentProvider(str, i);
        } catch (RemoteException e) {
            g.a(e);
            throw null;
        }
    }
}
