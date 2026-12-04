package miui.security;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;

public interface ISecurityManager extends IInterface {

    public static abstract class Stub extends Binder implements ISecurityManager {
        public static final String DESCRIPTOR = "miui.security.ISecurityManager";

        public static ISecurityManager asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface(DESCRIPTOR);
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof ISecurityManager)) {
                return (ISecurityManager) iInterfaceQueryLocalInterface;
            }
            a aVar = new a();
            aVar.a = iBinder;
            return aVar;
        }
    }
}
