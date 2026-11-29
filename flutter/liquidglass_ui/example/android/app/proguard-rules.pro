# Flutter Engine & Android Embedding rules for R8 obfuscation and shrinking
-keep class io.flutter.app.** { *; }
-keep class io.flutter.plugin.** { *; }
-keep class io.flutter.util.** { *; }
-keep class io.flutter.view.** { *; }
-keep class io.flutter.** { *; }
-keep class io.flutter.plugins.** { *; }
-dontwarn io.flutter.embedding.**
-dontwarn androidx.window.**

# Keep the application entry activity
-keep class dev.liquidglass.liquidglass_ui_example.MainActivity { *; }
