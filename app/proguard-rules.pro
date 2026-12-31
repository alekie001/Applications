# Firestore fills these in by field name.
-keep class com.visionboard.app.models.** { *; }

# Gson saves these by field name in UpdatesCache.
-keep class com.visionboard.app.data.remote.UpdateItem { *; }
-keep class com.visionboard.app.data.remote.Quote { *; }
-keepattributes Signature
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken

# WorkManager stores the class name between runs.
-keepnames class * extends androidx.work.ListenableWorker

# Readable crash reports
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
