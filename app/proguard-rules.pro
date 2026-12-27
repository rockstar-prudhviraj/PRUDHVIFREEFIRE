# Keep entry points cleanly; consumer rules handle AndroidX Startup & Compose.
-keep public class com.example.prudhvifreefire.PrudhviFreeFireApplication
-keep public class com.example.prudhvifreefire.MainActivity
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod,SourceFile,LineNumberTable
-dontwarn kotlin.**
-dontwarn kotlinx.**
