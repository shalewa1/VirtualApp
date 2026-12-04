package com.virtualapppubg.client.hook.patchs.account;

import android.accounts.IAccountManager;
import android.os.ServiceManager;
import com.virtualapppubg.client.hook.base.Patch;
import com.virtualapppubg.client.hook.base.PatchObject;
import com.virtualapppubg.client.hook.binders.HookAccountBinder;

@Patch({Hook_AddAccount.class, Hook_AddAccountAsUser.class, Hook_AddAccountExplicitly.class, Hook_RemoveAccount.class, Hook_RemoveAccountAsUser.class, Hook_InvalidateAuthToken.class, Hook_PeekAuthToken.class, Hook_SetPassword.class, Hook_ClearPassword.class, Hook_SetUserData.class, Hook_SetAuthToken.class, Hook_GetAccounts.class, Hook_GetAccountsAsUser.class, Hook_GetAccountsByType.class, Hook_GetAccountTypeForPackage.class, Hook_HasFeatures.class, Hook_GetAuthToken.class, Hook_GetUserData.class, Hook_GetPassword.class, Hook_GetAccountsByFeatures.class, Hook_GetSharedAccountsAsUser.class, Hook_AddSharedAccountAsUser.class, Hook_RemoveSharedAccountAsUser.class, Hook_RenameSharedAccountAsUser.class, Hook_CopyAccountToUser.class, Hook_GetAuthenticatorTypes.class, Hook_EditProperties.class, Hook_ConfirmCredentials.class, Hook_ConfirmCredentialsAsUser.class, Hook_UpdateCredentials.class, Hook_RemoveAccountExplicitly.class, Hook_GetAuthTokenLabel.class, Hook_AddAccountExplicitlyWithVisibility.class, Hook_GetAccountsForPackage.class, Hook_GetAccountsByTypeForPackage.class, Hook_GetAccountsAndVisibilityForPackage.class})
public class AccountManagerPatch extends PatchObject<IAccountManager, HookAccountBinder> {
    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public HookAccountBinder initHookObject() {
        return new HookAccountBinder();
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public void inject() {
        getHookObject().injectService("account");
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        return ServiceManager.getService("account") != getHookObject();
    }
}
