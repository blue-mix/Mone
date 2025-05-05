##################################
# 🌟 GENERAL KEEP RULES
##################################

# Keep all your app classes (adjust package as needed)
-keep class com.example.money.** { *; }

# Keep Kotlin metadata
-keepattributes *Annotation*, InnerClasses, Signature, EnclosingMethod

# Do not strip enums or sealed class hierarchies
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

##################################
# 🧱 JETPACK COMPOSE
##################################

# Needed for Compose to retain metadata and reflection support
-keep class androidx.compose.** { *; }
-keep class androidx.lifecycle.viewmodel.compose.** { *; }
-keepclassmembers class * {
    @androidx.compose.runtime.Composable <methods>;
}

# Avoid issues with reflection & recomposition
-dontwarn androidx.compose.**

##################################
# 🛠 KOIN DEPENDENCY INJECTION
##################################

-keep class org.koin.** { *; }
-dontwarn org.koin.**

##################################
# 📦 REALM KOTLIN SDK
##################################

# Retain Realm schema metadata and models
-keep class io.realm.kotlin.** { *; }
-keep class io.realm.** { *; }
-keep class com.example.money.data.models.** { *; }

-dontwarn io.realm.kotlin.**
-dontwarn io.realm.**

##################################
# 📊 CHARTING LIBRARIES (Vico / Compose-Charts / EhsanNarmani)
##################################

# Keep chart data classes
-keep class com.patrykandpatrick.vico.** { *; }
-keep class ir.ehsannarmani.compose_charts.** { *; }

-dontwarn com.patrykandpatrick.vico.**
-dontwarn ir.ehsannarmani.compose_charts.**

##################################
# 📦 GOOGLE / MATERIAL / DATASTORE
##################################

-keep class com.google.gson.** { *; }
-dontwarn com.google.gson.**

-keep class kotlinx.coroutines.** { *; }
-dontwarn kotlinx.coroutines.**

-keep class androidx.datastore.** { *; }
-dontwarn androidx.datastore.**

-keep class androidx.lifecycle.** { *; }
-dontwarn androidx.lifecycle.**

##################################
# 🎥 LOTTIE (optional)
##################################

-keep class com.airbnb.lottie.** { *; }
-dontwarn com.airbnb.lottie.**

##################################
# 🚫 REMOVE LOGS (optional for production)
##################################

-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** v(...);
    public static *** i(...);
    public static *** w(...);
    public static *** e(...);
}

##################################
# 📄 DEBUGGING OUTPUT (optional)
##################################

# Output removed/kept classes for analysis
-printusage build/removed.txt
-dump build/dump.txt
