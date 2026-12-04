package com.virtualapppubg.internal.d3;

import android.os.IBinder;
import com.virtualapppubg.service.am.ProcessRecord;
import com.virtualapppubg.service.am.VActivityManagerService;

/**
 * Real name: VActivityManagerService death recipients, merged by R8 into one class.
 * <ul>
 *   <li>{@code a == 1}: ProcessDeathRecipient, which calls {@code onProcessDead(ProcessRecord)}
 *       (built by the {@code (VAMS, IBinder, ProcessRecord)} constructor).</li>
 *   <li>{@code a == 0}: ProviderDeathRecipient, which removes the authority from
 *       {@code mProviderList} ({@link h}, the ProviderMap). It is built by the
 *       {@code (VAMS, String, IBinder)} constructor.</li>
 * </ul>
 * Each constructor stores its own discriminator value. In the dex, the first constructor runs
 * hoisted this into a single {@code int a = 1} field initializer. That made the provider
 * recipient take the process path, cast the authority String to ProcessRecord, and throw a
 * ClassCastException.
 */

public final class o implements IBinder.DeathRecipient {
    public final /* synthetic */ int a;
    public final /* synthetic */ IBinder b;
    public final /* synthetic */ VActivityManagerService c;
    public final /* synthetic */ Object d;

    /** ProcessDeathRecipient (a = 1). */
    public o(VActivityManagerService vActivityManagerService, IBinder iBinder, ProcessRecord processRecord) {
        this.a = 1;
        this.c = vActivityManagerService;
        this.b = iBinder;
        this.d = processRecord;
    }

    @Override // android.os.IBinder.DeathRecipient
    public final void binderDied() {
        int i = this.a;
        VActivityManagerService vActivityManagerService = this.c;
        Object obj = this.d;
        IBinder iBinder = this.b;
        switch (i) {
            case 0:
                vActivityManagerService.mProviderList.a.remove((String) obj);
                iBinder.unlinkToDeath(this, 0);
                break;
            default:
                iBinder.unlinkToDeath(this, 0);
                vActivityManagerService.onProcessDead((ProcessRecord) obj);
                break;
        }
    }

    /** ProviderDeathRecipient (a = 0): drops {@code authority} from the ProviderMap. */
    public o(VActivityManagerService vActivityManagerService, String str, IBinder iBinder) {
        this.a = 0;
        this.c = vActivityManagerService;
        this.d = str;
        this.b = iBinder;
    }
}
