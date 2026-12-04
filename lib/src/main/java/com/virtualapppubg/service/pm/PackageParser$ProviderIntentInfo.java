package com.virtualapppubg.service.pm;

import com.virtualapppubg.internal.e3.l;

public final class PackageParser$ProviderIntentInfo extends PackageParser$IntentInfo {
    public final l e;

    public PackageParser$ProviderIntentInfo(l lVar) {
        this.e = lVar;
    }

    public final String toString() {
        StringBuilder sb = new StringBuilder(128);
        sb.append("ProviderIntentInfo{");
        sb.append(Integer.toHexString(System.identityHashCode(this)));
        sb.append(' ');
        this.e.a(sb);
        sb.append('}');
        return sb.toString();
    }
}
