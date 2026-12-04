# R8 rules for the release build.
#
# The shipped APK was produced with R8 and "-repackageclasses com.virtualapppubg.internal". These rules
# keep every name that is looked up by string, by reflection, across binder, or through JNI
# symbol names, so a minified build behaves like the debug build.

-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod,Exceptions

# ---------------------------------------------------------------------------------------------
# Licence bridge. libvirtualapppubg.so binds these by JNI symbol name (Java_com_virtualapppubg_...), so the class
# and method names must not change even though the current bridge is pure Java.
-keep class com.virtualapppubg.IOHook { *; }
-keep class com.virtualapppubg.security.VirtualapppubgPRO { *; }

# ---------------------------------------------------------------------------------------------
# Binder contracts: interfaces, Stubs (DESCRIPTOR + TRANSACTION_* codes) and proxies. The
# descriptors are part of the wire format between the :x server, the stub processes and the UI.
-keep interface com.virtualapppubg.service.IAppManager { *; }
-keep interface com.virtualapppubg.service.IActivityManager { *; }
-keep interface com.virtualapppubg.service.IPackageManager { *; }
-keep interface com.virtualapppubg.service.IAccountManager { *; }
-keep interface com.virtualapppubg.service.interfaces.** { *; }
-keep interface com.virtualapppubg.client.IVClient { *; }
-keep class com.virtualapppubg.service.I*$Stub { *; }
-keep class com.virtualapppubg.service.interfaces.I*$Stub { *; }
-keep class com.virtualapppubg.client.IVClient$Stub { *; }

# Parcelables exchanged over binder.
-keep class com.virtualapppubg.helper.proto.** { *; }
-keepclassmembers class * implements android.os.Parcelable {
    public static final ** CREATOR;
}

# ---------------------------------------------------------------------------------------------
# Bundled copies of framework binder types. They must keep their framework names: the system
# and the guest apps talk to them with these descriptors.
-keep class android.app.IActivityManager$ContentProviderHolder { *; }
-keep class android.app.IServiceConnection { *; }
-keep class android.app.IServiceConnection$* { *; }
-keep class android.accounts.IAccountManagerResponse { *; }
-keep class android.accounts.IAccountManagerResponse$* { *; }
-keep class miui.security.ISecurityManager { *; }
-keep class miui.security.ISecurityManager$* { *; }

# ---------------------------------------------------------------------------------------------
# Manifest components (AAPT also emits rules for these; repeated for the stub naming scheme,
# which the engine builds as strings, e.g. "com.virtualapppubg.client.stub.StubActivity$C<n>").
-keep class com.google.VirtualapppubgApp { *; }
-keep class com.google.MainActivity { *; }
-keep class com.virtualapppubg.client.stub.** { *; }
-keep class com.virtualapppubg.service.BinderProvider { *; }

# ---------------------------------------------------------------------------------------------
# Hook framework. PatchObject.applyHooks() reads @Patch/@ApiLimit at run time and instantiates
# the listed Hook classes through their first declared constructor.
-keep @interface com.virtualapppubg.client.hook.base.Patch
-keep @interface com.virtualapppubg.client.hook.base.ApiLimit
-keep @com.virtualapppubg.client.hook.base.Patch class * { *; }
-keep class * extends com.virtualapppubg.client.hook.base.Hook { <init>(...); java.lang.String getName(); }
-keep class * extends com.virtualapppubg.client.hook.base.PatchObject { <init>(...); }
# Hook binders/proxies implement hidden framework interfaces; keep their members so that no
# interface method is dropped (the APK lost IAccountAuthenticatorResponse.onResult/onError and
# XmlSerializerAndParser methods this way).
-keep class com.virtualapppubg.client.hook.** { *; }
-keep class com.virtualapppubg.service.account.** { *; }
-keep class com.virtualapppubg.internal.c3.** { *; }

# ---------------------------------------------------------------------------------------------
# Hidden framework classes are compile-only stubs (project :hiddenapi) and are resolved on the
# device; R8 must not fail on them.
-dontwarn android.**
-dontwarn com.android.internal.**
-dontwarn dalvik.system.**
-dontwarn miui.**
-dontwarn org.xmlpull.v1.**

# Hidden-API unlock (looked up reflectively by the library itself).
-keep class org.lsposed.hiddenapibypass.** { *; }
-dontwarn org.lsposed.hiddenapibypass.**
