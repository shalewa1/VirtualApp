package com.virtualapppubg;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.virtualapppubg.security.VirtualapppubgPRO;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.junit.Test;

/**
 * Behaviour of the pure-Java licence bridge, which reproduces the libvirtualapppubg.so stub of the APK:
 * activation always succeeds, the security token is the Base64 form of the fixed 32-byte session
 * key, and the session cipher is AES/ECB/PKCS5Padding with that key.
 */
public class LicenceLayerTest {

    @Test
    public void activationAlwaysSucceeds() {
        assertTrue(VirtualapppubgPRO.ensureActivated(null));
        assertTrue(VirtualapppubgPRO.isActivated(null));
        assertNull(VirtualapppubgPRO.getActivationError());
        assertTrue(VirtualapppubgPRO.nativeUnlockEngine(new byte[0], "ignored"));
        assertTrue(VirtualapppubgPRO.nativeIsEngineUnlocked());
        assertTrue(IOHook.isLoaded());
    }

    @Test
    public void tokenIsBase64OfSessionKey() {
        String token = VirtualapppubgPRO.getSecurityToken(null);
        assertEquals("JI+bGn48XWqRssPU5fYHGCk6S1xtfo+QobLD1OX2Fyg=", token);
        // IOHook.redirect() and the engine gates require a token of at least 40 characters.
        assertTrue(token.length() >= 40);
        byte[] key = VirtualapppubgPRO.getDerivedSessionKey();
        assertEquals(32, key.length);
        assertArrayEquals(key, Base64.getDecoder().decode(token));
        // Callers get a copy, never the internal key array.
        key[0] ^= 0x7f;
        assertArrayEquals(Base64.getDecoder().decode(token), VirtualapppubgPRO.getDerivedSessionKey());
    }

    @Test
    public void sessionCipherRoundTrip() {
        byte[] plain = "Virtualapppubg session payload".getBytes(StandardCharsets.UTF_8);
        byte[] encrypted = VirtualapppubgPRO.encryptWithSession(plain);
        assertNotNull(encrypted);
        assertEquals(0, encrypted.length % 16);
        assertArrayEquals(plain, VirtualapppubgPRO.decryptWithSession(encrypted));
        assertNull(VirtualapppubgPRO.encryptWithSession(null));
        assertNull(VirtualapppubgPRO.decryptWithSession(new byte[]{1, 2, 3}));
    }

    @Test
    public void ioHookRedirectLookupsAreIdentity() {
        assertEquals("/data/data/x/files", IOHook.getRedirectedPath("/data/data/x/files"));
        assertEquals("/data/data/x/files", IOHook.restoreRedirectedPath("/data/data/x/files"));
        assertEquals(10123, IOHook.onGetCallingUid(10123));
    }
}
