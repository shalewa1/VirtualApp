package com.virtualapppubg.internal.c3;

import android.accounts.IAccountManagerResponse;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;

/** Real name: AccountManagerService.MessageHandler. */

public final class p extends Handler {
    /** MessageHandler(Looper); R8 inlined this constructor into its only caller. */
    public p(Looper looper) {
        super(looper);
    }

    @Override // android.os.Handler
    public final void handleMessage(Message message) {
        if (message.what != 3) {
            throw new IllegalStateException("unhandled message: " + message.what);
        }
        IAccountManagerResponse iAccountManagerResponseC = ((com.virtualapppubg.service.account.a) message.obj).c();
        if (iAccountManagerResponseC != null) {
            try {
                iAccountManagerResponseC.onError(1, "timeout");
            } catch (RemoteException unused) {
            }
        }
    }
}
