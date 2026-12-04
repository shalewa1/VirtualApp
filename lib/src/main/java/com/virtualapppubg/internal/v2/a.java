package com.virtualapppubg.internal.v2;

import android.os.IBinder;

public final class a implements IBinder.DeathRecipient {
    public final /* synthetic */ IBinder a;

    public a(IBinder iBinder) {
        this.a = iBinder;
    }

    @Override // android.os.IBinder.DeathRecipient
    public final void binderDied() {
        try {
            this.a.unlinkToDeath(this, 0);
        } catch (Throwable unused) {
        }
        synchronized (b.class) {
            b.a();
        }
    }
}
