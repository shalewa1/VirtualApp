package com.virtualapppubg.internal.c3;

import android.accounts.AuthenticatorDescription;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
import android.content.pm.XmlSerializerAndParser;
import android.content.res.XmlResourceParser;
import android.os.Handler;
import android.util.AtomicFile;
import android.util.AttributeSet;
import android.util.Xml;
import com.virtualapppubg.internal.g.b0;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;
import org.xmlpull.v1.XmlSerializer;

/**
 * RegisteredServicesCache for "android.accounts.AccountAuthenticator" (R8 name {@code c3.f}),
 * com.google.android.collect.Maps/Lists factories used by the APK are replaced by the equivalent
 * HashMap/ArrayList constructors.
 */

public abstract class f {
    /** Context. */
    public final Context a;
    /** Persistent-services serializer. */
    public final XmlSerializerAndParser e;
    /** Package receiver. */
    public final AtomicReference<BroadcastReceiver> f;
    /** Persistent services file. */
    public final AtomicFile h;
    /** Persistent services: type -> uid. */
    public HashMap<Object, Integer> i;
    /** Services: type -> service info. */
    public HashMap<Object, e> j;
    /** The persistent-services file did not exist. */
    public boolean k;
    /** Listener. */
    public g l;
    /** Listener handler. */
    public Handler m;
    /** Services lock. */
    public final Object g = new Object();
    /** Interface name. */
    public final String b = "android.accounts.AccountAuthenticator";
    /** Meta-data name. */
    public final String c = "android.accounts.AccountAuthenticator";
    /** Attributes name. */
    public final String d = "account-authenticator";

    public f(Context context, XmlSerializerAndParser xmlSerializerAndParser) {
        this.a = context;
        this.e = xmlSerializerAndParser;
        File file = new File(new File(context.getDir("data", 0), "system"), "registered_services");
        this.h = new AtomicFile(new File(file, "android.accounts.AccountAuthenticator.xml"));
        if (!file.exists()) {
            file.mkdirs();
        }
        b();
        b0 b0Var = new b0(1, this);
        this.f = new AtomicReference<BroadcastReceiver>(b0Var);
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.intent.action.PACKAGE_ADDED");
        intentFilter.addAction("android.intent.action.PACKAGE_CHANGED");
        intentFilter.addAction("android.intent.action.PACKAGE_REMOVED");
        intentFilter.addDataScheme("package");
        context.registerReceiver(b0Var, intentFilter);
        IntentFilter intentFilter2 = new IntentFilter();
        intentFilter2.addAction("android.intent.action.EXTERNAL_APPLICATIONS_AVAILABLE");
        intentFilter2.addAction("android.intent.action.EXTERNAL_APPLICATIONS_UNAVAILABLE");
        context.registerReceiver(b0Var, intentFilter2);
    }

    /** dump(). */
    public final void a(PrintWriter printWriter) {
        HashMap<Object, e> map;
        synchronized (this.g) {
            map = this.j;
        }
        printWriter.println("RegisteredServicesCache: " + map.size() + " services");
        for (e eVar : map.values()) {
            printWriter.println("  " + eVar);
        }
    }

    /** generateServicesMap(). */
    public final void b() {
        PackageManager packageManager = this.a.getPackageManager();
        ArrayList<e> serviceInfos = new ArrayList<>();
        for (ResolveInfo resolveInfo : packageManager.queryIntentServices(new Intent(this.b), PackageManager.GET_META_DATA)) {
            try {
                e info = e(resolveInfo);
                if (info != null) {
                    serviceInfos.add(info);
                }
            } catch (IOException | XmlPullParserException unused) {
            }
        }
        synchronized (this.g) {
            if (this.i == null) {
                f();
            }
            this.j = new HashMap<>();
            StringBuilder changes = new StringBuilder();
            for (e info2 : serviceInfos) {
                Integer previousUid = this.i.get(info2.a);
                if (previousUid == null) {
                    changes.append("  New service added: ").append(info2).append("\n");
                    this.j.put(info2.a, info2);
                    this.i.put(info2.a, Integer.valueOf(info2.c));
                    if (!this.k) {
                        d(info2.a, false);
                    }
                } else if (previousUid.intValue() == info2.c) {
                    this.j.put(info2.a, info2);
                } else if (c(info2.c) || !containsTypeAndUid(serviceInfos, info2.a, previousUid.intValue())) {
                    if (c(info2.c)) {
                        changes.append("  System service replacing existing: ").append(info2).append("\n");
                    } else {
                        changes.append("  Existing service replacing a removed service: ").append(info2).append("\n");
                    }
                    this.j.put(info2.a, info2);
                    this.i.put(info2.a, Integer.valueOf(info2.c));
                    d(info2.a, false);
                } else {
                    changes.append("  Existing service with new uid ignored: ").append(info2).append("\n");
                }
            }
            ArrayList<Object> toBeRemoved = new ArrayList<>();
            for (Object type : this.i.keySet()) {
                if (!containsType(serviceInfos, type)) {
                    toBeRemoved.add(type);
                }
            }
            for (Object type2 : toBeRemoved) {
                this.i.remove(type2);
                changes.append("  Service removed: ").append(type2).append("\n");
                d(type2, true);
            }
            if (changes.length() > 0) {
                g();
            }
            this.k = false;
        }
    }

    private static boolean containsType(ArrayList<e> arrayList, Object obj) {
        int size = arrayList.size();
        for (int i = 0; i < size; i++) {
            if (arrayList.get(i).a.equals(obj)) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsTypeAndUid(ArrayList<e> arrayList, Object obj, int i) {
        int size = arrayList.size();
        for (int i2 = 0; i2 < size; i2++) {
            e eVar = arrayList.get(i2);
            if (eVar.a.equals(obj) && eVar.c == i) {
                return true;
            }
        }
        return false;
    }

    /** inSystemImage(uid). */
    public final boolean c(int i) {
        Context context = this.a;
        String[] packagesForUid = context.getPackageManager().getPackagesForUid(i);
        if (packagesForUid == null) {
            return false;
        }
        for (String str : packagesForUid) {
            try {
                if ((context.getPackageManager().getPackageInfo(str, 0).applicationInfo.flags & 1) != 0) {
                    return true;
                }
            } catch (PackageManager.NameNotFoundException unused) {
            }
        }
        return false;
    }

    /** notifyListener(type, removed). */
    public final void d(Object obj, boolean z) {
        g gVar;
        Handler handler;
        synchronized (this) {
            gVar = this.l;
            handler = this.m;
        }
        if (gVar == null) {
            return;
        }
        handler.post(new d(this, gVar, obj, z));
    }

    /** parseServiceInfo(ResolveInfo). */
    public final e e(ResolveInfo resolveInfo) throws XmlPullParserException, IOException {
        ServiceInfo serviceInfo = resolveInfo.serviceInfo;
        ComponentName componentName = new ComponentName(serviceInfo.packageName, serviceInfo.name);
        PackageManager packageManager = this.a.getPackageManager();
        XmlResourceParser parser = null;
        try {
            parser = serviceInfo.loadXmlMetaData(packageManager, this.c);
            if (parser == null) {
                throw new XmlPullParserException("No " + this.c + " meta-data");
            }
            AttributeSet attributeSet = Xml.asAttributeSet(parser);
            int next;
            do {
                next = parser.next();
                if (next == XmlPullParser.END_DOCUMENT) {
                    break;
                }
            } while (next != XmlPullParser.START_TAG);
            if (!this.d.equals(parser.getName())) {
                throw new XmlPullParserException("Meta-data does not start with " + this.d + " tag");
            }
            AuthenticatorDescription description = com.virtualapppubg.internal.c3.b.h(packageManager.getResourcesForApplication(serviceInfo.applicationInfo), serviceInfo.packageName, attributeSet);
            if (description == null) {
                return null;
            }
            return new e(description, componentName, resolveInfo.serviceInfo.applicationInfo.uid);
        } catch (PackageManager.NameNotFoundException unused) {
            throw new XmlPullParserException("Unable to load resources for pacakge " + serviceInfo.packageName);
        } finally {
            if (parser != null) {
                parser.close();
            }
        }
    }

    /** readPersistentServicesLocked(). */
    @SuppressWarnings("unchecked")
    public final void f() {
        this.i = new HashMap<>();
        XmlSerializerAndParser xmlSerializerAndParser = this.e;
        if (xmlSerializerAndParser == null) {
            return;
        }
        FileInputStream fileInputStream = null;
        try {
            boolean z = !this.h.getBaseFile().exists();
            this.k = z;
            if (z) {
                return;
            }
            fileInputStream = this.h.openRead();
            XmlPullParser parser = Xml.newPullParser();
            parser.setInput(fileInputStream, null);
            int eventType = parser.getEventType();
            while (eventType != XmlPullParser.START_TAG) {
                eventType = parser.next();
            }
            if ("services".equals(parser.getName())) {
                int next = parser.next();
                do {
                    if (next == XmlPullParser.START_TAG && parser.getDepth() == 2 && "service".equals(parser.getName())) {
                        Object service = xmlSerializerAndParser.createFromXml(parser);
                        if (service == null) {
                            break;
                        }
                        this.i.put(service, Integer.valueOf(Integer.parseInt(parser.getAttributeValue(null, "uid"))));
                    }
                    next = parser.next();
                } while (next != XmlPullParser.END_DOCUMENT);
            }
        } catch (Exception unused) {
        } finally {
            if (fileInputStream != null) {
                try {
                    fileInputStream.close();
                } catch (IOException unused2) {
                }
            }
        }
    }

    @Override
    public final void finalize() throws Throwable {
        BroadcastReceiver broadcastReceiver = this.f.getAndSet(null);
        if (broadcastReceiver != null) {
            this.a.unregisterReceiver(broadcastReceiver);
        }
        super.finalize();
    }

    /** writePersistentServicesLocked(). */
    @SuppressWarnings("unchecked")
    public final void g() {
        XmlSerializerAndParser xmlSerializerAndParser = this.e;
        if (xmlSerializerAndParser == null) {
            return;
        }
        FileOutputStream fileOutputStream = null;
        try {
            fileOutputStream = this.h.startWrite();
            XmlSerializer serializer = Xml.newSerializer();
            serializer.setOutput(fileOutputStream, "utf-8");
            serializer.startDocument(null, Boolean.TRUE);
            serializer.setFeature("http://xmlpull.org/v1/doc/features.html#indent-output", true);
            serializer.startTag(null, "services");
            for (Map.Entry<Object, Integer> entry : this.i.entrySet()) {
                serializer.startTag(null, "service");
                serializer.attribute(null, "uid", Integer.toString(entry.getValue().intValue()));
                xmlSerializerAndParser.writeAsXml(entry.getKey(), serializer);
                serializer.endTag(null, "service");
            }
            serializer.endTag(null, "services");
            serializer.endDocument();
            this.h.finishWrite(fileOutputStream);
        } catch (IOException unused) {
            if (fileOutputStream != null) {
                this.h.failWrite(fileOutputStream);
            }
        }
    }
}
