package com.virtualapppubg.service.pm;

import com.virtualapppubg.internal.e3.d;

public final class PackageParser$ActivityIntentInfo extends PackageParser$IntentInfo {
    public final d e;

    public PackageParser$ActivityIntentInfo(d dVar) {
        this.e = dVar;
    }

    public final String toString() {
        StringBuilder sb = new StringBuilder("ActivityIntentInfo{");
        sb.append(Integer.toHexString(System.identityHashCode(this)));
        sb.append(" ");
        return sb.append(this.e.g.name).append("}").toString();
    }
}
