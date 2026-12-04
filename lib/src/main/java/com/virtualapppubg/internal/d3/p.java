package com.virtualapppubg.internal.d3;

import android.content.ContentProviderClient;
import android.content.pm.ProviderInfo;
import android.os.Bundle;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.service.am.ProcessRecord;

/** Real name: VActivityManagerService initProcess Runnable (calls the stub provider method "VA|_initProcess_" through z2.a.m). */

public final class p implements Runnable {
    public final /* synthetic */ m a;
    public final /* synthetic */ ProcessRecord b;

    public p(m mVar, ProcessRecord processRecord) {
        this.a = mVar;
        this.b = processRecord;
    }

    @Override // java.lang.Runnable
    public final void run() {
        ContentProviderClient contentProviderClientAcquireUnstableContentProviderClient;
        m mVar = this.a;
        ProviderInfo providerInfo = mVar.b;
        if (providerInfo == null || providerInfo.authority == null) {
            contentProviderClientAcquireUnstableContentProviderClient = null;
        } else {
            try {
                contentProviderClientAcquireUnstableContentProviderClient = VirtualCore.getCore().getContext().getContentResolver().acquireUnstableContentProviderClient(mVar.b.authority);
            } catch (Throwable unused) {
                contentProviderClientAcquireUnstableContentProviderClient = null;
            }
        }
        Bundle bundle = new Bundle();
        com.virtualapppubg.internal.w2.c.r(bundle, this.b);
        com.virtualapppubg.internal.z2.a.m(mVar.b.authority, VirtualCore.getCore().getContext(), "VA|_initProcess_", bundle);
        if (contentProviderClientAcquireUnstableContentProviderClient != null) {
            try {
                contentProviderClientAcquireUnstableContentProviderClient.release();
            } catch (Throwable unused2) {
            }
        }
    }
}
