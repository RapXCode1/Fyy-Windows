# ProGuard rules for FyyWindows — Production Hardened

# ==================== GENERAL ====================
# Preserve line numbers for crash reporting (Crashlytics)
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
-keepattributes *Annotation*
-keepattributes Signature
-keepattributes Exceptions

# ==================== STRIP LOGGING (Release) ====================
-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** v(...);
    public static *** i(...);
    public static *** w(...);
}

# ==================== APP CORE (Selective Keep) ====================
# Keep only classes that need to survive obfuscation
-keep class com.rapxcode.fyywindows.core.AppCore { *; }
-keep class com.rapxcode.fyywindows.core.Constants { *; }
-keep class com.rapxcode.fyywindows.engine.FloatingController { *; }
-keep class com.rapxcode.fyywindows.engine.LicenseEngine { *; }
-keep class com.rapxcode.fyywindows.engine.NetworkGrid { *; }
-keep class com.rapxcode.fyywindows.engine.NetworkGrid$* { *; }
-keep class com.rapxcode.fyywindows.engine.NetworkGrid$VanguardNode { *; }
-keep class com.rapxcode.fyywindows.engine.NetworkGrid$NetworkListener { *; }

# Keep all activities (referenced in Manifest)
-keep class com.rapxcode.fyywindows.ui.** extends android.app.Activity { *; }
-keep class com.rapxcode.fyywindows.ui.** extends androidx.appcompat.app.AppCompatActivity { *; }
-keep class com.rapxcode.fyywindows.ui.** extends androidx.fragment.app.Fragment { *; }

# Keep Services
-keep class com.rapxcode.fyywindows.service.** { *; }

# ==================== FIREBASE ====================
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**

# Firebase Realtime Database models
-keepclassmembers class com.rapxcode.fyywindows.engine.NetworkGrid$VanguardNode {
    public <fields>;
    public <init>(...);
}

# ==================== MATERIAL / ANDROIDX ====================
-keep class com.google.android.material.** { *; }
-keep class androidx.appcompat.** { *; }
-keep class androidx.recyclerview.** { *; }
-dontwarn com.google.android.material.**
-dontwarn androidx.**

# ==================== WEBVIEW ====================
-keep class android.webkit.** { *; }
-keepclassmembers class android.webkit.WebView {
    public *;
}
-keepclassmembers class * extends android.webkit.WebViewClient {
    public void *(android.webkit.WebView, java.lang.String, android.graphics.Bitmap);
    public boolean *(android.webkit.WebView, java.lang.String);
}

# ==================== ENUMS ====================
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# ==================== NATIVE ====================
-keepclasseswithmembernames class * {
    native <methods>;
}

# ==================== SERIALIZATION ====================
-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private static final java.io.ObjectStreamField[] serialPersistentFields;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}
