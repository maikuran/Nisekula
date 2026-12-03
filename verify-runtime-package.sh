#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
JAR='build/libs/HachiCraft-Java-Edition-all.jar'
if [[ ! -f "$JAR" ]]; then
  echo "Missing $JAR. Run: gradle clean fatJar" >&2
  exit 1
fi
for entry in org/joml/Vector3fc.class org/lwjgl/glfw/GLFW.class org/lwjgl/stb/STBImage.class assets/hachicraft/textures/blocks/atlas.png assets/hachicraft/textures/items/atlas.png assets/hachicraft/shaders/world.vert; do
  if ! jar tf "$JAR" | grep -Fxq "$entry"; then
    echo "Missing packaged runtime entry: $entry" >&2
    exit 1
  fi
done
echo 'Self-contained runtime JAR contains JOML, LWJGL, and all required assets.'
