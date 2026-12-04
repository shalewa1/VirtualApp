package com.virtualapppubg.internal.x2;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;

public abstract class b extends Service {
    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }
}
