package com.virtualapppubg.client.hook.patchs.am;

class Hook_BindIsolatedService extends Hook_BindService {
    @Override // com.virtualapppubg.client.hook.patchs.am.Hook_BindService, com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "bindIsolatedService";
    }
}
