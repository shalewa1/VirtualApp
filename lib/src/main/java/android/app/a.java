package android.app;

import android.os.Parcel;
import android.os.Parcelable;

/** CREATOR of {@link IActivityManager.ContentProviderHolder} (separate class in the APK). */
final class a implements Parcelable.Creator<IActivityManager.ContentProviderHolder> {
    @Override // android.os.Parcelable.Creator
    public IActivityManager.ContentProviderHolder createFromParcel(Parcel parcel) {
        return new IActivityManager.ContentProviderHolder(parcel);
    }

    @Override // android.os.Parcelable.Creator
    public IActivityManager.ContentProviderHolder[] newArray(int i) {
        return new IActivityManager.ContentProviderHolder[i];
    }
}
