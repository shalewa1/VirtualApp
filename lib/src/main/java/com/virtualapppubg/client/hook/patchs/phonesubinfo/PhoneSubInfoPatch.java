package com.virtualapppubg.client.hook.patchs.phonesubinfo;

import android.os.ServiceManager;
import com.android.internal.telephony.IPhoneSubInfo;
import com.virtualapppubg.client.hook.base.PatchObject;
import com.virtualapppubg.client.hook.base.ReplaceCallingPkgHook;
import com.virtualapppubg.client.hook.base.ReplaceLastPkgHook;
import com.virtualapppubg.client.hook.base.ResultStaticHook;
import com.virtualapppubg.client.hook.binders.HookPhoneSubInfoBinder;

public class PhoneSubInfoPatch extends PatchObject<IPhoneSubInfo, HookPhoneSubInfoBinder> {
    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public void applyHooks() {
        super.applyHooks();
        addHook(new ReplaceLastPkgHook("getNaiForSubscriber"));
        addHook(new ResultStaticHook("getImeiForSubscriber", null));
        addHook(new ReplaceCallingPkgHook("getDeviceSvn"));
        addHook(new ReplaceLastPkgHook("getDeviceSvnUsingSubId"));
        addHook(new ResultStaticHook("getSubscriberId", null));
        addHook(new ResultStaticHook("getSubscriberIdForSubscriber", null));
        addHook(new ReplaceCallingPkgHook("getGroupIdLevel1"));
        addHook(new ReplaceLastPkgHook("getGroupIdLevel1ForSubscriber"));
        addHook(new ReplaceCallingPkgHook("getLine1Number"));
        addHook(new ReplaceLastPkgHook("getLine1NumberForSubscriber"));
        addHook(new ReplaceCallingPkgHook("getLine1AlphaTag"));
        addHook(new ReplaceLastPkgHook("getLine1AlphaTagForSubscriber"));
        addHook(new ReplaceCallingPkgHook("getMsisdn"));
        addHook(new ReplaceLastPkgHook("getMsisdnForSubscriber"));
        addHook(new ReplaceCallingPkgHook("getVoiceMailNumber"));
        addHook(new ReplaceLastPkgHook("getVoiceMailNumberForSubscriber"));
        addHook(new ReplaceCallingPkgHook("getVoiceMailAlphaTag"));
        addHook(new ReplaceLastPkgHook("getVoiceMailAlphaTagForSubscriber"));
        addHook(new ResultStaticHook("getDeviceId", null));
        addHook(new ResultStaticHook("getDeviceIdForPhone", null));
        addHook(new ResultStaticHook("getIccSerialNumber", null));
        addHook(new ResultStaticHook("getIccSerialNumberForSubscriber", null));
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public HookPhoneSubInfoBinder initHookObject() {
        return new HookPhoneSubInfoBinder();
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public void inject() {
        getHookObject().injectService("iphonesubinfo");
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        return getHookObject() != ServiceManager.getService("iphonesubinfo");
    }
}
