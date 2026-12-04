package android.content.pm;

import java.io.IOException;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;
import org.xmlpull.v1.XmlSerializer;

/** Compile-time stub of the hidden framework interface (not packaged). */
public interface XmlSerializerAndParser<T> {
    void writeAsXml(T item, XmlSerializer out) throws IOException;

    T createFromXml(XmlPullParser parser) throws IOException, XmlPullParserException;
}
