package com.virtualapppubg.client.hook.binders;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.ServiceManager;
import android.util.Log;
import java.lang.reflect.Field;
import java.util.Map;

public class MockStatsBinder extends Binder {
    private static final String TAG = "MockStatsBinder";
    private final String mDescriptor;

    public MockStatsBinder(String str) {
        this.mDescriptor = str;
        attachInterface(new IInterface() { // from class: com.virtualapppubg.client.hook.binders.MockStatsBinder.1
            @Override // android.os.IInterface
            public IBinder asBinder() {
                return MockStatsBinder.this;
            }
        }, str);
    }

    public static void install() {
        try {
            Field declaredField = ServiceManager.class.getDeclaredField("sCache");
            declaredField.setAccessible(true);
            Map map = (Map) declaredField.get(null);
            if (map != null) {
                if (map.get("stats") == null) {
                    map.put("stats", new MockStatsBinder("android.os.IStatsManagerService"));
                }
                if (map.get("statscompanion") == null) {
                    map.put("statscompanion", new MockStatsBinder("android.os.IStatsCompanionService"));
                }
                if (map.get("incident") == null) {
                    map.put("incident", new MockStatsBinder("android.os.IIncidentManager"));
                }
                if (map.get("incidentcompanion") == null) {
                    map.put("incidentcompanion", new MockStatsBinder("android.os.IIncidentCompanion"));
                }
            }
        } catch (Throwable th) {
            Log.w(TAG, "Failed to install MockStatsBinder", th);
        }
    }

    @Override // android.os.Binder, android.os.IBinder
    public String getInterfaceDescriptor() {
        return this.mDescriptor;
    }

    @Override // android.os.Binder
    public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) {
        if (parcel2 == null) {
            return true;
        }
        parcel2.writeNoException();
        return true;
    }
}
