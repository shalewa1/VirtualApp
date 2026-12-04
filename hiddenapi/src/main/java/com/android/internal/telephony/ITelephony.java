package com.android.internal.telephony;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;

/** Compile-time stub of the hidden framework interface {@code com.android.internal.telephony.ITelephony}. Not packaged. */
public interface ITelephony extends IInterface {
    abstract class Stub extends Binder implements ITelephony {
        public static ITelephony asInterface(IBinder obj) {
            throw new RuntimeException("Stub!");
        }

        @Override
        public IBinder asBinder() {
            throw new RuntimeException("Stub!");
        }
    }
}
