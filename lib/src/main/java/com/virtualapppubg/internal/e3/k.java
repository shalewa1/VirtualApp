package com.virtualapppubg.internal.e3;

import android.content.pm.PermissionGroupInfo;

/** Real name: PackageParser.PermissionGroup. */

public final class k extends e {
    public final PermissionGroupInfo g;

    public k(g gVar) {
        super(gVar);
        this.g = new PermissionGroupInfo();
    }

    public final String toString() {
        StringBuilder sb = new StringBuilder("PermissionGroup{");
        sb.append(Integer.toHexString(System.identityHashCode(this)));
        sb.append(" ");
        return sb.append(this.g.name).append("}").toString();
    }
}
