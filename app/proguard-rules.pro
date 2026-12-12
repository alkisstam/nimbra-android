# The engine's bindings call into libnimbra_ffi.so through JNA, which finds its classes,
# callbacks and structures by reflection: keep them as they are.
-keep class com.sun.jna.** { *; }
-keep class * implements com.sun.jna.** { *; }
-keep class com.riangle.nimbra.core.** { *; }
-dontwarn java.awt.**
