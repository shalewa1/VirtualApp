package com.virtualapppubg.internal.d3;

import android.app.IActivityManager;
import java.util.HashMap;

/** Real name: ProviderMap (VActivityManagerService.mProviderList, authority -> ContentProviderHolder). */

public final class h {
    public final HashMap<String, IActivityManager.ContentProviderHolder> a = new HashMap<>();

    public final void a(String str, IActivityManager.ContentProviderHolder contentProviderHolder) {
        this.a.put(str, contentProviderHolder);
    }
}
