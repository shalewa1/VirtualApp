package com.virtualapppubg.internal.e3;

import android.content.pm.ComponentInfo;
import android.content.pm.ServiceInfo;

/** Real name: PackageParser.Service. */

public final class m extends e {
    public final ServiceInfo g;

    public m(h hVar, ServiceInfo serviceInfo) {
        super(hVar, (ComponentInfo) serviceInfo);
        this.g = serviceInfo;
        serviceInfo.applicationInfo = hVar.a.a;
    }

    public final String toString() {
        return "Service{" + Integer.toHexString(System.identityHashCode(this)) + " " + c() + "}";
    }
}
