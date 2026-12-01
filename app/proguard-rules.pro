# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in C:\Users\Frederik\AppData\Local\Android\sdk/tools/proguard/proguard-android.txt
# You can edit the include path and order by changing the proguardFiles
# directive in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# Add any project specific keep options here:

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Keep original class, method, and field names for readable crash logs
-dontobfuscate

# Keep file names and line numbers in stack traces
-keepattributes SourceFile,LineNumberTable

# Keep EdgeToEdge.enable() visible for Google Play Console edge-to-edge static analysis
-keep class androidx.activity.EdgeToEdge { public static *** enable*(...); }
-keepnames class androidx.activity.ComponentActivity
-keepnames class androidx.activity.SystemBarStyle
