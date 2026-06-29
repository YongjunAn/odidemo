# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
-keepattributes SourceFile, LineNumberTable, Signature, *Annotation*, InnerClasses, EnclosingMethod, MethodParameters, Exceptions

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile
# 로그
-verbose

-optimizationpasses 5
-dontusemixedcaseclassnames
-dontshrink

## wallet
-keep class com.raonsecure.odi.wallet.** { *; }
-keep interface com.raonsecure.odi.wallet.** { *; }

## guava
-keep class com.google.guava.** { *; }
-keep interface com.google.guava.** { *; }

## Google
#noinspection ShrinkerUnresolvedReference
-keepclasseswithmembernames class com.google.android.gms.ads.identifier.AdvertisingIdClient { *; }
-keepclasseswithmembernames class com.google.android.gms.common.GooglePlayServicesUtil { *; }

## Library
-keep class android.support.** { *; }
-keep interface android.support.** { *; }

-keep class androidx.lifecycle.** { *; }
-keep class * extends androidx.lifecycle.** { *; }

# Gson
-dontnote sun.misc.Unsafe
-dontnote com.google.gson.internal.UnsafeAllocator
-keep class sun.misc.Unsafe
-keep class com.google.gson.examples.android.model.**
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer

## spongycastle
-keep class org.spongycastle.** { *; }

## serialized/deserialized in app
-keep class com.raonsecure.odi.models.** { *; }

## message
-keep class com.raonsecure.odi.sdk.message.** { *; }
-keep interface com.raonsecure.odi.sdk.message.** { *; }

-dontwarn java.beans.ConstructorProperties
-dontwarn java.beans.Transient
-dontwarn java.lang.reflect.AnnotatedType
-dontwarn javax.lang.model.element.Modifier
-dontwarn javax.naming.Binding
-dontwarn javax.naming.NamingEnumeration
-dontwarn javax.naming.NamingException
-dontwarn javax.naming.directory.Attribute
-dontwarn javax.naming.directory.Attributes
-dontwarn javax.naming.directory.DirContext
-dontwarn javax.naming.directory.InitialDirContext
-dontwarn javax.naming.directory.SearchControls
-dontwarn javax.naming.directory.SearchResult