package com.virtualapppubg.internal.e3;

import android.content.pm.ApplicationInfo;
import android.content.pm.Signature;
import android.os.Bundle;
import java.util.ArrayList;

/** Real name: PackageParser.Package. */

public final class g {
    public final ApplicationInfo a;
    public final ArrayList b;
    public final ArrayList c;
    public final ArrayList d;
    public final ArrayList e;
    public final ArrayList f;
    public final ArrayList g;
    public final ArrayList h;
    public final ArrayList i;
    public final ArrayList j;
    public final String k;
    public ArrayList l;
    public ArrayList m;
    public ArrayList n;
    public ArrayList o;
    public ArrayList p;
    public Bundle q;
    public String r;
    public int s;
    public String t;
    public String u;
    public int v;
    public Signature[] w;
    public String x;
    public ArrayList y;
    public int z;

    public g(String str) {
        ApplicationInfo applicationInfo = new ApplicationInfo();
        this.a = applicationInfo;
        this.b = new ArrayList(0);
        this.c = new ArrayList(0);
        this.d = new ArrayList(0);
        this.e = new ArrayList(0);
        this.f = new ArrayList(0);
        this.g = new ArrayList(0);
        this.h = new ArrayList(0);
        this.i = new ArrayList();
        this.j = new ArrayList();
        this.m = null;
        this.n = null;
        this.o = null;
        this.p = null;
        this.q = null;
        this.y = null;
        this.k = str;
        applicationInfo.packageName = str;
        applicationInfo.uid = -1;
    }

    public final String toString() {
        StringBuilder sb = new StringBuilder("Package{");
        sb.append(Integer.toHexString(System.identityHashCode(this)));
        sb.append(" ");
        return sb.append(this.k).append("}").toString();
    }
}
