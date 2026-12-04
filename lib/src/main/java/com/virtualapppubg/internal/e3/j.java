package com.virtualapppubg.internal.e3;

import android.content.pm.PermissionInfo;

/** Real name: PackageParser.Permission. */

public final class j extends e {
    public final PermissionInfo g;

    public j(g gVar) {
        super(gVar);
        this.g = new PermissionInfo();
    }

    public final String toString() {
        StringBuilder sb = new StringBuilder("Permission{");
        sb.append(Integer.toHexString(System.identityHashCode(this)));
        sb.append(" ");
        return sb.append(this.g.name).append("}").toString();
    }
}
