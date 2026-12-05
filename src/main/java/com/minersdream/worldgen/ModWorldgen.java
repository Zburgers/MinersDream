package com.minersdream.worldgen;

import com.minersdream.MinersDream;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public final class ModWorldgen {
    private static final ResourceKey<PlacedFeature> ASNIUM_ORE = ResourceKey.create(Registries.PLACED_FEATURE, MinersDream.id("asnium_ore"));

    private ModWorldgen() {}

    public static void register() {
        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.UNDERGROUND_ORES, ASNIUM_ORE);
    }
}
