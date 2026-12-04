package com.virtualapppubg.service.filter;

import android.content.Intent;
import android.os.IBinder;
import com.virtualapppubg.service.interfaces.IIntentFilterObserver;

public class IntentFilterService extends IIntentFilterObserver.Stub {
    public static IntentFilterService sService = new IntentFilterService();
    public IIntentFilterObserver callBack;

    public static IntentFilterService getService() {
        return sService;
    }

    @Override // com.virtualapppubg.service.interfaces.IIntentFilterObserver
    public Intent filter(Intent intent) throws android.os.RemoteException {
        IIntentFilterObserver iIntentFilterObserver = this.callBack;
        return iIntentFilterObserver != null ? iIntentFilterObserver.filter(intent) : intent;
    }

    @Override // com.virtualapppubg.service.interfaces.IIntentFilterObserver
    public IBinder getCallBack() {
        IIntentFilterObserver iIntentFilterObserver = this.callBack;
        if (iIntentFilterObserver != null) {
            return iIntentFilterObserver.asBinder();
        }
        return null;
    }

    @Override // com.virtualapppubg.service.interfaces.IIntentFilterObserver
    public void setCallBack(IBinder iBinder) {
        if (iBinder != null) {
            this.callBack = IIntentFilterObserver.Stub.asInterface(iBinder);
        }
    }
}
