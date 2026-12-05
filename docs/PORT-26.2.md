# MinersDream — Fabric 26.2 Port

## Target and provenance

- Original: Playerrs MinersDream, Forge for Minecraft 1.18.2.
- Target: Minecraft 26.2, Fabric Loader 0.19.3, Fabric API 0.156.0+26.2, Java 25.
- Mod id and asset/data namespace: `minersdream` (preserved).
- Original authors credited by `mods.toml`: Player_rs, Reavik, HarryKaray.
- License: no LICENSE file exists in the original checkout. No license file is added.
- Original inventory inspected before port edits: 74 Java files, 170 files under `assets/minersdream`, 27 files under `data/minersdream`, and one structure NBT template.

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
- Data contains 11 Miner MK1 recipes: coal, raw copper, diamond, emerald, flint, glowstone dust, raw gold, raw iron, netherite scrap, quartz, and redstone. One `smelter` recipe turns raw iron into an iron ingot. There is no BlockTeste recipe data.
- JEI plugin exposes Miner MK1 and smelter recipe categories with their original GUI textures.

### Worldgen, loot, tags, and assets

- Resource-node structure: `chunk_ore` structure set (spacing 6, separation 1, salt 1646927480), `chunk_node.nbt` template, template pools, random block processor list, and a biome tag covering jungle/forest/taiga plus named plains, desert, and savanna biomes. The processor list also contains a 100% gold-block-to-red-wool rule marked for removal in its source comment.
- Asnium ore and deepslate Asnium ore are registered blocks but have no ore-generation data in the original.
- Forge global loot modifier `beryl_from_grass` adds one Beryl Nut to grass loot. Its original JSON condition uses an outdated/malformed-looking condition payload and will be represented with a Fabric loot-table modification.
- Original block mining tags: mineable by axe, hoe, pickaxe, shovel; needs stone, iron, or diamond tool. An item gem tag includes emerald and Asnium ingot.
- Preserve the `minersdream` blockstates, block/item models, GUI and item/block textures, English and Brazilian Portuguese language files, and pack metadata. 26.2 item-model definitions and data folder/schema changes will be added as needed.
- The Forge build declares GeckoLib 3.0.57, but source search found no GeckoLib API usage, no `.geo.json`/`.animation.json` files, and no Gecko model/animation resources. This inventory has no animated block, item, or entity to convert; the Fabric build will carry the requested GeckoLib 5.5.8 runtime dependency and this absence will remain explicitly recorded.

## Port and verification map

This table is updated as implementation and verification complete. “NOT RUN” means no passing claim is made.

| Original feature | Fabric port | Verification |
| --- | --- | --- |
| 41 blocks and paired items; custom item properties and creative tab | Pending | NOT RUN |
| 4 block-entity registrations; decanter, Miner MK1, furnace machine state and persistence | Pending | NOT RUN |
| 3 menu/screen flows | Pending | NOT RUN |
| 3 custom serializers and 12 recipe data files | Pending | NOT RUN |
| Resource-node structure generation and tool mining | Pending | NOT RUN |
| Asnium pickaxe, locator rod, foods, custom coal fuel, asphalt, lamp, conveyors | Pending | NOT RUN |
| Grass Beryl loot, block/item/worldgen tags, English and Portuguese text | Pending | NOT RUN |
| JEI categories (optional runtime integration) | Pending | NOT RUN |
| GeckoLib models/animations/renderers | No original GeckoLib models or animation resources found | NOT RUN; no animated originals to render |

## Build, tests, runtime requirements, and gaps

Implementation status: in progress.

Runtime jars and exact versions, build/test commands, GameTest names and assertions, inspected screenshot paths, build/jar/server/client results, and all port deviations are recorded here before handoff. No result is reported as passing until it has been run and inspected.
