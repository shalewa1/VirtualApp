package com.virtualapppubg.client.hook.patchs.am;

public class Hook_GetIntentSenderWithSourceToken extends Hook_GetIntentSender {
    @Override // com.virtualapppubg.client.hook.patchs.am.Hook_GetIntentSender, com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "getIntentSenderWithSourceToken";
    }

}
