package android.content.pm;

import android.os.Parcel;
import android.os.Parcelable;

/** Compile-time stub of the hidden framework class (not packaged). */
public class UserInfo implements Parcelable {
    public int id;
    public int serialNumber;
    public String name;
    public String iconPath;
    public int flags;

    public UserInfo(int id, String name, int flags) {
        throw new RuntimeException("Stub!");
    }

    @Override
    public int describeContents() {
        throw new RuntimeException("Stub!");
    }

    @Override
    public void writeToParcel(Parcel dest, int parcelableFlags) {
        throw new RuntimeException("Stub!");
    }
}
