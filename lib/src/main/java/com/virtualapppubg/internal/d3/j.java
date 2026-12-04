package com.virtualapppubg.internal.d3;

import android.app.IServiceConnection;
import android.os.IBinder;

/** Real name: ServiceRecord connection DeathRecipient (when the binder dies, removes the IServiceConnection from its IntentBindRecord). */

public final class j implements IBinder.DeathRecipient {
    public final k a;
    public final IServiceConnection b;

    public j(k kVar, IServiceConnection iServiceConnection) {
        this.a = kVar;
        this.b = iServiceConnection;
    }

    @Override // android.os.IBinder.DeathRecipient
    public final void binderDied() {
        k kVar = this.a;
        IServiceConnection iServiceConnection = this.b;
        kVar.c(iServiceConnection);
        iServiceConnection.asBinder().unlinkToDeath(this, 0);
    }
}
