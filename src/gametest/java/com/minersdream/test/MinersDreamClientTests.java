package com.minersdream.test;

import com.minersdream.block.ModContent;
import com.minersdream.client.MachineScreen;
import com.minersdream.machine.ModMachines;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.block.Block;

public final class MinersDreamClientTests implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (var singleplayer = context.worldBuilder().setUseConsistentSettings(true).create()) {
            context.waitFor(client -> client.player != null && client.level != null);
            verifyScreen(context, singleplayer, ModMachines.Kind.DECANTER, "minersdream-decanter-screen");
            verifyScreen(context, singleplayer, ModMachines.Kind.MINER, "minersdream-miner-screen");
            verifyScreen(context, singleplayer, ModMachines.Kind.SMELTER, "minersdream-smelter-screen");
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
    }

    private static void verifyScreen(ClientGameTestContext context, TestSingleplayerContext singleplayer,
            ModMachines.Kind kind, String screenshot) throws Exception {
        BlockPos machinePos = singleplayer.getServer().computeOnServer(server -> {
            ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
            ServerLevel level = (ServerLevel) player.level();
            BlockPos rootPos = new BlockPos(4 + kind.ordinal() * 8, 100, 4);
            BlockPos blockPos;
            if (kind == ModMachines.Kind.MINER) {
                level.setBlock(rootPos, ModContent.block("miner_mk1").defaultBlockState(), Block.UPDATE_ALL);
                blockPos = rootPos.above();
            } else {
                String block = kind == ModMachines.Kind.DECANTER ? "block_teste" : "furnace_smelter";
                level.setBlock(rootPos, ModContent.block(block).defaultBlockState(), Block.UPDATE_ALL);
                blockPos = rootPos;
            }

            player.setPos(blockPos.getX() + 0.5, blockPos.getY() + 1.0, blockPos.getZ() + 0.5);
            player.getInventory().setItem(9, ItemStack.EMPTY);
            player.getInventory().setItem(10, ItemStack.EMPTY);
            player.getInventory().setItem(11, ItemStack.EMPTY);
            if (kind == ModMachines.Kind.DECANTER) {
                player.getInventory().setItem(9, PotionContents.createItemStack(Items.POTION, Potions.WATER));
                player.getInventory().setItem(10, new ItemStack(ModContent.item("raw_asnium")));
                player.getInventory().setItem(11, new ItemStack(ModContent.item("asnium_pickaxe")));
            } else if (kind == ModMachines.Kind.SMELTER) {
                player.getInventory().setItem(9, new ItemStack(Items.RAW_IRON));
                player.getInventory().setItem(10, new ItemStack(ModContent.item("overclock")));
            }

            if (!(level.getBlockEntity(blockPos) instanceof MenuProvider provider)) {
                throw new AssertionError("Machine block should expose its menu provider: " + kind);
            }
            player.openMenu(provider);
            return blockPos;
        });

        context.waitFor(client -> client.gui.screen() instanceof MachineScreen screen && screen.machineKind() == kind);
        context.runOnClient(client -> {
            if (!(client.gui.screen() instanceof MachineScreen screen) || screen.machineKind() != kind) {
                Object activeScreen = client.gui.screen();
                throw new AssertionError("Expected " + kind + " machine screen, found "
                        + (activeScreen instanceof MachineScreen screen ? screen.machineKind() : activeScreen));
            }
            if (screen.width < 320 || screen.height < 240) {
                throw new AssertionError("Machine screen should be rendered at a useful GUI size");
            }
        });

        if (kind == ModMachines.Kind.DECANTER) {
            clickMenuSlot(singleplayer, 4);
            clickMenuSlot(singleplayer, 0);
            clickMenuSlot(singleplayer, 5);
            clickMenuSlot(singleplayer, 1);
            clickMenuSlot(singleplayer, 6);
            clickMenuSlot(singleplayer, 2);
            context.waitTicks(73);
            int output = singleplayer.getServer().computeOnServer(server ->
                    ((ModMachines.MachineEntity) server.overworld().getBlockEntity(machinePos)).getItem(3).getCount());
            if (output != 4) throw new AssertionError("Decanter GUI should produce four Asnium ingots, found " + output);
        } else if (kind == ModMachines.Kind.SMELTER) {
            clickMenuSlot(singleplayer, 5);
            clickMenuSlot(singleplayer, 4);
            clickMenuSlot(singleplayer, 6);
            clickMenuSlot(singleplayer, 1);
            context.waitTicks(91);
            boolean smelted = singleplayer.getServer().computeOnServer(server -> {
                var machine = (ModMachines.MachineEntity) server.overworld().getBlockEntity(machinePos);
                return machine.getItem(0).is(Items.IRON_INGOT);
            });
            if (!smelted) throw new AssertionError("Smelter GUI should show its iron ingot output");
        }

        context.takeScreenshot(screenshot);
    }

    private static void clickMenuSlot(TestSingleplayerContext singleplayer, int slot) throws Exception {
        singleplayer.getServer().runOnServer(server -> {
            ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
            if (!(player.containerMenu instanceof ModMachines.MachineMenu menu)) {
                throw new AssertionError("Machine GUI menu should be open before clicking slots");
            }
            menu.clicked(slot, 0, ContainerInput.PICKUP, player);
        });
    }
}
