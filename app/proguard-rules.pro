# Keep kotlinx-serialization models used by the AI brain
-keepclassmembers class com.example.ai.** {
    *** Companion;
}
-keepclasseswithmembers class com.example.ai.** {
    kotlinx.serialization.KSerializer serializer(...);
}
# Keep SceneView / Filament natives
-keep class io.github.sceneview.** { *; }
-keep class com.google.android.filament.** { *; }
