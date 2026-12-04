package com.virtualapppubg.client.hook.patchs.isub;

import android.os.ServiceManager;
import com.android.internal.telephony.ISub;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.client.hook.base.PatchObject;
import com.virtualapppubg.client.hook.base.ReplaceCallingPkgHook;
import com.virtualapppubg.client.hook.base.ReplaceLastPkgHook;
import com.virtualapppubg.client.hook.binders.HookSubBinder;
import java.lang.reflect.Method;

public class SubPatch extends PatchObject<ISub, HookSubBinder> {
    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public void applyHooks() {
        super.applyHooks();
        addHook(new ReplaceCallingPkgHook("getAllSubInfoList"));
        addHook(new ReplaceCallingPkgHook("getAllSubInfoCount"));
        addHook(new ReplaceLastPkgHook("getActiveSubscriptionInfo"));
        addHook(new ReplaceLastPkgHook("getActiveSubscriptionInfoForIccId"));
        addHook(new ReplaceLastPkgHook("getActiveSubscriptionInfoForSimSlotIndex"));
        addHook(new ReplaceLastPkgHook("getActiveSubscriptionInfoList"));
        addHook(new ReplaceLastPkgHook("getActiveSubInfoCount"));
        addHook(new ReplaceLastPkgHook("getSubscriptionProperty"));
        addHook(new Hook() { // from class: com.virtualapppubg.client.hook.patchs.isub.SubPatch.1
            @Override // com.virtualapppubg.client.hook.base.Hook
            public String getName() {
                return "getActiveSubIdList";
            }

            @Override // com.virtualapppubg.client.hook.base.Hook
            public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
                try {
                    Object objInvoke = method.invoke(obj, objArr);
                    if (objInvoke instanceof int[]) {
                        int[] iArr = (int[]) objInvoke;
                        if (iArr.length > 0) {
                            return iArr;
                        }
                    }
                    return new int[]{1};
                } catch (Throwable unused) {
                    return new int[]{1};
                }
            }
        });
        addHook(new Hook() { // from class: com.virtualapppubg.client.hook.patchs.isub.SubPatch.2
            @Override // com.virtualapppubg.client.hook.base.Hook
            public String getName() {
                return "getSubId";
            }

            @Override // com.virtualapppubg.client.hook.base.Hook
            public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
                try {
                    Object objInvoke = method.invoke(obj, objArr);
                    if (objInvoke instanceof int[]) {
                        int[] iArr = (int[]) objInvoke;
                        return iArr.length > 0 ? iArr : new int[]{1};
                    }
                    if (!(objInvoke instanceof Integer)) {
                        return new int[]{1};
                    }
                    int iIntValue = ((Integer) objInvoke).intValue();
                    if (iIntValue <= 0) {
                        iIntValue = 1;
                    }
                    return Integer.valueOf(iIntValue);
                } catch (Throwable unused) {
                    return new int[]{1};
                }
            }
        });
        addHook(new Hook() { // from class: com.virtualapppubg.client.hook.patchs.isub.SubPatch.3
            @Override // com.virtualapppubg.client.hook.base.Hook
            public String getName() {
                return "getDefaultDataSubId";
            }

            @Override // com.virtualapppubg.client.hook.base.Hook
            public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
                try {
                    Object objInvoke = method.invoke(obj, objArr);
                    if (!(objInvoke instanceof Integer)) {
                        return 1;
                    }
                    int iIntValue = ((Integer) objInvoke).intValue();
                    if (iIntValue <= 0) {
                        iIntValue = 1;
                    }
                    return Integer.valueOf(iIntValue);
                } catch (Throwable unused) {
                    return 1;
                }
            }
        });
        addHook(new Hook() { // from class: com.virtualapppubg.client.hook.patchs.isub.SubPatch.4
            @Override // com.virtualapppubg.client.hook.base.Hook
            public String getName() {
                return "getDefaultSubId";
            }

            @Override // com.virtualapppubg.client.hook.base.Hook
            public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
                try {
                    Object objInvoke = method.invoke(obj, objArr);
                    if (!(objInvoke instanceof Integer)) {
                        return 1;
                    }
                    int iIntValue = ((Integer) objInvoke).intValue();
                    if (iIntValue <= 0) {
                        iIntValue = 1;
                    }
                    return Integer.valueOf(iIntValue);
                } catch (Throwable unused) {
                    return 1;
                }
            }
        });
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public HookSubBinder initHookObject() {
        return new HookSubBinder();
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public void inject() {
        getHookObject().injectService(HookSubBinder.SERVICE_NAME);
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        return ServiceManager.getService(HookSubBinder.SERVICE_NAME) != getHookObject();
    }
}
