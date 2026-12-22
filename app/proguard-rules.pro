# Keep Room entities, DAOs, database, and enums
-keep class com.recall.reminders.data.** { *; }
-keep class com.recall.reminders.domain.** { *; }
-keep class * extends androidx.room.RoomDatabase { *; }
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Keep BroadcastReceivers and Application entry points
-keep class com.recall.reminders.RecallApp { *; }
-keep class com.recall.reminders.MainActivity { *; }
-keep class com.recall.reminders.notifications.** { *; }

# Keep Kotlin metadata & coroutines safe
-dontwarn kotlin.**
-dontwarn kotlinx.coroutines.**
-dontwarn androidx.room.**
