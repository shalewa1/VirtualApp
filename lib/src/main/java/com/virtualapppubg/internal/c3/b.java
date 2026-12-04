package com.virtualapppubg.internal.c3;

import android.accounts.AuthenticatorDescription;
import android.content.Context;
import android.content.pm.XmlSerializerAndParser;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.text.TextUtils;
import android.util.AttributeSet;
import com.android.internal.R;

/** Real name: AccountAuthenticatorCache. */

public final class b extends f implements c {
    public static final a n = new a();

    /** AccountAuthenticatorCache(Context); R8 inlined this constructor into its only caller. */
    public b(Context context, XmlSerializerAndParser xmlSerializerAndParser) {
        super(context, xmlSerializerAndParser);
    }

    public static AuthenticatorDescription h(Resources resources, String str, AttributeSet attributeSet) {
        TypedArray typedArrayObtainAttributes = resources.obtainAttributes(attributeSet, R.styleable.AccountAuthenticator);
        try {
            String string = typedArrayObtainAttributes.getString(2);
            int resourceId = typedArrayObtainAttributes.getResourceId(0, 0);
            int resourceId2 = typedArrayObtainAttributes.getResourceId(1, 0);
            int resourceId3 = typedArrayObtainAttributes.getResourceId(3, 0);
            int resourceId4 = typedArrayObtainAttributes.getResourceId(4, 0);
            boolean z = typedArrayObtainAttributes.getBoolean(5, false);
            if (TextUtils.isEmpty(string)) {
                return null;
            }
            return new AuthenticatorDescription(string, str, resourceId, resourceId2, resourceId3, resourceId4, z);
        } finally {
            typedArrayObtainAttributes.recycle();
        }
    }
}
