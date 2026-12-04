package com.virtualapppubg.client.hook.patchs.account;

public class Hook_GetAccountsAsUser extends Hook_GetAccounts {
    @Override // com.virtualapppubg.client.hook.patchs.account.Hook_GetAccounts, com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "getAccountsAsUser";
    }
}
