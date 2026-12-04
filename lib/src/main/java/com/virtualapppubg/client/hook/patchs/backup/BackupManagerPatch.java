package com.virtualapppubg.client.hook.patchs.backup;

import android.app.backup.BackupManager;
import android.app.backup.IBackupManager;
import android.os.ServiceManager;
import com.virtualapppubg.client.hook.base.PatchObject;
import com.virtualapppubg.client.hook.base.ResultStaticHook;
import com.virtualapppubg.client.hook.binders.HookBackupManagerBinder;
import com.virtualapppubg.internal.z2.b;

public class BackupManagerPatch extends PatchObject<IBackupManager, HookBackupManagerBinder> {
    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public void applyHooks() {
        super.applyHooks();
        addHook(new ResultStaticHook("dataChanged", null));
        addHook(new ResultStaticHook("clearBackupData", null));
        addHook(new ResultStaticHook("agentConnected", null));
        addHook(new ResultStaticHook("agentDisconnected", null));
        addHook(new ResultStaticHook("restoreAtInstall", null));
        addHook(new ResultStaticHook("setBackupEnabled", null));
        addHook(new ResultStaticHook("setBackupProvisioned", null));
        addHook(new ResultStaticHook("backupNow", null));
        addHook(new ResultStaticHook("fullBackup", null));
        addHook(new ResultStaticHook("fullTransportBackup", null));
        addHook(new ResultStaticHook("fullRestore", null));
        addHook(new ResultStaticHook("acknowledgeFullBackupOrRestore", null));
        addHook(new ResultStaticHook("getCurrentTransport", null));
        addHook(new ResultStaticHook("listAllTransports", new String[0]));
        addHook(new ResultStaticHook("selectBackupTransport", null));
        Boolean bool = Boolean.FALSE;
        addHook(new ResultStaticHook("isBackupEnabled", bool));
        addHook(new ResultStaticHook("setBackupPassword", Boolean.TRUE));
        addHook(new ResultStaticHook("hasBackupPassword", bool));
        addHook(new ResultStaticHook("beginRestoreSession", null));
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public HookBackupManagerBinder initHookObject() {
        return new HookBackupManagerBinder();
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public void inject() {
        getHookObject().injectService("backup");
        new b(BackupManager.class).m("sService", null);
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        return getHookObject() != ServiceManager.getService("backup");
    }
}
