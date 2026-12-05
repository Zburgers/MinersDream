package com.minersdream.client;

import com.minersdream.MinersDream;
import com.minersdream.machine.ModMachines;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public final class MachineScreen extends AbstractContainerScreen<ModMachines.MachineMenu> {
    private final Identifier background;

    public MachineScreen(ModMachines.MachineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, imageHeight(menu.kind()));
        this.background = MinersDream.id("textures/gui/" + switch (menu.kind()) {
            case DECANTER -> "block_teste.png";
            case MINER -> "miner_gui.png";
            case SMELTER -> "furnace_gui.png";
        });
    }

    @Override public void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, background, leftPos, topPos,
                0, 0, imageWidth, imageHeight, 256, 256);
        if (menu.isCrafting()) {
            int arrowU = menu.kind() == ModMachines.Kind.DECANTER ? 176 : 8;
            graphics.blit(RenderPipelines.GUI_TEXTURED, background, leftPos + 102, topPos + 41,
                    arrowU, 0, 8, menu.scaledProgress(), 256, 256);
        }
        super.extractContents(graphics, mouseX, mouseY, partialTick);
    }

    public ModMachines.Kind machineKind() { return menu.kind(); }

    private static int imageHeight(ModMachines.Kind kind) {
        return switch (kind) {
            case DECANTER -> 166;
            case MINER -> 221;
            case SMELTER -> 226;
        };
    }
}
