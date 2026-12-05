package com.minersdream.client;

import com.minersdream.machine.ModMachines;
import java.util.Set;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;

public final class MinersDreamClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        MenuScreens.register(ModMachines.decanterMenu(), MachineScreen::new);
        MenuScreens.register(ModMachines.minerMenu(), MachineScreen::new);
        MenuScreens.register(ModMachines.smelterMenu(), MachineScreen::new);
        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipFlag, lines) -> {
            var itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
            if (!itemId.getNamespace().equals("minersdream") || !TOOLTIPS.contains(itemId.getPath())) return;
            lines.add(Minecraft.getInstance().hasShiftDown()
                    ? Component.translatable("tooltip.minersdream." + itemId.getPath())
                    : Component.translatable("tooltip.minersdream.pressShift"));
        });
    }

    private static final Set<String> TOOLTIPS = Set.of(
            "coal", "asphalt", "iron_resource_node", "copper_resource_node", "gold_resource_node",
            "coal_resource_node", "flint_resource_node", "redstone_resource_node", "lapis_resource_node",
            "diamond_resource_node", "emerald_resource_node", "glowstone_resource_node", "quartz_resource_node",
            "ancient_debris_resource_node", "block_teste", "fence", "foundation", "miner_zero", "miner_mk1",
            "overclock", "asnium_pickaxe");
}
