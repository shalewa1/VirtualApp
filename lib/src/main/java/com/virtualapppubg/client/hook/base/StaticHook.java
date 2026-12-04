package com.virtualapppubg.client.hook.base;

public class StaticHook extends Hook {
    private String mName;

    public StaticHook(String str) {
        this.mName = str;
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return this.mName;
    }
}
