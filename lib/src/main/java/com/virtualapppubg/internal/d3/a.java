package com.virtualapppubg.internal.d3;

import android.content.pm.ActivityInfo;
import android.os.IBinder;

/** Real name: ActivityRecord (VActivityManagerService). */

public final class a {
    public int a;
    public IBinder b;
    public ActivityInfo c;
    public ActivityInfo d;

    public final boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || a.class != obj.getClass()) {
            return false;
        }
        a aVar = (a) obj;
        if (this.a != aVar.a) {
            return false;
        }
        IBinder iBinder = this.b;
        IBinder iBinder2 = aVar.b;
        if (iBinder != null) {
            return iBinder.equals(iBinder2);
        }
        return iBinder2 == null;
    }

    public final int hashCode() {
        int i = this.a * 31;
        IBinder iBinder = this.b;
        return i + (iBinder != null ? iBinder.hashCode() : 0);
    }
}
