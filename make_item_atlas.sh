#!/usr/bin/env bash
set -euo pipefail
D=src/main/resources/assets/hachicraft/textures/items
mapfile -t files < <(find "$D" -maxdepth 1 -type f -name '*.png' ! -name 'atlas.png' ! -name 'atlas-*.png' | sort)
: > "$D/atlas-index.txt"
args=()
for i in "${!files[@]}"; do name=$(basename "${files[$i]}" .png); printf '%s %d\n' "$name" "$i" >> "$D/atlas-index.txt"; args+=("${files[$i]}"); done
montage "${args[@]}" -tile 10x12 -geometry 16x16+0+0 -background '#00000000' "$D/atlas.png"
