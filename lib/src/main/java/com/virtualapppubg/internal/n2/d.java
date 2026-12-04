package com.virtualapppubg.internal.n2;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.virtualapppubg.client.VClientImpl;

/** Real name: VClientImpl.H. */

public final class d extends Handler {
    public final /* synthetic */ VClientImpl a;

    
    public d(VClientImpl vClientImpl) {
        super(Looper.getMainLooper());
        this.a = vClientImpl;
    }

    @Override // android.os.Handler
    public final void handleMessage(Message message) {
        if (message.what != 10) {
            return;
        }
        this.a.handleBindApplication((c) message.obj);
    }
}
