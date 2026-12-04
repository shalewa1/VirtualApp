package com.virtualapppubg.client.hook.patchs.account;

public class Hook_RemoveAccountAsUser extends Hook_RemoveAccount {
    @Override // com.virtualapppubg.client.hook.patchs.account.Hook_RemoveAccount, com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "removeAccountAsUser";
    }
}
