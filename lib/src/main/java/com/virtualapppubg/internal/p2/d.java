package com.virtualapppubg.internal.p2;

import android.os.IBinder;
import android.os.IInterface;
import com.virtualapppubg.client.hook.binders.StubBinder;
import java.lang.reflect.InvocationHandler;

public final class d extends StubBinder {
    /** R8 inlined this constructor into its only caller (HackServiceConnection). */
    public d(ClassLoader classLoader, IBinder iBinder) {
        super(classLoader, iBinder);
    }

    @Override // com.virtualapppubg.client.hook.binders.StubBinder
    public final InvocationHandler createHandler(Class cls, IInterface iInterface) {
        return new c(iInterface);
    }
}
