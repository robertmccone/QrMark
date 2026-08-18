# R8 rules for QrMark.
#
# Most of the app is straightforward Kotlin/Compose that R8 handles unaided.
# The rules below cover the libraries that resolve classes reflectively at
# runtime, where stripping or renaming would only fail once the app is running.

# --- ML Kit barcode scanning ---------------------------------------------
# ML Kit loads its detector implementations dynamically through Google Play
# Services; the vision internals are looked up by name, not referenced directly.
-keep class com.google.mlkit.** { *; }
-keep class com.google.android.gms.internal.mlkit_vision_barcode.** { *; }
-dontwarn com.google.mlkit.**

# ML Kit ships optional native/JNI entry points.
-keepclasseswithmembernames class * {
    native <methods>;
}

# --- ZXing ---------------------------------------------------------------
# The QR writer is referenced directly, but the format enums are also resolved
# by name in places; keeping them avoids surprises with reflective valueOf().
-keep class com.google.zxing.** { *; }
-dontwarn com.google.zxing.**

# --- Room ----------------------------------------------------------------
# The generated *_Impl classes are instantiated reflectively by Room at runtime.
-keep class * extends androidx.room.RoomDatabase { <init>(); }
-keep @androidx.room.Entity class * { *; }
-dontwarn androidx.room.paging.**

# --- Kotlin / coroutines -------------------------------------------------
# Enum valueOf() is reflective; Compose and Room both round-trip enums.
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Kotlin metadata is used by reflection-based library code.
-keep class kotlin.Metadata { *; }

# --- CameraX -------------------------------------------------------------
# CameraX resolves camera implementations via a provider named in metadata.
-keep class androidx.camera.** { *; }
-dontwarn androidx.camera.**

# Keep source file / line numbers so any crash report stays readable.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
