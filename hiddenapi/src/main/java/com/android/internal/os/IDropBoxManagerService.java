package com.android.internal.os;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;

/** Compile-time stub of the hidden framework interface {@code com.android.internal.os.IDropBoxManagerService}. Not packaged. */
public interface IDropBoxManagerService extends IInterface {
    abstract class Stub extends Binder implements IDropBoxManagerService {
        public static IDropBoxManagerService asInterface(IBinder obj) {
            throw new RuntimeException("Stub!");
        }

        @Override
        public IBinder asBinder() {
            throw new RuntimeException("Stub!");
        }
    }
}
