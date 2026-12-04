package com.virtualapppubg.internal.c3;

/** Real name: RegisteredServicesCache listener Runnable (delivers onServiceChanged). */

public final class d implements Runnable {
    public final /* synthetic */ g a;
    public final /* synthetic */ Object b;
    public final /* synthetic */ boolean c;
    public final /* synthetic */ f d;

    public d(f fVar, g gVar, Object obj, boolean z) {
        this.d = fVar;
        this.a = gVar;
        this.b = obj;
        this.c = z;
    }

    @Override // java.lang.Runnable
    public final void run() {
        this.a.onServiceChanged(this.b, this.c);
    }
}
