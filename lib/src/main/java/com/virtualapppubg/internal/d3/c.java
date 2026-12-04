package com.virtualapppubg.internal.d3;

import android.content.ComponentName;
import android.content.pm.ActivityInfo;
import android.os.IBinder;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;

/** Real name: TaskRecord. */

public final class c {
    public String c;
    public int d;
    public ComponentName f;
    public final LinkedList<a> a = new LinkedList<>();
    public final HashMap<IBinder, a> b = new HashMap<>();
    public int e = 0;

    public final boolean a(String str) {
        ActivityInfo activityInfo;
        if (str == null) {
            return false;
        }
        ComponentName componentName = this.f;
        if (componentName != null && str.equals(componentName.getPackageName())) {
            return true;
        }
        for (a aVar : this.a) {
            if (aVar != null && (activityInfo = aVar.c) != null && str.equals(activityInfo.packageName)) {
                return true;
            }
        }
        return false;
    }

    public final boolean b(ActivityInfo activityInfo) {
        Iterator it = this.a.iterator();
        while (it.hasNext()) {
            if (com.virtualapppubg.internal.z2.a.t0(((a) it.next()).c, activityInfo)) {
                return true;
            }
        }
        return false;
    }

    public final boolean c(ActivityInfo activityInfo) {
        a aVarE = e();
        return aVarE != null && com.virtualapppubg.internal.z2.a.t0(activityInfo, aVarE.c);
    }

    public final int d() {
        return this.a.size();
    }

    public final a e() {
        LinkedList linkedList = this.a;
        if (linkedList.isEmpty()) {
            return null;
        }
        return (a) linkedList.getLast();
    }

    public final IBinder f() {
        a aVarE = e();
        if (aVarE != null) {
            return aVarE.b;
        }
        return null;
    }
}
