package com.virtualapppubg.service.am;

import android.app.ActivityManager;
import android.app.IApplicationThread;
import android.app.IServiceConnection;
import android.app.Notification;
import android.content.ComponentName;
import android.content.ContentProviderClient;
import android.content.Context;
import android.content.IContentProvider;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.ComponentInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ProviderInfo;
import android.content.pm.ServiceInfo;
import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Parcel;
import android.os.Process;
import android.os.RemoteException;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.Log;
import android.util.Pair;
import android.util.SparseArray;
import com.virtualapppubg.client.IVClient;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.helper.proto.AppInfo;
import com.virtualapppubg.helper.proto.AppTaskInfo;
import com.virtualapppubg.helper.proto.VActRedirectResult;
import com.virtualapppubg.helper.proto.VParceledListSlice;
import com.virtualapppubg.helper.proto.VRedirectActRequest;
import com.virtualapppubg.internal.d3.a;
import com.virtualapppubg.internal.d3.b;
import com.virtualapppubg.internal.d3.c;
import com.virtualapppubg.internal.d3.f;
import com.virtualapppubg.internal.d3.g;
import com.virtualapppubg.internal.d3.h;
import com.virtualapppubg.internal.d3.k;
import com.virtualapppubg.internal.d3.l;
import com.virtualapppubg.internal.d3.m;
import com.virtualapppubg.internal.d3.n;
import com.virtualapppubg.internal.d3.o;
import com.virtualapppubg.internal.d3.p;
import com.virtualapppubg.internal.w2.i;
import com.virtualapppubg.service.IActivityManager;
import com.virtualapppubg.service.interfaces.IProcessObserver;
import com.virtualapppubg.service.pm.VPackageManagerService;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

public class VActivityManagerService extends IActivityManager.Stub {
    private String mLastPendingCallerPkg;
    private static final AtomicReference<VActivityManagerService> sService = new AtomicReference<>();
    private static final String TAG = "VActivityManagerService";
    private final Map<String, m> stubInfoMap = new ConcurrentHashMap();
    private final Set<String> stubProcessList = new HashSet();
    private final b mMainStack = new b();
    private final List<l> mHistory = new ArrayList();
    public final h mProviderList = new h();
    private final g mProcessMap = new g();
    private ActivityManager am = (ActivityManager) VirtualCore.getCore().getContext().getSystemService("activity");
    private Map<String, ProcessRecord> mPendingProcesses = new HashMap();

    private void addRecord(l lVar) {
        this.mHistory.add(lVar);
    }

    private void cleanUpForFreshHostLaunchLocked(String str, int i, int i2) {
        int i3;
        String str2;
        ContentProviderClient contentProviderClient;
        pruneDeadProcessesLocked();
        synchronized (this.mMainStack) {
            try {
                ListIterator listIterator = this.mMainStack.a.listIterator();
                while (listIterator.hasNext()) {
                    c cVar = (c) listIterator.next();
                    if (cVar.e == i && cVar.a(str)) {
                        cVar.b.clear();
                        cVar.a.clear();
                        listIterator.remove();
                    }
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        if (i > 0) {
            str = str + ":c" + i;
        }
        Iterator<Map.Entry<String, ProcessRecord>> it = this.mPendingProcesses.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, ProcessRecord> next = it.next();
            String key = next.getKey();
            if (key != null && key.equals(str)) {
                ProcessRecord value = next.getValue();
                if (value != null && (contentProviderClient = value.providerClient) != null) {
                    try {
                        contentProviderClient.release();
                    } catch (Throwable unused) {
                    }
                    value.providerClient = null;
                }
                it.remove();
            }
        }
        ArrayList<ProcessRecord> arrayList = new ArrayList();
        synchronized (this.mProcessMap) {
            for (int i4 = 0; i4 < this.mProcessMap.b.size(); i4++) {
                try {
                    ProcessRecord processRecord = (ProcessRecord) this.mProcessMap.b.valueAt(i4);
                    if (processRecord != null && (i3 = processRecord.pid) != i2 && i3 != Process.myPid() && (str2 = processRecord.processName) != null && str2.equals(str)) {
                        arrayList.add(processRecord);
                    }
                } catch (Throwable th2) {
                    throw th2;
                }
            }
        }
        for (ProcessRecord processRecord2 : arrayList) {
            onProcessDead(processRecord2);
            int i5 = processRecord2.pid;
            if (i5 > 0) {
                Process.killProcess(i5);
            }
        }
    }

    
    public ComponentName dispatchStartService(ProcessRecord processRecord, l lVar, ServiceInfo serviceInfo, Intent intent, boolean z) {
        Intent intent2;
        if (processRecord == null || lVar == null || serviceInfo == null) {
            return null;
        }
        IApplicationThread iApplicationThread = processRecord.thread;
        lVar.d = processRecord.pid;
        lVar.i = iApplicationThread;
        if (!lVar.l) {
            lVar.l = true;
            scheduleCreateService(processRecord, lVar.f, lVar.e);
        }
        synchronized (lVar.a) {
            try {
                for (k kVar : lVar.a) {
                    if (kVar != null && (intent2 = kVar.b) != null) {
                        scheduleBindService(lVar, intent2, false);
                    }
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        if (z && intent != null) {
            int i = lVar.g + 1;
            lVar.g = i;
            ApplicationInfo applicationInfo = serviceInfo.applicationInfo;
            scheduleServiceArgs(processRecord, lVar.f, applicationInfo != null && applicationInfo.targetSdkVersion < 5, i, 0, intent);
        }
        return new ComponentName(serviceInfo.packageName, serviceInfo.name);
    }

    private ActivityInfo ensureAppInfo(ActivityInfo activityInfo) {
        if (activityInfo != null && activityInfo.applicationInfo == null) {
            try {
                AppInfo appInfoFindApp = VirtualCore.getCore().findApp(activityInfo.packageName);
                if (appInfoFindApp != null && appInfoFindApp.getApplicationInfo() != null) {
                    activityInfo.applicationInfo = appInfoFindApp.getApplicationInfo();
                }
            } catch (Throwable unused) {
            }
            if (activityInfo.applicationInfo == null) {
                ApplicationInfo applicationInfo = new ApplicationInfo();
                activityInfo.applicationInfo = applicationInfo;
                applicationInfo.packageName = activityInfo.packageName;
            }
        }
        return activityInfo;
    }

    private l findRecord(IServiceConnection iServiceConnection) {
        synchronized (this.mHistory) {
            try {
                for (l lVar : this.mHistory) {
                    Iterator it = lVar.a.iterator();
                    while (it.hasNext()) {
                        if (((k) it.next()).b(iServiceConnection)) {
                            return lVar;
                        }
                    }
                }
                return null;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    private int getCloneIdForPidLocked(int i) {
        String str;
        int iIndexOf;
        ProcessRecord processRecordFindProcess = findProcess(i);
        if (processRecordFindProcess == null || (str = processRecordFindProcess.processName) == null || (iIndexOf = str.indexOf(":c")) <= 0) {
            return 0;
        }
        try {
            return Integer.parseInt(processRecordFindProcess.processName.substring(iIndexOf + 2));
        } catch (Throwable unused) {
            return 0;
        }
    }

    private String getProcessName(int i) {
        try {
            File file = new File("/proc/" + i + "/cmdline");
            if (file.exists()) {
                BufferedReader bufferedReader = new BufferedReader(new FileReader(file));
                String line = bufferedReader.readLine();
                bufferedReader.close();
                if (line != null) {
                    return line.trim();
                }
            }
        } catch (Throwable unused) {
        }
        try {
            List<ActivityManager.RunningAppProcessInfo> runningAppProcesses = this.am.getRunningAppProcesses();
            if (runningAppProcesses == null) {
                return null;
            }
            for (ActivityManager.RunningAppProcessInfo runningAppProcessInfo : runningAppProcesses) {
                if (runningAppProcessInfo.pid == i) {
                    return runningAppProcessInfo.processName;
                }
            }
            return null;
        } catch (Throwable unused2) {
            return null;
        }
    }

    public static VActivityManagerService getService() {
        return sService.get();
    }

    private synchronized int getTopTaskId() {
        try {
            List<ActivityManager.RunningTaskInfo> runningTasks = this.am.getRunningTasks(1);
            if (runningTasks != null && runningTasks.size() > 0) {
                return runningTasks.get(0).id;
            }
        } catch (Throwable unused) {
        }
        return -1;
    }

    private boolean hasActivityInPid(int i) {
        LinkedList<a> linkedList;
        synchronized (this.mMainStack.a) {
            try {
                for (c cVar : this.mMainStack.a) {
                    if (cVar != null && (linkedList = cVar.a) != null) {
                        for (a aVar : linkedList) {
                            if (aVar != null && aVar.a == i) {
                                return true;
                            }
                        }
                    }
                }
                return false;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    private static boolean isProcessRecordAlive(ProcessRecord processRecord) {
        IVClient iVClient;
        if (processRecord != null && processRecord.pid > 0 && (iVClient = processRecord.client) != null) {
            try {
                IBinder iBinderAsBinder = iVClient.asBinder();
                if (iBinderAsBinder != null && iBinderAsBinder.isBinderAlive() && iBinderAsBinder.pingBinder()) {
                    return true;
                }
            } catch (Throwable unused) {
            }
        }
        return false;
    }

    private boolean isStubComponent(ComponentInfo componentInfo) {
        Bundle bundle = componentInfo.metaData;
        return bundle != null && TextUtils.equals(bundle.getString("X-Identity"), "Stub-User");
    }

    private boolean isStubPendingLocked(m mVar) {
        m mVar2;
        if (mVar == null) {
            return false;
        }
        for (ProcessRecord processRecord : this.mPendingProcesses.values()) {
            if (processRecord != null && (mVar2 = processRecord.stubInfo) != null && mVar2.equals(mVar)) {
                return true;
            }
        }
        return false;
    }

    private boolean linkProviderToDeath(String str, IBinder iBinder) {
        if (iBinder == null) {
            return false;
        }
        try {
            iBinder.linkToDeath(new o(this, str, iBinder), 0);
            return true;
        } catch (RemoteException unused) {
            return false;
        }
    }

    
    public void onProcessDead(ProcessRecord processRecord) {
        ApplicationInfo applicationInfo;
        String str;
        if (processRecord != null && (applicationInfo = processRecord.info) != null && (str = applicationInfo.packageName) != null && !str.equals(VirtualCore.getCore().getHostPkg())) {
            Log.w("VIRTUALAPPPUBG_VAM", "Virtual app process died: " + processRecord.processName + " (pkg=" + str + ", pid=" + processRecord.pid + ")");
        }
        ContentProviderClient contentProviderClient = processRecord.providerClient;
        if (contentProviderClient != null) {
            try {
                contentProviderClient.release();
            } catch (Throwable unused) {
            }
            processRecord.providerClient = null;
        }
        g gVar = this.mProcessMap;
        int i = processRecord.pid;
        SparseArray sparseArray = gVar.b;
        ProcessRecord processRecord2 = (ProcessRecord) sparseArray.get(i);
        if (processRecord2 != null) {
            gVar.a.remove(processRecord2.processName);
            sparseArray.remove(i);
        }
        processDead(processRecord);
        processRecord.lock.open();
        processRecord.attachLock.open();
        synchronized (processRecord.pendingOperations) {
            processRecord.pendingOperations.clear();
        }
    }

    private ProcessRecord performStartProcessLocked(m mVar, ApplicationInfo applicationInfo, String str) {
        ProcessRecord processRecord = new ProcessRecord(mVar, applicationInfo, str, VPackageManagerService.getService().queryContentProviders(str, 0).getList(), VPackageManagerService.getService().querySharedPackages(applicationInfo.packageName));
        this.mPendingProcesses.put(str, processRecord);
        new Thread(new p(mVar, processRecord), "StartProcess-" + str).start();
        return processRecord;
    }

    private void pruneDeadProcessesLocked() {
        ArrayList arrayList = new ArrayList();
        synchronized (this.mProcessMap) {
            for (int i = 0; i < this.mProcessMap.b.size(); i++) {
                try {
                    ProcessRecord processRecord = (ProcessRecord) this.mProcessMap.b.valueAt(i);
                    if (!isProcessRecordAlive(processRecord)) {
                        arrayList.add(processRecord);
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        }
        Iterator it = arrayList.iterator();
        while (it.hasNext()) {
            onProcessDead((ProcessRecord) it.next());
        }
        long jElapsedRealtime = SystemClock.elapsedRealtime();
        Iterator<Map.Entry<String, ProcessRecord>> it2 = this.mPendingProcesses.entrySet().iterator();
        while (it2.hasNext()) {
            ProcessRecord value = it2.next().getValue();
            if (value == null || jElapsedRealtime - value.createTime > 6000) {
                if (value != null) {
                    value.attachLock.open();
                    value.lock.open();
                    synchronized (value.pendingOperations) {
                        value.pendingOperations.clear();
                    }
                    ContentProviderClient contentProviderClient = value.providerClient;
                    if (contentProviderClient != null) {
                        try {
                            contentProviderClient.release();
                        } catch (Throwable unused) {
                        }
                        value.providerClient = null;
                    }
                }
                it2.remove();
            }
        }
    }

    /** The process record that currently runs {@code stub}, if any. */
    private ProcessRecord findRecordForStub(m stub) {
        synchronized (this.mProcessMap) {
            SparseArray<ProcessRecord> records = this.mProcessMap.b;
            for (int i = 0; i < records.size(); i++) {
                ProcessRecord record = records.valueAt(i);
                if (record.stubInfo != null && record.stubInfo.equals(stub)) {
                    return record;
                }
            }
        }
        return null;
    }

    /**
     * then a stub whose stale OS process is killed, then the oldest idle virtual process (not the
     * top task, not pending, at least 20 s old, without activities) which is recycled.
     */
    private m queryFreeStubForProcess(String str) {
        pruneDeadProcessesLocked();
        HashSet<String> runningNames = new HashSet<>();
        HashMap<String, Integer> runningPids = new HashMap<>();
        try {
            List<ActivityManager.RunningAppProcessInfo> runningAppProcesses = this.am.getRunningAppProcesses();
            if (runningAppProcesses != null) {
                for (ActivityManager.RunningAppProcessInfo processInfo : runningAppProcesses) {
                    if (processInfo != null && processInfo.processName != null) {
                        runningNames.add(processInfo.processName);
                        runningPids.put(processInfo.processName, Integer.valueOf(processInfo.pid));
                    }
                }
            }
        } catch (Throwable unused) {
        }
        for (m stub : getStubs()) {
            boolean running = runningNames.contains(stub.a);
            if (findRecordForStub(stub) == null && !running && !isStubPendingLocked(stub)) {
                return stub;
            }
        }
        for (m stub2 : getStubs()) {
            if (isStubPendingLocked(stub2) || findRecordForStub(stub2) != null) {
                continue;
            }
            Integer pid = runningPids.get(stub2.a);
            if (pid != null && pid.intValue() > 0) {
                try {
                    Process.killProcess(pid.intValue());
                    Thread.sleep(50L);
                } catch (Throwable unused2) {
                }
            }
            return stub2;
        }
        c topTask = getTopTask();
        int topPid = (topTask == null || topTask.e() == null) ? -1 : topTask.e().a;
        long now = SystemClock.elapsedRealtime();
        ProcessRecord victim = null;
        synchronized (this.mProcessMap) {
            for (int i = 0; i < this.mProcessMap.b.size(); i++) {
                ProcessRecord record = (ProcessRecord) this.mProcessMap.b.valueAt(i);
                if (record != null && record.pid != topPid && record.stubInfo != null && !isStubPendingLocked(record.stubInfo) && now - record.createTime >= 20000 && !hasActivityInPid(record.pid)) {
                    victim = record;
                    break;
                }
            }
        }
        if (victim == null) {
            return null;
        }
        m victimStub = victim.stubInfo;
        onProcessDead(victim);
        if (victim.pid > 0) {
            try {
                Process.killProcess(victim.pid);
            } catch (Throwable unused3) {
            }
        }
        return victimStub;
    }

    private VActRedirectResult redirectTargetActivityLocked(VRedirectActRequest vRedirectActRequest) {
        ActivityInfo activityInfo;
        int i;
        IBinder iBinderF;
        int i2;
        c cVarD;
        ActivityInfo activityInfo2;
        c topTask;
        c cVarD2;
        c topTask2;
        c cVarE;
        VActRedirectResult vActRedirectResult = null;
        Log.e("VIRTUALAPPPUBG_VAM", "redirectTargetActivityLocked step 1");
        if (vRedirectActRequest != null && (activityInfo = vRedirectActRequest.targetActInfo) != null) {
            int i3 = vRedirectActRequest.targetFlags;
            int i4 = vRedirectActRequest.cloneId;
            String strG0 = com.virtualapppubg.internal.z2.a.g0(activityInfo);
            if (i4 > 0) {
                strG0 = strG0 + ":c" + i4;
            }
            Log.e("VIRTUALAPPPUBG_VAM", "redirectTargetActivityLocked step 2: targetProcessName=" + strG0);
            if (vRedirectActRequest.fromHost) {
                String str = activityInfo.packageName;
                if (str != null && !com.virtualapppubg.internal.w2.h.t(str)) {
                    ProcessRecord processRecordB = this.mProcessMap.b(strG0);
                    if (processRecordB == null) {
                        synchronized (this.mProcessMap) {
                            for (int i5 = 0; i5 < this.mProcessMap.b.size(); i5++) {
                                try {
                                    ProcessRecord processRecord = (ProcessRecord) this.mProcessMap.b.valueAt(i5);
                                    if (processRecord != null && strG0.equals(processRecord.processName)) {
                                        processRecordB = processRecord;
                                        break;
                                    }
                                } catch (Throwable th) {
                                    throw th;
                                }
                            }
                        }
                    }
                    if (processRecordB != null && isProcessRecordAlive(processRecordB) && (cVarE = this.mMainStack.e(i4, activityInfo.packageName)) != null && !cVarE.a.isEmpty()) {
                        try {
                            this.am.moveTaskToFront(cVarE.d, 1);
                        } catch (Throwable unused) {
                        }
                        a aVarE = cVarE.e();
                        if (aVarE != null && processRecordB.thread != null) {
                            return new VActRedirectResult(aVarE.b, processRecordB.thread.asBinder());
                        }
                    }
                    cleanUpForFreshHostLaunchLocked(activityInfo.packageName, i4, Binder.getCallingPid());
                }
                i2 = 270532608;
                iBinderF = null;
            } else {
                String strH0 = com.virtualapppubg.internal.z2.a.h0(activityInfo);
                a aVarA = this.mMainStack.a(vRedirectActRequest.resultTo);
                if ((32768 & i3) != 0 && (cVarD2 = this.mMainStack.d(strH0)) != null) {
                    Iterator it = cVarD2.a.iterator();
                    while (it.hasNext()) {
                        com.virtualapppubg.internal.w2.a.a(((a) it.next()).b);
                    }
                }
                if (activityInfo.launchMode == 3) {
                    c cVarD3 = this.mMainStack.d(strH0);
                    if (cVarD3 != null) {
                        this.am.moveTaskToFront(cVarD3.d, 0);
                        a aVarE2 = cVarD3.e();
                        return new VActRedirectResult(aVarE2.b, findProcess(aVarE2.a).thread.asBinder());
                    }
                    i = 402653184;
                } else {
                    i = 0;
                }
                if (activityInfo.launchMode == 1 && (topTask = getTopTask()) != null && topTask.c(activityInfo)) {
                    a aVarE3 = topTask.e();
                    return new VActRedirectResult(aVarE3.b, findProcess(aVarE3.a).thread.asBinder());
                }
                if (activityInfo.launchMode == 2) {
                    i |= 4194304;
                    c topTask3 = getTopTask();
                    if (topTask3 != null && topTask3.b(activityInfo)) {
                        ListIterator listIterator = topTask3.a.listIterator(topTask3.d());
                        a aVar = null;
                        while (listIterator.hasPrevious()) {
                            aVar = (a) listIterator.previous();
                            if (com.virtualapppubg.internal.z2.a.t0(aVar.c, activityInfo)) {
                                break;
                            }
                            com.virtualapppubg.internal.w2.a.a(aVar.b);
                        }
                        if (aVar != null) {
                            return new VActRedirectResult(aVar.b, findProcess(aVar.a).thread.asBinder());
                        }
                    }
                }
                if (aVarA == null || (activityInfo2 = aVarA.d) == null || aVarA.c.launchMode != 3) {
                    iBinderF = null;
                } else {
                    String strH1 = com.virtualapppubg.internal.z2.a.h0(activityInfo2);
                    synchronized (this.mMainStack) {
                        try {
                            c cVarD4 = this.mMainStack.d(strH1);
                            if (cVarD4 != null) {
                                this.am.moveTaskToFront(cVarD4.d, 0);
                                iBinderF = cVarD4.f();
                            } else {
                                iBinderF = null;
                            }
                        } catch (Throwable th2) {
                            throw th2;
                        }
                    }
                }
                int i6 = (i3 & 262144) != 0 ? 262144 | i : i;
                if ((i3 & 67108864) != 0 && (cVarD = this.mMainStack.d(strH0)) != null && cVarD.b(activityInfo)) {
                    if (cVarD.c(activityInfo)) {
                        com.virtualapppubg.internal.w2.a.a(cVarD.f());
                        return new VActRedirectResult();
                    }
                    ListIterator listIterator2 = cVarD.a.listIterator();
                    while (listIterator2.hasNext()) {
                        a aVar2 = (a) listIterator2.next();
                        if (com.virtualapppubg.internal.z2.a.t0(aVar2.c, activityInfo)) {
                            while (listIterator2.hasNext()) {
                                com.virtualapppubg.internal.w2.a.a(((a) listIterator2.next()).b);
                            }
                            return new VActRedirectResult(aVar2.b, findProcess(aVar2.a).thread.asBinder());
                        }
                    }
                }
                i2 = i6;
            }
            Log.e("VIRTUALAPPPUBG_VAM", "redirectTargetActivityLocked: calling startProcess for " + strG0);
            ProcessRecord processRecordStartProcess = startProcess(strG0, activityInfo.applicationInfo);
            Log.e("VIRTUALAPPPUBG_VAM", "redirectTargetActivityLocked: startProcess returned " + processRecordStartProcess);
            if (processRecordStartProcess == null) {
                Log.e("VIRTUALAPPPUBG_VAM", "redirectTargetActivityLocked: processRecord is NULL!");
                return null;
            }
            m mVar = processRecordStartProcess.stubInfo;
            StringBuilder sb = new StringBuilder("redirectTargetActivityLocked: selectedStub=");
            sb.append(mVar != null ? mVar.a : "null");
            Log.e("VIRTUALAPPPUBG_VAM", sb.toString());
            ActivityInfo activityInfoA = mVar != null ? mVar.a(activityInfo) : null;
            Log.e("VIRTUALAPPPUBG_VAM", "redirectTargetActivityLocked: stubActInfo=" + activityInfoA);
            if (activityInfoA == null) {
                return null;
            }
            vActRedirectResult = new VActRedirectResult(activityInfoA, i2);
            if (!vRedirectActRequest.fromHost && vRedirectActRequest.resultTo == null && iBinderF == null && (topTask2 = getTopTask()) != null && topTask2.e() != null) {
                iBinderF = topTask2.e().b;
            }
            vActRedirectResult.replaceToken = iBinderF;
        }
        return vActRedirectResult;
    }

    private static ServiceInfo resolveServiceInfo(Intent intent) {
        AppInfo appInfoFindApp;
        if (intent != null) {
            ServiceInfo serviceInfoResolveServiceInfo = VirtualCore.getCore().resolveServiceInfo(intent);
            if (serviceInfoResolveServiceInfo != null) {
                Log.e("VIRTUALAPPPUBG_ACC", "resolveServiceInfo from PM: " + serviceInfoResolveServiceInfo.name + " (" + serviceInfoResolveServiceInfo.processName + ") for " + intent);
                return serviceInfoResolveServiceInfo;
            }
            ComponentName component = intent.getComponent();
            if (component != null && "com.google.android.gms".equals(component.getPackageName()) && (appInfoFindApp = VirtualCore.getCore().findApp("com.google.android.gms")) != null) {
                ServiceInfo serviceInfo = new ServiceInfo();
                serviceInfo.packageName = component.getPackageName();
                serviceInfo.name = component.getClassName();
                serviceInfo.processName = "com.google.android.gms.ui";
                serviceInfo.applicationInfo = appInfoFindApp.getApplicationInfo();
                Log.e("VIRTUALAPPPUBG_ACC", "resolveServiceInfo fallback: " + serviceInfo.name + " (" + serviceInfo.processName + ") for " + intent);
                return serviceInfo;
            }
        }
        Log.e("VIRTUALAPPPUBG_ACC", "resolveServiceInfo null for " + intent);
        return null;
    }

    private void scheduleBindService(l lVar, Intent intent, boolean z) {
        IVClient iVClient;
        StringBuilder sb = new StringBuilder("VAMS.scheduleBindService: r=");
        sb.append(lVar != null ? lVar.e.name : "null");
        sb.append(" service=");
        sb.append(intent);
        sb.append(" rebind=");
        sb.append(z);
        sb.append(" targetClient=");
        sb.append(lVar != null ? lVar.j : "null");
        Log.e("VIRTUALAPPPUBG_ACC", sb.toString());
        if (lVar != null && (iVClient = lVar.j) != null) {
            try {
                if (iVClient.asBinder() != null && lVar.j.asBinder().isBinderAlive()) {
                    lVar.j.scheduleBindService(lVar.f, intent, z);
                    return;
                }
            } catch (Throwable th) {
                Log.e("VIRTUALAPPPUBG_ACC", "VAMS.scheduleBindService targetClient threw exception", th);
            }
        }
        StringBuilder sb2 = new StringBuilder("VAMS.scheduleBindService falling back to targetAppThread=");
        sb2.append(lVar != null ? lVar.i : "null");
        Log.e("VIRTUALAPPPUBG_ACC", sb2.toString());
        com.virtualapppubg.internal.w2.i.b(lVar != null ? lVar.i : null, lVar != null ? lVar.f : null, intent, z);
    }

    private void scheduleCreateService(ProcessRecord processRecord, IBinder iBinder, ServiceInfo serviceInfo) {
        IVClient iVClient;
        if (processRecord != null && (iVClient = processRecord.client) != null) {
            try {
                if (iVClient.asBinder() != null && processRecord.client.asBinder().isBinderAlive()) {
                    processRecord.client.scheduleCreateService(iBinder, serviceInfo);
                    return;
                }
            } catch (Throwable unused) {
            }
        }
        com.virtualapppubg.internal.w2.i.c(processRecord != null ? processRecord.thread : null, iBinder, serviceInfo);
    }

    private void scheduleServiceArgs(ProcessRecord processRecord, IBinder iBinder, boolean z, int i, int i2, Intent intent) {
        IVClient iVClient;
        if (processRecord != null && (iVClient = processRecord.client) != null) {
            try {
                if (iVClient.asBinder() != null && processRecord.client.asBinder().isBinderAlive()) {
                    processRecord.client.scheduleServiceArgs(iBinder, z, i, i2, intent);
                    return;
                }
            } catch (Throwable unused) {
            }
        }
        com.virtualapppubg.internal.w2.i.e(processRecord != null ? processRecord.thread : null, iBinder, z, i, i2, intent);
    }

    private void scheduleStopService(l lVar) {
        IVClient iVClient;
        if (lVar != null) {
            lVar.l = false;
        }
        if (lVar != null && (iVClient = lVar.j) != null) {
            try {
                if (iVClient.asBinder() != null && lVar.j.asBinder().isBinderAlive()) {
                    lVar.j.scheduleStopService(lVar.f);
                    return;
                }
            } catch (Throwable unused) {
            }
        }
        com.virtualapppubg.internal.w2.i.f(lVar != null ? lVar.i : null, lVar != null ? lVar.f : null);
    }

    private void scheduleUnbindService(l lVar, Intent intent) {
        IVClient iVClient;
        if (lVar != null && (iVClient = lVar.j) != null) {
            try {
                if (iVClient.asBinder() != null && lVar.j.asBinder().isBinderAlive()) {
                    lVar.j.scheduleUnbindService(lVar.f, intent);
                    return;
                }
            } catch (Throwable unused) {
            }
        }
        com.virtualapppubg.internal.w2.i.g(lVar != null ? lVar.i : null, lVar != null ? lVar.f : null, intent);
    }

    private ComponentName startServiceCommon(IBinder iBinder, Intent intent, String str, boolean z) {
        try {
            ServiceInfo serviceInfoResolveServiceInfo = resolveServiceInfo(intent);
            if (serviceInfoResolveServiceInfo == null) {
                Log.e("VIRTUALAPPPUBG_ACC", "startServiceCommon: resolveServiceInfo returned null for " + intent);
                return null;
            }
            StringBuilder sb = new StringBuilder("startServiceCommon: for ");
            sb.append(serviceInfoResolveServiceInfo.name);
            sb.append(" proc=");
            String str2 = ((ComponentInfo) serviceInfoResolveServiceInfo).processName;
            if (str2 == null) {
                str2 = ((ComponentInfo) serviceInfoResolveServiceInfo).packageName;
                ((ComponentInfo) serviceInfoResolveServiceInfo).processName = str2;
            }
            sb.append(str2);
            Log.e("VIRTUALAPPPUBG_ACC", sb.toString());
            String str3 = ((ComponentInfo) serviceInfoResolveServiceInfo).processName;
            if (str3 == null) {
                str3 = ((ComponentInfo) serviceInfoResolveServiceInfo).packageName;
                ((ComponentInfo) serviceInfoResolveServiceInfo).processName = str3;
            }
            ProcessRecord processRecordStartProcess = startProcess(str3, serviceInfoResolveServiceInfo.applicationInfo);
            if (processRecordStartProcess == null) {
                return null;
            }
            l lVarFindRecord = findRecord(serviceInfoResolveServiceInfo);
            if (lVarFindRecord == null) {
                lVarFindRecord = new l();
                lVarFindRecord.d = processRecordStartProcess.pid;
                lVarFindRecord.g = 0;
                lVarFindRecord.b = SystemClock.elapsedRealtime();
                lVarFindRecord.i = processRecordStartProcess.thread;
                lVarFindRecord.j = processRecordStartProcess.client;
                lVarFindRecord.f = new Binder();
                lVarFindRecord.e = serviceInfoResolveServiceInfo;
                addRecord(lVarFindRecord);
            }
            Intent intent2 = intent != null ? new Intent(intent) : null;
            if (processRecordStartProcess.thread != null || processRecordStartProcess.client != null) {
                return dispatchStartService(processRecordStartProcess, lVarFindRecord, serviceInfoResolveServiceInfo, intent, z);
            }
            synchronized (processRecordStartProcess.pendingOperations) {
                processRecordStartProcess.pendingOperations.add(new n(this, processRecordStartProcess, lVarFindRecord, serviceInfoResolveServiceInfo, intent2, z));
            }
            return new ComponentName(serviceInfoResolveServiceInfo.packageName, serviceInfoResolveServiceInfo.name);
        } catch (Throwable unused) {
            return null;
        }
    }

    public static void systemReady(Context context) {
        new VActivityManagerService().onCreate(context);
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public void appDoneExecuting() {
        synchronized (this.mProcessMap) {
            try {
                ProcessRecord processRecordA = this.mProcessMap.a(Binder.getCallingPid());
                if (processRecordA != null) {
                    processRecordA.doneExecuting = true;
                    processRecordA.lock.open();
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public synchronized void attachClient(IBinder iBinder) {
        int callingPid = Binder.getCallingPid();
        IVClient client = IVClient.Stub.asInterface(iBinder);
        if (client == null) {
            Log.e("VIRTUALAPPPUBG_VAM", "attachClient: client is null for callingPid=" + callingPid);
            Process.killProcess(callingPid);
            return;
        }
        IApplicationThread thread;
        try {
            thread = com.virtualapppubg.internal.w2.i.a(client.getAppThread());
        } catch (RemoteException e) {
            Log.e("VIRTUALAPPPUBG_VAM", "attachClient: client.getAppThread threw RemoteException for pid=" + callingPid, e);
            thread = null;
        }
        if (thread == null) {
            Log.e("VIRTUALAPPPUBG_VAM", "attachClient: thread is null for callingPid=" + callingPid);
            Process.killProcess(callingPid);
            return;
        }
        // The token handed to the stub process in initProcess is the server-side ProcessRecord.
        ProcessRecord app = null;
        try {
            IBinder token = client.getToken();
            if (token instanceof ProcessRecord) {
                app = (ProcessRecord) token;
            }
        } catch (RemoteException e2) {
            Log.e("VIRTUALAPPPUBG_VAM", "attachClient: client.getToken threw RemoteException for pid=" + callingPid, e2);
        }
        if (app == null) {
            String stubProcessName = getProcessName(callingPid);
            if (stubProcessName != null) {
                for (ProcessRecord pending : this.mPendingProcesses.values()) {
                    if (pending.stubInfo != null && pending.stubInfo.a.equals(stubProcessName)) {
                        app = pending;
                        break;
                    }
                }
            }
        }
        if (app == null) {
            Log.e("VIRTUALAPPPUBG_VAM", "attachClient: app is null for callingPid=" + callingPid + " stub=" + getProcessName(callingPid));
            Process.killProcess(callingPid);
            return;
        }
        try {
            iBinder.linkToDeath(new o(this, iBinder, app), 0);
        } catch (RemoteException unused) {
        }
        app.client = client;
        app.thread = thread;
        app.pid = callingPid;
        this.mPendingProcesses.remove(app.processName);
        this.mProcessMap.a.put(app.processName, app.pid);
        this.mProcessMap.b.put(app.pid, app);
        app.attachLock.open();
        try {
            client.bindApplication(app.processName, app.info, app.sharedPackages, app.providers);
        } catch (RemoteException unused2) {
        }
        ArrayList<Runnable> operations;
        synchronized (app.pendingOperations) {
            operations = new ArrayList<>(app.pendingOperations);
            app.pendingOperations.clear();
        }
        for (Runnable operation : operations) {
            try {
                operation.run();
            } catch (Throwable th) {
                Log.e("VIRTUALAPPPUBG_ACC", "Error running pending app op", th);
            }
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public int bindService(IBinder iBinder, IBinder iBinder2, Intent intent, String str, IServiceConnection iServiceConnection, int i) {
        try {
            synchronized (this) {
                try {
                    ServiceInfo serviceInfoResolveServiceInfo = resolveServiceInfo(intent);
                    if (serviceInfoResolveServiceInfo == null) {
                        Log.e("VIRTUALAPPPUBG_ACC", "bindService: resolveServiceInfo null for " + intent);
                        return 0;
                    }
                    l lVarFindRecord = findRecord(serviceInfoResolveServiceInfo);
                    if (lVarFindRecord == null && (i & 1) != 0) {
                        startServiceCommon(iBinder, intent, str, false);
                        lVarFindRecord = findRecord(serviceInfoResolveServiceInfo);
                    }
                    if (lVarFindRecord == null) {
                        Log.e("VIRTUALAPPPUBG_ACC", "bindService: ServiceRecord still null after startServiceCommon for " + serviceInfoResolveServiceInfo.name);
                        return 0;
                    }
                    Log.e("VIRTUALAPPPUBG_ACC", "bindService: found/started ServiceRecord=" + lVarFindRecord.e.name + " pid=" + lVarFindRecord.d + " targetClient=" + lVarFindRecord.j);
                    IBinder iBinderE = lVarFindRecord.e(intent);
                    if (iBinderE != null) {
                        if (lVarFindRecord.k) {
                            scheduleBindService(lVarFindRecord, intent, true);
                        }
                        ServiceInfo serviceInfo = lVarFindRecord.e;
                        try {
                            com.virtualapppubg.internal.w2.c.c(iServiceConnection, new ComponentName(serviceInfo.packageName, serviceInfo.name), iBinderE);
                        } catch (Throwable unused) {
                        }
                    } else if (lVarFindRecord.j != null || lVarFindRecord.i != null) {
                        scheduleBindService(lVarFindRecord, intent, false);
                    }
                    lVarFindRecord.c = SystemClock.uptimeMillis();
                    lVarFindRecord.a(intent, iServiceConnection);
                    return 1;
                } catch (Throwable th) {
                    throw th;
                }
            }
        } catch (Throwable unused2) {
            return 0;
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public void dump() {
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public void ensureAppBound(String str, ApplicationInfo applicationInfo) {
        m next;
        int callingPid = Binder.getCallingPid();
        ProcessRecord processRecordFindProcess = findProcess(callingPid);
        if (processRecordFindProcess == null) {
            processRecordFindProcess = this.mPendingProcesses.get(str);
        }
        if (processRecordFindProcess != null || str == null || applicationInfo == null) {
            return;
        }
        String processName = getProcessName(callingPid);
        Iterator<m> it = getStubs().iterator();
        do {
            if (!it.hasNext()) {
                next = null;
                break;
            }
            next = it.next();
        } while (!next.a.equals(processName));
        if (next != null) {
            performStartProcessLocked(next, applicationInfo, str);
        }
    }

    public ProcessRecord findProcess(int i) {
        return this.mProcessMap.a(i);
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public ActivityInfo getActivityInfo(IBinder iBinder) {
        synchronized (this.mMainStack) {
            try {
                if (iBinder == null) {
                    return null;
                }
                a aVarA = this.mMainStack.a(iBinder);
                if (aVarA == null) {
                    return null;
                }
                return aVarA.c;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public String getAppProcessName(int i) {
        synchronized (this.mProcessMap) {
            try {
                ProcessRecord processRecordA = this.mProcessMap.a(i);
                if (processRecordA == null) {
                    return null;
                }
                return processRecordA.processName;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public ActivityInfo getCallingActivity(IBinder iBinder) {
        LinkedList linkedList;
        int iIndexOf;
        a aVar;
        ActivityInfo activityInfo;
        String str;
        ApplicationInfo applicationInfo;
        String str2;
        LinkedList linkedList2;
        ActivityInfo activityInfo2;
        LinkedList linkedList3;
        ActivityInfo activityInfo3;
        synchronized (this.mMainStack) {
            if (iBinder != null) {
                try {
                    a aVarA = this.mMainStack.a(iBinder);
                    if (aVarA != null) {
                        ActivityInfo activityInfo4 = aVarA.d;
                        if (activityInfo4 != null && (str = activityInfo4.packageName) != null && !com.virtualapppubg.internal.w2.h.t(str)) {
                            return ensureAppInfo(aVarA.d);
                        }
                        c cVarC = this.mMainStack.c(iBinder);
                        if (cVarC != null && (linkedList = cVarC.a) != null && (iIndexOf = linkedList.indexOf(aVarA)) > 0 && (aVar = (a) cVarC.a.get(iIndexOf - 1)) != null && (activityInfo = aVar.c) != null && !com.virtualapppubg.internal.w2.h.t(activityInfo.packageName)) {
                            return ensureAppInfo(aVar.c);
                        }
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
            String str3 = this.mLastPendingCallerPkg;
            if (str3 != null && !com.virtualapppubg.internal.w2.h.t(str3)) {
                return ensureAppInfo(com.virtualapppubg.internal.z2.a.x(this.mLastPendingCallerPkg));
            }
            c topTask = getTopTask();
            if (topTask != null && (linkedList3 = topTask.a) != null) {
                for (int size = linkedList3.size() - 1; size >= 0; size--) {
                    a aVar2 = (a) topTask.a.get(size);
                    if (aVar2 != null && (activityInfo3 = aVar2.c) != null && !com.virtualapppubg.internal.w2.h.t(activityInfo3.packageName)) {
                        return ensureAppInfo(aVar2.c);
                    }
                }
            }
            for (int size2 = this.mMainStack.a.size() - 1; size2 >= 0; size2--) {
                c cVar = (c) this.mMainStack.a.get(size2);
                if (cVar != null && (linkedList2 = cVar.a) != null) {
                    for (int size3 = linkedList2.size() - 1; size3 >= 0; size3--) {
                        a aVar3 = (a) cVar.a.get(size3);
                        if (aVar3 != null && (activityInfo2 = aVar3.c) != null && !com.virtualapppubg.internal.w2.h.t(activityInfo2.packageName)) {
                            return ensureAppInfo(aVar3.c);
                        }
                    }
                }
            }
            synchronized (this.mProcessMap) {
                for (int i = 0; i < this.mProcessMap.b.size(); i++) {
                    try {
                        ProcessRecord processRecord = (ProcessRecord) this.mProcessMap.b.valueAt(i);
                        if (processRecord != null && (applicationInfo = processRecord.info) != null && (str2 = applicationInfo.packageName) != null && !com.virtualapppubg.internal.w2.h.t(str2)) {
                            Log.e("VIRTUALAPPPUBG_ACC", "VAMS.getCallingActivity fallback to mProcessMap: " + processRecord.info.packageName);
                            ActivityInfo activityInfoX = com.virtualapppubg.internal.z2.a.x(processRecord.info.packageName);
                            ApplicationInfo applicationInfo2 = processRecord.info;
                            if (applicationInfo2 != null) {
                                activityInfoX.applicationInfo = applicationInfo2;
                            }
                            return ensureAppInfo(activityInfoX);
                        }
                    } catch (Throwable th2) {
                        throw th2;
                    }
                }
                return null;
            }
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public android.app.IActivityManager.ContentProviderHolder getContentProvider(String str) {
        ProviderInfo providerInfoResolveContentProvider;
        if (TextUtils.isEmpty(str) || (providerInfoResolveContentProvider = VPackageManagerService.getService().resolveContentProvider(str, 0)) == null) {
            return null;
        }
        android.app.IActivityManager.ContentProviderHolder contentProviderHolder = (android.app.IActivityManager.ContentProviderHolder) this.mProviderList.a.get(str);
        if (contentProviderHolder != null && contentProviderHolder.provider != null) {
            return contentProviderHolder;
        }
        ProcessRecord processRecordFindProcess = findProcess(providerInfoResolveContentProvider.processName);
        if (processRecordFindProcess == null) {
            String str2 = ((ComponentInfo) providerInfoResolveContentProvider).processName;
            if (str2 == null) {
                str2 = ((ComponentInfo) providerInfoResolveContentProvider).packageName;
                ((ComponentInfo) providerInfoResolveContentProvider).processName = str2;
            }
            processRecordFindProcess = startProcess(str2, providerInfoResolveContentProvider.applicationInfo);
            if (processRecordFindProcess == null) {
                return null;
            }
        }
        if (!processRecordFindProcess.doneExecuting) {
            processRecordFindProcess.lock.block(5000L);
        }
        android.app.IActivityManager.ContentProviderHolder contentProviderHolder2 = (android.app.IActivityManager.ContentProviderHolder) this.mProviderList.a.get(str);
        if (contentProviderHolder2 == null || contentProviderHolder2.provider == null) {
            return null;
        }
        return contentProviderHolder2;
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public String getInitialPackage(int i) {
        synchronized (this.mProcessMap) {
            try {
                ProcessRecord processRecordA = this.mProcessMap.a(i);
                if (processRecordA == null) {
                    return null;
                }
                return processRecordA.info.packageName;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public String getPackageForToken(IBinder iBinder) {
        ActivityInfo activityInfo;
        String str;
        synchronized (this.mMainStack) {
            if (iBinder != null) {
                try {
                    a aVarA = this.mMainStack.a(iBinder);
                    if (aVarA != null && (activityInfo = aVarA.c) != null && (str = activityInfo.packageName) != null) {
                        return str;
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
            return null;
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public List<String> getProcessPkgList(int i) {
        synchronized (this.mProcessMap) {
            try {
                ProcessRecord processRecordA = this.mProcessMap.a(i);
                if (processRecordA == null) {
                    return null;
                }
                return new ArrayList(processRecordA.pkgList);
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public VParceledListSlice<ActivityManager.RunningServiceInfo> getServices(int i, int i2) {
        VParceledListSlice<ActivityManager.RunningServiceInfo> vParceledListSlice;
        synchronized (this.mHistory) {
            try {
                int iMyUid = Process.myUid();
                ArrayList arrayList = new ArrayList(this.mHistory.size());
                for (l lVar : this.mHistory) {
                    ActivityManager.RunningServiceInfo runningServiceInfo = new ActivityManager.RunningServiceInfo();
                    runningServiceInfo.uid = iMyUid;
                    int i3 = lVar.d;
                    runningServiceInfo.pid = i3;
                    ProcessRecord processRecordFindProcess = findProcess(i3);
                    if (processRecordFindProcess != null) {
                        runningServiceInfo.process = processRecordFindProcess.processName;
                        runningServiceInfo.clientPackage = processRecordFindProcess.info.packageName;
                    }
                    runningServiceInfo.activeSince = lVar.b;
                    runningServiceInfo.lastActivityTime = lVar.c;
                    runningServiceInfo.clientCount = lVar.a.size();
                    ServiceInfo serviceInfo = lVar.e;
                    runningServiceInfo.service = new ComponentName(((ComponentInfo) serviceInfo).packageName, ((ComponentInfo) serviceInfo).name);
                    runningServiceInfo.started = lVar.g > 0;
                }
                vParceledListSlice = new VParceledListSlice<>(arrayList);
            } catch (Throwable th) {
                throw th;
            }
        }
        return vParceledListSlice;
    }

    public Set<String> getStubProcessList() {
        return Collections.unmodifiableSet(this.stubProcessList);
    }

    public Collection<m> getStubs() {
        return this.stubInfoMap.values();
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public int getTaskIdForPackage(String str, int i) {
        a aVarE;
        ProcessRecord processRecordFindProcess;
        if (str == null) {
            return -1;
        }
        synchronized (this.mMainStack) {
            try {
                for (c cVar : this.mMainStack.a) {
                    if (cVar.e == i && cVar.a(str) && (aVarE = cVar.e()) != null && (processRecordFindProcess = findProcess(aVarE.a)) != null && isProcessRecordAlive(processRecordFindProcess)) {
                        return cVar.d;
                    }
                }
                return -1;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public AppTaskInfo getTaskInfo(int i) {
        synchronized (this.mMainStack) {
            try {
                c cVarB = this.mMainStack.b(i);
                ComponentName componentName = null;
                if (cVarB == null) {
                    return null;
                }
                LinkedList linkedList = cVarB.a;
                a aVar = linkedList.isEmpty() ? null : (a) linkedList.getLast();
                if (aVar != null) {
                    ActivityInfo activityInfo = aVar.c;
                    componentName = new ComponentName(activityInfo.packageName, activityInfo.name);
                }
                return new AppTaskInfo(cVarB.d, cVarB.f, componentName);
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public c getTopTask() {
        synchronized (this.mMainStack) {
            try {
                int topTaskId = getTopTaskId();
                if (topTaskId == -1) {
                    return null;
                }
                return this.mMainStack.b(topTaskId);
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public void handleApplicationCrash() {
        synchronized (this.mProcessMap) {
            try {
                ProcessRecord processRecordA = this.mProcessMap.a(Binder.getCallingPid());
                if (processRecordA != null) {
                    processRecordA.lock.open();
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public boolean isAppPid(int i) {
        return findProcess(i) != null;
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public boolean isAppProcess(String str) {
        if (TextUtils.isEmpty(str)) {
            return false;
        }
        return getStubProcessList().contains(str);
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public void killAllApps() {
        synchronized (this.mProcessMap) {
            g gVar = this.mProcessMap;
            int i = 0;
            while (true) {
                SparseArray sparseArray = gVar.b;
                if (i < sparseArray.size()) {
                    Process.killProcess(((ProcessRecord) sparseArray.valueAt(i)).pid);
                    i++;
                }
            }
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public void killAppByPkg(String str) {
        ApplicationInfo applicationInfo;
        ApplicationInfo applicationInfo2;
        if (str == null) {
            return;
        }
        synchronized (this) {
            try {
                Iterator<Map.Entry<String, ProcessRecord>> it = this.mPendingProcesses.entrySet().iterator();
                while (it.hasNext()) {
                    ProcessRecord value = it.next().getValue();
                    if (value != null && (value.pkgList.contains(str) || ((applicationInfo2 = value.info) != null && str.equals(applicationInfo2.packageName)))) {
                        ContentProviderClient contentProviderClient = value.providerClient;
                        if (contentProviderClient != null) {
                            try {
                                contentProviderClient.release();
                            } catch (Throwable unused) {
                            }
                            value.providerClient = null;
                        }
                        it.remove();
                    }
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        ArrayList<ProcessRecord> arrayList = new ArrayList();
        synchronized (this.mProcessMap) {
            g gVar = this.mProcessMap;
            int i = 0;
            while (true) {
                SparseArray sparseArray = gVar.b;
                if (i >= sparseArray.size()) {
                    break;
                }
                ProcessRecord processRecord = (ProcessRecord) sparseArray.valueAt(i);
                if (processRecord != null && (processRecord.pkgList.contains(str) || ((applicationInfo = processRecord.info) != null && str.equals(applicationInfo.packageName)))) {
                    arrayList.add(processRecord);
                }
                i++;
            }
        }
        for (ProcessRecord processRecord2 : arrayList) {
            onProcessDead(processRecord2);
            int i2 = processRecord2.pid;
            if (i2 > 0) {
                Process.killProcess(i2);
            }
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public void killApplicationProcess(String str, int i) {
        synchronized (this.mProcessMap) {
            g gVar = this.mProcessMap;
            int i2 = 0;
            while (true) {
                SparseArray sparseArray = gVar.b;
                if (i2 < sparseArray.size()) {
                    ProcessRecord processRecord = (ProcessRecord) sparseArray.valueAt(i2);
                    if (processRecord.processName.equals(str)) {
                        Process.killProcess(processRecord.pid);
                    }
                    i2++;
                }
            }
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public void onActivityCreated(IBinder iBinder, ActivityInfo activityInfo, ActivityInfo activityInfo2, int i) {
        int callingPid = Binder.getCallingPid();
        int cloneIdForPidLocked = getCloneIdForPidLocked(callingPid);
        synchronized (this.mMainStack) {
            try {
                c cVarB = this.mMainStack.b(i);
                if (cVarB == null) {
                    cVarB = new c();
                    cVarB.d = i;
                    cVarB.e = cloneIdForPidLocked;
                    cVarB.c = com.virtualapppubg.internal.z2.a.h0(activityInfo);
                    cVarB.f = new ComponentName(activityInfo.packageName, activityInfo.name);
                    this.mMainStack.a.add(cVarB);
                } else {
                    cVarB.e = cloneIdForPidLocked;
                }
                a aVar = new a();
                aVar.c = activityInfo;
                aVar.b = iBinder;
                aVar.d = activityInfo2;
                aVar.a = callingPid;
                cVarB.a.add(aVar);
                cVarB.b.put(iBinder, aVar);
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public void onActivityDestroyed(IBinder iBinder) {
        synchronized (this.mMainStack) {
            try {
                c cVarC = this.mMainStack.c(iBinder);
                if (cVarC != null) {
                    cVarC.a.remove((a) cVarC.b.remove(iBinder));
                    if (cVarC.a.isEmpty()) {
                        this.mMainStack.a.remove(cVarC);
                    }
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public void onActivityResumed(IBinder iBinder) {
        a aVar;
        synchronized (this.mMainStack) {
            try {
                c cVarC = this.mMainStack.c(iBinder);
                if (cVarC != null && cVarC.a.peekLast() != (aVar = (a) cVarC.b.get(iBinder))) {
                    cVarC.a.remove(aVar);
                    cVarC.a.addLast(aVar);
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public void onCreate(Context context) {
        PackageInfo packageInfo;
        if (f.c == null) {
            f.c = new f(context);
        }
        try {
            packageInfo = context.getPackageManager().getPackageInfo(context.getPackageName(), 137);
        } catch (PackageManager.NameNotFoundException unused) {
            packageInfo = null;
        }
        if (packageInfo == null) {
            throw new RuntimeException("Unable to found PackageInfo : " + context.getPackageName());
        }
        for (ActivityInfo activityInfo : packageInfo.activities) {
            if (isStubComponent(activityInfo)) {
                String str = activityInfo.processName;
                this.stubProcessList.add(str);
                m mVar = this.stubInfoMap.get(str);
                if (mVar == null) {
                    mVar = new m();
                    mVar.a = str;
                    this.stubInfoMap.put(str, mVar);
                }
                (activityInfo.name.endsWith("_") ? mVar.d : mVar.c).add(activityInfo);
            }
        }
        for (ProviderInfo providerInfo : packageInfo.providers) {
            if (providerInfo.authority != null && isStubComponent(providerInfo)) {
                String str2 = providerInfo.processName;
                this.stubProcessList.add(str2);
                m mVar2 = this.stubInfoMap.get(str2);
                if (mVar2 == null) {
                    mVar2 = new m();
                    mVar2.a = str2;
                    this.stubInfoMap.put(str2, mVar2);
                }
                if (mVar2.b == null) {
                    mVar2.b = providerInfo;
                }
            }
        }
        sService.set(this);
    }

    @Override // com.virtualapppubg.service.IActivityManager.Stub, android.os.Binder
    public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) throws android.os.RemoteException {
        return super.onTransact(i, parcel, parcel2, i2);
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public IBinder peekService(Intent intent, String str) {
        synchronized (this) {
            try {
                ServiceInfo serviceInfoResolveServiceInfo = resolveServiceInfo(intent);
                if (serviceInfoResolveServiceInfo == null) {
                    return null;
                }
                l lVarFindRecord = findRecord(serviceInfoResolveServiceInfo);
                if (lVarFindRecord == null) {
                    return null;
                }
                IBinder iBinderE = lVarFindRecord.e(intent);
                if (iBinderE != null && iBinderE.isBinderAlive()) {
                    return iBinderE;
                }
                IBinder iBinder = lVarFindRecord.h;
                if (iBinder == null || !iBinder.isBinderAlive()) {
                    return lVarFindRecord.f;
                }
                return lVarFindRecord.h;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public void processDead(ProcessRecord processRecord) {
        synchronized (this.mHistory) {
            try {
                ListIterator<l> listIterator = this.mHistory.listIterator();
                while (listIterator.hasNext()) {
                    if (com.virtualapppubg.internal.z2.a.g0(listIterator.next().e).equals(processRecord.processName)) {
                        listIterator.remove();
                    }
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        synchronized (this.mMainStack) {
            try {
                int i = processRecord.pid;
                LinkedList<Pair> linkedList = new LinkedList();
                for (c cVar : this.mMainStack.a) {
                    for (a aVar : cVar.b.values()) {
                        if (aVar.a == i) {
                            linkedList.add(Pair.create(cVar, aVar));
                        }
                    }
                }
                for (Pair pair : linkedList) {
                    c cVar2 = (c) pair.first;
                    a aVar2 = (a) pair.second;
                    cVar2.b.remove(aVar2.b);
                    cVar2.a.remove(aVar2);
                }
                b bVar = this.mMainStack;
                synchronized (bVar) {
                    ListIterator listIterator2 = bVar.a.listIterator();
                    while (listIterator2.hasNext()) {
                        if (((c) listIterator2.next()).b.isEmpty()) {
                            listIterator2.remove();
                        }
                    }
                }
            } catch (Throwable th2) {
                throw th2;
            }
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public void publishContentProviders(List<android.app.IActivityManager.ContentProviderHolder> list) {
        String str;
        if (list == null || list.isEmpty()) {
            return;
        }
        for (android.app.IActivityManager.ContentProviderHolder contentProviderHolder : list) {
            ProviderInfo providerInfo = contentProviderHolder.info;
            IContentProvider iContentProvider = contentProviderHolder.provider;
            if (iContentProvider != null && providerInfo != null && (str = providerInfo.authority) != null) {
                linkProviderToDeath(str, iContentProvider.asBinder());
                synchronized (this.mProviderList) {
                    try {
                        for (String str2 : str.split(";")) {
                            this.mProviderList.a(str2, contentProviderHolder);
                        }
                    } catch (Throwable th) {
                        throw th;
                    }
                }
            }
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public void publishService(IBinder iBinder, Intent intent, IBinder iBinder2) {
        ServiceInfo serviceInfoResolveServiceInfo;
        Log.e("VIRTUALAPPPUBG_ACC", "VAMS.publishService: token=" + iBinder + " intent=" + intent + " service=" + iBinder2);
        try {
            synchronized (this) {
                try {
                    l lVarFindRecord = findRecord(iBinder);
                    if (lVarFindRecord == null && intent != null && (serviceInfoResolveServiceInfo = resolveServiceInfo(intent)) != null) {
                        lVarFindRecord = findRecord(serviceInfoResolveServiceInfo);
                    }
                    if (lVarFindRecord == null) {
                        return;
                    }
                    if (intent == null) {
                        synchronized (lVarFindRecord.a) {
                            try {
                                if (!lVarFindRecord.a.isEmpty()) {
                                    ArrayList arrayList = lVarFindRecord.a;
                                    intent = ((k) arrayList.get(arrayList.size() - 1)).b;
                                }
                            } catch (Throwable th) {
                                throw th;
                            }
                        }
                    }
                    lVarFindRecord.h = iBinder2;
                    lVarFindRecord.g(intent, iBinder2);
                    ArrayList<IServiceConnection> arrayListD = intent != null ? lVarFindRecord.d(intent) : lVarFindRecord.c();
                    if (arrayListD.isEmpty()) {
                        arrayListD = lVarFindRecord.c();
                    }
                    Log.e("VIRTUALAPPPUBG_ACC", "VAMS.publishService: delivering to " + arrayListD.size() + " connections for " + lVarFindRecord.e.name);
                    if (arrayListD.isEmpty()) {
                        return;
                    }
                    ArrayList arrayList2 = null;
                    for (IServiceConnection iServiceConnection : arrayListD) {
                        if (iServiceConnection.asBinder().isBinderAlive()) {
                            ServiceInfo serviceInfo = lVarFindRecord.e;
                            com.virtualapppubg.internal.w2.c.c(iServiceConnection, new ComponentName(serviceInfo.packageName, serviceInfo.name), iBinder2);
                        } else {
                            if (arrayList2 == null) {
                                arrayList2 = new ArrayList();
                            }
                            arrayList2.add(iServiceConnection);
                        }
                    }
                    if (arrayList2 != null) {
                        arrayListD.removeAll(arrayList2);
                    }
                } catch (Throwable th2) {
                    throw th2;
                }
            }
        } catch (Throwable unused) {
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public VActRedirectResult redirectTargetActivity(VRedirectActRequest vRedirectActRequest) {
        VActRedirectResult vActRedirectResultRedirectTargetActivityLocked;
        ActivityInfo activityInfo;
        ActivityInfo activityInfo2;
        StringBuilder sb = new StringBuilder("VAMS.redirectTargetActivity: ENTER target=");
        sb.append((vRedirectActRequest == null || (activityInfo2 = vRedirectActRequest.targetActInfo) == null) ? "null" : activityInfo2.name);
        Log.e("VIRTUALAPPPUBG_VAM", sb.toString());
        synchronized (this) {
            try {
                StringBuilder sb2 = new StringBuilder("VAMS.redirectTargetActivity: GOT LOCK target=");
                sb2.append((vRedirectActRequest == null || (activityInfo = vRedirectActRequest.targetActInfo) == null) ? "null" : activityInfo.name);
                Log.e("VIRTUALAPPPUBG_VAM", sb2.toString());
                vActRedirectResultRedirectTargetActivityLocked = redirectTargetActivityLocked(vRedirectActRequest);
                Log.e("VIRTUALAPPPUBG_VAM", "VAMS.redirectTargetActivity: FINISHED res=" + vActRedirectResultRedirectTargetActivityLocked);
            } catch (Throwable th) {
                throw th;
            }
        }
        return vActRedirectResultRedirectTargetActivityLocked;
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public void registerProcessObserver(IProcessObserver iProcessObserver) {
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public void serviceDoneExecuting(IBinder iBinder, int i, int i2, int i3) {
        synchronized (this) {
            try {
                l lVarFindRecord = findRecord(iBinder);
                if (lVarFindRecord == null) {
                    return;
                }
                if (2 == i) {
                    lVarFindRecord.l = false;
                    this.mHistory.remove(lVarFindRecord);
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public void setLastPendingCaller(String str) {
        this.mLastPendingCallerPkg = str;
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public void setServiceForeground(ComponentName componentName, IBinder iBinder, int i, Notification notification, boolean z) {
    }

    public ProcessRecord startProcess(String str, ApplicationInfo applicationInfo) {
        String str2;
        String str3;
        Log.e("VIRTUALAPPPUBG_VAM", "startProcess ENTER for " + str);
        synchronized (this) {
            try {
                Log.e("VIRTUALAPPPUBG_VAM", "startProcess GOT LOCK for " + str);
                pruneDeadProcessesLocked();
                ProcessRecord processRecordB = this.mProcessMap.b(str);
                if (processRecordB != null) {
                    Log.e("VIRTUALAPPPUBG_VAM", "startProcess: already in mProcessMap: " + str + " pid=" + processRecordB.pid);
                    if (applicationInfo != null && (str3 = applicationInfo.packageName) != null && !processRecordB.pkgList.contains(str3)) {
                        processRecordB.pkgList.add(applicationInfo.packageName);
                    }
                    return processRecordB;
                }
                ProcessRecord processRecord = this.mPendingProcesses.get(str);
                if (processRecord != null) {
                    Log.e("VIRTUALAPPPUBG_VAM", "startProcess: already in mPendingProcesses: " + str);
                    if (applicationInfo != null && (str2 = applicationInfo.packageName) != null) {
                        processRecord.pkgList.add(str2);
                    }
                    return processRecord;
                }
                m mVarQueryFreeStubForProcess = queryFreeStubForProcess(str);
                StringBuilder sb = new StringBuilder("startProcess: queryFreeStubForProcess returned ");
                sb.append(mVarQueryFreeStubForProcess != null ? mVarQueryFreeStubForProcess.a : "null");
                Log.e("VIRTUALAPPPUBG_VAM", sb.toString());
                if (mVarQueryFreeStubForProcess == null) {
                    return null;
                }
                ProcessRecord processRecordPerformStartProcessLocked = performStartProcessLocked(mVarQueryFreeStubForProcess, applicationInfo, str);
                Log.e("VIRTUALAPPPUBG_VAM", "startProcess: performStartProcessLocked returned " + processRecordPerformStartProcessLocked);
                return processRecordPerformStartProcessLocked;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public ComponentName startService(IBinder iBinder, Intent intent, String str) {
        ComponentName componentNameStartServiceCommon;
        try {
            synchronized (this) {
                componentNameStartServiceCommon = startServiceCommon(iBinder, intent, str, true);
            }
            return componentNameStartServiceCommon;
        } catch (Throwable unused) {
            return null;
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public int stopService(IBinder iBinder, Intent intent, String str) {
        try {
            synchronized (this) {
                try {
                    ServiceInfo serviceInfoResolveServiceInfo = resolveServiceInfo(intent);
                    if (serviceInfoResolveServiceInfo == null) {
                        return 0;
                    }
                    l lVarFindRecord = findRecord(serviceInfoResolveServiceInfo);
                    if (lVarFindRecord == null) {
                        return 0;
                    }
                    if (lVarFindRecord.a.size() <= 0) {
                        scheduleStopService(lVarFindRecord);
                    }
                    return 1;
                } catch (Throwable th) {
                    throw th;
                }
            }
        } catch (Throwable unused) {
            return 0;
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public boolean stopServiceToken(ComponentName componentName, IBinder iBinder, int i) {
        try {
            synchronized (this) {
                try {
                    l lVarFindRecord = findRecord(iBinder);
                    if (lVarFindRecord == null) {
                        return false;
                    }
                    if (lVarFindRecord.g != i) {
                        return false;
                    }
                    scheduleStopService(lVarFindRecord);
                    return true;
                } catch (Throwable th) {
                    throw th;
                }
            }
        } catch (Throwable unused) {
            return false;
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public void unbindFinished(IBinder iBinder, Intent intent, boolean z) {
        synchronized (this) {
            try {
                l lVarFindRecord = findRecord(iBinder);
                if (lVarFindRecord != null) {
                    lVarFindRecord.k = z;
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public boolean unbindService(IServiceConnection iServiceConnection) {
        try {
            synchronized (this) {
                try {
                    l lVarFindRecord = findRecord(iServiceConnection);
                    if (lVarFindRecord == null) {
                        return false;
                    }
                    Intent intentF = lVarFindRecord.f(iServiceConnection);
                    if (intentF != null) {
                        scheduleUnbindService(lVarFindRecord, intentF);
                        if (lVarFindRecord.g <= 0 && lVarFindRecord.c().isEmpty()) {
                            scheduleStopService(lVarFindRecord);
                        }
                    }
                    return true;
                } catch (Throwable th) {
                    throw th;
                }
            }
        } catch (Throwable unused) {
            return false;
        }
    }

    @Override // com.virtualapppubg.service.IActivityManager
    public void unregisterProcessObserver(IProcessObserver iProcessObserver) {
    }

    public ProcessRecord findProcess(String str) {
        return this.mProcessMap.b(str);
    }

    private l findRecord(ServiceInfo serviceInfo) {
        synchronized (this.mHistory) {
            try {
                for (l lVar : this.mHistory) {
                    if (com.virtualapppubg.internal.z2.a.t0(serviceInfo, lVar.e)) {
                        return lVar;
                    }
                }
                return null;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    private l findRecord(IBinder iBinder) {
        synchronized (this.mHistory) {
            try {
                for (l lVar : this.mHistory) {
                    Binder binder = lVar.f;
                    if (binder != iBinder && (binder == null || iBinder == null || !binder.equals(iBinder))) {
                    }
                    return lVar;
                }
                return null;
            } catch (Throwable th) {
                throw th;
            }
        }
    }
}
