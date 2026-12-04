package com.virtualapppubg.client.hook.patchs.am;

import android.content.Intent;
import android.os.RemoteException;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.u2.d;
import com.virtualapppubg.internal.v2.b;
import com.virtualapppubg.service.interfaces.IIntentFilterObserver;
import java.lang.reflect.Method;

public abstract class Hook_BaseStartActivity extends Hook {
    /**
     * Maps install/uninstall intents to the virtual actions and passes the intent through the
     */
    public Intent filterIntent(Intent intent) {
        if ("android.intent.action.INSTALL_PACKAGE".equals(intent.getAction()) || (("android.intent.action.VIEW".equals(intent.getAction()) && "file".equals(intent.getScheme())) || "application/vnd.android.package-archive".equals(intent.getType()))) {
            intent.setAction("android.intent.action.VIRTUAL_INSTALL_PACKAGE");
        } else if ("android.intent.action.UNINSTALL_PACKAGE".equals(intent.getAction()) || "android.intent.action.DELETE".equals(intent.getAction()) || ("android.intent.action.VIEW".equals(intent.getAction()) && "package".equals(intent.getScheme()))) {
            intent.setAction("android.intent.action.VIRTUAL_UNINSTALL_PACKAGE");
        }
        IIntentFilterObserver observer = d.a;
        if (observer == null || !observer.asBinder().isBinderAlive() || !d.a.asBinder().pingBinder()) {
            synchronized (d.class) {
                IIntentFilterObserver observer2 = d.a;
                if (observer2 == null || !observer2.asBinder().isBinderAlive() || !d.a.asBinder().pingBinder()) {
                    d.a = IIntentFilterObserver.Stub.asInterface(b.b("intent_filter"));
                }
            }
        }
        IIntentFilterObserver observer3 = d.a;
        if (observer3 != null) {
            try {
                return new Intent(observer3.filter(intent));
            } catch (RemoteException unused) {
            }
        }
        return intent;
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        int iM0 = com.virtualapppubg.internal.z2.a.m0(Intent.class, objArr);
        if (iM0 != -1) {
            objArr[iM0] = filterIntent((Intent) objArr[iM0]);
        } else {
            int iM1 = com.virtualapppubg.internal.z2.a.m0(Intent[].class, objArr);
            if (iM1 == -1) {
                return null;
            }
            Intent[] intentArr = (Intent[]) objArr[iM1];
            for (int i = 0; i < intentArr.length; i++) {
                intentArr[i] = filterIntent(intentArr[i]);
            }
        }
        return null;
    }
}
