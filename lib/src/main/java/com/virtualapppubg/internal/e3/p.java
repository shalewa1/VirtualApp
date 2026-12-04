package com.virtualapppubg.internal.e3;

import android.content.pm.ResolveInfo;
import java.util.Comparator;

/** ResolveInfo order: priority, preferredOrder, isDefault, match, system (all descending). */
/** Real name: ResolvePrioritySorter (PackageManagerService). */
public final class p implements Comparator<ResolveInfo> {
    public static int a(ResolveInfo resolveInfo, ResolveInfo resolveInfo2) {
        int i = resolveInfo.priority;
        int i2 = resolveInfo2.priority;
        if (i != i2) {
            return i > i2 ? -1 : 1;
        }
        int i3 = resolveInfo.preferredOrder;
        int i4 = resolveInfo2.preferredOrder;
        if (i3 != i4) {
            return i3 > i4 ? -1 : 1;
        }
        boolean z = resolveInfo.isDefault;
        if (z != resolveInfo2.isDefault) {
            return z ? -1 : 1;
        }
        int i5 = resolveInfo.match;
        int i6 = resolveInfo2.match;
        if (i5 != i6) {
            return i5 > i6 ? -1 : 1;
        }
        boolean system = c(resolveInfo);
        if (system != c(resolveInfo2)) {
            return system ? -1 : 1;
        }
        return 0;
    }

    private static java.lang.reflect.Field sSystem;

    /** ResolveInfo.system is a hidden framework field. */
    public static boolean c(ResolveInfo resolveInfo) {
        try {
            return b().getBoolean(resolveInfo);
        } catch (Throwable th) {
            return false;
        }
    }

    public static void d(ResolveInfo resolveInfo, boolean z) {
        try {
            b().setBoolean(resolveInfo, z);
        } catch (Throwable unused) {
        }
    }

    private static java.lang.reflect.Field b() throws NoSuchFieldException {
        if (sSystem == null) {
            java.lang.reflect.Field field = ResolveInfo.class.getDeclaredField("system");
            field.setAccessible(true);
            sSystem = field;
        }
        return sSystem;
    }

    @Override // java.util.Comparator
    public final int compare(ResolveInfo obj, ResolveInfo obj2) {
        return a(obj, obj2);
    }
}
