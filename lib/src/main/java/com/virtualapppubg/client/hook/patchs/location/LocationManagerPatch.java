package com.virtualapppubg.client.hook.patchs.location;

import android.location.ILocationManager;
import android.os.ServiceManager;
import com.virtualapppubg.client.hook.base.Patch;
import com.virtualapppubg.client.hook.base.PatchObject;
import com.virtualapppubg.client.hook.base.ReplaceLastPkgHook;
import com.virtualapppubg.client.hook.binders.HookLocationBinder;

@Patch({Hook_RequestLocationUpdates.class})
public class LocationManagerPatch extends PatchObject<ILocationManager, HookLocationBinder> {
    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public void applyHooks() {
        super.applyHooks();
        addHook(new ReplaceLastPkgHook("requestLocationUpdates"));
        addHook(new ReplaceLastPkgHook("removeUpdates"));
        addHook(new ReplaceLastPkgHook("requestGeofence"));
        addHook(new ReplaceLastPkgHook("removeGeofence"));
        addHook(new ReplaceLastPkgHook("getLastLocation"));
        addHook(new ReplaceLastPkgHook("addGpsStatusListener"));
        addHook(new ReplaceLastPkgHook("addGpsMeasurementsListener"));
        addHook(new ReplaceLastPkgHook("addGpsNavigationMessageListener"));
        addHook(new ReplaceLastPkgHook("addTestProvider"));
        addHook(new ReplaceLastPkgHook("removeTestProvider"));
        addHook(new ReplaceLastPkgHook("setTestProviderLocation"));
        addHook(new ReplaceLastPkgHook("clearTestProviderLocation"));
        addHook(new ReplaceLastPkgHook("setTestProviderEnabled"));
        addHook(new ReplaceLastPkgHook("clearTestProviderEnabled"));
        addHook(new ReplaceLastPkgHook("setTestProviderStatus"));
        addHook(new ReplaceLastPkgHook("clearTestProviderStatus"));
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public HookLocationBinder initHookObject() {
        return new HookLocationBinder();
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public void inject() {
        getHookObject().injectService("location");
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        return ServiceManager.getService("location") != getHookObject();
    }
}
