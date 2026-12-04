package com.virtualapppubg.internal.g;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import com.virtualapppubg.service.account.VAccountManagerService;

/**
 * R8 switch-lambda of the APK (case 0 is AppCompat library code). Engine cases:
 * 1 - package change: refresh the RegisteredServicesCache ({@link com.virtualapppubg.internal.c3.f#b()});
 * 2 - package removed: {@link VAccountManagerService#purgeOldGrants()}.
 */
public final class b0 extends BroadcastReceiver {
    public final int a;
    public final Object b;

    public b0(int i, Object obj) {
        this.a = i;
        this.b = obj;
    }

    @Override // android.content.BroadcastReceiver
    public final void onReceive(Context context, Intent intent) {
        if (this.a == 1) {
            ((com.virtualapppubg.internal.c3.f) this.b).b();
        } else {
            ((VAccountManagerService) this.b).purgeOldGrants();
        }
    }
}
