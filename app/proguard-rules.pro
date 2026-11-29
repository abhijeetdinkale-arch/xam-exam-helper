-keep class com.xam.examhelper.widget.XamWidgetProvider { *; }

# Keep source file and line numbers for readable deobfuscated crash stack traces
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Keep kotlinx.serialization serializers & @Serializable navigation keys
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.SerializationKt
-keep,includedescriptorclasses class com.xam.examhelper.**$$serializer { *; }
-keepclassmembers class com.xam.examhelper.** {
    *** Companion;
}
-keepclasseswithmembers class com.xam.examhelper.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-dontwarn kotlinx.serialization.**
