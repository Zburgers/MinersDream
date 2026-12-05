# MinersDream Fabric 26.2 port

## Target and provenance

- Original project: Playerrs MinersDream, Forge for Minecraft 1.18.2.
- Port target: Minecraft 26.2, Fabric Loader 0.19.3, Fabric API 0.156.0+26.2, Java 25.
- Namespace and mod id: `minersdream`.
- Original authors remain credited: Player_rs, Reavik, and HarryKaray. The original checkout has no `LICENSE`; no license file or `license` metadata was added.
- This port registers 41 blocks and block items plus seven standalone items.

## Restored behavior

- The resource-node jigsaw set, structure, start pool, processor list, biome tag, and `chunk_node.nbt` template are retained. The template lives at `data/minersdream/structure/chunk_node.nbt`, the singular 26.2 path. The processor list randomizes andesite into resource nodes when the template is placed. The GameTest applies that registered processor while placing the template and checks for a node block. A fresh-world dedicated-server `/locate structure minersdream:chunk_ore` check is part of the final verification.
- Asnium ore and deepslate Asnium ore are registered and have recipes, but the original project supplied no natural Asnium ore world-generation feature or biome modification. This port adds none. The ores can still occur where the original resource-node structure template contains them.
- Horizontal, diagonal, and corner conveyors restore the original item-entity behavior: reset rotation, apply a 10-tick pickup delay, center/lift items as appropriate, and move or turn them at the original 0.01 speed.
- Miner MK1 multiblock assembly runs from player placement only. Structure or other non-player placement does not build the assembly.
- Machine menus support shift-clicking, validate recipe and upgrade inputs, keep result slots output-only, and limit upgrade slots to one item. Hopper-style sided access preserves the original unrestricted item-handler slots on every side. Machine progress is synchronized and rendered in the GUI.
- Resource nodes retain their original non-harvestable behavior: they are excluded from vanilla pickaxe-mineable tags and have no successful resource drop. The locator searches the original 32-block range, skips unloaded chunks, and has a 20-tick cooldown.
- Asnium ore, ingot, raw material, and storage block tags are provided under both `minersdream` and Fabric's `c:` conventions. The c: parent tags include their Asnium subtags.
- Partial block shapes and no-occlusion settings, original strengths, light emission, and tool requirements are restored. The Asnium lamp emits 15 when lit; the glowstone node emits 10; Overclock emits 6; resource nodes and machine parts emit 1.
- The Asnium pickaxe has 2,652 durability, mining speed 14, enchantability 44, Fortune V on crafting, and Asnium-ingot-only repairs. In 26.2 attribute terms, its +11 damage modifier yields 12 total attack damage, and its +1 speed modifier yields 5 total attack speed.
- Original item rarities, locator-rod durability 250, coal fuel, and Paleberry food behavior are retained. Paleberry uses the original Beryl Nut food definition. The original food stack limit of 128 is represented as 99, 26.2's maximum.
- Decanter progress is 73 ticks. Asphalt and lamp require the correct tool for drops; lamp strength is 1.
- GeckoLib was removed from Gradle and mod metadata because the source has no GeckoLib calls, animated models, or animation resources. JEI remains compile-only and its plugin entrypoint is optional at runtime.

## Verification

All Gradle invocations use Java 25, `--offline`, and `flock /tmp/mcmods-game.lock`.

- Server GameTests cover registrations and recipes; processed structure template placement; resource-node harvest behavior; pickaxe, locator, and conveyor behavior; menu transfer/input/sided-slot rules; machine crafting and inventory persistence; block properties; and player-only Miner MK1 placement.
- Client GameTest opens the Decanter, Miner MK1, and Smelter screens, runs Decanter and Smelter recipes, captures a mid-process progress arrow, and captures the processed resource-node structure in-world. Screenshots are kept under `docs/screenshots/` and must be visually inspected before they are referenced here.
- A dedicated server starts a fresh world and runs `/locate structure minersdream:chunk_ore` to verify world generation. Scratch worlds and logs are removed after verification; `run/resources` is retained.
- `git diff --check` and JSON parsing are also run before commit.

## Original-source limitations

- The Forge source declares a furnace-input block-entity id but has no implementation class; the port does not register a placeholder.
- JEI-present runtime behavior is not covered by the default client test because JEI is optional.
- No license was declared by the original project, so this port does not invent one.

## Final verification record

The command results, exact test counts, screenshot paths, built JAR path and SHA-256, and final Git commit are recorded here after the final verification run.
