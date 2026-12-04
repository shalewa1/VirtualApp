package com.virtualapppubg.client.hook.patchs.mount;

import android.os.IInterface;
import android.os.ServiceManager;
import com.virtualapppubg.client.hook.base.Patch;
import com.virtualapppubg.client.hook.base.PatchObject;
import com.virtualapppubg.client.hook.binders.HookMountServiceBinder;
import java.lang.reflect.Field;

@Patch({Hook_GetVolumeList.class, Hook_Mkdirs.class})
public class MountServicePatch extends PatchObject<IInterface, HookMountServiceBinder> {
    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public HookMountServiceBinder initHookObject() {
        return new HookMountServiceBinder();
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public void inject() {
        if (getHookObject() == null || getHookObject().getBaseObject() == null) {
            return;
        }
        getHookObject().injectService(HookMountServiceBinder.SERVICE_NAME);
        try {
            getHookObject().injectService("storage");
        } catch (Throwable unused) {
        }
        try {
            Class<?> cls = Class.forName("android.os.storage.StorageManager");
            String[] strArr = {"sStorageManager", "mStorageManager"};
            for (int i = 0; i < 2; i++) {
                try {
                    Field declaredField = cls.getDeclaredField(strArr[i]);
                    declaredField.setAccessible(true);
                    declaredField.set(null, getHookObject().getProxyObject());
                } catch (Throwable unused2) {
                }
            }
        } catch (Throwable unused3) {
        }
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        return (getHookObject() == null || ServiceManager.getService("storage") == getHookObject() || ServiceManager.getService(HookMountServiceBinder.SERVICE_NAME) == getHookObject()) ? false : true;
    }
}
