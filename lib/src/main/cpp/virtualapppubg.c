/*
 * libvirtualapppubg.so — JNI stubs for the security and IO hook bridge.
 *
 * Exports JNI symbols called from VirtualapppubgPRO and IOHook:
 *
 *   • nativeGetSecurityToken   – returns the fixed Base64-encoded 32-byte key
 *   • nativeGetSessionKey      – returns the same 32-byte key as a jbyteArray
 *   • nativeIsActivated        – always true
 *   • nativeEnsureActivated    – always true
 *   • nativeGetActivationError – always NULL (no error)
 *   • nativeIsEngineUnlocked   – always true
 *   • nativeUnlockEngine       – always true  (args ignored)
 *   • nativeDisablePointerTagging – no-op (tagging already off via manifest)
 *   • nativeDecrypt / nativeEncrypt – identity stubs (AES-ECB handled in Java)
 *
 * Shipping this arm64-v8a library causes Android/MuMu to route the host
 * process through the ARM64 translation layer so guest ARM64 game libraries
 * (libUE4.so etc.) can be loaded inside the virtual process.
 */

#include <jni.h>
#include <string.h>
#include <stdlib.h>

/* Fixed 32-byte session key. */
static const jbyte SESSION_KEY[32] = {
    (jbyte)0x24, (jbyte)0x8f, (jbyte)0x9b, (jbyte)0x1a,
    (jbyte)0x7e, (jbyte)0x3c, (jbyte)0x5d, (jbyte)0x6a,
    (jbyte)0x91, (jbyte)0xb2, (jbyte)0xc3, (jbyte)0xd4,
    (jbyte)0xe5, (jbyte)0xf6, (jbyte)0x07, (jbyte)0x18,
    (jbyte)0x29, (jbyte)0x3a, (jbyte)0x4b, (jbyte)0x5c,
    (jbyte)0x6d, (jbyte)0x7e, (jbyte)0x8f, (jbyte)0x90,
    (jbyte)0xa1, (jbyte)0xb2, (jbyte)0xc3, (jbyte)0xd4,
    (jbyte)0xe5, (jbyte)0xf6, (jbyte)0x17, (jbyte)0x28
};

/* Base64 encoding of SESSION_KEY. */
static const char SECURITY_TOKEN[] = "JI+bGn48XWqRssPU5fYHGCk6S1xtfo+QobLD1OX2Fyg=";

JNIEXPORT jstring JNICALL
Java_com_vanta_security_VantaPRO_nativeGetSecurityToken(JNIEnv *env, jclass clazz, jobject ctx) {
    return (*env)->NewStringUTF(env, SECURITY_TOKEN);
}

JNIEXPORT jbyteArray JNICALL
Java_com_vanta_security_VantaPRO_nativeGetSessionKey(JNIEnv *env, jclass clazz) {
    jbyteArray arr = (*env)->NewByteArray(env, 32);
    if (arr) (*env)->SetByteArrayRegion(env, arr, 0, 32, SESSION_KEY);
    return arr;
}

JNIEXPORT jboolean JNICALL
Java_com_vanta_security_VantaPRO_nativeIsActivated(JNIEnv *env, jclass clazz) {
    return JNI_TRUE;
}

JNIEXPORT jboolean JNICALL
Java_com_vanta_security_VantaPRO_nativeEnsureActivated(JNIEnv *env, jclass clazz, jobject ctx) {
    return JNI_TRUE;
}

JNIEXPORT jstring JNICALL
Java_com_vanta_security_VantaPRO_nativeGetActivationError(JNIEnv *env, jclass clazz) {
    return NULL;
}

JNIEXPORT jboolean JNICALL
Java_com_vanta_security_VantaPRO_nativeIsEngineUnlocked(JNIEnv *env, jclass clazz) {
    return JNI_TRUE;
}

JNIEXPORT jboolean JNICALL
Java_com_vanta_security_VantaPRO_nativeUnlockEngine(JNIEnv *env, jclass clazz,
                                                     jbyteArray token, jstring pkg) {
    return JNI_TRUE;
}

JNIEXPORT jbyteArray JNICALL
Java_com_vanta_security_VantaPRO_nativeDecrypt(JNIEnv *env, jclass clazz, jbyteArray data) {
    return data;
}

JNIEXPORT jbyteArray JNICALL
Java_com_vanta_security_VantaPRO_nativeEncrypt(JNIEnv *env, jclass clazz, jbyteArray data) {
    return data;
}

JNIEXPORT void JNICALL
Java_com_vanta_IOHook_nativeDisablePointerTagging(JNIEnv *env, jclass clazz) {
    /* no-op: tagging is already disabled via android:allowNativeHeapPointerTagging="false" */
}

JNIEXPORT jboolean JNICALL
Java_com_vanta_IOHook_nativeIsEngineUnlocked(JNIEnv *env, jclass clazz) {
    return JNI_TRUE;
}

JNIEXPORT jboolean JNICALL
Java_com_vanta_IOHook_nativeUnlockEngine(JNIEnv *env, jclass clazz,
                                          jbyteArray token, jstring pkg) {
    return JNI_TRUE;
}
