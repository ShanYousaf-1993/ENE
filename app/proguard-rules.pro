# ENE - Eat & Earn R8 / ProGuard rules
-keepattributes SourceFile,LineNumberTable
-keepattributes Signature,*Annotation*,EnclosingMethod,InnerClasses

# Keep Room entities, DAOs, and generated database classes
-keep class com.example.data.local.** { *; }
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Keep data models & API payloads
-keep class com.example.model.** { *; }
-keep class com.example.data.SheetPayload { *; }
-keep class com.example.data.UserRegistrationPayload { *; }
-keep class com.example.data.UserLoginPayload { *; }
-keep class com.example.data.UserAuthResponse { *; }
-keep class com.example.data.OrderPostResponse { *; }
-keep class com.example.data.AppUpdateInfo { *; }

# Keep OkHttp / Okio safe under R8
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
