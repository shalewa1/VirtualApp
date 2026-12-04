package com.virtualapppubg.internal.e3;

import android.content.pm.InstrumentationInfo;

/** Real name: PackageParser.Instrumentation. */

public final class f extends e {
    public final InstrumentationInfo g;

    public f(i iVar, InstrumentationInfo instrumentationInfo) {
        super(iVar, instrumentationInfo);
        this.g = instrumentationInfo;
    }

    public final String toString() {
        return "Instrumentation{" + Integer.toHexString(System.identityHashCode(this)) + " " + c() + "}";
    }
}
