package com.virtualapppubg.client.hook.patchs.am;

import android.app.ActivityManager;
import android.os.RemoteException;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.helper.proto.AppTaskInfo;
import com.virtualapppubg.internal.p2.g;
import com.virtualapppubg.internal.u2.c;
import java.lang.reflect.Method;
import java.util.List;

class Hook_GetTasks extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "getTasks";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean isEnable() {
        return isAppProcess();
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        List list = (List) method.invoke(obj, objArr);
        for (int i = 0; i < list.size(); i++) {
            ActivityManager.RunningTaskInfo runningTaskInfo = (ActivityManager.RunningTaskInfo) list.get(i);
            c cVar = c.c;
            int i2 = runningTaskInfo.id;
            cVar.getClass();
            try {
                AppTaskInfo taskInfo = cVar.h().getTaskInfo(i2);
                if (taskInfo != null) {
                    runningTaskInfo.topActivity = taskInfo.topActivity;
                    runningTaskInfo.baseActivity = taskInfo.baseActivity;
                }
            } catch (RemoteException e) {
                g.a(e);
                throw null;
            }
        }
        return list;
    }
}
