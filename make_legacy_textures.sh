#!/usr/bin/env bash
set -euo pipefail
D=src/main/resources/assets/hachicraft/textures/blocks
mkdir -p "$D"
# Hand-authored 16x16 pixel patterns; each texture uses a restrained material palette.
base(){ convert -size 16x16 "xc:$2" "$D/$1.png"; }
noise(){ local n=$1 c=$2 d=$3 m=$4 l=$5; base "$n" "$c"; for i in $(seq 1 62); do x=$(((i*7+${#n}*3)%16)); y=$(((i*11+${#n}*5)%16)); col=$d; if ((i%7==0)); then col=$m; fi; if ((i%19==0)); then col=$l; fi; convert "$D/$n.png" -fill "$col" -draw "point $x,$y" "$D/$n.png"; done; }
# Sandstone: layered sediment bands and chipped corners.
noise sandstone '#d8c38a' '#c1aa70' '#e5d39e' '#f0dfad'
convert "$D/sandstone.png" -fill '#a88f5e' -draw 'line 0,5 15,5 line 0,11 15,11' -fill '#ead9a5' -draw 'line 1,2 6,2 line 9,8 14,8 line 3,14 10,14' "$D/sandstone.png"
noise lapis_ore '#777975' '#5e625f' '#858983' '#a2a49a'
convert "$D/lapis_ore.png" -fill '#173f9b' -draw 'polygon 2,3 5,2 7,5 5,8 2,7 polygon 10,9 13,8 14,12 11,14 9,12' -fill '#4d83e8' -draw 'point 3,3 point 11,10 point 12,12' "$D/lapis_ore.png"
noise lapis_block '#244caa' '#18357f' '#3263c2' '#5688df'
convert "$D/lapis_block.png" -fill '#17377f' -draw 'rectangle 0,0 15,1 rectangle 0,14 15,15 rectangle 0,0 1,15 rectangle 14,0 15,15' -fill '#4d7bd0' -draw 'line 3,3 11,3 line 3,4 3,11 line 4,12 12,12 line 12,5 12,11' "$D/lapis_block.png"
noise redstone_ore '#777975' '#5e625f' '#858983' '#a2a49a'
convert "$D/redstone_ore.png" -fill '#6d1717' -draw 'polygon 2,3 5,2 7,5 5,8 2,7 polygon 10,9 13,8 14,12 11,14 9,12' -fill '#e04432' -draw 'point 3,3 point 11,10 point 12,12' "$D/redstone_ore.png"
noise obsidian '#25253a' '#171725' '#33334d' '#4b4968'
convert "$D/obsidian.png" -fill '#55516f' -draw 'line 2,1 5,1 line 5,1 6,3 line 10,7 13,7 line 13,7 14,9' -fill '#191a2c' -draw 'rectangle 3,8 7,10 rectangle 10,12 13,14' "$D/obsidian.png"
noise netherrack '#713d3a' '#542c2c' '#8d4940' '#a65a4a'
convert "$D/netherrack.png" -fill '#3d282b' -draw 'line 1,4 5,6 line 5,6 7,5 line 9,12 14,9' -fill '#b36a50' -draw 'point 3,3 point 11,5 point 7,13 point 13,14' "$D/netherrack.png"
noise soul_sand '#594235' '#392c27' '#70503b' '#8b6548'
convert "$D/soul_sand.png" -fill '#342c29' -draw 'ellipse 3,6 6,8 0,360 ellipse 10,11 13,13 0,360' -fill '#a17a55' -draw 'point 2,2 point 8,4 point 13,3 point 6,14' "$D/soul_sand.png"
noise glowstone '#c49a4e' '#99703b' '#dfb96c' '#f4d88e'
convert "$D/glowstone.png" -fill '#8c6336' -draw 'line 3,0 3,4 line 3,4 6,6 line 10,8 13,8 line 8,11 8,15' -fill '#fff0ad' -draw 'point 5,2 point 11,4 point 4,10 point 13,13' "$D/glowstone.png"
noise ice '#b7d6e4' '#8fb9d0' '#cce7ee' '#f0fbfa'
convert "$D/ice.png" -fill '#79a9c5' -draw 'line 2,1 5,4 line 5,4 4,7 line 10,8 13,11' -fill '#f3ffff' -draw 'line 1,11 3,13 line 9,2 12,2' "$D/ice.png"
noise clay '#9c9c9b' '#7e8587' '#b0acab' '#c4bfba'
convert "$D/clay.png" -fill '#737d80' -draw 'line 0,6 4,6 line 4,6 5,9 line 10,2 14,2' -fill '#d1c9bd' -draw 'point 7,4 point 12,12 point 3,14' "$D/clay.png"
noise mossy_cobblestone '#77796e' '#555c50' '#89917b' '#a5a88a'
convert "$D/mossy_cobblestone.png" -fill '#49613a' -draw 'rectangle 2,2 5,4 rectangle 10,9 13,11 rectangle 5,13 7,14' -fill '#b0aa8d' -draw 'line 7,1 10,1 line 1,8 3,8' "$D/mossy_cobblestone.png"
noise stone_bricks '#858681' '#666b67' '#999b91' '#b4b2a5'
convert "$D/stone_bricks.png" -fill '#555a56' -draw 'line 0,5 15,5 line 0,11 15,11 line 7,0 7,5 line 3,6 3,11 line 12,12 12,15' -fill '#b7b4a7' -draw 'line 1,2 5,2 line 9,8 14,8' "$D/stone_bricks.png"
noise pumpkin '#d66c20' '#a94b18' '#e9862b' '#f4ad43'
convert "$D/pumpkin.png" -fill '#783b19' -draw 'line 2,0 2,15 line 7,0 7,15 line 12,0 12,15' -fill '#e99a32' -draw 'line 3,2 5,2 line 8,9 10,9' "$D/pumpkin.png"
noise melon '#4d813b' '#315d30' '#6a9844' '#8eb454'
convert "$D/melon.png" -fill '#c7a85a' -draw 'line 0,3 15,3 line 0,9 15,9 line 0,14 15,14' -fill '#d8c176' -draw 'point 3,4 point 11,10 point 7,14' "$D/melon.png"
noise cactus '#397044' '#285638' '#4d8750' '#73a45d'
convert "$D/cactus.png" -fill '#1f4b35' -draw 'line 3,0 3,15 line 11,0 11,15' -fill '#8db56c' -draw 'point 4,2 point 12,6 point 4,12' "$D/cactus.png"
noise bookshelf '#9a7045' '#704a2e' '#b18451' '#c69a62'
convert "$D/bookshelf.png" -fill '#68452e' -draw 'line 0,5 15,5 line 0,10 15,10' -fill '#8d342e' -draw 'rectangle 2,1 4,4 rectangle 9,1 11,4' -fill '#315c86' -draw 'rectangle 6,1 8,4 rectangle 12,6 14,9' -fill '#d1ae57' -draw 'rectangle 2,6 4,9 rectangle 6,11 8,14' "$D/bookshelf.png"
noise tnt '#c7c4b7' '#aaa99f' '#ddd7c6' '#f0e8d5'
convert "$D/tnt.png" -fill '#b8322c' -draw 'rectangle 0,4 15,11' -fill '#f0e9d7' -draw 'rectangle 2,6 13,9' -fill '#9d2824' -draw 'line 1,3 14,3 line 1,12 14,12' "$D/tnt.png"
noise snow_block '#e8eeee' '#c6d3d7' '#f0f4f1' '#ffffff'
convert "$D/snow_block.png" -fill '#b9cbd1' -draw 'line 0,7 5,7 line 10,12 15,12' -fill '#ffffff' -draw 'point 3,3 point 12,4 point 8,14' "$D/snow_block.png"
noise farmland '#76543b' '#4d382b' '#8c6746' '#a17b52'
convert "$D/farmland.png" -fill '#392e27' -draw 'line 0,3 15,3 line 0,8 15,8 line 0,13 15,13' -fill '#98734d' -draw 'line 2,1 5,1 line 9,10 12,10' "$D/farmland.png"
convert -size 16x16 xc:"#a77b4d" -fill "#68452e" -draw "rectangle 0,0 15,2 rectangle 0,13 15,15 rectangle 0,0 2,15 rectangle 13,0 15,15" -fill "#c2935b" -draw "rectangle 3,3 12,12" -fill "#765033" -draw "rectangle 4,4 11,11" -fill "#d2a36a" -draw "point 3,3 point 12,3 point 3,12 point 12,12" "$D/crafting_table_top.png"
convert -size 16x16 xc:"#a77b4d" -fill "#765034" -draw "line 0,3 15,3 line 0,10 15,10" -fill "#c3935d" -draw "line 1,1 6,1 line 9,7 14,7 line 2,13 8,13" -fill "#68452e" -draw "rectangle 2,4 13,9" -fill "#b98a54" -draw "line 3,5 12,5 line 3,8 12,8" -fill "#8e3028" -draw "rectangle 6,5 9,7" "$D/crafting_table_side.png"
# Preserve existing first 20 atlas slots; append 16 new classic materials.
files=(grass_top grass_side dirt stone bedrock sand gravel oak_log_side oak_log_top oak_planks leaves coal_ore iron_ore gold_ore diamond_ore cobblestone bricks glass snow water sandstone lapis_ore lapis_block redstone_ore obsidian netherrack soul_sand glowstone ice clay mossy_cobblestone stone_bricks pumpkin melon cactus bookshelf tnt snow_block farmland crafting_table_side crafting_table_top)
: > "$D/atlas-index.txt"
for i in "${!files[@]}"; do printf '%s %d\n' "${files[$i]}" "$i" >> "$D/atlas-index.txt"; done
args=(); for n in "${files[@]}"; do args+=("$D/$n.png"); done
montage "${args[@]}" -tile 8x6 -geometry 16x16+0+0 -background '#000000' "$D/atlas.png"
