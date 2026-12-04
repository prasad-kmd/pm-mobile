# ============================================================================
# PM-Mobile ProGuard Rules - Production Build
# ============================================================================

# Preserve line numbers for crash reporting
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# ============================================================================
# Kotlin & Coroutines
# ============================================================================
-keep class kotlin.Metadata { *; }
-keepclassmembers class **$WhenMappings {
    <fields>;
}
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}

# ============================================================================
# Kotlinx Serialization
# ============================================================================
-keepattributes *Annotation*, InnerClasses
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class lk.prasad.kmd.blogfolio.v3.**$$serializer { *; }
-keepclassmembers class lk.prasad.kmd.blogfolio.v3.** {
    *** Companion;
}
-keepclasseswithmembers class lk.prasad.kmd.blogfolio.v3.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep class * extends kotlinx.serialization.GeneratedSerializer { *; }

# ============================================================================
# Retrofit & OkHttp
# ============================================================================
-keepattributes Signature
-keepattributes Exceptions
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation

# Retrofit - API interfaces
-keep,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
-dontwarn org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement
-dontwarn javax.annotation.**
-dontwarn kotlin.Unit
-dontwarn retrofit2.KotlinExtensions
-dontwarn retrofit2.KotlinExtensions$*

# OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
-keepnames class okhttp3.internal.publicsuffix.PublicSuffixDatabase

# ============================================================================
# Firebase
# ============================================================================
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-keep class com.google.android.gms.tasks.Task { *; }

# ============================================================================
# Coil (Image Loading)
# ============================================================================
-dontwarn coil3.**
-keep class coil3.** { *; }

# ============================================================================
# Room Database
# ============================================================================
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**
-keep class * extends androidx.room.RoomDatabase {
    <init>(...);
}
-keepclassmembers class * {
    @androidx.room.Dao *;
}

# ============================================================================
# Hilt (Dependency Injection)
# ============================================================================
-dontwarn dagger.hilt.**
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager$FragmentContextWrapper { *; }

# ============================================================================
# Jetpack Compose
# ============================================================================
-keep class androidx.compose.** { *; }

# ============================================================================
# Navigation
# ============================================================================
-keep class androidx.navigation.** { *; }
-keepclassmembers class * extends androidx.navigation.NavArgs {
    <fields>;
}

# ============================================================================
# DataStore
# ============================================================================
-keep class androidx.datastore.** { *; }

# ============================================================================
# Model Classes (Serialization)
# ============================================================================
-keep class lk.prasad.kmd.blogfolio.v3.core.model.** { *; }
-keep class lk.prasad.kmd.blogfolio.v3.core.database.entity.** { *; }

# ============================================================================
# API Services (Retrofit)
# ============================================================================
-keep interface lk.prasad.kmd.blogfolio.v3.core.network.api.** { *; }

# ============================================================================
# Repository Layer
# ============================================================================
-keep class lk.prasad.kmd.blogfolio.v3.core.repository.** { *; }

# ============================================================================
# ViewModels
# ============================================================================
-keep class * extends androidx.lifecycle.ViewModel { *; }
-keep class * extends androidx.lifecycle.AndroidViewModel { *; }

# ============================================================================
# Feature Screens (Compose)
# ============================================================================
-keep class lk.prasad.kmd.blogfolio.v3.feature.** { *; }

# ============================================================================
# Enum Handling
# ============================================================================
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# ============================================================================
# Parcelable
# ============================================================================
-keep class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}

# ============================================================================
# Serializable
# ============================================================================
-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private static final java.io.ObjectStreamField[] serialPersistentFields;
    !static !transient <fields>;
    !private <fields>;
    !private <methods>;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}

# ============================================================================
# Remove Verbose Logging in Release
# ============================================================================
-assumenosideeffects class android.util.Log {
    public static int d(...);
    public static int v(...);
    public static int i(...);
}

# ============================================================================
# Material Components
# ============================================================================
-keep class com.google.android.material.** { *; }

# ============================================================================
# ExoPlayer / Media3
# ============================================================================
-keep class androidx.media3.** { *; }
-dontwarn androidx.media3.**

# ============================================================================
# Paging
# ============================================================================
-keep class androidx.paging.** { *; }

# ============================================================================
# Keep Native Methods
# ============================================================================
-keepclasseswithmembernames class * {
    native <methods>;
}

# ============================================================================
# Keep Constructors for Reflection
# ============================================================================
-keepclassmembers class * {
    public <init>(...);
}

# ============================================================================
# Keep Inner Classes
# ============================================================================
-keep class * {
    <fields>;
}
