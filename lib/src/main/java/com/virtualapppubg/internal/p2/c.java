package com.virtualapppubg.internal.p2;

import android.os.IInterface;
import com.virtualapppubg.client.env.HackServiceConnection;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;

public final class c implements InvocationHandler {
    public final /* synthetic */ IInterface a;

    public c(IInterface iInterface) {
        this.a = iInterface;
    }

    @Override // java.lang.reflect.InvocationHandler
    public final Object invoke(Object obj, Method method, Object[] objArr) throws Throwable {
        if (objArr != null && objArr.length > 0) {
            HackServiceConnection.dumpCallingInfo(false, method, objArr);
        }
        return method.invoke(this.a, objArr);
    }
}
