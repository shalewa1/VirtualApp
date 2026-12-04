package com.virtualapppubg.client.hook.patchs.user;

import android.annotation.TargetApi;
import android.os.Bundle;
import android.os.IUserManager;
import android.os.ServiceManager;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.client.hook.base.PatchObject;
import com.virtualapppubg.client.hook.base.ReplaceCallingPkgHook;
import com.virtualapppubg.client.hook.base.ResultStaticHook;
import com.virtualapppubg.client.hook.binders.HookUserBinder;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;

@TargetApi(17)
public class UserManagerPatch extends PatchObject<IUserManager, HookUserBinder> {
    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public void applyHooks() {
        super.applyHooks();
        addHook(new ReplaceCallingPkgHook("setApplicationRestrictions"));
        addHook(new ReplaceCallingPkgHook("getApplicationRestrictions"));
        addHook(new ReplaceCallingPkgHook("getApplicationRestrictionsForUser"));
        addHook(new ResultStaticHook("getUserIcon", null));
        addHook(new ResultStaticHook("getDefaultGuestRestrictions", null));
        addHook(new ResultStaticHook("setDefaultGuestRestrictions", null));
        addHook(new ResultStaticHook("removeRestrictions", null));
        addHook(new ResultStaticHook("createUser", null));
        addHook(new ResultStaticHook("createProfileForUser", null));
        Boolean bool = Boolean.FALSE;
        addHook(new ResultStaticHook("isManagedProfile", bool));
        addHook(new ResultStaticHook("isQuietModeEnabled", bool));
        addHook(new ResultStaticHook("isDemoUser", bool));
        addHook(new ResultStaticHook("isGuestUser", bool));
        addHook(new ResultStaticHook("isRestrictedProfile", bool));
        addHook(new ResultStaticHook("isRestricted", bool));
        Boolean bool2 = Boolean.TRUE;
        addHook(new ResultStaticHook("isUserUnlocked", bool2));
        addHook(new ResultStaticHook("isUserRunning", bool2));
        addHook(new ResultStaticHook("isUserUnlockingOrUnlocked", bool2));
        addHook(new ResultStaticHook("setUserEnabled", null));
        addHook(new ResultStaticHook("removeUser", bool));
        addHook(new ResultStaticHook("setUserName", null));
        addHook(new ResultStaticHook("setUserIcon", null));
        addHook(new ResultStaticHook("canAddMoreManagedProfiles", bool));
        addHook(new ResultStaticHook("setUserRestrictions", null));
        addHook(new ResultStaticHook("setUserRestriction", null));
        addHook(new ResultStaticHook("getUserRestrictions", new Bundle()));
        addHook(new ResultStaticHook("getBaseUserRestrictions", new Bundle()));
        addHook(new ResultStaticHook("hasUserRestriction", bool));
        addHook(new ResultStaticHook("hasBaseUserRestriction", bool));
        addHook(new ResultStaticHook("getUserAccount", null));
        addHook(new ResultStaticHook("markGuestForDeletion", bool2));
        addHook(new ResultStaticHook("createRestrictedProfile", null));
        addHook(new ResultStaticHook("getPrimaryUser", null));
        addHook(new ResultStaticHook("getUserName", ""));
        addHook(new ResultStaticHook("getSeedAccountOptions", null));
        addHook(new ResultStaticHook("getSeedAccountName", null));
        addHook(new ResultStaticHook("getSeedAccountType", null));
        addHook(new ResultStaticHook("getProfileIds", new int[]{0}));
        addHook(new ResultStaticHook("getUserCreationTime", 0L));
        addHook(new ResultStaticHook("hasBadge", bool));
        addHook(new ResultStaticHook("canAddMoreUsers", bool));
        addHook(new Hook() { // from class: com.virtualapppubg.client.hook.patchs.user.UserManagerPatch.1
            @Override // com.virtualapppubg.client.hook.base.Hook
            public String getName() {
                return "isUserOfType";
            }

            @Override // com.virtualapppubg.client.hook.base.Hook
            public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
                int iIntValue;
                String str = null;
                if (objArr != null) {
                    iIntValue = 0;
                    for (Object obj2 : objArr) {
                        if (obj2 instanceof Integer) {
                            iIntValue = ((Integer) obj2).intValue();
                        } else if (obj2 instanceof String) {
                            str = (String) obj2;
                        }
                    }
                } else {
                    iIntValue = 0;
                }
                if ("android.os.usertype.full.SYSTEM".equals(str)) {
                    return Boolean.valueOf(iIntValue == 0);
                }
                return Boolean.FALSE;
            }
        });
        addHook(new Hook() { // from class: com.virtualapppubg.client.hook.patchs.user.UserManagerPatch.2
            @Override // com.virtualapppubg.client.hook.base.Hook
            public String getName() {
                return "isUserAdmin";
            }

            /** Only user 0 (or an unspecified user) is an admin. */
            @Override // com.virtualapppubg.client.hook.base.Hook
            public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
                boolean z = true;
                if (objArr != null && objArr.length > 0 && (objArr[0] instanceof Integer) && ((Integer) objArr[0]).intValue() != 0) {
                    z = false;
                }
                return Boolean.valueOf(z);
            }
        });
        addHook(new Hook() { // from class: com.virtualapppubg.client.hook.patchs.user.UserManagerPatch.3
            @Override // com.virtualapppubg.client.hook.base.Hook
            public String getName() {
                return "getUserSerialNumber";
            }

            @Override // com.virtualapppubg.client.hook.base.Hook
            public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
                int iIntValue = 0;
                if (objArr != null && objArr.length > 0) {
                    Object obj2 = objArr[0];
                    if (obj2 instanceof Integer) {
                        iIntValue = ((Integer) obj2).intValue();
                    }
                }
                return Integer.valueOf(iIntValue);
            }
        });
        addHook(new Hook() { // from class: com.virtualapppubg.client.hook.patchs.user.UserManagerPatch.4
            @Override // com.virtualapppubg.client.hook.base.Hook
            public String getName() {
                return "getUserHandle";
            }

            @Override // com.virtualapppubg.client.hook.base.Hook
            public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
                int iIntValue = 0;
                if (objArr != null && objArr.length > 0) {
                    Object obj2 = objArr[0];
                    if (obj2 instanceof Integer) {
                        iIntValue = ((Integer) obj2).intValue();
                    }
                }
                return Integer.valueOf(iIntValue);
            }
        });
        Object adminUserInfo = null;
        try {
            Class<?> cls = Class.forName("android.content.pm.UserInfo");
            Class<?> cls2 = Integer.TYPE;
            Constructor<?> declaredConstructor = cls.getDeclaredConstructor(cls2, String.class, cls2);
            declaredConstructor.setAccessible(true);
            adminUserInfo = declaredConstructor.newInstance(0, "Admin", 1);
        } catch (Throwable unused) {
        }
        final Object objNewInstance = adminUserInfo;
        addHook(new ResultStaticHook("getUserInfo", objNewInstance));
        addHook(new ResultStaticHook("getProfileParent", objNewInstance));
        addHook(new Hook() { // from class: com.virtualapppubg.client.hook.patchs.user.UserManagerPatch.5
            @Override // com.virtualapppubg.client.hook.base.Hook
            public String getName() {
                return "getUsers";
            }

            @Override // com.virtualapppubg.client.hook.base.Hook
            public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
                ArrayList arrayList = new ArrayList();
                Object obj2 = objNewInstance;
                if (obj2 != null) {
                    arrayList.add(obj2);
                }
                return arrayList;
            }
        });
        addHook(new Hook() { // from class: com.virtualapppubg.client.hook.patchs.user.UserManagerPatch.6
            @Override // com.virtualapppubg.client.hook.base.Hook
            public String getName() {
                return "getProfiles";
            }

            @Override // com.virtualapppubg.client.hook.base.Hook
            public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
                ArrayList arrayList = new ArrayList();
                Object obj2 = objNewInstance;
                if (obj2 != null) {
                    arrayList.add(obj2);
                }
                return arrayList;
            }
        });
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public HookUserBinder initHookObject() {
        return new HookUserBinder();
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public void inject() {
        getHookObject().injectService("user");
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        return getHookObject() != ServiceManager.getService("user");
    }
}
