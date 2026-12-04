package android.app;

import android.content.ContentProviderNative;
import android.content.IContentProvider;
import android.content.pm.ProviderInfo;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.Parcelable;

/**
 * Bundled copy of the pre-O framework holder {@code android.app.IActivityManager$ContentProviderHolder}
 * (as in the APK). On Android 7.x the framework class is used instead (same field names); on
 * Android 8+ the framework no longer has this nested class, so this copy is the one that is loaded
 * and it serves as the parcelable used by the virtual IActivityManager.publishContentProviders /
 * getContentProvider IPC.
 */
public interface IActivityManager extends IInterface {

    class ContentProviderHolder implements Parcelable {
        public static final Parcelable.Creator<ContentProviderHolder> CREATOR = new a();
        public final ProviderInfo info;
        public IContentProvider provider;
        public IBinder connection;
        public boolean noReleaseNeeded;

        public ContentProviderHolder(ProviderInfo providerInfo) {
            this.info = providerInfo;
        }

        ContentProviderHolder(Parcel parcel) {
            ProviderInfo providerInfo = null;
            if (parcel.readInt() != 0) {
                providerInfo = ProviderInfo.CREATOR.createFromParcel(parcel);
            }
            this.info = providerInfo;
            this.provider = ContentProviderNative.asInterface(parcel.readStrongBinder());
            this.connection = parcel.readStrongBinder();
            this.noReleaseNeeded = parcel.readInt() != 0;
        }

        @Override // android.os.Parcelable
        public final int describeContents() {
            return 0;
        }

        @Override // android.os.Parcelable
        public final void writeToParcel(Parcel parcel, int i) {
            if (this.info != null) {
                parcel.writeInt(1);
                this.info.writeToParcel(parcel, i);
            } else {
                parcel.writeInt(0);
            }
            parcel.writeStrongBinder(this.provider != null ? this.provider.asBinder() : null);
            parcel.writeStrongBinder(this.connection);
            parcel.writeInt(this.noReleaseNeeded ? 1 : 0);
        }
    }
}
