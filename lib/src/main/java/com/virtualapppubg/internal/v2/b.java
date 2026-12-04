package com.virtualapppubg.internal.v2;

import android.content.Context;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.internal.b3.c;
import com.virtualapppubg.service.interfaces.IServiceFetcher;
import java.util.concurrent.ConcurrentHashMap;

public abstract class b {
    public static IServiceFetcher a;
    public static final ConcurrentHashMap b = new ConcurrentHashMap();

    public static synchronized void a() {
        a = null;
        b.clear();
    }

    public static IBinder b(String str) {
        if (VirtualCore.getCore().isServiceProcess()) {
            return (IBinder) c.a.get(str);
        }
        ConcurrentHashMap concurrentHashMap = b;
        IBinder iBinder = (IBinder) concurrentHashMap.get(str);
        if (iBinder != null && iBinder.isBinderAlive()) {
            return iBinder;
        }
        IServiceFetcher iServiceFetcherD = d();
        if (iServiceFetcherD != null) {
            try {
                IBinder service = iServiceFetcherD.getService(str);
                if (service != null && service.isBinderAlive()) {
                    concurrentHashMap.put(str, service);
                    return service;
                }
            } catch (RemoteException unused) {
            }
        }
        a();
        IServiceFetcher iServiceFetcherD2 = d();
        if (iServiceFetcherD2 == null) {
            return null;
        }
        try {
            IBinder service2 = iServiceFetcherD2.getService(str);
            if (service2 != null && service2.isBinderAlive()) {
                concurrentHashMap.put(str, service2);
            }
            return service2;
        } catch (RemoteException unused2) {
            return null;
        }
    }

    public static String c() {
        return VirtualCore.getCore().getHostPkg() + ".virtual.service.BinderProvider";
    }

    public static synchronized IServiceFetcher d() {
        IBinder iBinderH;
        try {
            IServiceFetcher iServiceFetcher = a;
            if (iServiceFetcher == null || !iServiceFetcher.asBinder().isBinderAlive()) {
                a = null;
                try {
                    Context context = VirtualCore.getCore().getContext();
                    if (context == null) {
                        return null;
                    }
                    Bundle bundleM = com.virtualapppubg.internal.z2.a.m(c(), context, "@", new Bundle());
                    if (bundleM != null && (iBinderH = com.virtualapppubg.internal.w2.c.h(bundleM)) != null) {
                        try {
                            iBinderH.linkToDeath(new a(iBinderH), 0);
                        } catch (RemoteException unused) {
                        }
                        a = IServiceFetcher.Stub.asInterface(iBinderH);
                    }
                } catch (Throwable unused2) {
                }
            }
            return a;
        } catch (Throwable th) {
            throw th;
        }
    }
}
