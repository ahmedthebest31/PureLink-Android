# --- App Services (Keep Android System Entry Points) ---
-keep class com.ahmedsamy.purelink.ClipboardService { *; }
-keep class com.ahmedsamy.purelink.PureLinkTileService { *; }
-keep class com.ahmedsamy.purelink.workers.UpdateRulesWorker { <init>(...); }

# --- Preserve crash report info (Keep lines for readable stack traces) ---
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# --- Strip logging in release ---
# -dontoptimize used to sit here. It switched off the optimization pass that
# -assumenosideeffects depends on, so the Log calls below were never removed and the
# release build shipped unoptimized. Keep optimization on for release builds.
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
}