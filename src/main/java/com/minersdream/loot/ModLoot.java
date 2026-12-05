package com.minersdream.loot;

import com.minersdream.MinersDream;
import com.minersdream.block.ModContent;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

public final class ModLoot {
    private ModLoot() {}

    public static void register() {
        Identifier shortGrass = Identifier.withDefaultNamespace("blocks/short_grass");
        Identifier tallGrass = Identifier.withDefaultNamespace("blocks/tall_grass");
        LootTableEvents.MODIFY.register((key, table, source, registries) -> {
            Identifier id = key.identifier();
            if (id.equals(shortGrass) || id.equals(tallGrass)) {
                table.withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(ModContent.item("beryl_nut"))));
            }
        });
    }
}
