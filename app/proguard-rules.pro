# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
-keepattributes SourceFile,LineNumberTable
-keepattributes Signature,*Annotation*,EnclosingMethod,InnerClasses

# Keep Firestore-serialized app data models (zero-arg constructors & fields)
-keep class com.example.data.UserProfile { *; }
-keep class com.example.data.PersonalRecord { *; }
-keep class com.example.data.WorkoutRoutine { *; }
-keep class com.example.data.WorkoutLog { *; }
-keep class com.example.data.HealthDailyLog { *; }
-keep class com.example.data.MealLog { *; }
-keep class com.example.data.ProgressPhotoMeta { *; }
-keep class com.example.data.FeedPost { *; }
-keep class com.example.data.Challenge { *; }
-keep class com.example.data.OwnerUsageRecord { *; }

# Keep Firebase / Credential Manager / Play Core / Wear OS consumer rules active
# (all four AARs ship their own minimal R8 rules; broad -keep rules bloat APK size).

# Suppress harmless optional transitive warnings
-dontwarn com.google.firebase.appcheck.**
-dontwarn io.grpc.**
-dontwarn com.google.protobuf.**
-dontwarn javax.annotation.**
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn org.codehaus.mojo.animal_sniffer.**
-dontwarn com.google.errorprone.annotations.**
-dontwarn org.slf4j.**
