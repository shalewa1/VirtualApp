package com.virtualapppubg.client.hook.patchs.appwidget;

import android.annotation.TargetApi;
import android.os.ServiceManager;
import com.android.internal.appwidget.IAppWidgetService;
import com.virtualapppubg.client.hook.base.PatchObject;
import com.virtualapppubg.client.hook.base.ResultStaticHook;
import com.virtualapppubg.client.hook.binders.HookAppWidgetBinder;

@TargetApi(21)
public class AppWidgetManagerPatch extends PatchObject<IAppWidgetService, HookAppWidgetBinder> {
    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public void applyHooks() {
        super.applyHooks();
        addHook(new ResultStaticHook("startListening", new int[0]));
        addHook(new ResultStaticHook("stopListening", 0));
        addHook(new ResultStaticHook("allocateAppWidgetId", 0));
        addHook(new ResultStaticHook("deleteAppWidgetId", 0));
        addHook(new ResultStaticHook("deleteHost", 0));
        addHook(new ResultStaticHook("deleteAllHosts", 0));
        addHook(new ResultStaticHook("getAppWidgetViews", null));
        addHook(new ResultStaticHook("getAppWidgetIdsForHost", null));
        addHook(new ResultStaticHook("createAppWidgetConfigIntentSender", null));
        addHook(new ResultStaticHook("updateAppWidgetIds", 0));
        addHook(new ResultStaticHook("updateAppWidgetOptions", 0));
        addHook(new ResultStaticHook("getAppWidgetOptions", null));
        addHook(new ResultStaticHook("partiallyUpdateAppWidgetIds", 0));
        addHook(new ResultStaticHook("updateAppWidgetProvider", 0));
        addHook(new ResultStaticHook("notifyAppWidgetViewDataChanged", 0));
        addHook(new ResultStaticHook("getInstalledProvidersForProfile", null));
        addHook(new ResultStaticHook("getAppWidgetInfo", null));
        Boolean bool = Boolean.FALSE;
        addHook(new ResultStaticHook("hasBindAppWidgetPermission", bool));
        addHook(new ResultStaticHook("setBindAppWidgetPermission", 0));
        addHook(new ResultStaticHook("bindAppWidgetId", bool));
        addHook(new ResultStaticHook("bindRemoteViewsService", 0));
        addHook(new ResultStaticHook("unbindRemoteViewsService", 0));
        addHook(new ResultStaticHook("getAppWidgetIds", new int[0]));
        addHook(new ResultStaticHook("isBoundWidgetPackage", bool));
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public HookAppWidgetBinder initHookObject() {
        return new HookAppWidgetBinder();
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public void inject() {
        getHookObject().injectService("appwidget");
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        return ServiceManager.getService("appwidget") != getHookObject();
    }
}
