# Poppy Tiles R8 / ProGuard keep rules
-keepattributes SourceFile,LineNumberTable

# Keep Room database, entities, and DAOs
-keep class com.example.data.local.** { *; }
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**
