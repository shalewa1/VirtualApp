package com.virtualapppubg.internal.e3;

import android.content.pm.ComponentInfo;
import android.content.pm.ProviderInfo;

/** Real name: PackageParser.Provider. */

public final class l extends e {
    public final ProviderInfo g;

    public l(h hVar, ProviderInfo providerInfo) {
        super(hVar, (ComponentInfo) providerInfo);
        this.g = providerInfo;
        providerInfo.applicationInfo = hVar.a.a;
    }

    public final String toString() {
        StringBuilder sb = new StringBuilder(128);
        sb.append("Provider{");
        sb.append(Integer.toHexString(System.identityHashCode(this)));
        sb.append(' ');
        a(sb);
        sb.append('}');
        return sb.toString();
    }
}
