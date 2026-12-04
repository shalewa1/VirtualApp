package com.virtualapppubg.internal.c3;

import android.accounts.AuthenticatorDescription;
import android.content.pm.XmlSerializerAndParser;
import java.io.IOException;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;
import org.xmlpull.v1.XmlSerializer;

/**
 * AccountAuthenticatorCache.MySerializer (R8 name {@code c3.a}).
 *
 * <p>In the APK this class has no methods: R8 had no definition of the hidden framework interface
 * and removed them, so persisting the authenticator cache would throw AbstractMethodError. The AOSP
 * implementation (the authenticator type is the persisted key) is restored.
 */

public final class a implements XmlSerializerAndParser<AuthenticatorDescription> {
    @Override // android.content.pm.XmlSerializerAndParser
    public final void writeAsXml(AuthenticatorDescription authenticatorDescription, XmlSerializer xmlSerializer) throws IOException {
        xmlSerializer.attribute(null, "type", authenticatorDescription.type);
    }

    @Override // android.content.pm.XmlSerializerAndParser
    public final AuthenticatorDescription createFromXml(XmlPullParser xmlPullParser) throws IOException, XmlPullParserException {
        return AuthenticatorDescription.newKey(xmlPullParser.getAttributeValue(null, "type"));
    }
}
