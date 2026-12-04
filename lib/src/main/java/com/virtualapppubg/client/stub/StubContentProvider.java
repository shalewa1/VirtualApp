package com.virtualapppubg.client.stub;

import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;
import com.virtualapppubg.client.VClientImpl;
import com.virtualapppubg.internal.w2.c;
import com.virtualapppubg.internal.x2.a;

public abstract class StubContentProvider extends a {

    public static class C0 extends StubContentProvider {
    }

    public static class C1 extends StubContentProvider {
    }

    public static class C10 extends StubContentProvider {
    }

    public static class C11 extends StubContentProvider {
    }

    public static class C12 extends StubContentProvider {
    }

    public static class C13 extends StubContentProvider {
    }

    public static class C14 extends StubContentProvider {
    }

    public static class C15 extends StubContentProvider {
    }

    public static class C16 extends StubContentProvider {
    }

    public static class C17 extends StubContentProvider {
    }

    public static class C18 extends StubContentProvider {
    }

    public static class C19 extends StubContentProvider {
    }

    public static class C2 extends StubContentProvider {
    }

    public static class C20 extends StubContentProvider {
    }

    public static class C3 extends StubContentProvider {
    }

    public static class C4 extends StubContentProvider {
    }

    public static class C5 extends StubContentProvider {
    }

    public static class C6 extends StubContentProvider {
    }

    public static class C7 extends StubContentProvider {
    }

    public static class C8 extends StubContentProvider {
    }

    public static class C9 extends StubContentProvider {
    }

    private void initProcess(Bundle bundle) {
        IBinder iBinderH = c.h(bundle);
        final VClientImpl client = VClientImpl.getClient();
        client.setToken(iBinderH);
        new Thread(new Runnable() { // from class: com.virtualapppubg.client.stub.StubContentProvider.1
            @Override // java.lang.Runnable
            public void run() {
                try {
                    com.virtualapppubg.internal.u2.c cVar = com.virtualapppubg.internal.u2.c.c;
                    VClientImpl vClientImpl = client;
                    cVar.getClass();
                    try {
                        cVar.h().attachClient(vClientImpl);
                    } catch (RemoteException unused) {
                    }
                } catch (Throwable th) {
                    Log.e("StubCP", "attachClient failed", th);
                }
            }
        }, "VirtualapppubgInitProcess").start();
    }

    @Override // android.content.ContentProvider
    public Bundle call(String str, String str2, Bundle bundle) {
        if ("VA|_initProcess_".equals(str)) {
            initProcess(bundle);
        }
        return null;
    }
}
