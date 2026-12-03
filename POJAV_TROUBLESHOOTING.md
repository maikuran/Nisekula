# Launcher and dependency troubleshooting

## `NoClassDefFoundError: org/joml/Vector3fc`

This means the plain application JAR was launched without its JOML runtime dependency. Do not run the thin `*-plain.jar` or the ordinary `jar` task output by itself. Build and use the self-contained artifact:

```bash
gradle clean fatJar
java -jar build/libs/HachiCraft-Java-Edition-all.jar
```

The `fatJar` Gradle task embeds JOML, LWJGL Java classes, runtime native resources selected for the build host, and the game's assets. It also makes shader and texture loading work from inside the JAR through the classpath fallback in `AssetIO`.

## PojavLauncher / Android

HachiCraft is a standalone GLFW/OpenGL desktop application, not a Minecraft mod. Do not install it through Pojav's Mod Installer or place its JAR in `.minecraft/mods`.

The fat JAR fixes the missing JOML class for supported desktop builds. It does **not** make desktop LWJGL/GLFW native binaries compatible with Android. Pojav/Android support requires an Android-compatible window/input/OpenGL backend and matching native libraries; it must not be claimed as supported until built and tested on an Android device. The `.java.policy` missing-file warning in some launchers is separate from the JOML class-loading error.

If the JOML error persists after launching `HachiCraft-Java-Edition-all.jar`, verify that the launcher is opening that exact file and not an older thin JAR. For any subsequent native/window error, attach the complete `latestlog.txt` from the same attempt.
