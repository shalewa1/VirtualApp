package com.virtualapppubg.internal.e3;

import android.content.pm.ActivityInfo;
import android.content.pm.ComponentInfo;

/** Real name: PackageParser.Activity. */

public final class d extends e {
    public final ActivityInfo g;

    public d(h hVar, ActivityInfo activityInfo) {
        super(hVar, (ComponentInfo) activityInfo);
        this.g = activityInfo;
        activityInfo.applicationInfo = hVar.a.a;
    }

    public final String toString() {
        return "Activity{" + Integer.toHexString(System.identityHashCode(this)) + " " + c() + "}";
    }
}
