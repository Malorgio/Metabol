# Room
-keep class * extends androidx.room.RoomDatabase
# kotlinx.serialization
-keepattributes *Annotation*, InnerClasses
-keepclassmembers class com.metabol.app.data.nutrition.** { *** Companion; }
-keepclasseswithmembers class com.metabol.app.data.nutrition.** { kotlinx.serialization.KSerializer serializer(...); }
# Anthropic SDK (Jackson + OkHttp)
-keep class com.anthropic.** { *; }
-keep class com.fasterxml.jackson.** { *; }
-dontwarn com.fasterxml.jackson.**
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn org.slf4j.**
-dontwarn java.beans.**
