package com.virtualapppubg.helper.compat;

import android.os.Binder;
import android.os.Parcel;

class OEMCompat$1 extends Binder {
    @Override // android.os.Binder
    public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) {
        if (parcel2 == null) {
            return true;
        }
        parcel2.writeNoException();
        parcel2.writeInt(0);
        return true;
    }
}
