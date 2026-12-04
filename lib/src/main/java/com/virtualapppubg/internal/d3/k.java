package com.virtualapppubg.internal.d3;

import android.app.IServiceConnection;
import android.content.Intent;
import android.os.RemoteException;
import java.util.ArrayList;
import java.util.Iterator;

/** Real name: ServiceRecord.IntentBindRecord. */

public final class k {
    public ArrayList<IServiceConnection> a;
    public Intent b;

    public final void a(IServiceConnection iServiceConnection) {
        if (b(iServiceConnection)) {
            return;
        }
        this.a.add(iServiceConnection);
        try {
            iServiceConnection.asBinder().linkToDeath(new j(this, iServiceConnection), 0);
        } catch (RemoteException unused) {
        }
    }

    public final boolean b(IServiceConnection iServiceConnection) {
        Iterator it = this.a.iterator();
        while (it.hasNext()) {
            if (((IServiceConnection) it.next()).asBinder() == iServiceConnection.asBinder()) {
                return true;
            }
        }
        return false;
    }

    public final void c(IServiceConnection iServiceConnection) {
        ArrayList arrayList = new ArrayList();
        ArrayList<IServiceConnection> arrayList2 = this.a;
        for (IServiceConnection iServiceConnection2 : arrayList2) {
            if (iServiceConnection2.asBinder() == iServiceConnection.asBinder()) {
                arrayList.add(iServiceConnection2);
            }
        }
        Iterator it = arrayList.iterator();
        while (it.hasNext()) {
            arrayList2.remove((IServiceConnection) it.next());
        }
    }
}
