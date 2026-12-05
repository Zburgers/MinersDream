# MinersDream — Fabric 26.2 Port

## Target and provenance

- Original: Playerrs MinersDream, Forge for Minecraft 1.18.2.
- Target: Minecraft 26.2, Fabric Loader 0.19.3, Fabric API 0.156.0+26.2, Java 25.
- Mod id and asset/data namespace: `minersdream` (preserved).
- Original authors credited by `mods.toml`: Player_rs, Reavik, HarryKaray.
- License: no LICENSE file exists in the original checkout. No license file is added.
- Original inventory: 74 Java files, 170 main asset files, 8 generated model files, 27 main datapack files, 67 Forge datagen datapack files, and one structure NBT template. The original Forge build included `src/generated/resources`; its recipes, tags, advancements, and loot tables are ported below.

## Original registered objects and features

### Blocks and block items (41 each)

`asnium_block`, `asnium_ore`, `deepslate_asnium_ore`, `asphalt`, `asnium_lamp`; resource nodes `iron_resource_node`, `copper_resource_node`, `gold_resource_node`, `redstone_resource_node`, `lapis_resource_node`, `coal_resource_node`, `diamond_resource_node`, `emerald_resource_node`, `quartz_resource_node`, `glowstone_resource_node`, `ancient_debris_resource_node`, `flint_resource_node`; decanter `block_teste`; `fence_vertical`, `fence`, `foundation`; `miner_zero`, `miner_mk1`, `overclock`; Miner MK1 components `miner_mk1_separador`, `miner_mk1_vacum`, `miner_mk1_broca`, `miner_mk1_back`, `miner_mk1_motor`, `miner_mk1_plataforma`, `miner_mk1_gerenciador_parte1`, `miner_mk1_gerenciador_parte2`; furnace components `furnace_aquecedor_parte1`, `furnace_aquecedor_parte2`, `furnace_ejetor`, `furnace_input`, `furnace_smelter`, `furnace_tubes`; conveyors `horizontal_conveior`, `diagonal_conveior`, `coner_conveior`.

Every block is paired with a registered block item in the MinersDream creative tab. Block behavior includes resource-node mining tiers, the light-toggle Asnium lamp, Speed II asphalt, the decanter, Miner ZERO/MK1 assemblies and upgrades, furnace pieces, conveyors, and fence pieces. Most furnace and Miner MK1 sub-blocks are decorative connectors in the original source.

### Standalone items and item behavior (7 additional item entries)

- `asnium_ingot`, `raw_asnium`.
- `asnium_pickaxe`: Asnium tier (durability 2652, mining speed 14, attack damage 10, enchantability 44, diamond-level mining requirement); gains Fortune V when crafted.
- `locate_rod`: searches within 32 blocks for resource-node-tagged blocks and reports a distance cue.
- `beryl_nut`, `paleberry`: foods; the original item registration gives both the Beryl Nut food definition even though a distinct Paleberry definition exists.
- `coal`: custom fuel with a 6400-tick burn time.

Together these make 48 item entries including the 41 block items. The original creative tab is `minersdream`, with `asnium_ingot` as its icon.

### Block entities and menus

- Registered block-entity ids: `block_teste_entity` (decanter), `miner_mk1_block_entity` (registered for `miner_mk1_motor`), `furnace_smelter_block_entity`, `furnace_input_block_entity`.
- `furnace_input_block_entity` references a `FurnaceInputBlockEntity` class that is absent from the original Java tree. This is an existing source inconsistency, not a port-side feature cut.
- Menus/screens: `block_teste_menu` / Decanter screen; `miner_mk1_menu` / Miner MK1 screen; `furnace_smelter_menu` / Smelter screen.
- No registered custom mob/entity types are present. The old structure spawn override mentions vanilla illusioners, pillagers, and parrots.

### Recipes and JEI

- Registered recipe serializers: `minersdream:block_teste`, `minersdream:miner_mk1`, `minersdream:smelter`.
- Recipe implementations/types: `BlockTesteRecipe`, `MinerMk1Recipe`, and `FurnaceSmelterRecipe`. The original only explicitly registers the BlockTeste and Miner MK1 recipe types; the smelter type is declared but not registered. `MinerRecipe` is an unused implementation with no registered serializer.
- Data contains 11 Miner MK1 recipes: coal, raw copper, diamond, emerald, flint, glowstone dust, raw gold, raw iron, netherite scrap, quartz, and redstone; one smelter recipe for raw iron; and one generated Decanter recipe that converts raw Asnium into four ingots. Generated vanilla recipes also craft the Asnium block, recover ingots from the block, craft the pickaxe, and smelt/blast Asnium ore, deepslate ore, or raw Asnium. There are 22 recipes total.
- JEI plugin exposes Miner MK1 and smelter recipe categories with their original GUI textures.

### Worldgen, loot, tags, and assets

- Resource-node structure: `chunk_ore` structure set (spacing 6, separation 1, salt 1646927480), `chunk_node.nbt` template, template pools, random block processor list, and a biome tag covering jungle/forest/taiga plus named plains, desert, and savanna biomes. The processor list also contains a 100% gold-block-to-red-wool rule marked for removal in its source comment.
- Asnium ore and deepslate Asnium ore are registered blocks but have no ore-generation data in the original.
- Forge global loot modifier `beryl_from_grass` adds one Beryl Nut to grass loot. Its original JSON condition uses an outdated/malformed-looking condition payload and will be represented with a Fabric loot-table modification.
- Original block mining tags: mineable by axe, hoe, pickaxe, shovel; needs stone, iron, or diamond tool. Forge tags also grouped Asnium ores, resource nodes, Miner MK1 parts, and conveyor pieces for both blocks and items. An item gem tag includes emerald and Asnium ingot.
- Preserve the `minersdream` blockstates, block/item models, GUI and item/block textures, English and Brazilian Portuguese language files, and pack metadata. The three generated block models and 26.2 item-model definitions are included. Forge tag paths and the old plural recipe/loot/advancement folders are converted to their 26.2 equivalents.
- The Forge build declares GeckoLib 3.0.57, but source search found no GeckoLib API usage, no `.geo.json`/`.animation.json` files, and no Gecko model/animation resources. This inventory has no animated block, item, or entity to convert; the Fabric build will carry the requested GeckoLib 5.5.8 runtime dependency and this absence will remain explicitly recorded.

## Port and verification map

| Original feature | Fabric port | Verification and result |
| --- | --- | --- |
| 41 blocks and paired block items; custom properties and creative tab | Registered under `minersdream`; original models and textures retained, with three generated ore/asphalt block models added and Blockbench UVs corrected for 26.2. | `allRegistrationsAndRecipesLoad` passed. Client resource reload had no MinersDream missing model/texture/particle warnings after the asset fixes. |
| Decanter, Miner MK1, and smelter block entities and inventories | Three working block-entity types. Miner MK1 places its directional multiblock and routes output through Fabric Transfer API to chest/conveyor or its internal inventory. | `minerMk1RunsOnPoweredResourceNode`, `smelterProcessesAndKeepsInventoryAcrossEntityReload`, and `decanterUsesWaterPickaxeAndRecipeInputs` passed. Smelter test round-trips saved block-entity NBT. |
| Four original block-entity registrations | The absent `FurnaceInputBlockEntity` class from the Forge tree cannot be ported; no placeholder is registered. | Source inconsistency recorded; furnace input is a decorative block only. |
| Decanter, Miner MK1, and smelter screens | Custom menus and screens use the original GUI textures and layouts. Client GameTest opens each screen in a singleplayer world; Decanter and smelter inputs are moved through the open menu's slot-click handler and output is asserted. | `MinersDreamClientTests.runTest` passed; inspected [Decanter](screenshots/0000_minersdream-decanter-screen.png), [Miner MK1](screenshots/0001_minersdream-miner-screen.png), and [Smelter](screenshots/0002_minersdream-smelter-screen.png) screenshots. Textures, item icons, and slot layouts render without missing textures. |
| 3 recipe serializers/types; 11 Miner MK1, 1 Decanter, 1 smelter, 3 crafting, and 6 smelting/blasting recipes | Custom serializers use 26.2 `MapCodec` / `StreamCodec` recipe serializers; original generated recipes and unlock advancements are converted to singular 26.2 datapack paths and item-id strings. | `allRegistrationsAndRecipesLoad` passed for every Miner output, the raw-Asnium-to-four-ingot Decanter recipe, Asnium crafting recipes, and all six smelting/blasting inputs. `minerMk1RunsOnPoweredResourceNode`, `decanterUsesWaterPickaxeAndRecipeInputs`, and `smelterProcessesAndKeepsInventoryAcrossEntityReload` exercised custom machine recipes. |
| Original ore, machine, block, and chest loot | Original generated block loot semantics are preserved, including Silk Touch and Fortune drops for Asnium ore, non-dropping Miner MK1 connector parts, and the custom chest table. Six furnace connector blocks intentionally have no block loot table, matching the original. | `oreMiningNeedsTheRightToolAndDropsRawAsnium` covers ordinary and Silk Touch Asnium drops. The other loot tables loaded without namespace parse errors; chest contents were not separately sampled. |
| Resource nodes, ore mining, chunk structure, and Asnium ore | Resource-node structure data is retained; a configured/placed Asnium ore feature is added because the original had no Asnium generation data. | `oreMiningNeedsTheRightToolAndDropsRawAsnium` passed: the configured feature generated an ore in a seeded stone patch, a shovel yielded no resource, an iron pickaxe harvested it, and Silk Touch preserved the ore. Natural chunk distribution and the original `chunk_ore` structure start were not verified. |
| Asnium pickaxe, locator rod, foods, custom coal fuel, asphalt, lamp, and conveyors | Pickaxe stats and Fortune V crafting behavior, nearest-node locator, food components/effects, 6400-tick custom coal fuel, Speed II asphalt, lamp toggle, and Miner MK1 output routes are ported. | `craftedAsniumPickaxeHasFortuneFiveAndTheRegisteredToolStats`, `locatorFindsTheNearestTaggedResourceNode`, `asphaltAppliesSpeedTwoWhenSteppedOn`, and `lampTogglesAndFoodComponentsArePresent` passed. |
| Beryl grass loot, Forge tag equivalents, English and Portuguese text | Fabric loot-table modification and singular 26.2 tag paths are used; original block/item tags are represented under `minersdream`, and Asnium ores are also added to the vanilla ore tags. | Server datapack loading and resource reload completed without MinersDream data/loot/tag parse errors. Beryl's grass drop and external-mod tag compatibility were not separately asserted. |
| JEI categories | JEI 30.48.0.244 is client compile-only; plugin entrypoint loads only when JEI requests it. JEI is absent from default runtime classpaths. | Client compile passed as part of the final build. Runtime with JEI installed was not tested. |
| GeckoLib animated content | Required runtime dependency GeckoLib Fabric 5.5.8. Original-source search found no GeckoLib API use, `.geo.json`/`.animation.json` files, or model/animation resources. | Client log reports `Loaded 0 models and 0 animations from resources`; there are no animated objects for two-time screenshots. |

## Build, tests, runtime requirements, and gaps

### Runtime requirements

- Minecraft 26.2, Fabric Loader 0.19.3, Fabric API 0.156.0+26.2, Java 25.
- GeckoLib Fabric 5.5.8 is required at runtime.
- JEI Fabric 30.48.0.244 is optional and only needed for JEI categories.

### Verification commands and current results

Commands were run from the MinersDream repository with Java 25 at `/home/naki/.local/opt/android-studio/jbr`.

- PASS — `JAVA_HOME=/home/naki/.local/opt/android-studio/jbr ./gradlew compileJava compileClientJava compileGametestJava --console plain` — compilation succeeded after the GameTest changes.
- PASS — `JAVA_HOME=/home/naki/.local/opt/android-studio/jbr timeout 1800 flock /tmp/mcmods-game.lock ./gradlew clean build --console plain` — all 10 server GameTests passed; 1,607 recipes and 1,698 advancements loaded. This final run includes the restored crafting, smelting, and blasting recipes, tags, and loot.
- PASS — `JAVA_HOME=/home/naki/.local/opt/android-studio/jbr ALSOFT_DRIVERS=null timeout 1200 flock /tmp/mcmods-game.lock xvfb-run -a -s '-screen 0 1366x768x24' ./gradlew runClientGameTest --console plain` — Gradle exited 0 after opening all three real machine screens. The client test moved Decanter and smelter inputs through menu slot click handling and asserted four Asnium ingots and one iron ingot. Inspected all three refreshed screenshots; no MinersDream missing model, texture, or particle warnings appeared. Headless logs include the fake account's Mojang 401/Realms failures, X11 cursor/anisotropy errors, and player teleport warnings.
- PASS — `JAVA_HOME=/home/naki/.local/opt/android-studio/jbr timeout 300 flock /tmp/mcmods-game.lock ./gradlew runServer --console plain` — with `run/eula.txt` set to `eula=true`, the dedicated server reached `Done (1.821s)!`, loaded 1,607 recipes and 1,698 advancements, then accepted `stop` and exited 0. No server error mentioned the MinersDream namespace.
- PASS — `unzip -p build/libs/minersdream-0.0.1+26.2.jar fabric.mod.json`, `unzip -l build/libs/minersdream-0.0.1+26.2.jar`, and `jar tf build/libs/minersdream-0.0.1+26.2.jar | rg 'net/minecraftforge|net/neoforged|data/forge'` — expanded version `0.0.1+26.2`; all 3 entrypoint classes present; packaged file sets exactly match 226 assets and 100 data files in `src/main/resources`; no bundled optional jars or Forge paths. `sha256sum build/libs/minersdream-0.0.1+26.2.jar` = `5d7ad3445d2a2876909d4b5965f46a2a906bed5b9fc6a99a3a53adf4e13de148`.

### GameTest names and coverage

- `allRegistrationsAndRecipesLoad` — checks all 48 registered items, every Miner MK1 recipe, the Decanter four-ingot recipe, the smelter recipe, all custom crafting patterns, all six Asnium smelting/blasting recipes, and the placed-ore registry entry.
- `oreMiningNeedsTheRightToolAndDropsRawAsnium` — checks a wrong tool yields no resource-node drop, an iron pickaxe harvests the node, the configured feature places mineable Asnium ore, an iron pickaxe yields raw Asnium, and Silk Touch preserves the ore block.
- `craftedAsniumPickaxeHasFortuneFiveAndTheRegisteredToolStats` — checks Fortune V, 2,652 durability, and the tool component.
- `locatorFindsTheNearestTaggedResourceNode` — checks nearest tagged-node selection within 32 blocks.
- `asphaltAppliesSpeedTwoWhenSteppedOn` — checks the Speed II effect.
- `minerMk1RunsOnPoweredResourceNode` — checks the placed multiblock, redstone activation, one raw-iron output in a connected chest, and empty internal output.
- `smelterProcessesAndKeepsInventoryAcrossEntityReload` — checks raw-iron smelting with an overclock and output persistence after block-entity save/reload.
- `decanterUsesWaterPickaxeAndRecipeInputs` — checks water potion, raw Asnium, and pickaxe inputs produce four ingots, an empty bottle, and one pickaxe durability loss.
- `lampTogglesAndFoodComponentsArePresent` — checks lamp toggling and the Beryl Nut/Paleberry food components.
- `MinersDreamClientTests.runTest` — opens the Decanter, Miner MK1, and smelter screens; performs menu slot-click handling for Decanter and smelter inputs; asserts four Asnium ingots and an iron ingot; captures the three GUI screenshots linked above.

### Known differences and limits

- The original source has no `LICENSE` file; none was added.
- Asnium ore generation is an addition; natural chunk distribution and the original jigsaw node structure were not tested.
- The client test opens the actual screens and invokes the menu's slot-click handler directly; it does not inject mouse events at screen coordinates.
- The original lapis resource node has no Miner MK1 recipe.
- The original registered a furnace-input block-entity id whose implementation class is absent from its Java source; this port omits the invalid registration.
- The source declares GeckoLib 3.0.57 but contains no animated models or animation resources. GeckoLib 5.5.8 is present as a hard runtime dependency, with no animation conversion applicable.
- JEI-present runtime behavior was not tested; JEI remains optional and compile-only.
