# Preserve ViewModel constructors invoked via reflection by ViewModelProvider
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}
-keepclassmembers class * extends androidx.lifecycle.AndroidViewModel {
    <init>(...);
}

# Preserve Activity entry points
-keep public class com.holiday.travel.MainActivity { *; }

# Keep library compatibility clean under R8 full mode
-dontwarn dev.chrisbanes.haze.**
-dontwarn com.google.zxing.**
-dontwarn org.bouncycastle.**
