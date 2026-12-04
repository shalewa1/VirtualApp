package com.android.internal.telephony;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;

/** Compile-time stub of the hidden framework interface {@code com.android.internal.telephony.IPhoneSubInfo}. Not packaged. */
public interface IPhoneSubInfo extends IInterface {
    abstract class Stub extends Binder implements IPhoneSubInfo {
        public static IPhoneSubInfo asInterface(IBinder obj) {
            throw new RuntimeException("Stub!");
        }

        @Override
        public IBinder asBinder() {
            throw new RuntimeException("Stub!");
        }
    }
}
