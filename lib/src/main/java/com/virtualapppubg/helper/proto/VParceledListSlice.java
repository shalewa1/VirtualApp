package com.virtualapppubg.helper.proto;

import android.os.Binder;
import android.os.IBinder;
import android.os.Parcel;
import android.os.Parcelable;
import android.os.RemoteException;
import java.util.ArrayList;
import java.util.List;

public class VParceledListSlice<T extends Parcelable> implements Parcelable {
    private static final int MAX_FIRST_IPC_SIZE = 131072;
    private static final int MAX_IPC_SIZE = 262144;
    private final List<T> mList;
    public static final Parcelable.ClassLoaderCreator<VParceledListSlice> CREATOR = new Parcelable.ClassLoaderCreator<VParceledListSlice>() { // from class: com.virtualapppubg.helper.proto.VParceledListSlice.1
        
        @Override // android.os.Parcelable.Creator
        public VParceledListSlice createFromParcel(Parcel parcel) {
            return new VParceledListSlice(parcel, null);
        }

        @Override // android.os.Parcelable.Creator
        public VParceledListSlice[] newArray(int i) {
            return new VParceledListSlice[i];
        }

        
        @Override // android.os.Parcelable.ClassLoaderCreator
        public VParceledListSlice createFromParcel(Parcel parcel, ClassLoader classLoader) {
            return new VParceledListSlice(parcel, classLoader);
        }
    };
    private static String TAG = "ParceledListSlice";
    private static boolean DEBUG = true;

    private VParceledListSlice(Parcel parcel, ClassLoader classLoader) {
        int i = parcel.readInt();
        this.mList = new ArrayList(i);
        if (i <= 0) {
            return;
        }
        Class<?> cls = null;
        int i2 = 0;
        while (i2 < i && parcel.readInt() != 0) {
            Parcelable parcelable = parcel.readParcelable(classLoader);
            if (cls == null) {
                cls = parcelable.getClass();
            } else {
                verifySameType(cls, parcelable.getClass());
            }
            this.mList.add((T) parcelable);
            i2++;
        }
        if (i2 >= i) {
            return;
        }
        IBinder strongBinder = parcel.readStrongBinder();
        while (i2 < i) {
            Parcel parcelObtain = Parcel.obtain();
            Parcel parcelObtain2 = Parcel.obtain();
            parcelObtain.writeInt(i2);
            try {
                strongBinder.transact(1, parcelObtain, parcelObtain2, 0);
                while (i2 < i && parcelObtain2.readInt() != 0) {
                    Parcelable parcelable2 = parcelObtain2.readParcelable(classLoader);
                    verifySameType(cls, parcelable2.getClass());
                    this.mList.add((T) parcelable2);
                    i2++;
                }
                parcelObtain2.recycle();
                parcelObtain.recycle();
            } catch (RemoteException unused) {
                return;
            }
        }
    }

    
    public static void verifySameType(Class<?> cls, Class<?> cls2) {
        if (cls2.equals(cls)) {
            return;
        }
        throw new IllegalArgumentException("Can't unparcel type " + cls2.getName() + " in list of type " + cls.getName());
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        int iDescribeContents = 0;
        for (int i = 0; i < this.mList.size(); i++) {
            iDescribeContents |= this.mList.get(i).describeContents();
        }
        return iDescribeContents;
    }

    public List<T> getList() {
        return this.mList;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, final int i) {
        final int size = this.mList.size();
        parcel.writeInt(size);
        if (size > 0) {
            final Class<?> cls = this.mList.get(0).getClass();
            int i2 = 0;
            while (i2 < size && parcel.dataSize() < MAX_FIRST_IPC_SIZE) {
                parcel.writeInt(1);
                T t = this.mList.get(i2);
                verifySameType(cls, t.getClass());
                parcel.writeParcelable(t, i);
                i2++;
            }
            if (i2 < size) {
                parcel.writeInt(0);
                parcel.writeStrongBinder(new Binder() { // from class: com.virtualapppubg.helper.proto.VParceledListSlice.2
                    @Override // android.os.Binder
                    public boolean onTransact(int i3, Parcel parcel2, Parcel parcel3, int i4) throws RemoteException {
                        if (i3 != 1) {
                            return super.onTransact(i3, parcel2, parcel3, i4);
                        }
                        int i5 = parcel2.readInt();
                        boolean unused = VParceledListSlice.DEBUG;
                        while (i5 < size && parcel3.dataSize() < 65536) {
                            parcel3.writeInt(1);
                            Parcelable parcelable = (Parcelable) VParceledListSlice.this.mList.get(i5);
                            VParceledListSlice.verifySameType(cls, parcelable.getClass());
                            parcel3.writeParcelable(parcelable, i);
                            boolean unused2 = VParceledListSlice.DEBUG;
                            i5++;
                        }
                        if (i5 < size) {
                            boolean unused3 = VParceledListSlice.DEBUG;
                            parcel3.writeInt(0);
                        }
                        return true;
                    }
                });
            }
        }
    }

    public VParceledListSlice(List<T> list) {
        this.mList = list;
    }
}
