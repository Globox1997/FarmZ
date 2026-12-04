# FarmZ
FarmZ adds some features to farming like golden crops, watering cans, sprinklers and fixed timed crop growth.

### Installation
FarmZ is a mod built for both the [Fabric Loader](https://fabricmc.net/) and [NeoForge](https://neoforged.net/).

- **Fabric:** requires [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) and [Cloth Config API](https://www.curseforge.com/minecraft/mc-mods/cloth-config) to be installed separately.
- **NeoForge:** requires [Cloth Config API](https://www.curseforge.com/minecraft/mc-mods/cloth-config) to be installed separately.

### License
#### Source Code
The source code in this repository is licensed under the MIT License.
See the LICENSE file for details.

#### Assets
All assets (including but not limited to images, audio, models, and other media)
are **All Rights Reserved** and may not be used, modified, or redistributed
without explicit permission from the copyright holder.

### Datapacks
Golden crop chance items and fixed timed crop growth are data driven.

If you don't know how to create a datapack check out [Data Pack Wiki](https://minecraft.wiki/w/Data_Pack)
website and try to create your first one for the vanilla game.

#### Golden crop chance
Worn items increase the chance that a planted crop turns into a golden crop. The value is the added chance in percent.
Put the json file inside data/modid/farmer/YOURFILE.json

Example:
```json
{
  "replace": false,
  "farmz:farmers_hat": 5,
  "minecraft:iron_chestplate": 2
}
```

#### Fixed timed crop growth
If the config option `timedCropGrowth` is enabled (default), listed crops no longer grow by random ticks. Instead each crop grows one stage after a fixed time, so the full growth from planting to harvest takes the set amount of ticks (20 ticks = 1 second, 24000 ticks = 1 Minecraft day).
Only crop blocks (blocks extending the vanilla crop block) are supported. A value of 0 removes the crop from fixed timed growth, so it grows by random ticks again.
Put the json file inside data/modid/crop_growth/YOURFILE.json

FarmZ provides data/farmz/crop_growth/default.json:
```json
{
  "replace": false,
  "minecraft:wheat": 24000,
  "minecraft:carrots": 24000,
  "minecraft:potatoes": 24000,
  "minecraft:beetroots": 18000,
  "minecraft:torchflower_crop": 12000
}
```

#### Biome crop growth
Biomes and dimensions can change the growth speed of fixed timed crops. Each file is one modifier, all set filters have to match (biomes, dimensions and conditions) and a file without filters applies everywhere. Biome and crop entries starting with # are tags.  
The multiplier applies to all fixed timed crops, crop entries override it (block ids before tags). 1 is normal speed, 0.5 half speed and 0 stops the growth. If multiple files match, their multipliers are multiplied.  
Optional: conditions check the temperature and downfall of the biome, min and max are optional.  
If the config option `biomeGrowthAffectsRandomTickCrops` is enabled (default), crops without fixed timed growth get more or fewer random ticks instead, so they grow faster or slower on average. Other plants like sweet berry bushes, cocoa or stems are only affected if they are listed in crops.  
Put the json file inside data/modid/biome_growth/YOURFILE.json  

Examples:
```json
{
  "replace": false,
  "biomes": ["minecraft:desert", "#minecraft:is_badlands"],
  "multiplier": 0.75
}
```
```json
{
  "replace": false,
  "biomes": ["minecraft:desert", "#minecraft:is_badlands"],
  "multiplier": 0.75,
  "crops": {
    "minecraft:wheat": 0.5,
    "#minecraft:crops": 0.8
  }
}
```
```json
{
  "replace": false,
  "biomes": ["minecraft:desert", "#minecraft:is_badlands"],
  "dimensions": ["minecraft:overworld"],
  "conditions": {
    "temperature": { "min": 1.0 },
    "downfall": { "max": 0.2 }
  },
  "multiplier": 0.75,
  "crops": {
    "minecraft:wheat": 0.5,
    "#minecraft:crops": 0.8
  }
}
```
