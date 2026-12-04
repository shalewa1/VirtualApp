package com.virtualapppubg.client.hook.patchs.appops;

import android.annotation.TargetApi;
import android.os.Build;
import android.os.Process;
import android.os.ServiceManager;
import com.android.internal.app.IAppOpsService;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.hook.base.PatchObject;
import com.virtualapppubg.client.hook.base.ReplaceCallingPkgHook;
import com.virtualapppubg.client.hook.base.ReplaceLastPkgHook;
import com.virtualapppubg.client.hook.base.StaticHook;
import com.virtualapppubg.client.hook.binders.HookAppOpsBinder;
import com.virtualapppubg.internal.z2.a;
import java.lang.reflect.Method;

@TargetApi(19)
public class AppOpsManagerPatch extends PatchObject<IAppOpsService, HookAppOpsBinder> {

    public class BaseHook extends StaticHook {
        public final int a;
        public final int b;

        public BaseHook(AppOpsManagerPatch appOpsManagerPatch, String str, int i, int i2) {
            super(str);
            this.a = i2;
            this.b = i;
        }

        @Override // com.virtualapppubg.client.hook.base.Hook
        public boolean beforeHook(Object obj, Method method, Object... objArr) {
            int i = this.a;
            if (i != -1 && objArr != null && objArr.length > i) {
                Object obj2 = objArr[i];
                if (obj2 instanceof String) {
                    String str = (String) obj2;
                    if (isAppPkg(str) || !getHostPkg().equals(str)) {
                        objArr[i] = getHostPkg();
                    }
                }
            }
            int i2 = this.b;
            if (i2 == -1 || objArr == null || objArr.length <= i2 || !(objArr[i2] instanceof Integer)) {
                return true;
            }
            objArr[i2] = Integer.valueOf(Process.myUid());
            return true;
        }
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public void applyHooks() {
        super.applyHooks();
        addHook(new BaseHook(this, "checkOperation", 1, 2));
        addHook(new BaseHook(this, "checkOperationRaw", 1, 2));
        addHook(new BaseHook(this, "noteOperation", 1, 2));
        addHook(new BaseHook(this, "startOperation", 2, 3));
        addHook(new BaseHook(this, "finishOperation", 2, 3));
        addHook(new BaseHook(this, "startWatchingMode", -1, 1));
        addHook(new BaseHook(this, "checkPackage", 0, 1));
        addHook(new BaseHook(this, "getOpsForPackage", 0, 1));
        addHook(new BaseHook(this, "setMode", 1, 2));
        addHook(new BaseHook(this, "checkAudioOperation", 2, 3));
        addHook(new BaseHook(this, "setAudioRestriction", 2, -1));
        addHook(new ReplaceCallingPkgHook("noteProxyOperation"));
        addHook(new ReplaceLastPkgHook("resetAllModes"));
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public HookAppOpsBinder initHookObject() {
        return new HookAppOpsBinder() { // from class: com.virtualapppubg.client.hook.patchs.appops.AppOpsManagerPatch.1
            @Override // com.virtualapppubg.client.hook.base.HookBinder
            public Object onInvoke(Object obj, Method method, Object[] objArr) throws Throwable {
                String name = method.getName();
                if ("checkPackage".equals(name)) {
                    return 0;
                }
                if ((name.startsWith("check") || name.startsWith("note") || name.startsWith("start")) && objArr != null && objArr.length > 0) {
                    Object obj2 = objArr[0];
                    if (obj2 instanceof Integer) {
                        int iIntValue = ((Integer) obj2).intValue();
                        if (iIntValue == 59 || iIntValue == 60 || iIntValue == 81 || iIntValue == 82 || iIntValue == 83 || iIntValue == 87 || iIntValue == 90 || iIntValue == 92 || iIntValue == 93) {
                            return 0;
                        }
                    } else if (obj2 instanceof String) {
                        String str = (String) obj2;
                        if (str.contains("STORAGE") || str.contains("MEDIA")) {
                            return 0;
                        }
                    }
                }
                if (objArr != null) {
                    String hostPkg = VirtualCore.getCore().getHostPkg();
                    for (int i = 0; i < objArr.length; i++) {
                        if ((objArr[i] instanceof String) && VirtualCore.getCore().isAppInstalled((String) objArr[i])) {
                            objArr[i] = hostPkg;
                        }
                    }
                }
                if (Build.VERSION.SDK_INT >= 31 && objArr != null) {
                    a.J(objArr);
                }
                try {
                    return super.onInvoke(obj, method, objArr);
                } catch (Throwable unused) {
                    Class<?> returnType = method.getReturnType();
                    if (returnType == Boolean.TYPE || returnType == Boolean.class) {
                        return Boolean.FALSE;
                    }
                    return (returnType == Integer.TYPE || returnType == Integer.class) ? 0 : null;
                }
            }
        };
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public void inject() {
        getHookObject().injectService("appops");
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        return ServiceManager.getService("appops") != getHookObject();
    }
}
