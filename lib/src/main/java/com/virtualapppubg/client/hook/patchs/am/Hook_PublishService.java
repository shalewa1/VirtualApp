package com.virtualapppubg.client.hook.patchs.am;

import android.content.ComponentName;
import android.content.Intent;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.client.hook.delegate.FakeAssetModuleService;
import com.virtualapppubg.internal.u2.c;
import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * IActivityManager.publishService(token, intent, service): routes the published binder of a guest
 * service to the virtual ActivityManagerService instead of the system one.
 *
 * <p>The APK additionally wraps account-authenticator binders in "GmsFix$AuthenticatorBinderProxy",
 * which re-stamps every incoming call with the system uid (1000) before forwarding it. Forging
 * caller identity is intentionally not reproduced; the binder is published unchanged.
 */
class Hook_PublishService extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "publishService";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean isEnable() {
        return true;
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        Log.e("VIRTUALAPPPUBG_ACC", "Hook_PublishService.onHook method=" + (method != null ? method.getName() : "null") + " args=" + Arrays.toString(objArr));
        IBinder token = null;
        Intent intent = null;
        IBinder service = null;
        if (objArr != null) {
            for (Object arg : objArr) {
                if (arg instanceof Intent) {
                    intent = (Intent) arg;
                } else if (arg instanceof IBinder) {
                    if (token == null) {
                        token = (IBinder) arg;
                    } else {
                        service = (IBinder) arg;
                    }
                }
            }
        }
        Log.e("VIRTUALAPPPUBG_ACC", "Hook_PublishService parsed: token=" + token + " intent=" + intent + " service=" + service);
        if (intent != null && service != null) {
            String action = intent.getAction();
            ComponentName component = intent.getComponent();
            if ("com.google.android.play.core.assetmoduleservice.BIND_ASSET_MODULE_SERVICE".equals(action)
                    || (component != null && component.getClassName() != null && component.getClassName().contains("AssetModuleService"))) {
                service = new FakeAssetModuleService(service);
            }
        }
        try {
            c.c.h().publishService(token, intent, service);
        } catch (RemoteException unused) {
        }
        return null;
    }
}
