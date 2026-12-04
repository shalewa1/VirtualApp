package miui.security;

import android.os.IBinder;

public final class a implements ISecurityManager {
    public IBinder a;

    @Override // android.os.IInterface
    public final IBinder asBinder() {
        return this.a;
    }
}
