# Keep entry points cleanly; consumer rules handle AndroidX Startup & Compose.
-keep public class com.prudhviraj.prudhvidionstrike.PrudhviDionStrikeApplication
-keep public class com.prudhviraj.prudhvidionstrike.MainActivity
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod,SourceFile,LineNumberTable
-dontwarn kotlin.**
-dontwarn kotlinx.**
