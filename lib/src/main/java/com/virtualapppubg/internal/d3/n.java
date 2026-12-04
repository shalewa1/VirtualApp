package com.virtualapppubg.internal.d3;

import android.content.Intent;
import android.content.pm.ServiceInfo;
import com.virtualapppubg.service.am.ProcessRecord;
import com.virtualapppubg.service.am.VActivityManagerService;

/** Real name: VActivityManagerService startService Runnable (calls dispatchStartService). */

public final class n implements Runnable {
    public final /* synthetic */ ProcessRecord a;
    public final /* synthetic */ l b;
    public final /* synthetic */ ServiceInfo c;
    public final /* synthetic */ Intent d;
    public final /* synthetic */ boolean e;
    public final /* synthetic */ VActivityManagerService f;

    public n(VActivityManagerService vActivityManagerService, ProcessRecord processRecord, l lVar, ServiceInfo serviceInfo, Intent intent, boolean z) {
        this.f = vActivityManagerService;
        this.a = processRecord;
        this.b = lVar;
        this.c = serviceInfo;
        this.d = intent;
        this.e = z;
    }

    @Override // java.lang.Runnable
    public final void run() {
        this.f.dispatchStartService(this.a, this.b, this.c, this.d, this.e);
    }
}
