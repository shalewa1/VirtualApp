package com.virtualapppubg.client.hook.binders;

import android.app.backup.IBackupManager;
import android.os.IBinder;
import android.os.ServiceManager;
import com.virtualapppubg.client.hook.base.HookBinder;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class HookBackupManagerBinder extends HookBinder<IBackupManager> {
    @Override // com.virtualapppubg.client.hook.base.HookBinder
    
    public IBackupManager mo0createInterface(IBinder iBinder) {
        return IBackupManager.Stub.asInterface(iBinder);
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public Object onInvoke(Object obj, Method method, Object[] objArr) throws Throwable {
        try {
            return super.onInvoke(obj, method, objArr);
        } catch (Throwable th) {
            th = th;
            if ((th instanceof InvocationTargetException) && th.getCause() != null) {
                th = th.getCause();
            }
            if (!(th instanceof SecurityException)) {
                throw th;
            }
            Class<?> returnType = method.getReturnType();
            if (returnType == Boolean.TYPE || returnType == Boolean.class) {
                return Boolean.FALSE;
            }
            if (returnType == Integer.TYPE || returnType == Integer.class) {
                return 0;
            }
            return (returnType == Long.TYPE || returnType == Long.class) ? 0L : null;
        }
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public IBinder queryBaseBinder() {
        return ServiceManager.getService("backup");
    }
}
