#!/usr/bin/env bash
# Rebuilds the complete 41-tile block atlas as hand-authored, shaded 16x16 pixel art.
# Requires ImageMagick. Run from the project root. No Python is used.
set -euo pipefail
D='src/main/resources/assets/hachicraft/textures/blocks'
mkdir -p "$D"

# Deterministic, restrained pixel grain. Each tile gets material-specific marks below.
texture() {
  local name="$1" base="$2" dark="$3" mid="$4" light="$5" pattern="$6"
  local draw='' i x y c
  for i in $(seq 1 42); do
    x=$(((i*7 + ${#name}*3 + i*i)%16)); y=$(((i*11 + ${#name}*5 + i*3)%16))
    case $((i%9)) in
      0|1) c="$dark";; 2|3|4) c="$mid";; 5) c="$light";; *) continue;;
    esac
    draw+=" point $x,$y"
  done
  convert -size 16x16 "xc:$base" -fill "$dark" -draw "$draw" "$D/$name.png"
  case "$pattern" in
    grass_top)
      convert "$D/$name.png" -fill '#285b27' -draw 'rectangle 0,0 15,1 rectangle 1,4 3,5 rectangle 11,10 13,11' -fill '#74ad42' -draw 'point 3,2 point 8,3 point 13,5 point 5,8 point 10,13 point 2,12' "$D/$name.png";;
    grass_side)
      convert "$D/$name.png" -fill '#4f7930' -draw 'rectangle 0,0 15,2 rectangle 0,3 4,3 rectangle 10,3 15,3' -fill '#754d32' -draw 'rectangle 2,5 5,7 rectangle 10,9 12,12 rectangle 6,13 8,15' -fill '#9a7549' -draw 'point 1,9 point 7,5 point 13,7 point 4,12' "$D/$name.png";;
    stone|bedrock|cobblestone|gravel|clay|stone_bricks|mossy_cobblestone)
      convert "$D/$name.png" -fill "$dark" -draw 'line 1,4 4,3 line 4,3 5,5 line 10,1 12,2 line 8,10 11,9 line 3,13 5,12' -fill "$light" -draw 'point 2,2 point 7,6 point 13,4 point 5,9 point 12,13' "$D/$name.png";;
    ore)
      convert "$D/$name.png" -fill "$dark" -draw 'polygon 1,3 4,2 6,4 5,7 2,7 polygon 9,9 12,8 14,11 12,14 9,13' -fill "$light" -draw 'point 3,3 point 4,5 point 11,10 point 12,12' "$D/$name.png";;
    log_side)
      convert "$D/$name.png" -fill "$dark" -draw 'rectangle 1,0 2,15 rectangle 7,0 8,15 rectangle 13,0 14,15' -fill "$light" -draw 'line 4,0 4,15 line 10,0 10,15' -fill '#e0bd7c' -draw 'point 5,3 point 11,11' "$D/$name.png";;
    log_top)
      convert "$D/$name.png" -fill "$dark" -draw 'circle 8,8 14,8' -fill "$mid" -draw 'circle 8,8 11,8' -fill "$light" -draw 'circle 8,8 8,8' -fill "$dark" -draw 'point 3,4 point 12,12' "$D/$name.png";;
    planks)
      convert "$D/$name.png" -fill "$dark" -draw 'line 0,5 15,5 line 0,11 15,11 line 4,0 4,4 line 12,6 12,10 line 7,12 7,15' -fill "$light" -draw 'line 1,2 3,2 line 7,8 10,8 line 9,14 13,14' "$D/$name.png";;
    leaves)
      convert "$D/$name.png" -fill "$dark" -draw 'point 1,2 point 4,1 point 8,3 point 13,2 point 2,8 point 6,7 point 11,8 point 14,12 point 5,14' -fill "$light" -draw 'point 3,4 point 9,5 point 12,10 point 6,12' "$D/$name.png";;
    brick)
      convert "$D/$name.png" -fill "$dark" -draw 'line 0,5 15,5 line 0,11 15,11 line 7,0 7,5 line 3,6 3,11 line 12,12 12,15' -fill "$light" -draw 'line 1,2 5,2 line 9,8 14,8' "$D/$name.png";;
    sand)
      convert "$D/$name.png" -fill "$dark" -draw 'point 2,3 point 8,2 point 12,5 point 4,8 point 14,11 point 7,14' -fill "$light" -draw 'point 5,4 point 10,9 point 2,12' "$D/$name.png";;
    glass)
      convert -size 16x16 xc:'#9cc9d5' -fill '#d9f3ef' -draw 'line 1,1 1,14 line 2,1 2,14 line 1,1 14,1 line 1,2 14,2' -fill '#6f9eae' -draw 'line 14,3 14,14 line 3,14 14,14' "$D/$name.png";;
    snow)
      convert "$D/$name.png" -fill '#ffffff' -draw 'rectangle 0,0 15,3' -fill '#d8e6e8' -draw 'point 2,7 point 11,5 point 6,12 point 14,14' "$D/$name.png";;
    water)
      convert -size 16x16 xc:'#397eae' -fill '#63a8cc' -draw 'line 0,3 4,3 line 6,3 12,3 line 2,8 8,8 line 11,8 15,8 line 0,13 5,13 line 8,13 14,13' -fill '#a4d5df' -draw 'point 3,2 point 9,7 point 12,12' "$D/$name.png";;
    ore_lapis)
      convert "$D/$name.png" -fill '#163a8b' -draw 'polygon 2,3 5,2 7,5 5,8 2,7 polygon 10,9 13,8 14,12 11,14 9,12' -fill '#73a5ff' -draw 'point 3,3 point 11,10 point 12,12' "$D/$name.png";;
    ore_red)
      convert "$D/$name.png" -fill '#651c20' -draw 'polygon 2,3 5,2 7,5 5,8 2,7 polygon 10,9 13,8 14,12 11,14 9,12' -fill '#ff6740' -draw 'point 3,3 point 11,10 point 12,12' "$D/$name.png";;
    ore_coal)
      convert "$D/$name.png" -fill '#252729' -draw 'polygon 2,3 5,2 7,5 5,8 2,7 polygon 10,9 13,8 14,12 11,14 9,12' -fill '#656a6a' -draw 'point 3,3 point 11,10' "$D/$name.png";;
    ore_iron)
      convert "$D/$name.png" -fill '#a77d63' -draw 'polygon 2,3 5,2 7,5 5,8 2,7 polygon 10,9 13,8 14,12 11,14 9,12' -fill '#e4b69a' -draw 'point 3,3 point 11,10' "$D/$name.png";;
    ore_gold)
      convert "$D/$name.png" -fill '#a97824' -draw 'polygon 2,3 5,2 7,5 5,8 2,7 polygon 10,9 13,8 14,12 11,14 9,12' -fill '#ffe16a' -draw 'point 3,3 point 11,10' "$D/$name.png";;
    ore_diamond)
      convert "$D/$name.png" -fill '#267d83' -draw 'polygon 2,3 5,2 7,5 5,8 2,7 polygon 10,9 13,8 14,12 11,14 9,12' -fill '#a8fff1' -draw 'point 3,3 point 11,10 point 12,12' "$D/$name.png";;
    sandstone)
      convert "$D/$name.png" -fill '#a88f5e' -draw 'line 0,5 15,5 line 0,11 15,11' -fill '#f0dfad' -draw 'line 2,2 6,2 line 9,8 14,8 line 3,14 10,14' "$D/$name.png";;
    obsidian)
      convert "$D/$name.png" -fill '#111323' -draw 'line 2,1 5,1 line 5,1 6,3 line 10,7 13,7 line 13,7 14,9' -fill '#6a638d' -draw 'point 4,2 point 11,8 point 7,13' "$D/$name.png";;
    netherrack)
      convert "$D/$name.png" -fill '#3d282b' -draw 'line 1,4 5,6 line 5,6 7,5 line 9,12 14,9' -fill '#d16a4b' -draw 'point 3,3 point 11,5 point 7,13 point 13,14' "$D/$name.png";;
    soul_sand)
      convert "$D/$name.png" -fill '#342c29' -draw 'ellipse 3,6 6,8 0,360 ellipse 10,11 13,13 0,360' -fill '#a17a55' -draw 'point 2,2 point 8,4 point 13,3 point 6,14' "$D/$name.png";;
    glowstone)
      convert "$D/$name.png" -fill '#8c6336' -draw 'line 3,0 3,4 line 3,4 6,6 line 10,8 13,8 line 8,11 8,15' -fill '#fff2b0' -draw 'point 5,2 point 11,4 point 4,10 point 13,13' "$D/$name.png";;
    ice)
      convert "$D/$name.png" -fill '#79a9c5' -draw 'line 2,1 5,4 line 5,4 4,7 line 10,8 13,11' -fill '#f3ffff' -draw 'line 1,11 3,13 line 9,2 12,2' "$D/$name.png";;
    moss)
      convert "$D/$name.png" -fill '#49613a' -draw 'rectangle 2,2 5,4 rectangle 10,9 13,11 rectangle 5,13 7,14' -fill '#c0bd9e' -draw 'line 7,1 10,1 line 1,8 3,8' "$D/$name.png";;
    pumpkin)
      convert "$D/$name.png" -fill '#783b19' -draw 'line 2,0 2,15 line 7,0 7,15 line 12,0 12,15' -fill '#f4ad43' -draw 'line 3,2 5,2 line 8,9 10,9' "$D/$name.png";;
    melon)
      convert "$D/$name.png" -fill '#c7a85a' -draw 'line 0,3 15,3 line 0,9 15,9 line 0,14 15,14' -fill '#e0cf83' -draw 'point 3,4 point 11,10 point 7,14' "$D/$name.png";;
    cactus)
      convert "$D/$name.png" -fill '#1f4b35' -draw 'line 3,0 3,15 line 11,0 11,15' -fill '#a4c778' -draw 'point 4,2 point 12,6 point 4,12' "$D/$name.png";;
    bookshelf)
      convert "$D/$name.png" -fill '#68452e' -draw 'line 0,5 15,5 line 0,10 15,10' -fill '#8d342e' -draw 'rectangle 2,1 4,4 rectangle 9,1 11,4' -fill '#315c86' -draw 'rectangle 6,1 8,4 rectangle 12,6 14,9' -fill '#d1ae57' -draw 'rectangle 2,6 4,9 rectangle 6,11 8,14' "$D/$name.png";;
    tnt)
      convert "$D/$name.png" -fill '#9d2824' -draw 'rectangle 0,3 15,12' -fill '#f0e9d7' -draw 'rectangle 2,5 13,10' -fill '#33302b' -draw 'rectangle 4,6 5,9 rectangle 8,6 9,9 rectangle 11,6 12,9' "$D/$name.png";;
    farmland)
      convert "$D/$name.png" -fill '#392e27' -draw 'line 0,3 15,3 line 0,8 15,8 line 0,13 15,13' -fill '#b28a58' -draw 'line 2,1 5,1 line 9,10 12,10' "$D/$name.png";;
    craft_top)
      convert -size 16x16 xc:'#a77b4d' -fill '#68452e' -draw 'rectangle 0,0 15,2 rectangle 0,13 15,15 rectangle 0,0 2,15 rectangle 13,0 15,15' -fill '#c2935b' -draw 'rectangle 3,3 12,12' -fill '#765033' -draw 'rectangle 4,4 11,11' -fill '#d2a36a' -draw 'point 3,3 point 12,3 point 3,12 point 12,12' "$D/$name.png";;
    craft_side)
      convert -size 16x16 xc:'#a77b4d' -fill '#765034' -draw 'line 0,3 15,3 line 0,10 15,10' -fill '#c3935d' -draw 'line 1,1 6,1 line 9,7 14,7 line 2,13 8,13' -fill '#68452e' -draw 'rectangle 2,4 13,9' -fill '#b98a54' -draw 'line 3,5 12,5 line 3,8 12,8' -fill '#8e3028' -draw 'rectangle 6,5 9,7' "$D/$name.png";;
    *) :;;
  esac
}

texture grass_top '#4f8b35' '#315f2a' '#5e9b3d' '#8fbd55' grass_top
texture grass_side '#795336' '#503725' '#926443' '#b18255' grass_side
texture dirt '#795336' '#503725' '#926443' '#b18255' sand
texture stone '#777b78' '#535b59' '#92958e' '#b7b7a9' stone
texture bedrock '#363936' '#171b1b' '#505653' '#72766e' stone
texture sand '#d8c38a' '#aa915e' '#e5d39e' '#f3e4b7' sand
texture gravel '#88877c' '#5d615d' '#aaa394' '#c3bba8' stone
texture oak_log_side '#8d653b' '#533a26' '#a77b4a' '#c79a60' log_side
texture oak_log_top '#bd9561' '#65462b' '#d0a975' '#e3c18c' log_top
texture oak_planks '#b98a55' '#704b2d' '#d0a06a' '#e3bd83' planks
texture leaves '#47783b' '#28552d' '#5e9147' '#82ae57' leaves
texture coal_ore '#777b78' '#535b59' '#92958e' '#b7b7a9' ore_coal
texture iron_ore '#777b78' '#535b59' '#92958e' '#b7b7a9' ore_iron
texture gold_ore '#777b78' '#535b59' '#92958e' '#b7b7a9' ore_gold
texture diamond_ore '#777b78' '#535b59' '#92958e' '#b7b7a9' ore_diamond
texture cobblestone '#777b78' '#535b59' '#92958e' '#b7b7a9' cobblestone
texture bricks '#a45c48' '#67382f' '#bd7960' '#d99a78' brick
texture glass '#9cc9d5' '#6f9eae' '#bce3e5' '#e4ffff' glass
texture snow '#e6eeee' '#b7cbd2' '#f1f5f2' '#ffffff' snow
texture water '#397eae' '#245d8d' '#63a8cc' '#a4d5df' water
texture sandstone '#d8c38a' '#a88f5e' '#e5d39e' '#f0dfad' sandstone
texture lapis_ore '#777b78' '#535b59' '#92958e' '#b7b7a9' ore_lapis
texture lapis_block '#244caa' '#17357f' '#3263c2' '#75a5ef' planks
texture redstone_ore '#777b78' '#535b59' '#92958e' '#b7b7a9' ore_red
texture obsidian '#25253a' '#111323' '#393951' '#6a638d' obsidian
texture netherrack '#713d3a' '#542c2c' '#8d4940' '#d16a4b' netherrack
texture soul_sand '#594235' '#392c27' '#70503b' '#a17a55' soul_sand
texture glowstone '#c49a4e' '#99703b' '#dfb96c' '#fff2b0' glowstone
texture ice '#b7d6e4' '#79a9c5' '#cce7ee' '#f3ffff' ice
texture clay '#9c9c9b' '#737d80' '#b0acab' '#d1c9bd' stone
texture mossy_cobblestone '#77796e' '#555c50' '#89917b' '#c0bd9e' moss
texture stone_bricks '#858681' '#555a56' '#999b91' '#b7b4a7' brick
texture pumpkin '#d66c20' '#a94b18' '#e9862b' '#f4ad43' pumpkin
texture melon '#4d813b' '#315d30' '#6a9844' '#8eb454' melon
texture cactus '#397044' '#285638' '#4d8750' '#a4c778' cactus
texture bookshelf '#9a7045' '#704a2e' '#b18451' '#d1ae57' bookshelf
texture tnt '#c7c4b7' '#aaa99f' '#ddd7c6' '#f0e8d5' tnt
texture snow_block '#e8eeee' '#c6d3d7' '#f0f4f1' '#ffffff' snow
texture farmland '#76543b' '#4d382b' '#8c6746' '#b28a58' farmland
texture crafting_table_side '#a77b4d' '#68452e' '#c3935d' '#d2a36a' craft_side
texture crafting_table_top '#a77b4d' '#68452e' '#c2935b' '#d2a36a' craft_top

files=(grass_top grass_side dirt stone bedrock sand gravel oak_log_side oak_log_top oak_planks leaves coal_ore iron_ore gold_ore diamond_ore cobblestone bricks glass snow water sandstone lapis_ore lapis_block redstone_ore obsidian netherrack soul_sand glowstone ice clay mossy_cobblestone stone_bricks pumpkin melon cactus bookshelf tnt snow_block farmland crafting_table_side crafting_table_top)
: > "$D/atlas-index.txt"
args=()
for i in "${!files[@]}"; do
  printf '%s %d\n' "${files[$i]}" "$i" >> "$D/atlas-index.txt"
  args+=("$D/${files[$i]}.png")
done
montage "${args[@]}" -tile 8x6 -geometry 16x16+0+0 -background '#000000' "$D/atlas.png"
echo "Generated ${#files[@]} Minecraft-style 16x16 block textures and 128x96 atlas."
