#!/usr/bin/env bash
set -euo pipefail
D=src/main/resources/assets/hachicraft/textures/items
mkdir -p "$D"
icon(){ local name="$1"; shift; convert -size 16x16 xc:none "$@" -filter point "$D/$name.png"; }
icon sandstone -fill '#d8c38a' -draw 'polygon 2,4 11,2 14,6 12,12 4,14 1,9' -fill '#a88f5e' -draw 'line 2,7 13,7 line 4,11 11,11' -fill '#f0dfad' -draw 'line 4,4 9,4 point 12,9'
icon lapis_lazuli -fill '#173f9b' -draw 'polygon 3,4 7,2 12,4 14,9 9,14 4,12 2,8' -fill '#4d83e8' -draw 'point 5,5 point 10,6 point 8,10' -fill '#9ab8ff' -draw 'point 6,4'
icon redstone -fill '#a11e1c' -draw 'polygon 3,4 7,2 12,4 14,9 9,14 4,12 2,8' -fill '#f04a36' -draw 'point 5,5 point 10,6 point 8,10' -fill '#ff9b5a' -draw 'point 6,4'
icon obsidian -fill '#24243a' -draw 'polygon 3,3 11,2 14,7 12,13 5,14 2,9' -fill '#55516f' -draw 'line 4,5 8,4 line 9,10 12,9' -fill '#8580a0' -draw 'point 5,6'
icon glowstone_dust -fill '#e2a943' -draw 'polygon 7,1 10,4 8,7 12,8 9,12 5,10 3,7' -fill '#fff0a2' -draw 'point 7,4 point 10,8 point 6,9'
icon clay_ball -fill '#a9a7a0' -draw 'circle 8,8 13,8' -fill '#d0c9bb' -draw 'ellipse 7,6 10,8 0,300' -fill '#777d7e' -draw 'point 10,11'
icon ice -fill '#a9d0e2' -draw 'polygon 3,3 11,2 14,7 11,13 4,12 2,7' -fill '#efffff' -draw 'line 4,4 8,7 line 8,7 7,11' -fill '#6fa6c3' -draw 'point 11,10'
icon mossy_cobblestone -fill '#6c7165' -draw 'polygon 2,3 7,1 13,4 14,10 9,14 3,12 1,7' -fill '#42633a' -draw 'rectangle 3,4 5,5 rectangle 10,9 12,11' -fill '#aaa58d' -draw 'point 7,5 point 5,10'
icon stone_bricks -fill '#858681' -draw 'rectangle 2,2 13,13' -fill '#555a56' -draw 'line 2,6 13,6 line 2,10 13,10 line 7,2 7,6 line 4,7 4,10 line 10,11 10,13' -fill '#b7b4a7' -draw 'line 3,3 6,3 point 11,8'
icon pumpkin -fill '#d66c20' -draw 'circle 8,8 14,8' -fill '#783b19' -draw 'line 4,2 4,14 line 8,1 8,15 line 12,2 12,14' -fill '#f4ad43' -draw 'line 5,4 6,4 point 10,10' -fill '#4b7838' -draw 'line 8,1 9,0'
icon melon -fill '#4d813b' -draw 'roundrectangle 2,2 13,13 3,3' -fill '#c7a85a' -draw 'line 2,5 13,5 line 2,10 13,10' -fill '#315d30' -draw 'point 5,3 point 10,8 point 6,12'
icon cactus -fill '#397044' -draw 'rectangle 5,2 10,14' -fill '#285638' -draw 'line 4,3 4,13 line 11,3 11,13' -fill '#8db56c' -draw 'point 6,4 point 9,8 point 6,12'
icon bookshelf -fill '#9a7045' -draw 'rectangle 2,2 13,13' -fill '#68452e' -draw 'line 2,6 13,6 line 2,10 13,10' -fill '#8d342e' -draw 'rectangle 3,3 4,5 rectangle 9,3 10,5' -fill '#315c86' -draw 'rectangle 6,3 8,5 rectangle 11,7 12,9' -fill '#d1ae57' -draw 'rectangle 4,7 5,9 rectangle 7,11 9,12'
icon tnt -fill '#b8322c' -draw 'rectangle 2,3 13,13' -fill '#f0e9d7' -draw 'rectangle 3,6 12,9' -fill '#9d2824' -draw 'line 2,4 13,4 line 2,12 13,12' -fill '#51483b' -draw 'point 5,7 point 7,7 point 9,7'
icon snow_block -fill '#e8eeee' -draw 'polygon 2,4 8,1 14,4 14,11 8,14 2,11' -fill '#b9cbd1' -draw 'line 2,8 8,11 line 8,11 14,8' -fill '#ffffff' -draw 'point 6,4 point 11,5'
icon end_stone -fill '#d8d19a' -draw 'rectangle 2,3 13,12' -fill '#b9b27c' -draw 'point 4,5 point 10,4 point 7,9 point 12,10' -fill '#eee5b2' -draw 'line 3,3 7,3 line 8,7 12,7'
icon ender_eye -fill '#b58b39' -draw 'polygon 1,8 5,3 11,3 15,8 11,13 5,13' -fill '#4e9a88' -draw 'circle 8,8 11,8' -fill '#1c3039' -draw 'circle 8,8 9,8' -fill '#f0dfad' -draw 'point 7,6'
# Full five-material tool families: crisp 16x16 silhouettes, shaded heads and a consistent wooden grip.
tool(){
  local material="$1" kind="$2" head shadow shine
  case "$material" in
    wooden) head='#a87943';shadow='#68452e';shine='#d4a56a';;
    stone) head='#92948d';shadow='#555b59';shine='#c4c5b8';;
    iron) head='#b7c1c2';shadow='#69777a';shine='#edf2eb';;
    gold) head='#e4b936';shadow='#966b20';shine='#fff08a';;
    diamond) head='#4ec6bd';shadow='#247e88';shine='#b1fff0';;
  esac
  local out="$D/${material}_${kind}.png"
  case "$kind" in
    pickaxe) convert -size 16x16 xc:none -fill '#765033' -draw 'line 4,13 11,4 line 5,13 12,4' -fill "$shadow" -draw 'line 2,4 12,4 line 2,4 1,7 line 1,7 4,8 line 4,8 6,6 line 6,6 10,7 line 10,7 14,5 line 14,5 13,2 line 13,2 5,2' -fill "$head" -draw 'line 2,3 12,3 line 2,5 5,6 line 6,5 10,6 line 11,5 13,4' -fill "$shine" -draw 'line 5,3 10,3 point 3,4' "$out";;
    axe) convert -size 16x16 xc:none -fill '#765033' -draw 'line 4,13 11,4 line 5,13 12,4' -fill "$shadow" -draw 'polygon 4,3 10,1 14,3 13,8 9,7 7,9 5,7 3,7' -fill "$head" -draw 'polygon 5,3 10,2 12,3 11,6 8,6 6,7 4,6' -fill "$shine" -draw 'line 6,3 10,2 point 12,3' "$out";;
    shovel) convert -size 16x16 xc:none -fill '#765033' -draw 'line 5,13 10,4 line 6,13 11,4' -fill "$shadow" -draw 'polygon 8,1 13,2 14,6 11,9 7,7 6,4' -fill "$head" -draw 'polygon 9,2 12,3 13,5 10,7 8,6 7,4' -fill "$shine" -draw 'line 9,2 12,3 point 8,4' "$out";;
    sword) convert -size 16x16 xc:none -fill '#765033' -draw 'line 3,12 6,9 line 4,13 7,10' -fill '#59402c' -draw 'line 2,10 7,14 line 3,9 8,13' -fill "$shadow" -draw 'polygon 5,9 7,7 12,2 14,1 13,5 8,10 6,11' -fill "$head" -draw 'polygon 7,8 12,3 13,2 12,5 8,9' -fill "$shine" -draw 'line 10,4 12,2' "$out";;
    hoe) convert -size 16x16 xc:none -fill '#765033' -draw 'line 5,13 10,4 line 6,13 11,4' -fill "$shadow" -draw 'line 5,3 13,3 line 5,3 4,6 line 4,6 7,7 line 7,7 9,5' -fill "$head" -draw 'line 6,3 12,3 line 5,4 7,5' -fill "$shine" -draw 'line 7,3 11,3' "$out";;
  esac
}
for m in wooden stone iron gold diamond; do for k in pickaxe axe shovel sword hoe; do tool "$m" "$k"; done; done
icon crafting_table -fill '#a77b4d' -draw 'rectangle 1,1 14,14' -fill '#68452e' -draw 'rectangle 1,1 14,3 rectangle 1,12 14,14 rectangle 1,1 3,14 rectangle 12,1 14,14' -fill '#c2935b' -draw 'rectangle 4,4 11,11' -fill '#765033' -draw 'rectangle 5,5 10,10' -fill '#d2a36a' -draw 'point 4,4 point 11,4 point 4,11 point 11,11'
armor_icon(){
  local material="$1" part="$2" main shade highlight
  case "$material" in leather) main='#86532f';shade='#56351f';highlight='#b17a4c';; iron) main='#aeb8b9';shade='#667477';highlight='#e8efeb';; gold) main='#e1b63b';shade='#95691c';highlight='#fff08b';; diamond) main='#42bdb8';shade='#1d6878';highlight='#b0fff0';; esac
  local out="$D/${material}_${part}.png"
  case "$part" in
    helmet) convert -size 16x16 xc:none -fill "$shade" -draw 'polygon 2,7 3,3 6,1 10,1 13,3 14,7 13,10 3,10' -fill "$main" -draw 'polygon 3,6 4,3 7,2 9,2 12,3 13,6 12,8 4,8' -fill "$highlight" -draw 'line 5,3 9,3 point 4,5 point 11,5' "$out";;
    chestplate) convert -size 16x16 xc:none -fill "$shade" -draw 'polygon 3,2 6,3 8,5 10,3 13,2 15,5 13,13 3,13 1,5' -fill "$main" -draw 'polygon 4,3 6,4 8,6 10,4 12,3 13,5 12,11 4,11 3,5' -fill "$highlight" -draw 'line 5,4 7,6 line 11,4 9,6' "$out";;
    leggings) convert -size 16x16 xc:none -fill "$shade" -draw 'polygon 3,2 13,2 12,8 11,14 8,14 7,8 5,14 2,14 3,8' -fill "$main" -draw 'polygon 4,3 12,3 11,8 10,12 9,12 8,7 6,12 4,12 5,7' -fill "$highlight" -draw 'line 5,4 7,4 line 9,4 11,4' "$out";;
    boots) convert -size 16x16 xc:none -fill "$shade" -draw 'polygon 2,2 7,2 7,9 10,10 13,10 14,14 2,14 1,11 4,9 4,5 2,5' -fill "$main" -draw 'polygon 3,3 6,3 6,10 10,11 12,11 12,13 3,13 3,11 5,9' -fill "$highlight" -draw 'line 3,4 5,4 point 10,12' "$out";;
  esac
}
for m in leather iron gold diamond; do for p in helmet chestplate leggings boots; do armor_icon "$m" "$p"; done; done
B=src/main/resources/assets/hachicraft/textures/blocks
for pair in "planks oak_planks" "log oak_log_top" "leaves leaves" "sand sand" "cobblestone cobblestone" "glass glass" "bricks bricks" "dirt dirt" "stone stone" "iron_ore iron_ore" "gold_ore gold_ore" "coal_ore coal_ore" "diamond_ore diamond_ore" "lapis_ore lapis_ore" "redstone_ore redstone_ore" "lapis_block lapis_block" "netherrack netherrack" "soul_sand soul_sand" "glowstone glowstone" "farmland farmland"; do set -- $pair; cp "$B/$2.png" "$D/$1.png"; done
icon sapling -fill '#765033' -draw 'line 8,14 8,7' -fill '#315f31' -draw 'polygon 8,1 4,4 5,7 2,8 6,10 8,8 11,10 14,7 11,6 12,3' -fill '#77a94a' -draw 'point 7,3 point 10,6 point 6,8'
icon chest -fill '#8b5b34' -draw 'rectangle 2,4 13,13' -fill '#c18a4e' -draw 'rectangle 3,5 12,12' -fill '#6a432a' -draw 'line 2,7 13,7 line 2,12 13,12' -fill '#e1b65e' -draw 'rectangle 7,7 9,10' -fill '#f4d27b' -draw 'point 8,8'
icon furnace -fill '#777a78' -draw 'rectangle 2,2 13,13' -fill '#555a59' -draw 'rectangle 4,5 11,11' -fill '#202526' -draw 'rectangle 5,6 10,10' -fill '#d66c24' -draw 'polygon 8,7 6,10 8,10 7,12 11,9 9,9' -fill '#f4c04a' -draw 'point 8,8'
icon brewing_stand -fill '#aeb7b8' -draw 'line 8,2 8,9 line 8,9 4,13 line 8,9 12,13' -fill '#d8e5df' -draw 'rectangle 6,1 10,4' -fill '#8b633c' -draw 'line 3,14 13,14' -fill '#4b9bd1' -draw 'point 4,12 point 12,12'
icon enchanting_table -fill '#6a302f' -draw 'rectangle 2,9 13,13' -fill '#b13b35' -draw 'rectangle 3,8 12,10' -fill '#3b2a55' -draw 'polygon 4,2 8,1 12,3 11,7 7,8 4,6' -fill '#d9c6ed' -draw 'line 5,3 9,2 line 9,2 11,4' -fill '#e3bd58' -draw 'point 8,5'
icon torch -fill '#765033' -draw 'polygon 7,7 9,7 10,15 6,15' -fill '#d66c24' -draw 'polygon 8,1 5,5 7,8 9,8 11,5' -fill '#f5c04a' -draw 'polygon 8,2 7,5 9,6 9,4' -fill '#fff0a2' -draw 'point 8,3'
icon bow -fill '#8b5b34' -draw 'line 5,1 9,4 line 9,4 11,8 line 11,8 9,12 line 9,12 5,15' -fill '#d5b17a' -draw 'line 6,1 10,4 line 10,4 12,8 line 12,8 10,12 line 10,12 6,15' -fill '#e5dfce' -draw 'line 5,1 5,15'
icon fishing_rod -fill '#765033' -draw 'line 4,13 10,3 line 5,13 11,3' -fill '#ded8c8' -draw 'line 11,3 13,2 line 13,2 14,5 line 14,5 12,7' -fill '#b17d4b' -draw 'point 5,12'
icon flint_and_steel -fill '#737b7c' -draw 'polygon 3,9 7,4 12,5 14,10 10,13 5,13' -fill '#c1c9c5' -draw 'line 4,9 8,6 line 9,6 12,9' -fill '#d66c24' -draw 'point 12,3 point 13,1'
icon bucket -fill '#9da8a9' -draw 'polygon 3,5 13,5 11,14 5,14' -fill '#e1e9e4' -draw 'line 3,4 13,4 line 5,6 6,12' -fill '#59696d' -draw 'line 3,3 3,1 line 3,1 13,1 line 13,1 13,3'
icon water_bucket -fill '#9da8a9' -draw 'polygon 3,5 13,5 11,14 5,14' -fill '#397eb0' -draw 'rectangle 4,8 12,13' -fill '#75b6d2' -draw 'line 5,9 8,9 line 9,10 11,10' -fill '#59696d' -draw 'line 3,3 3,1 line 3,1 13,1 line 13,1 13,3'
icon lava_bucket -fill '#9da8a9' -draw 'polygon 3,5 13,5 11,14 5,14' -fill '#bd3e1f' -draw 'rectangle 4,8 12,13' -fill '#f6a12d' -draw 'polygon 8,8 6,11 9,10 10,13 12,9' -fill '#59696d' -draw 'line 3,3 3,1 line 3,1 13,1 line 13,1 13,3'
./make_item_atlas.sh
