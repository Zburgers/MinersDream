package com.minersdream;

import com.minersdream.block.ModContent;
import com.minersdream.recipe.ModRecipes;
import com.minersdream.loot.ModLoot;
import com.minersdream.worldgen.ModWorldgen;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import net.minecraft.core.Registry;

public final class MinersDream implements ModInitializer {
    public static final String MOD_ID = "minersdream";
    public static CreativeModeTab TAB;

    @Override
    public void onInitialize() {
        ModContent.register();
        ModRecipes.register();
        ModLoot.register();
        ModWorldgen.register();
        TAB = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,
                id("minersdream"), CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
                        .title(Component.translatable("itemGroup.minersdream"))
                        .icon(() -> new ItemStack(ModContent.item("asnium_ingot")))
                        .displayItems((parameters, output) -> ModContent.items().forEach(output::accept))
                        .build());
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static ResourceKey<net.minecraft.world.level.block.Block> blockKey(String path) {
        return ResourceKey.create(Registries.BLOCK, id(path));
    }

    public static ResourceKey<net.minecraft.world.item.Item> itemKey(String path) {
        return ResourceKey.create(Registries.ITEM, id(path));
    }
}
