# Preserve line numbers for stack traces if needed
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Keep org.json classes used by GitHubUpdateManager
-keep class org.json.** { *; }

# Keep FileProvider for in-app APK install
-keep class androidx.core.content.FileProvider { *; }

# Keep update models
-keep class com.quienesmasprobable.app.update.** { *; }
