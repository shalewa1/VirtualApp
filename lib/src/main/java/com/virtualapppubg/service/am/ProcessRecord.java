package com.virtualapppubg.service.am;

import android.app.IApplicationThread;
import android.content.ContentProviderClient;
import android.content.pm.ApplicationInfo;
import android.content.pm.ProviderInfo;
import android.os.Binder;
import android.os.ConditionVariable;
import android.os.SystemClock;
import com.virtualapppubg.client.IVClient;
import com.virtualapppubg.internal.d3.m;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class ProcessRecord extends Binder {
    public IVClient client;
    public final long createTime;
    boolean doneExecuting;
    public final ApplicationInfo info;
    public int pid;
    final Set<String> pkgList;
    public final String processName;
    public ContentProviderClient providerClient;
    final List<ProviderInfo> providers;
    final List<String> sharedPackages;
    public final m stubInfo;
    public IApplicationThread thread;
    public final ConditionVariable lock = new ConditionVariable();
    public final ConditionVariable attachLock = new ConditionVariable();
    public final List<Runnable> pendingOperations = new ArrayList();

    public ProcessRecord(m mVar, ApplicationInfo applicationInfo, String str, List<ProviderInfo> list, List<String> list2) {
        String str2;
        HashSet hashSet = new HashSet();
        this.pkgList = hashSet;
        this.createTime = SystemClock.elapsedRealtime();
        this.stubInfo = mVar;
        this.info = applicationInfo;
        this.processName = str;
        this.providers = list;
        this.sharedPackages = list2;
        if (applicationInfo == null || (str2 = applicationInfo.packageName) == null) {
            return;
        }
        hashSet.add(str2);
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || ProcessRecord.class != obj.getClass()) {
            return false;
        }
        String str = this.processName;
        String str2 = ((ProcessRecord) obj).processName;
        if (str != null) {
            return str.equals(str2);
        }
        return str2 == null;
    }
}
