package com.virtualapppubg.service.pm;

import com.virtualapppubg.internal.e3.m;

public final class PackageParser$ServiceIntentInfo extends PackageParser$IntentInfo {
    public final m e;

    public PackageParser$ServiceIntentInfo(m mVar) {
        this.e = mVar;
    }

    public final String toString() {
        StringBuilder sb = new StringBuilder("ServiceIntentInfo{");
        sb.append(Integer.toHexString(System.identityHashCode(this)));
        sb.append(" ");
        return sb.append(this.e.g.name).append("}").toString();
    }
}
