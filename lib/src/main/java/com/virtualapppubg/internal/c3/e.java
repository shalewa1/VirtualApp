package com.virtualapppubg.internal.c3;

import android.accounts.AuthenticatorDescription;
import android.content.ComponentName;

/** Real name: RegisteredServicesCache.ServiceInfo. */

public final class e {
    public final Object a;
    public final ComponentName b;
    public final int c;

    public e(AuthenticatorDescription authenticatorDescription, ComponentName componentName, int i) {
        this.a = authenticatorDescription;
        this.b = componentName;
        this.c = i;
    }

    public final String toString() {
        return "ServiceInfo: " + this.a + ", " + this.b + ", uid " + this.c;
    }
}
