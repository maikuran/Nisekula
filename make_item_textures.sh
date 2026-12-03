#!/usr/bin/env bash
set -euo pipefail
D="src/main/resources/assets/hachicraft/textures/items"
mkdir -p "$D"
# Each icon is authored on a 16x16 canvas with nearest-neighbour pixel details.
icon(){ local name="$1" base="$2"; shift 2; convert -size 16x16 "xc:$base" "$@" -filter point "$D/$name.png"; }
icon stick '#00000000' -fill '#765033' -draw 'rectangle 7,2 8,14' -fill '#b17d4b' -draw 'point 7,3 point 8,8 point 7,13'
icon string '#00000000' -fill '#ded8c8' -draw 'line 4,2 11,13 line 5,2 12,13 line 3,3 10,14'
icon arrow '#00000000' -fill '#805a38' -draw 'rectangle 7,2 8,13' -fill '#c5c8c7' -draw 'polygon 8,0 5,4 7,4 7,7 9,7 9,4 11,4' -fill '#dedbd0' -draw 'point 8,1' -fill '#e4e0d6' -draw 'polygon 7,12 3,15 7,14 8,15 9,14 13,15 9,12'
icon coal '#00000000' -fill '#292d30' -draw 'polygon 4,3 10,2 13,7 11,13 5,14 2,9' -fill '#555b5e' -draw 'point 5,4 point 10,5 point 4,9 point 9,11' -fill '#181b1e' -draw 'point 7,7 point 11,9'
icon iron_ingot '#00000000' -fill '#aeb7b8' -draw 'polygon 3,5 11,3 14,8 11,12 4,13 2,9' -fill '#e3e8e5' -draw 'polygon 4,5 10,4 12,7 5,8' -fill '#777f82' -draw 'point 4,10 point 10,11'
icon gold_ingot '#00000000' -fill '#c48b23' -draw 'polygon 3,5 11,3 14,8 11,12 4,13 2,9' -fill '#ffe16a' -draw 'polygon 4,5 10,4 12,7 5,8' -fill '#9d681b' -draw 'point 4,10 point 10,11'
icon diamond '#00000000' -fill '#42bdb8' -draw 'polygon 3,5 6,2 11,2 14,6 9,14 5,11' -fill '#b3fff0' -draw 'polygon 6,3 10,3 12,6 8,7' -fill '#268f9a' -draw 'polygon 8,8 12,6 9,13'
icon apple '#00000000' -fill '#a72e28' -draw 'circle 6,9 3,5' -fill '#d84b38' -draw 'circle 10,9 13,5' -fill '#7e2525' -draw 'point 5,12 point 11,12' -fill '#795032' -draw 'line 8,3 9,1' -fill '#5b9b3d' -draw 'ellipse 10,2 13,4 0,300'
icon bread '#00000000' -fill '#9a5c2e' -draw 'roundrectangle 2,5 13,12 3,3' -fill '#d99a4c' -draw 'roundrectangle 3,4 12,10 3,3' -fill '#f0c477' -draw 'line 5,5 6,7 line 9,4 10,6'
icon wheat '#00000000' -fill '#6e9a3b' -draw 'line 8,14 8,5' -fill '#e8c64f' -draw 'line 8,7 4,3 line 8,9 12,4 line 8,5 7,1 line 8,11 4,8'
icon potion '#00000000' -fill '#d8e5df' -draw 'rectangle 6,1 9,4 rectangle 5,4 10,12' -fill '#4b9bd1' -draw 'rectangle 6,8 9,11' -fill '#f4ffff' -draw 'point 6,5 point 7,6' -fill '#9babb1' -draw 'line 6,2 9,2'
icon blaze_rod '#00000000' -fill '#b66a25' -draw 'rectangle 6,1 9,14' -fill '#f4c34e' -draw 'line 7,2 7,12' -fill '#f58b32' -draw 'point 8,4 point 8,8 point 8,11'
icon ender_pearl '#00000000' -fill '#155b55' -draw 'circle 8,8 13,8' -fill '#398e80' -draw 'ellipse 7,6 10,9 0,300' -fill '#a2d5ad' -draw 'point 6,5 point 10,10'
icon nether_wart '#00000000' -fill '#76252a' -draw 'line 8,14 8,5 line 8,8 4,4 line 8,10 12,6' -fill '#b64036' -draw 'rectangle 3,2 5,5 rectangle 10,3 13,6 rectangle 7,1 9,4'
icon leather '#00000000' -fill '#80502f' -draw 'polygon 3,4 12,2 14,10 8,14 2,10' -fill '#ad7749' -draw 'polygon 4,5 11,4 12,9 7,12 4,9' -fill '#5f3a27' -draw 'point 3,9 point 11,11'
icon feather '#00000000' -fill '#e8e3d4' -draw 'polygon 4,14 6,5 12,1 13,7 8,13' -fill '#b4b6b1' -draw 'line 4,14 12,3' -fill '#ffffff' -draw 'line 7,7 10,5'
icon gunpowder '#00000000' -fill '#4a4e4d' -draw 'polygon 4,4 11,2 14,8 10,13 3,11 2,7' -fill '#777b73' -draw 'point 5,5 point 10,6 point 7,10' -fill '#272b2b' -draw 'point 4,9 point 11,10'
icon blaze_powder '#00000000' -fill '#e58a26' -draw 'polygon 7,2 11,4 13,8 10,13 5,12 3,8' -fill '#ffd35a' -draw 'point 7,4 point 10,7 point 6,9' -fill '#b94b20' -draw 'point 4,7 point 9,12'
icon ghast_tear '#00000000' -fill '#d7e6df' -draw 'polygon 8,1 12,6 11,11 8,14 5,11 4,6' -fill '#f4fff6' -draw 'point 7,4 point 9,6 point 6,8' -fill '#9cb6ad' -draw 'point 9,11'
icon magma_cream '#00000000' -fill '#a54a20' -draw 'circle 8,8 13,8' -fill '#e58b31' -draw 'ellipse 7,7 11,10 0,300' -fill '#f5c14a' -draw 'point 6,5 point 10,6 point 8,11'
icon nether_brick '#00000000' -fill '#512b30' -draw 'rectangle 2,4 13,12' -fill '#87494b' -draw 'line 2,7 13,7 line 7,4 7,7 line 4,8 4,12 line 11,8 11,12' -fill '#b06b60' -draw 'line 3,5 6,5 point 9,9'
