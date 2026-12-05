package com.minersdream.test;

import com.minersdream.block.ModContent;
import com.minersdream.machine.ModMachines;
import com.minersdream.recipe.ModRecipes;
import com.minersdream.MinersDream;
import com.minersdream.item.LocateRodItem;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.GameType;
import java.util.List;

public final class MinersDreamGameTests {
    @GameTest
    public void allRegistrationsAndRecipesLoad(GameTestHelper helper) {
        helper.assertTrue(ModContent.items().size() == 48, "All 48 original item registrations should exist");
        String[] miners = {"coal_resource_node", "copper_resource_node", "diamond_resource_node", "emerald_resource_node",
                "flint_resource_node", "glowstone_resource_node", "gold_resource_node", "iron_resource_node",
                "ancient_debris_resource_node", "quartz_resource_node", "redstone_resource_node"};
        net.minecraft.world.item.Item[] products = {Items.COAL, Items.RAW_COPPER, Items.DIAMOND, Items.EMERALD, Items.FLINT,
                Items.GLOWSTONE_DUST, Items.RAW_GOLD, Items.RAW_IRON, Items.NETHERITE_SCRAP, Items.QUARTZ, Items.REDSTONE};
        for (int i = 0; i < miners.length; i++) {
            String name = miners[i];
            var recipe = helper.getLevel().recipeAccess().getRecipeFor(ModRecipes.MINER_TYPE,
                    new SingleRecipeInput(new ItemStack(ModContent.item(name))), helper.getLevel());
            helper.assertTrue(recipe.isPresent(), "Missing miner recipe for " + name);
            ItemStack result = recipe.orElseThrow().value().assemble(new SingleRecipeInput(new ItemStack(ModContent.item(name))));
            helper.assertTrue(result.is(products[i]), "Miner recipe for " + name + " should produce " + products[i]);
        }
        helper.assertTrue(helper.getLevel().recipeAccess().getRecipeFor(ModRecipes.SMELTER_TYPE,
                new SingleRecipeInput(new ItemStack(Items.RAW_IRON)), helper.getLevel()).isPresent(), "Smelter recipe should load");
        SingleRecipeInput rawAsnium = new SingleRecipeInput(new ItemStack(ModContent.item("raw_asnium")));
        helper.assertTrue(helper.getLevel().recipeAccess().getRecipeFor(ModRecipes.DECANTER_TYPE,
                rawAsnium, helper.getLevel()).isPresent(), "Decanter recipe should load");
        var decanterRecipe = helper.getLevel().recipeAccess().getRecipeFor(ModRecipes.DECANTER_TYPE, rawAsnium, helper.getLevel()).orElseThrow();
        helper.assertTrue(decanterRecipe.value().assemble(rawAsnium).getCount() == 4,
                "Original raw Asnium decanter recipe should produce four ingots");

        CraftingInput ingots = CraftingInput.of(3, 3, List.of(
                new ItemStack(ModContent.item("asnium_ingot")), new ItemStack(ModContent.item("asnium_ingot")), new ItemStack(ModContent.item("asnium_ingot")),
                new ItemStack(ModContent.item("asnium_ingot")), new ItemStack(ModContent.item("asnium_ingot")), new ItemStack(ModContent.item("asnium_ingot")),
                new ItemStack(ModContent.item("asnium_ingot")), new ItemStack(ModContent.item("asnium_ingot")), new ItemStack(ModContent.item("asnium_ingot"))));
        helper.assertTrue(helper.getLevel().recipeAccess().getRecipeFor(RecipeType.CRAFTING, ingots, helper.getLevel()).isPresent(),
                "Nine Asnium ingots should craft an Asnium block");
        CraftingInput asniumBlock = CraftingInput.of(3, 3, List.of(
                new ItemStack(ModContent.item("asnium_block")), ItemStack.EMPTY, ItemStack.EMPTY,
                ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY,
                ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY));
        helper.assertTrue(helper.getLevel().recipeAccess().getRecipeFor(RecipeType.CRAFTING, asniumBlock, helper.getLevel()).isPresent(),
                "An Asnium block should craft back into ingots");
        CraftingInput pickaxe = CraftingInput.of(3, 3, List.of(
                new ItemStack(ModContent.item("asnium_block")), new ItemStack(ModContent.item("asnium_block")), new ItemStack(ModContent.item("asnium_block")),
                ItemStack.EMPTY, new ItemStack(Items.OBSIDIAN), ItemStack.EMPTY,
                ItemStack.EMPTY, new ItemStack(Items.OBSIDIAN), ItemStack.EMPTY));
        helper.assertTrue(helper.getLevel().recipeAccess().getRecipeFor(RecipeType.CRAFTING, pickaxe, helper.getLevel()).isPresent(),
                "The Asnium block and obsidian pattern should craft a pickaxe");
        for (String input : new String[] {"asnium_ore", "deepslate_asnium_ore", "raw_asnium"}) {
            SingleRecipeInput oreInput = new SingleRecipeInput(new ItemStack(ModContent.item(input)));
            helper.assertTrue(helper.getLevel().recipeAccess().getRecipeFor(RecipeType.SMELTING, oreInput, helper.getLevel()).isPresent(),
                    "Missing Asnium smelting recipe for " + input);
            helper.assertTrue(helper.getLevel().recipeAccess().getRecipeFor(RecipeType.BLASTING, oreInput, helper.getLevel()).isPresent(),
                    "Missing Asnium blasting recipe for " + input);
        }
        var placedOreKey = net.minecraft.resources.ResourceKey.create(Registries.PLACED_FEATURE,
                com.minersdream.MinersDream.id("asnium_ore"));
        helper.assertTrue(helper.getLevel().registryAccess().lookupOrThrow(Registries.PLACED_FEATURE).get(placedOreKey).isPresent(),
                "Asnium ore placed feature should load into the worldgen registry");
        helper.succeed();
    }

    @GameTest
    public void oreMiningNeedsTheRightToolAndDropsRawAsnium(GameTestHelper helper) {
        BlockPos node = new BlockPos(1, 1, 1);
        BlockPos oreOrigin = new BlockPos(4, 1, 1);
        helper.setBlock(node, ModContent.block("iron_resource_node"));
        helper.assertBlockTag(LocateRodItem.RESOURCE_NODES, node);
        ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
        BlockPos absoluteNode = helper.absolutePos(node);
        player.setPos(absoluteNode.getX() + 0.5, absoluteNode.getY() + 0.5, absoluteNode.getZ() + 0.5);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SHOVEL));
        helper.assertTrue(player.gameMode.destroyBlock(absoluteNode), "Survival players can break the resource node with an incorrect tool");
        helper.assertTrue(!hasDrop(helper.getLevel(), absoluteNode, Items.RAW_IRON), "An incorrect tool should not harvest the resource node");

        helper.setBlock(node, ModContent.block("iron_resource_node"));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_PICKAXE));
        helper.assertTrue(player.gameMode.destroyBlock(absoluteNode), "An iron pickaxe should mine the iron node");
        helper.assertTrue(hasDrop(helper.getLevel(), absoluteNode, Items.RAW_IRON), "Iron node should drop raw iron with a correct tool");

        for (int x = -3; x <= 3; x++) {
            for (int y = -3; y <= 3; y++) {
                for (int z = -3; z <= 3; z++) {
                    helper.setBlock(oreOrigin.offset(x, y, z), Blocks.STONE);
                }
            }
        }
        var configuredOreKey = ResourceKey.create(Registries.CONFIGURED_FEATURE, MinersDream.id("asnium_ore"));
        var configuredOre = helper.getLevel().registryAccess().lookupOrThrow(Registries.CONFIGURED_FEATURE)
                .getOrThrow(configuredOreKey).value();
        helper.assertTrue(configuredOre.place(helper.getLevel(), helper.getLevel().getChunkSource().getGenerator(),
                        RandomSource.create(123456L), helper.absolutePos(oreOrigin)),
                "The configured Asnium ore feature should generate ore in stone");
        BlockPos generatedOre = null;
        for (int x = -3; x <= 3 && generatedOre == null; x++) {
            for (int y = -3; y <= 3 && generatedOre == null; y++) {
                for (int z = -3; z <= 3; z++) {
                    BlockPos candidate = oreOrigin.offset(x, y, z);
                    if (helper.getBlockState(candidate).is(ModContent.block("asnium_ore"))) {
                        generatedOre = candidate;
                        break;
                    }
                }
            }
        }
        helper.assertTrue(generatedOre != null, "Ore feature placement should leave a mineable Asnium ore block");
        helper.assertBlockTag(TagKey.create(Registries.BLOCK, MinersDream.id("ores/asnium")), generatedOre);
        BlockPos absoluteOre = helper.absolutePos(generatedOre);
        player.setPos(absoluteOre.getX() + 0.5, absoluteOre.getY() + 0.5, absoluteOre.getZ() + 0.5);
        helper.assertTrue(player.gameMode.destroyBlock(absoluteOre), "An iron pickaxe should mine generated Asnium ore");
        helper.assertTrue(hasDrop(helper.getLevel(), absoluteOre, ModContent.item("raw_asnium")), "Asnium ore should drop raw Asnium");

        BlockPos silkTouchOre = generatedOre.east();
        helper.setBlock(silkTouchOre, ModContent.block("asnium_ore"));
        var silkTouch = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH);
        ItemStack silkTouchPickaxe = new ItemStack(Items.IRON_PICKAXE);
        silkTouchPickaxe.enchant(silkTouch, 1);
        BlockPos absoluteSilkTouchOre = helper.absolutePos(silkTouchOre);
        player.setPos(absoluteSilkTouchOre.getX() + 0.5, absoluteSilkTouchOre.getY() + 0.5, absoluteSilkTouchOre.getZ() + 0.5);
        player.setItemInHand(InteractionHand.MAIN_HAND, silkTouchPickaxe);
        helper.assertTrue(player.gameMode.destroyBlock(absoluteSilkTouchOre), "Silk Touch should mine Asnium ore");
        helper.assertTrue(hasDrop(helper.getLevel(), absoluteSilkTouchOre, ModContent.item("asnium_ore")),
                "Silk Touch should preserve the Asnium ore block");
        helper.succeed();
    }

    @GameTest
    public void craftedAsniumPickaxeHasFortuneFiveAndTheRegisteredToolStats(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack pickaxe = new ItemStack(ModContent.item("asnium_pickaxe"));
        pickaxe.getItem().onCraftedBy(pickaxe, player);
        var fortune = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE);
        helper.assertTrue(pickaxe.getEnchantments().getLevel(fortune) == 5, "Crafting the Asnium pickaxe should apply Fortune V");
        helper.assertTrue(pickaxe.getMaxDamage() == 2652, "Asnium pickaxe durability should be 2652");
        helper.assertTrue(pickaxe.get(DataComponents.TOOL) != null, "Asnium pickaxe should retain its tool component");
        helper.succeed();
    }

    @GameTest
    public void locatorFindsTheNearestTaggedResourceNode(GameTestHelper helper) {
        BlockPos origin = new BlockPos(1, 1, 1);
        BlockPos nearest = new BlockPos(3, 1, 1);
        helper.setBlock(nearest, ModContent.block("iron_resource_node"));
        helper.setBlock(new BlockPos(10, 1, 1), ModContent.block("gold_resource_node"));
        BlockPos found = LocateRodItem.findNearestResourceNode(helper.getLevel(), helper.absolutePos(origin),
                Vec3.atCenterOf(helper.absolutePos(origin)));
        helper.assertTrue(found != null && found.equals(helper.absolutePos(nearest)), "Locator should select the nearest resource node within 32 blocks");
        helper.succeed();
    }

    @GameTest
    public void asphaltAppliesSpeedTwoWhenSteppedOn(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModContent.block("asphalt"));
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var absolute = helper.absolutePos(pos);
        BlockState state = helper.getBlockState(pos);
        state.getBlock().stepOn(helper.getLevel(), absolute, state, player);
        var speed = player.getEffect(net.minecraft.world.effect.MobEffects.SPEED);
        helper.assertTrue(speed != null && speed.getAmplifier() == 1, "Asphalt should apply Speed II");
        helper.succeed();
    }

    @GameTest(maxTicks = 240)
    public void minerMk1RunsOnPoweredResourceNode(GameTestHelper helper) {
        BlockPos rootPos = new BlockPos(2, 1, 2);
        BlockPos machinePos = rootPos.above();
        helper.setBlock(rootPos, ModContent.block("miner_mk1"));
        helper.assertBlockPresent(ModContent.block("miner_mk1_broca"), rootPos);
        helper.assertBlockPresent(ModContent.block("miner_mk1_motor"), machinePos);
        helper.assertBlockPresent(ModContent.block("miner_mk1_gerenciador_parte2"), rootPos.above(4));
        helper.setBlock(rootPos.below(), ModContent.block("iron_resource_node"));
        helper.setBlock(machinePos.east(), Blocks.REDSTONE_BLOCK);
        BlockPos outputPos = machinePos.east(3).below();
        helper.setBlock(outputPos, Blocks.CHEST);
        ModMachines.MachineEntity machine = helper.getBlockEntity(machinePos, ModMachines.MachineEntity.class);
        helper.runAfterDelay(181, () -> {
            ChestBlockEntity chest = helper.getBlockEntity(outputPos, ChestBlockEntity.class);
            helper.assertTrue(chest.getItem(0).is(Items.RAW_IRON), "Powered miner should transfer raw iron to its connected chest");
            helper.assertTrue(chest.getItem(0).getCount() == 1, "Miner should produce one resource per cycle");
            helper.assertTrue(machine.getItem(0).isEmpty(), "Miner should prefer a connected inventory output");
            helper.succeed();
        });
    }

    @GameTest(maxTicks = 120)
    public void smelterProcessesAndKeepsInventoryAcrossEntityReload(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 2, 2);
        helper.setBlock(pos, ModContent.block("furnace_smelter"));
        ModMachines.MachineEntity machine = helper.getBlockEntity(pos, ModMachines.MachineEntity.class);
        machine.setItem(4, new ItemStack(Items.RAW_IRON));
        machine.setItem(1, new ItemStack(ModContent.item("overclock")));
        helper.runAfterDelay(91, () -> {
            helper.assertTrue(machine.getItem(0).is(Items.IRON_INGOT), "Smelter GUI input should produce an iron ingot");
            var tag = machine.saveWithFullMetadata(helper.getLevel().registryAccess());
            BlockEntity reloaded = BlockEntity.loadStatic(helper.absolutePos(pos), helper.getBlockState(pos), tag,
                    helper.getLevel().registryAccess());
            helper.assertTrue(reloaded instanceof ModMachines.MachineEntity, "Saved machine block entity should reload");
            helper.assertTrue(((ModMachines.MachineEntity) reloaded).getItem(0).is(Items.IRON_INGOT),
                    "Machine output should survive entity save and reload");
            helper.succeed();
        });
    }

    @GameTest(maxTicks = 100)
    public void decanterUsesWaterPickaxeAndRecipeInputs(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 2, 2);
        helper.setBlock(pos, ModContent.block("block_teste"));
        ModMachines.MachineEntity machine = helper.getBlockEntity(pos, ModMachines.MachineEntity.class);
        machine.setItem(0, PotionContents.createItemStack(Items.POTION, Potions.WATER));
        machine.setItem(1, new ItemStack(ModContent.item("raw_asnium")));
        machine.setItem(2, new ItemStack(ModContent.item("asnium_pickaxe")));
        helper.runAfterDelay(73, () -> {
            helper.assertTrue(machine.getItem(3).is(ModContent.item("asnium_ingot")) && machine.getItem(3).getCount() == 4,
                    "Decanter should process raw Asnium into four ingots");
            helper.assertTrue(machine.getItem(0).is(Items.GLASS_BOTTLE), "Water potion should leave an empty bottle");
            helper.assertTrue(machine.getItem(2).getDamageValue() == 1, "Decanter should wear the Asnium pickaxe");
            helper.succeed();
        });
    }

    @GameTest
    public void lampTogglesAndFoodComponentsArePresent(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModContent.block("asnium_lamp"));
        var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(helper.absolutePos(pos)),
                Direction.UP, helper.absolutePos(pos), false);
        helper.getBlockState(pos).useWithoutItem(helper.getLevel(), player, hit);
        helper.assertTrue(helper.getBlockState(pos).getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT),
                "Lamp should toggle on when used");
        helper.assertTrue(ModContent.item("beryl_nut").components().has(DataComponents.CONSUMABLE), "Beryl Nut should retain its status effect");
        helper.assertTrue(ModContent.item("paleberry").components().has(DataComponents.FOOD), "Paleberry should remain food");
        helper.succeed();
    }

    private static boolean hasDrop(ServerLevel level, BlockPos pos, net.minecraft.world.item.Item item) {
        return level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(1.0))
                .stream().anyMatch(entity -> entity.getItem().is(item));
    }
}
