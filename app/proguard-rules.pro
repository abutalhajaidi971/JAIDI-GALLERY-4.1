# Keep annotations & generic signatures
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod

# Keep WebView JavaScript bridge methods
-keepclassmembers class com.jaidigallery.app.MainActivity$JaidiGalleryBridge {
    @android.webkit.JavascriptInterface <methods>;
}

# Keep Coil image loader, GIF, and SVG decoders
-keep class coil.** { *; }
-dontwarn coil.**
-keepclassmembers class * implements coil.decode.Decoder$Factory { *; }

# Keep SubsamplingScaleImageView (full-screen tile zoom)
-keep class com.davemorrissey.labs.subscaleview.** { *; }
-dontwarn com.davemorrissey.labs.subscaleview.**

# Keep Android-TiffBitmapFactory JNI native bridge classes & methods
-keep class org.beyka.tiffbitmapfactory.** { *; }
-keepclasseswithmembernames class org.beyka.tiffbitmapfactory.** {
    native <methods>;
}
-dontwarn org.beyka.tiffbitmapfactory.**

# Keep AndroidX ExifInterface
-keep class androidx.exifinterface.media.ExifInterface { *; }

# Keep Kotlin Coroutines & metadata safely
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-dontwarn kotlinx.coroutines.**

# Keep Media3 ExoPlayer reflection entrypoints
-keepclassmembers class androidx.media3.** { *; }
-dontwarn androidx.media3.**

# Keep bundled offline ML Kit Text Recognition
-keep class com.google.mlkit.** { *; }
-dontwarn com.google.mlkit.**
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.android.gms.**

# Keep AndroidSVG classes bundled via coil-svg
-keep class com.caverock.androidsvg.** { *; }
-dontwarn com.caverock.androidsvg.**

# Keep custom app classes referenced in Manifest / reflection
-keep class com.jaidigallery.app.JaidiGalleryApp { *; }
-keep class com.jaidigallery.app.NativeZoomActivity { *; }
-keep class com.jaidigallery.app.NativeVideoActivity { *; }
-keep class com.jaidigallery.app.SafeMediaDecoder { *; }
