package com.virtualapppubg.client.hook.patchs.am;

class Hook_GetContentProviderExternal extends Hook_GetContentProvider {
    @Override // com.virtualapppubg.client.hook.patchs.am.Hook_GetContentProvider, com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "getContentProviderExternal";
    }

    @Override // com.virtualapppubg.client.hook.patchs.am.Hook_GetContentProvider
    public int getProviderNameIndex() {
        return 0;
    }

    @Override // com.virtualapppubg.client.hook.patchs.am.Hook_GetContentProvider, com.virtualapppubg.client.hook.base.Hook
    public boolean isEnable() {
        return isAppProcess();
    }
}
