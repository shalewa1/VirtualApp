package com.virtualapppubg.helper.proto;

import android.content.pm.ActivityInfo;
import android.os.IBinder;
import android.os.Parcel;
import android.os.Parcelable;

public class VRedirectActRequest implements Parcelable {
    public static final Parcelable.Creator<VRedirectActRequest> CREATOR = new Parcelable.Creator<VRedirectActRequest>() { // from class: com.virtualapppubg.helper.proto.VRedirectActRequest.1
        
        @Override // android.os.Parcelable.Creator
        public VRedirectActRequest createFromParcel(Parcel parcel) {
            return new VRedirectActRequest(parcel);
        }

        
        @Override // android.os.Parcelable.Creator
        public VRedirectActRequest[] newArray(int i) {
            return new VRedirectActRequest[i];
        }
    };
    public int cloneId;
    public boolean fromHost;
    public IBinder resultTo;
    public ActivityInfo targetActInfo;
    public int targetFlags;

    public VRedirectActRequest(ActivityInfo activityInfo, int i) {
        this.cloneId = 0;
        this.targetActInfo = activityInfo;
        this.targetFlags = i;
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeParcelable(this.targetActInfo, i);
        parcel.writeStrongBinder(this.resultTo);
        parcel.writeInt(this.targetFlags);
        parcel.writeByte(this.fromHost ? (byte) 1 : (byte) 0);
        parcel.writeInt(this.cloneId);
    }

    public VRedirectActRequest(ActivityInfo activityInfo, IBinder iBinder, int i) {
        this.cloneId = 0;
        this.targetActInfo = activityInfo;
        this.resultTo = iBinder;
        this.targetFlags = i;
    }

    public VRedirectActRequest(Parcel parcel) {
        this.cloneId = 0;
        this.targetActInfo = (ActivityInfo) parcel.readParcelable(ActivityInfo.class.getClassLoader());
        this.resultTo = parcel.readStrongBinder();
        this.targetFlags = parcel.readInt();
        this.fromHost = parcel.readByte() != 0;
        if (parcel.dataAvail() > 0) {
            this.cloneId = parcel.readInt();
        }
    }
}
