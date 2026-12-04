package com.virtualapppubg.client.hook.security;

import android.util.Log;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.security.KeyStore;
import java.security.KeyStoreSpi;
import java.security.Provider;
import java.security.Security;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.Collections;
import java.util.Date;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Set;

public final class VirtualapppubgKeyStoreHook {
    // OID 1.3.6.1.4.1.11129.2.1.17 encoded as DER bytes
    private static final byte[] ATTESTATION_OID;
    private static final String PROVIDER_NAME = "AndroidKeyStore";
    private static final String TAG = "VIRTUALAPPPUBG_KEYSTORE";
    // Context-specific tag 0x45 (BF 85 45 — constructed, class context, tag 5) for attestationApplicationId
    private static final byte[] TAG_ATTESTATION_APP_ID;

    public static final class DerTlv {
        public final int a; // tag start
        public final int b; // value-length field start
        public final int c; // value start
        public final int d; // value length
        public final int e; // end (c + d)

        public DerTlv(int tagStart, int lenStart, int valueStart, int valueLen) {
            this.a = tagStart;
            this.b = lenStart;
            this.c = valueStart;
            this.d = valueLen;
            this.e = valueStart + valueLen;
        }
    }

    public static final class VirtualapppubgKeyStoreProvider extends Provider {
        private final Provider delegate;
        private final String hostPkg;
        private final String virtualPkg;

        public VirtualapppubgKeyStoreProvider(Provider delegate, String hostPkg, String virtualPkg) {
            super(delegate.getName(), delegate.getVersion(), delegate.getInfo());
            this.delegate = delegate;
            this.hostPkg = hostPkg;
            this.virtualPkg = virtualPkg;
            putAll(delegate);
        }

        @Override
        public synchronized Provider.Service getService(String type, String algorithm) {
            Provider.Service service = this.delegate.getService(type, algorithm);
            if (service == null) {
                service = super.getService(type, algorithm);
            }
            if (service == null) return null;
            if ("KeyStore".equalsIgnoreCase(type)
                    && PROVIDER_NAME.equalsIgnoreCase(algorithm)) {
                return new WrappedKeyStoreService(this, service, this.hostPkg, this.virtualPkg);
            }
            return service;
        }

        @Override
        public synchronized Set<Provider.Service> getServices() {
            Set<Provider.Service> original = this.delegate.getServices();
            LinkedHashSet<Provider.Service> result = new LinkedHashSet<>(original.size());
            for (Provider.Service s : original) {
                if ("KeyStore".equalsIgnoreCase(s.getType())
                        && PROVIDER_NAME.equalsIgnoreCase(s.getAlgorithm())) {
                    result.add(new WrappedKeyStoreService(this, s, this.hostPkg, this.virtualPkg));
                }
                result.add(s);
            }
            return Collections.unmodifiableSet(result);
        }
    }

    public static final class WrappedKeyStoreService extends Provider.Service {
        private final String hostPkg;
        private final Provider.Service realService;
        private final String virtualPkg;

        public WrappedKeyStoreService(Provider provider, Provider.Service realService,
                String hostPkg, String virtualPkg) {
            super(provider, realService.getType(), realService.getAlgorithm(),
                    realService.getClassName(), null, null);
            this.realService = realService;
            this.hostPkg = hostPkg;
            this.virtualPkg = virtualPkg;
        }

        @Override
        public Object newInstance(Object param) throws java.security.NoSuchAlgorithmException {
            Object spi = this.realService.newInstance(param);
            if (spi instanceof KeyStoreSpi) {
                return new WrappedKeyStoreSpi((KeyStoreSpi) spi, this.hostPkg, this.virtualPkg);
            }
            return spi;
        }

        @Override
        public boolean supportsParameter(Object parameter) {
            return this.realService.supportsParameter(parameter);
        }
    }

    public static final class WrappedKeyStoreSpi extends KeyStoreSpi {
        private final KeyStoreSpi delegate;
        private final byte[] hostBytes;
        private final byte[] virtualBytes;

        public WrappedKeyStoreSpi(KeyStoreSpi delegate, String hostPkg, String virtualPkg) {
            this.delegate = delegate;
            this.hostBytes = hostPkg.getBytes(StandardCharsets.UTF_8);
            this.virtualBytes = virtualPkg.getBytes(StandardCharsets.UTF_8);
        }

        private Certificate patchCertificate(Certificate cert) {
            if (!(cert instanceof X509Certificate)) return cert;
            try {
                byte[] encoded = cert.getEncoded();
                byte[] patched = VirtualapppubgKeyStoreHook.a(encoded, this.hostBytes, this.virtualBytes);
                if (patched == encoded) return cert;
                return CertificateFactory.getInstance("X.509")
                        .generateCertificate(new ByteArrayInputStream(patched));
            } catch (Throwable th) {
                Log.w(TAG, "Failed to patch attestation certificate", th);
                return cert;
            }
        }

        @Override public Enumeration<String> engineAliases() { return this.delegate.engineAliases(); }
        @Override public boolean engineContainsAlias(String alias) { return this.delegate.engineContainsAlias(alias); }
        @Override public void engineDeleteEntry(String alias) throws java.security.KeyStoreException { this.delegate.engineDeleteEntry(alias); }
        @Override public boolean engineEntryInstanceOf(String alias, Class<? extends KeyStore.Entry> entryClass) { return this.delegate.engineEntryInstanceOf(alias, entryClass); }
        @Override public Certificate engineGetCertificate(String alias) { return patchCertificate(this.delegate.engineGetCertificate(alias)); }
        @Override public String engineGetCertificateAlias(Certificate cert) { return this.delegate.engineGetCertificateAlias(cert); }
        @Override public Certificate[] engineGetCertificateChain(String alias) {
            Certificate[] chain = this.delegate.engineGetCertificateChain(alias);
            if (chain == null || chain.length == 0) return chain;
            chain = chain.clone();
            for (int i = 0; i < chain.length; i++) chain[i] = patchCertificate(chain[i]);
            return chain;
        }
        @Override public Date engineGetCreationDate(String alias) { return this.delegate.engineGetCreationDate(alias); }
        @Override public KeyStore.Entry engineGetEntry(String alias, KeyStore.ProtectionParameter param) throws java.security.KeyStoreException, java.security.NoSuchAlgorithmException, java.security.UnrecoverableEntryException { return this.delegate.engineGetEntry(alias, param); }
        @Override public Key engineGetKey(String alias, char[] password) throws java.security.NoSuchAlgorithmException, java.security.UnrecoverableKeyException { return this.delegate.engineGetKey(alias, password); }
        @Override public boolean engineIsCertificateEntry(String alias) { return this.delegate.engineIsCertificateEntry(alias); }
        @Override public boolean engineIsKeyEntry(String alias) { return this.delegate.engineIsKeyEntry(alias); }
        @Override public void engineLoad(InputStream stream, char[] password) throws java.io.IOException, java.security.NoSuchAlgorithmException, java.security.cert.CertificateException { this.delegate.engineLoad(stream, password); }
        @Override public void engineSetCertificateEntry(String alias, Certificate cert) throws java.security.KeyStoreException { this.delegate.engineSetCertificateEntry(alias, cert); }
        @Override public void engineSetEntry(String alias, KeyStore.Entry entry, KeyStore.ProtectionParameter param) throws java.security.KeyStoreException { this.delegate.engineSetEntry(alias, entry, param); }
        @Override public void engineSetKeyEntry(String alias, Key key, char[] password, Certificate[] chain) throws java.security.KeyStoreException { this.delegate.engineSetKeyEntry(alias, key, password, chain); }
        @Override public int engineSize() { return this.delegate.engineSize(); }
        @Override public void engineStore(OutputStream stream, char[] password) throws java.io.IOException, java.security.NoSuchAlgorithmException, java.security.cert.CertificateException { this.delegate.engineStore(stream, password); }
        @Override public void engineLoad(KeyStore.LoadStoreParameter param) throws java.io.IOException, java.security.NoSuchAlgorithmException, java.security.cert.CertificateException { this.delegate.engineLoad(param); }
        @Override public void engineSetKeyEntry(String alias, byte[] key, Certificate[] chain) throws java.security.KeyStoreException { this.delegate.engineSetKeyEntry(alias, key, chain); }
        @Override public void engineStore(KeyStore.LoadStoreParameter param) throws java.io.IOException, java.security.NoSuchAlgorithmException, java.security.cert.CertificateException { this.delegate.engineStore(param); }
    }

    static {
        // DER encoding of OID 1.3.6.1.4.1.11129.2.1.17
        ATTESTATION_OID = new byte[]{43, 6, 1, 4, 1, -42, 121, 2, 1, 17};
        // Context-specific constructed tag BF 85 45 for attestationApplicationId
        TAG_ATTESTATION_APP_ID = new byte[]{-65, -123, 69};
    }

    private VirtualapppubgKeyStoreHook() {}

    /** Entry point: rewrite cert bytes replacing hostPkg with virtualPkg in attestation extension. */
    public static byte[] a(byte[] certBytes, byte[] hostBytes, byte[] virtualBytes) {
        DerTlv root = parseTlv(certBytes, 0, certBytes.length);
        if (root == null) return certBytes;
        if ((certBytes[root.a] & 0xFF) != 0x30) return certBytes;
        if (indexOf(certBytes, hostBytes) < 0) return certBytes;
        byte[] rewritten = rewriteNode(certBytes, 0, certBytes.length, false, false, hostBytes, virtualBytes);
        if (rewritten == null) return certBytes;
        return rewritten;
    }

    private static int indexOf(byte[] haystack, byte[] needle) {
        if (needle.length == 0) return -1;
        if (haystack.length < needle.length) return -1;
        outer:
        for (int i = 0; i <= haystack.length - needle.length; i++) {
            for (int j = 0; j < needle.length; j++) {
                if (haystack[i + j] != needle[j]) continue outer;
            }
            return i;
        }
        return -1;
    }

    public static void install(String hostPackage, String guestPackage) {
        if (hostPackage == null || guestPackage == null) return;
        if (hostPackage.equals(guestPackage)) return;
        try {
            Provider provider = Security.getProvider(PROVIDER_NAME);
            if (provider == null) {
                try {
                    Class.forName("android.security.keystore2.AndroidKeyStoreProvider")
                            .getMethod("install").invoke(null);
                    provider = Security.getProvider(PROVIDER_NAME);
                } catch (Throwable th) {
                    Log.w(TAG, "Failed to install VirtualapppubgKeyStoreProvider", th);
                    return;
                }
            }
            if (provider == null) return;
            if (provider instanceof VirtualapppubgKeyStoreProvider) return;
            Provider[] providers = Security.getProviders();
            int position = 1;
            if (providers != null) {
                for (int i = 0; i < providers.length; i++) {
                    if (providers[i] == provider) { position = i + 1; break; }
                }
            }
            VirtualapppubgKeyStoreProvider wrapper = new VirtualapppubgKeyStoreProvider(provider, hostPackage, guestPackage);
            Security.removeProvider(PROVIDER_NAME);
            Security.insertProviderAt(wrapper, position);
        } catch (Throwable th) {
            Log.w(TAG, "Failed to install VirtualapppubgKeyStoreProvider", th);
        }
    }

    private static DerTlv parseTlv(byte[] buf, int start, int end) {
        if (start >= end) return null;
        int pos = start + 1;
        // skip long-form tag bytes
        if ((buf[start] & 0x1F) == 0x1F) {
            while (pos < end && (buf[pos] & 0x80) != 0) pos++;
            pos++;
        }
        if (pos >= end) return null;
        int lenByte = buf[pos] & 0xFF;
        int valueStart = pos + 1;
        int valueLen;
        if ((buf[pos] & 0x80) == 0) {
            valueLen = lenByte;
        } else {
            int numBytes = lenByte & 0x7F;
            if (numBytes == 0 || numBytes > 4) return null;
            if (valueStart + numBytes > end) return null;
            valueLen = 0;
            for (int i = 0; i < numBytes; i++) {
                valueLen = (valueLen << 8) | (buf[valueStart] & 0xFF);
                valueStart++;
            }
        }
        if (valueLen < 0 || valueStart + valueLen > end) return null;
        return new DerTlv(start, pos, valueStart, valueLen);
    }

    private static byte[] rewriteChildren(byte[] buf, int start, int end,
            boolean inAttestation, boolean inAppId, byte[] from, byte[] to) {
        ByteArrayOutputStream out = new ByteArrayOutputStream((end - start) + 32);
        int pos = start;
        boolean changed = false;
        while (pos < end) {
            DerTlv tlv = parseTlv(buf, pos, end);
            if (tlv == null) return null;
            byte[] rewritten = rewriteNode(buf, pos, tlv.e, inAttestation, inAppId, from, to);
            if (rewritten != null) {
                out.write(rewritten, 0, rewritten.length);
                changed = true;
            } else {
                out.write(buf, pos, tlv.e - pos);
            }
            pos = tlv.e;
        }
        if (!changed) return null;
        return out.toByteArray();
    }

    private static byte[] rewriteNode(byte[] buf, int start, int end,
            boolean inAttestation, boolean inAppId, byte[] from, byte[] to) {
        DerTlv tlv = parseTlv(buf, start, end);
        if (tlv == null) return null;
        int tagStart = tlv.a;
        int tagByte = buf[tagStart] & 0xFF;
        boolean nowInAppId = inAppId;

        // Check if we are entering the TAG_ATTESTATION_APP_ID node
        if (!inAppId && inAttestation) {
            byte[] tag = TAG_ATTESTATION_APP_ID;
            int tagLen = tlv.b - tagStart;
            if (tagLen == tag.length) {
                boolean match = true;
                for (int i = 0; i < tagLen; i++) {
                    if (buf[tagStart + i] != tag[i]) { match = false; break; }
                }
                if (match) nowInAppId = true;
            }
        }

        int valueStart = tlv.c;
        int valueLen = tlv.d;

        // Inside attestationApplicationId: replace OCTET STRING value == from with to
        if (nowInAppId) {
            if (tagByte == 0x04 && valueLen == from.length) {
                boolean match = true;
                for (int i = 0; i < valueLen; i++) {
                    if (buf[valueStart + i] != from[i]) { match = false; break; }
                }
                if (match) return wrapTlv(buf, tlv, to);
            }
            // recurse into constructed children
            if (valueLen > 2 && (buf[valueStart] & 0xFF) == 0x30) {
                byte[] children = rewriteChildren(buf, valueStart, tlv.e, inAttestation, true, from, to);
                if (children != null) return wrapTlv(buf, tlv, children);
            }
            return null;
        }

        // Check OCTET STRING containing a SEQUENCE (the DER-encoded attestation extension value)
        if (inAttestation) {
            if (tagByte == 0x04 && valueLen > 2 && (buf[valueStart] & 0xFF) == 0x30) {
                byte[] children = rewriteChildren(buf, valueStart, tlv.e, true, false, from, to);
                if (children == null) return null;
                return wrapTlv(buf, tlv, children);
            }
        }

        // Look for a SEQUENCE containing an OID that matches ATTESTATION_OID
        if ((tagByte & 0x20) != 0) { // constructed
            if (!inAttestation && tagByte == 0x30) {
                DerTlv firstChild = parseTlv(buf, valueStart, tlv.e);
                if (firstChild != null && (buf[firstChild.a] & 0xFF) == 0x06) {
                    byte[] oid = ATTESTATION_OID;
                    if (firstChild.d == oid.length) {
                        boolean match = true;
                        for (int i = 0; i < oid.length; i++) {
                            if (buf[firstChild.c + i] != oid[i]) { match = false; break; }
                        }
                        if (match) {
                            // This SEQUENCE is the attestation extension — recurse with inAttestation=true
                            byte[] children = rewriteChildren(buf, tlv.c, tlv.e, true, false, from, to);
                            if (children != null) return wrapTlv(buf, tlv, children);
                            return null;
                        }
                    }
                }
            }
            // recurse normally
            byte[] children = rewriteChildren(buf, tlv.c, tlv.e, inAttestation, nowInAppId, from, to);
            if (children != null) return wrapTlv(buf, tlv, children);
        }
        return null;
    }

    private static byte[] wrapTlv(byte[] buf, DerTlv tlv, byte[] newValue) {
        int tagLen = tlv.b - tlv.a;
        ByteArrayOutputStream out = new ByteArrayOutputStream(tagLen + 5 + newValue.length);
        out.write(buf, tlv.a, tagLen);
        int len = newValue.length;
        if (len < 128) {
            out.write(len);
        } else if (len <= 255) {
            out.write(0x81);
            out.write(len);
        } else if (len <= 65535) {
            out.write(0x82);
            out.write((len >> 8) & 0xFF);
            out.write(len & 0xFF);
        } else {
            out.write(0x83);
            out.write((len >> 16) & 0xFF);
            out.write((len >> 8) & 0xFF);
            out.write(len & 0xFF);
        }
        out.write(newValue, 0, newValue.length);
        return out.toByteArray();
    }
}
