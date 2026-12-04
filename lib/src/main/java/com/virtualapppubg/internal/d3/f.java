package com.virtualapppubg.internal.d3;

import android.content.Context;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import java.util.HashMap;
import java.util.WeakHashMap;

/** Real name: AttributeCache. */

public final class f {
    public static f c;
    public final Context a;
    public final WeakHashMap b = new WeakHashMap();

    public f(Context context) {
        new Configuration();
        this.a = context;
    }

    public static f b() {
        return c;
    }

    public final d a(String str, int i, int[] iArr) {
        HashMap map;
        d dVar;
        synchronized (this) {
            e eVar = (e) this.b.get(str);
            if (eVar != null) {
                map = (HashMap) eVar.b.get(i);
                if (map != null && (dVar = (d) map.get(iArr)) != null) {
                    return dVar;
                }
            } else {
                try {
                    Context contextCreatePackageContext = this.a.createPackageContext(str, 3);
                    if (contextCreatePackageContext == null) {
                        return null;
                    }
                    e eVar2 = new e(contextCreatePackageContext);
                    this.b.put(str, eVar2);
                    map = null;
                    eVar = eVar2;
                } catch (PackageManager.NameNotFoundException unused) {
                    return null;
                }
            }
            if (map == null) {
                map = new HashMap();
                eVar.b.put(i, map);
            }
            try {
                d dVar2 = new d(eVar.a.obtainStyledAttributes(i, iArr));
                map.put(iArr, dVar2);
                return dVar2;
            } catch (Resources.NotFoundException unused2) {
                return null;
            }
        }
    }
}
