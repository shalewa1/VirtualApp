package android.content.pm;

import android.os.Parcel;
import android.os.Parcelable;
import java.util.List;

/** Compile-time stub of the hidden framework class (not packaged). */
public class ParceledListSlice<T extends Parcelable> implements Parcelable {
    public ParceledListSlice(List<T> list) {
        throw new RuntimeException("Stub!");
    }

    public List<T> getList() {
        throw new RuntimeException("Stub!");
    }

    @Override
    public int describeContents() {
        throw new RuntimeException("Stub!");
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        throw new RuntimeException("Stub!");
    }
}
