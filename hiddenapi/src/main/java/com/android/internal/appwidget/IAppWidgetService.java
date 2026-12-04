package com.android.internal.appwidget;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;

/** Compile-time stub of the hidden framework interface {@code com.android.internal.appwidget.IAppWidgetService}. Not packaged. */
public interface IAppWidgetService extends IInterface {
    abstract class Stub extends Binder implements IAppWidgetService {
        public static IAppWidgetService asInterface(IBinder obj) {
            throw new RuntimeException("Stub!");
        }

        @Override
        public IBinder asBinder() {
            throw new RuntimeException("Stub!");
        }
    }
}
