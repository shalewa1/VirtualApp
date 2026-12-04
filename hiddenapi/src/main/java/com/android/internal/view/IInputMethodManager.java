package com.android.internal.view;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;

/** Compile-time stub of the hidden framework interface {@code com.android.internal.view.IInputMethodManager}. Not packaged. */
public interface IInputMethodManager extends IInterface {
    abstract class Stub extends Binder implements IInputMethodManager {
        public static IInputMethodManager asInterface(IBinder obj) {
            throw new RuntimeException("Stub!");
        }

        @Override
        public IBinder asBinder() {
            throw new RuntimeException("Stub!");
        }
    }
}
