#!/usr/bin/env bash
set -euo pipefail
D="src/main/resources/assets/hachicraft/textures/blocks"
mkdir -p "$D"
noise(){ local name="$1" base="$2" dark="$3" mid="$4" light="$5"; local -a a=(); for i in $(seq 1 54); do local x=$(((i*7+${#name}*3)%16)) y=$(((i*11+${#name}*5)%16)) c="$dark"; ((i%5==0))&&c="$mid"; ((i%13==0))&&c="$light"; a+=(-fill "$c" -draw "point $x,$y"); done; convert -size 16x16 "xc:$base" "${a[@]}" "$D/$name.png"; }
overlay(){ local name="$1"; shift; convert "$D/$name.png" "$@" "$D/$name.png"; }
noise grass_top '#648f3f' '#527b35' '#719d43' '#88b653'
overlay grass_top -fill '#416b30' -draw 'rectangle 1,2 2,3 rectangle 11,8 12,9 rectangle 5,12 6,13' -fill '#7ca94a' -draw 'rectangle 3,6 4,7 rectangle 13,2 14,3 rectangle 8,1 9,2' 
noise dirt '#76513a' '#60402f' '#80583d' '#956b4a'
overlay dirt -fill '#553a2d' -draw 'rectangle 2,3 3,3 rectangle 10,11 11,11 rectangle 5,14 6,14' -fill '#a07854' -draw 'rectangle 7,2 8,2 rectangle 13,6 14,6 rectangle 1,10 2,10'
noise stone '#858582' '#686b68' '#777a77' '#a2a19a'
overlay stone -fill '#666965' -draw 'line 2,3 4,3 line 4,3 4,5 line 10,10 12,10 line 12,10 12,12' -fill '#aaa9a2' -draw 'line 5,7 7,7 line 7,7 7,8 line 12,3 14,3'
noise bedrock '#343638' '#202326' '#414446' '#55585a'
overlay bedrock -fill '#181b1d' -draw 'rectangle 2,2 4,3 rectangle 10,9 12,10 rectangle 5,13 7,14' -fill '#5a5c5d' -draw 'point 7,3 point 13,5 point 2,11'
noise sand '#d9c58a' '#c7b276' '#dfca91' '#ead69b'
overlay sand -fill '#bca66f' -draw 'line 1,4 4,4 line 9,12 13,12' -fill '#f0dfa9' -draw 'line 5,7 8,7 line 11,2 14,2'
noise gravel '#88847b' '#686760' '#9b968b' '#b1aa9d'
overlay gravel -fill '#696b68' -draw 'rectangle 2,2 4,4 rectangle 10,8 12,10 rectangle 5,12 7,14' -fill '#aaa69a' -draw 'rectangle 5,1 6,2 rectangle 13,3 14,4 rectangle 1,9 2,10'
noise oak_planks '#a77b4d' '#8b613c' '#b18453' '#c3935d'
overlay oak_planks -fill '#765034' -draw 'line 0,4 15,4 line 0,10 15,10' -fill '#c99a61' -draw 'line 1,1 6,1 line 8,7 13,7 line 3,13 10,13' -fill '#704a30' -draw 'point 3,4 point 12,10'
noise leaves '#426b35' '#31572b' '#527a3b' '#6c9147'
overlay leaves -fill '#294b27' -draw 'rectangle 2,2 4,3 rectangle 10,8 12,9 rectangle 5,12 7,13' -fill '#79a34d' -draw 'rectangle 6,1 7,2 rectangle 13,4 14,5 rectangle 1,9 2,10'
noise coal_ore '#858582' '#686b68' '#777a77' '#a2a19a'
overlay coal_ore -fill '#242729' -draw 'rectangle 2,3 4,4 rectangle 3,5 4,5 rectangle 10,10 12,11 rectangle 11,12 12,12' -fill '#3d4143' -draw 'point 1,4 point 9,9 point 13,12'
noise iron_ore '#858582' '#686b68' '#777a77' '#a2a19a'
overlay iron_ore -fill '#b18b70' -draw 'rectangle 2,3 3,4 rectangle 4,4 4,5 rectangle 10,10 12,10 rectangle 11,11 12,12' -fill '#d4b49a' -draw 'point 3,3 point 11,10 point 12,12'
noise gold_ore '#858582' '#686b68' '#777a77' '#a2a19a'
overlay gold_ore -fill '#d7ae35' -draw 'rectangle 2,3 4,4 rectangle 3,5 4,5 rectangle 10,10 12,11 rectangle 11,12 12,12' -fill '#f5d45b' -draw 'point 3,3 point 11,10 point 12,12'
noise diamond_ore '#858582' '#686b68' '#777a77' '#a2a19a'
overlay diamond_ore -fill '#42b9b3' -draw 'rectangle 2,3 4,4 rectangle 3,5 4,5 rectangle 10,10 12,11 rectangle 11,12 12,12' -fill '#8be2d6' -draw 'point 3,3 point 11,10 point 12,12'
noise cobblestone '#777875' '#565956' '#858780' '#a2a198'
overlay cobblestone -fill '#555955' -draw 'line 0,5 5,5 line 5,5 5,10 line 8,0 8,4 line 10,10 15,10' -fill '#a5a49b' -draw 'line 1,2 4,2 line 10,7 14,7'
noise bricks '#985b4b' '#774338' '#a96855' '#bd8069'
overlay bricks -fill '#5e4037' -draw 'line 0,5 15,5 line 0,11 15,11 line 7,0 7,5 line 3,6 3,11 line 11,12 11,15' -fill '#c3846d' -draw 'line 1,2 5,2 line 9,8 14,8'
noise glass '#a7c9cb' '#7ca7ac' '#b5d9d7' '#e0f1eb'
overlay glass -fill '#dff4ef' -draw 'line 2,1 2,5 line 3,1 3,3 line 11,9 11,13' -fill '#79aeb4' -draw 'line 0,15 15,15 line 15,0 15,15'
noise snow '#e5e9e8' '#cbd5d6' '#dbe4e3' '#f7f8f5'
overlay snow -fill '#b9cbd0' -draw 'line 1,10 4,10 line 4,10 4,12 line 10,3 13,3' -fill '#ffffff' -draw 'point 3,2 point 12,7 point 7,14'
noise water '#397eb0' '#28648f' '#478db7' '#65a9cb'
overlay water -fill '#24618d' -draw 'line 0,4 4,4 line 9,10 15,10' -fill '#72b5d0' -draw 'line 5,2 9,2 line 1,12 5,12'
# Grass side is a dirt face with an irregular green turf cap and hanging grass pixels.
cp "$D/dirt.png" "$D/grass_side.png"
for x in $(seq 0 15); do h=$((2 + (x*7 + x*x) % 3)); convert "$D/grass_side.png" -fill '#648f3f' -draw "line $x,0 $x,$((h-1))" "$D/grass_side.png"; done
for i in 1 3 5 8 11 13 15; do convert "$D/grass_side.png" -fill '#7ca94a' -draw "point $i,0" "$D/grass_side.png"; done
# Oak log side: dark bark grooves and lighter vertical grain.
noise oak_log_side '#8c623b' '#68462d' '#9d7045' '#ad8050'
overlay oak_log_side -fill '#68462d' -draw 'line 2,0 2,15 line 7,0 7,15 line 13,0 13,15' -fill '#bd905b' -draw 'line 4,1 4,5 line 10,8 10,14'
# Oak log end: concentric pixel-square rings around a darker heart.
noise oak_log_top '#b68b59' '#8d6844' '#c29a65' '#d0a873'
overlay oak_log_top -fill none -stroke '#8d6844' -draw 'rectangle 2,2 13,13 rectangle 4,4 11,11 rectangle 6,6 9,9' -fill '#765638' -stroke none -draw 'rectangle 7,7 8,8' -fill '#d9b17a' -draw 'point 3,3 point 12,12'
# Rebuild a stable atlas; tile order is shared with World.java.
files=(grass_top grass_side dirt stone bedrock sand gravel oak_log_side oak_log_top oak_planks leaves coal_ore iron_ore gold_ore diamond_ore cobblestone bricks glass snow water)
for i in "${!files[@]}"; do printf '%s %d\n' "${files[$i]}" "$i"; done > "$D/atlas-index.txt"
inputs=(); for name in "${files[@]}"; do inputs+=("$D/$name.png"); done
montage "${inputs[@]}" -tile 5x4 -geometry 16x16+0+0 -background '#000000' "$D/atlas.png"
