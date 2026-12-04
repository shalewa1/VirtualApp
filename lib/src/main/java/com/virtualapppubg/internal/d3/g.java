package com.virtualapppubg.internal.d3;

import android.util.SparseArray;
import com.virtualapppubg.service.am.ProcessRecord;
import java.util.HashMap;

/** Real name: ProcessMap (the VActivityManagerService process index, by process name and by pid). */

public final class g {
    public final HashMap<String, Integer> a = new HashMap<>(10);
    public final SparseArray<ProcessRecord> b = new SparseArray<>(10);

    public final ProcessRecord a(int i) {
        return (ProcessRecord) this.b.get(i);
    }

    public final ProcessRecord b(String str) {
        Integer num = (Integer) this.a.get(str);
        if (num != null) {
            return a(num.intValue());
        }
        return null;
    }
}
