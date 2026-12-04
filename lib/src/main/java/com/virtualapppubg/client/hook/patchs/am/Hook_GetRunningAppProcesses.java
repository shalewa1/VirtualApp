package com.virtualapppubg.client.hook.patchs.am;

import android.app.ActivityManager;
import android.os.Process;
import android.os.RemoteException;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.p2.g;
import com.virtualapppubg.internal.u2.c;
import java.lang.reflect.Method;
import java.util.List;

class Hook_GetRunningAppProcesses extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "getRunningAppProcesses";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public synchronized Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        List<ActivityManager.RunningAppProcessInfo> list;
        try {
            list = (List) method.invoke(obj, objArr);
            if (list != null) {
                int iMyUid = Process.myUid();
                for (ActivityManager.RunningAppProcessInfo runningAppProcessInfo : list) {
                    if (runningAppProcessInfo.uid == iMyUid) {
                        c cVar = c.c;
                        int i = runningAppProcessInfo.pid;
                        cVar.getClass();
                        try {
                            if (cVar.h().isAppPid(i)) {
                                try {
                                    List<String> processPkgList = cVar.h().getProcessPkgList(runningAppProcessInfo.pid);
                                    try {
                                        String appProcessName = cVar.h().getAppProcessName(runningAppProcessInfo.pid);
                                        if (appProcessName != null) {
                                            runningAppProcessInfo.processName = appProcessName;
                                        }
                                        runningAppProcessInfo.pkgList = (String[]) processPkgList.toArray(new String[processPkgList.size()]);
                                    } catch (RemoteException e) {
                                        g.a(e);
                                        throw null;
                                    }
                                } catch (RemoteException e2) {
                                    g.a(e2);
                                    throw null;
                                }
                            } else {
                                continue;
                            }
                        } catch (RemoteException e3) {
                            g.a(e3);
                            throw null;
                        }
                    }
                }
            }
        } catch (Throwable th) {
            throw th;
        }
        return list;
    }
}
