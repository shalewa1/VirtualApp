package com.virtualapppubg.service;

import android.content.Context;
import android.os.Bundle;
import android.os.IBinder;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.stub.KeepService;
import com.virtualapppubg.service.account.VAccountManagerService;
import com.virtualapppubg.service.am.VActivityManagerService;
import com.virtualapppubg.service.filter.IntentFilterService;
import com.virtualapppubg.service.interfaces.IServiceFetcher;
import com.virtualapppubg.service.pm.VAppManagerService;
import com.virtualapppubg.service.pm.VPackageManagerService;

public final class BinderProvider extends com.virtualapppubg.internal.x2.a {
    private final ServiceFetcher mServiceFetcher = new ServiceFetcher();

    public class ServiceFetcher extends IServiceFetcher.Stub {
        private ServiceFetcher() {
        }

        @Override // com.virtualapppubg.service.interfaces.IServiceFetcher
        public void addService(String str, IBinder iBinder) {
            if (str == null || iBinder == null) {
                return;
            }
            com.virtualapppubg.internal.b3.c.a.put(str, iBinder);
        }

        @Override // com.virtualapppubg.service.interfaces.IServiceFetcher
        public IBinder getService(String str) {
            if (str != null) {
                return (IBinder) com.virtualapppubg.internal.b3.c.a.get(str);
            }
            return null;
        }

        @Override // com.virtualapppubg.service.interfaces.IServiceFetcher
        public void removeService(String str) {
            if (str != null) {
            }
        }
    }

    private void addService(String str, IBinder iBinder) {
        com.virtualapppubg.internal.b3.c.a.put(str, iBinder);
    }

    @Override // android.content.ContentProvider
    public Bundle call(String str, String str2, Bundle bundle) {
        if (str.equals("VA|_initService_")) {
            return null;
        }
        Bundle bundle2 = new Bundle();
        com.virtualapppubg.internal.w2.c.r(bundle2, this.mServiceFetcher);
        return bundle2;
    }

    @Override // com.virtualapppubg.internal.x2.a, android.content.ContentProvider
    public boolean onCreate() {
        Context context = getContext();
        try {
            KeepService.startup(context);
        } catch (Throwable unused) {
        }
        if (!VirtualCore.getCore().isStartup()) {
            return true;
        }
        try {
            com.virtualapppubg.internal.b3.a aVar = com.virtualapppubg.internal.b3.a.a;
            VPackageManagerService.systemReady();
            addService("package", VPackageManagerService.getService());
            VAppManagerService.systemReady();
            addService("app", VAppManagerService.getService());
            VActivityManagerService.systemReady(context);
            addService("activity", VActivityManagerService.getService());
            VAccountManagerService.systemReady(context);
            addService("account", VAccountManagerService.getSingleton());
            addService("intent_filter", IntentFilterService.getService());
        } catch (Throwable unused2) {
        }
        return true;
    }
}
