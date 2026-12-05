# ROADGUARD ProGuard rules
-keep class com.roytech.roadguard.** { *; }
-keepattributes *Annotation*
-keepattributes SourceFile,LineNumberTable

# VPN service must not be renamed
-keep class * extends android.net.VpnService { *; }
-keep class * extends android.app.Service { *; }