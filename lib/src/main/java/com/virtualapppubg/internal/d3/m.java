package com.virtualapppubg.internal.d3;

import android.content.pm.ActivityInfo;
import android.content.pm.ProviderInfo;
import android.content.res.TypedArray;
import android.text.TextUtils;
import com.android.internal.R;
import java.util.ArrayList;

/** Real name: StubInfo (per stub process: processName, stub ProviderInfo, and the standard and translucent stub ActivityInfo lists). */

public final class m {
    public String a;
    public ProviderInfo b;
    public final ArrayList<ActivityInfo> c = new ArrayList<>(1);
    public final ArrayList<ActivityInfo> d = new ArrayList<>(1);

    public final ActivityInfo a(ActivityInfo activityInfo) {
        boolean z = false;
        boolean z2 = false;
        boolean z3 = false;
        TypedArray typedArray;
        try {
            com.virtualapppubg.internal.z2.b bVarH = com.virtualapppubg.internal.z2.b.h(R.styleable.class);
            int[] iArr = (int[]) bVarH.f("Window");
            int iIntValue = ((Integer) bVarH.f("Window_windowIsTranslucent")).intValue();
            int iIntValue2 = ((Integer) bVarH.f("Window_windowIsFloating")).intValue();
            int iIntValue3 = ((Integer) bVarH.f("Window_windowShowWallpaper")).intValue();
            d dVarA = f.b().a(activityInfo.packageName, activityInfo.theme, iArr);
            if (dVarA == null || (typedArray = dVarA.a) == null) {
                z3 = false;
                z = false;
                z2 = false;
            } else {
                z = typedArray.getBoolean(iIntValue3, false);
                try {
                    z2 = typedArray.getBoolean(iIntValue, false);
                    try {
                        z3 = typedArray.getBoolean(iIntValue2, false);
                    } catch (Throwable unused) {
                        z3 = false;
                    }
                } catch (Throwable unused2) {
                    z2 = false;
                }
            }
        } catch (Throwable unused3) {
            z = false;
            z2 = false;
        }
        return (ActivityInfo) ((z3 || z2 || z) ? this.d : this.c).get(0);
    }

    public final boolean equals(Object obj) {
        return (obj instanceof m) && TextUtils.equals(((m) obj).a, this.a);
    }
}
