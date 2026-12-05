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
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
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
        var placedOreKey = ResourceKey.create(Registries.PLACED_FEATURE, MinersDream.id("asnium_ore"));
        var configuredOreKey = ResourceKey.create(Registries.CONFIGURED_FEATURE, MinersDream.id("asnium_ore"));
        helper.assertTrue(helper.getLevel().registryAccess().lookupOrThrow(Registries.PLACED_FEATURE).get(placedOreKey).isEmpty(),
                "Asnium ore should not have a natural placed feature");
        helper.assertTrue(helper.getLevel().registryAccess().lookupOrThrow(Registries.CONFIGURED_FEATURE).get(configuredOreKey).isEmpty(),
                "Asnium ore should not have a natural configured feature");
        helper.assertTrue(new ItemStack(ModContent.item("asnium_ingot")).is(TagKey.create(Registries.ITEM,
                net.minecraft.resources.Identifier.fromNamespaceAndPath("c", "ingots/asnium"))), "Asnium ingot should have its c: tag");
        helper.assertTrue(ModContent.block("asnium_ore").defaultBlockState().is(TagKey.create(Registries.BLOCK,
                net.minecraft.resources.Identifier.fromNamespaceAndPath("c", "ores/asnium"))), "Asnium ore block should have its c: tag");
        helper.assertTrue(new ItemStack(ModContent.item("raw_asnium")).is(TagKey.create(Registries.ITEM,
                net.minecraft.resources.Identifier.fromNamespaceAndPath("c", "raw_materials/asnium"))), "Raw Asnium should have its c: tag");
        helper.assertTrue(new ItemStack(ModContent.item("asnium_block")).is(TagKey.create(Registries.ITEM,
                net.minecraft.resources.Identifier.fromNamespaceAndPath("c", "storage_blocks/asnium"))), "Asnium block item should have its c: tag");
        helper.succeed();
    }

    @GameTest(maxTicks = 100)
    public void resourceNodeStructureTemplateLoadsAndPlaces(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        var structureKey = ResourceKey.create(Registries.STRUCTURE, MinersDream.id("chunk_ore"));
        var structureSetKey = ResourceKey.create(Registries.STRUCTURE_SET, MinersDream.id("chunk_ore"));
        var poolKey = ResourceKey.create(Registries.TEMPLATE_POOL, MinersDream.id("run_chunk_ore/start_pool"));
        var processorsKey = ResourceKey.create(Registries.PROCESSOR_LIST, MinersDream.id("randomize_stonebrick"));
        helper.assertTrue(registries.lookupOrThrow(Registries.STRUCTURE).get(structureKey).isPresent(),
                "Resource node jigsaw structure should register");
        helper.assertTrue(registries.lookupOrThrow(Registries.STRUCTURE_SET).get(structureSetKey).isPresent(),
                "Resource node structure set should register for world generation");
        helper.assertTrue(registries.lookupOrThrow(Registries.TEMPLATE_POOL).get(poolKey).isPresent(),
                "Resource node start template pool should register");
        helper.assertTrue(registries.lookupOrThrow(Registries.PROCESSOR_LIST).get(processorsKey).isPresent(),
                "Resource node structure processor list should register");

        var template = helper.getLevel().getStructureManager().get(MinersDream.id("chunk_node"));
        helper.assertTrue(template.isPresent(), "Moved structure template should load from structure/chunk_node.nbt");
        var structureTemplate = template.orElseThrow();
        BlockPos origin = helper.absolutePos(new BlockPos(1, 1, 1));
        var processors = registries.lookupOrThrow(Registries.PROCESSOR_LIST).getOrThrow(processorsKey).value().list();
        StructurePlaceSettings placementSettings = new StructurePlaceSettings().setIgnoreEntities(true);
        processors.forEach(placementSettings::addProcessor);
        boolean placed = structureTemplate.placeInWorld(helper.getLevel(), origin, origin,
                placementSettings, RandomSource.create(7262L), Block.UPDATE_ALL);
        helper.assertTrue(placed, "Resource node NBT template should place in the GameTest world");

        boolean foundNode = false;
        var size = structureTemplate.getSize();
        for (int x = 0; x < size.getX() && !foundNode; x++) {
            for (int y = 0; y < size.getY() && !foundNode; y++) {
                for (int z = 0; z < size.getZ(); z++) {
                    if (helper.getLevel().getBlockState(origin.offset(x, y, z)).is(LocateRodItem.RESOURCE_NODES)) {
                        foundNode = true;
                        break;
                    }
                }
            }
        }
        helper.assertTrue(foundNode, "Placed resource node structure should contain a tagged node block");
        helper.succeed();
    }

    @GameTest
    public void resourceNodesCannotBeHarvestedAndAsniumOreStillDrops(GameTestHelper helper) {
        BlockPos node = new BlockPos(1, 1, 1);
        helper.setBlock(node, ModContent.block("iron_resource_node"));
        helper.assertBlockTag(LocateRodItem.RESOURCE_NODES, node);
        helper.assertFalse(helper.getBlockState(node).is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE),
                "Resource nodes should remain outside vanilla pickaxe-mineable tags");
        ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
        BlockPos absoluteNode = helper.absolutePos(node);
        player.setPos(absoluteNode.getX() + 0.5, absoluteNode.getY() + 0.5, absoluteNode.getZ() + 0.5);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_PICKAXE));
        helper.assertTrue(player.gameMode.destroyBlock(absoluteNode), "Survival players can break the resource node block");
        helper.assertFalse(hasAnyDrop(helper.getLevel(), absoluteNode),
                "Even a pickaxe should not harvest an original resource node");

        BlockPos ore = new BlockPos(4, 1, 1);
        helper.setBlock(ore, ModContent.block("asnium_ore"));
        helper.assertBlockTag(TagKey.create(Registries.BLOCK, MinersDream.id("ores/asnium")), ore);
        BlockPos absoluteOre = helper.absolutePos(ore);
        player.setPos(absoluteOre.getX() + 0.5, absoluteOre.getY() + 0.5, absoluteOre.getZ() + 0.5);
        helper.assertTrue(player.gameMode.destroyBlock(absoluteOre), "An iron pickaxe should mine placed Asnium ore");
        helper.assertTrue(hasDrop(helper.getLevel(), absoluteOre, ModContent.item("raw_asnium")), "Asnium ore should drop raw Asnium");

        BlockPos silkTouchOre = ore.east();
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
        var attributes = pickaxe.get(DataComponents.ATTRIBUTE_MODIFIERS);
        double damageModifier = attributes.modifiers().stream()
                .filter(entry -> entry.attribute().is(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE))
                .findFirst().orElseThrow().modifier().amount();
        double speedModifier = attributes.modifiers().stream()
                .filter(entry -> entry.attribute().is(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED))
                .findFirst().orElseThrow().modifier().amount();
        helper.assertTrue(damageModifier == 11.0 && speedModifier == 1.0,
                "Pickaxe modifiers should yield 12 total attack damage and 5 total attack speed");
        var repairable = pickaxe.get(DataComponents.REPAIRABLE);
        helper.assertTrue(repairable != null && repairable.isValidRepairItem(new ItemStack(ModContent.item("asnium_ingot"))),
                "Only the Asnium ingot tag should repair the pickaxe");
        helper.assertFalse(repairable.isValidRepairItem(new ItemStack(Items.EMERALD)),
                "Emerald should not repair the pickaxe");
        helper.assertTrue(ModContent.item("asnium_pickaxe").components().get(DataComponents.RARITY) == net.minecraft.world.item.Rarity.EPIC,
                "Asnium pickaxe should retain its original Epic rarity");
        ItemStack locator = new ItemStack(ModContent.item("locate_rod"));
        helper.assertTrue(locator.getMaxDamage() == 250
                        && locator.get(DataComponents.RARITY) == net.minecraft.world.item.Rarity.RARE,
                "Locate rod should retain its original 250 durability and final Rare rarity");
        helper.succeed();
    }

    @GameTest
    public void locatorFindsTheNearestTaggedResourceNode(GameTestHelper helper) {
        BlockPos origin = new BlockPos(1, 1, 1);
        BlockPos nearest = new BlockPos(3, 1, 1);
        helper.setBlock(nearest, ModContent.block("iron_resource_node"));
        helper.setBlock(new BlockPos(10, 1, 1), ModContent.block("gold_resource_node"));
        BlockPos absoluteOrigin = helper.absolutePos(origin);
        BlockPos absoluteNearest = helper.absolutePos(nearest);
        BlockPos found = LocateRodItem.findNearestResourceNode(helper.getLevel(), absoluteOrigin, Vec3.atCenterOf(absoluteOrigin));
        helper.assertTrue(found != null && found.equals(absoluteNearest), "Locator should select the nearest resource node within 32 blocks");

        BlockPos remoteOrigin = helper.absolutePos(origin.offset(256, 0, 256));
        BlockPos remoteNode = remoteOrigin.east(2);
        helper.getLevel().setBlock(remoteNode, ModContent.block("iron_resource_node").defaultBlockState(), Block.UPDATE_ALL);
        List<Long> chunksNotLoadedBefore = new java.util.ArrayList<>();
        for (int chunkX = Math.floorDiv(remoteOrigin.getX() - 32, 16); chunkX <= Math.floorDiv(remoteOrigin.getX() + 32, 16); chunkX++) {
            for (int chunkZ = Math.floorDiv(remoteOrigin.getZ() - 32, 16); chunkZ <= Math.floorDiv(remoteOrigin.getZ() + 32, 16); chunkZ++) {
                if (!helper.getLevel().hasChunk(chunkX, chunkZ)) chunksNotLoadedBefore.add(net.minecraft.world.level.ChunkPos.pack(chunkX, chunkZ));
            }
        }
        helper.assertTrue(!chunksNotLoadedBefore.isEmpty(), "Locator test should include unloaded chunks in its scan radius");
        BlockPos remoteFound = LocateRodItem.findNearestResourceNode(helper.getLevel(), remoteOrigin, Vec3.atCenterOf(remoteOrigin));
        helper.assertTrue(remoteFound != null && remoteFound.distToCenterSqr(Vec3.atCenterOf(remoteOrigin)) <= 4.0,
                "Locator should find a resource node in a loaded chunk without loading farther chunks");
        for (long chunk : chunksNotLoadedBefore) {
            helper.assertFalse(helper.getLevel().hasChunk(net.minecraft.world.level.ChunkPos.getX(chunk),
                    net.minecraft.world.level.ChunkPos.getZ(chunk)), "Locator must not load chunks while scanning");
        }

        helper.succeed();
    }

    @GameTest(maxTicks = 40)
    public void conveyorMovesAndCentersItemsByFacing(GameTestHelper helper) {
        BlockPos horizontalPos = new BlockPos(1, 1, 1);
        BlockState horizontal = ModContent.block("horizontal_conveior").defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.EAST);
        helper.setBlock(horizontalPos, horizontal);
        BlockPos absoluteHorizontal = helper.absolutePos(horizontalPos);
        ItemEntity moving = new ItemEntity(helper.getLevel(), absoluteHorizontal.getX() + 0.2,
                absoluteHorizontal.getY() + 0.25, absoluteHorizontal.getZ() + 0.2, new ItemStack(Items.STONE), 0, 0, 0);
        helper.getLevel().addFreshEntity(moving);
        horizontal.getBlock().stepOn(helper.getLevel(), absoluteHorizontal, horizontal, moving);
        helper.assertTrue(moving.getDeltaMovement().x > 0, "East-facing horizontal conveyor should push east");
        helper.assertTrue(Math.abs(moving.getZ() - (absoluteHorizontal.getZ() + 0.5)) < 0.001,
                "Horizontal conveyor should center the item on its travel axis");
        helper.assertTrue(moving.hasPickUpDelay(), "Conveyor should delay item pickup");
        double startX = moving.getX();

        BlockPos diagonalPos = new BlockPos(3, 1, 1);
        BlockState diagonal = ModContent.block("diagonal_conveior").defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.EAST);
        helper.setBlock(diagonalPos, diagonal);
        BlockPos absoluteDiagonal = helper.absolutePos(diagonalPos);
        ItemEntity lifted = new ItemEntity(helper.getLevel(), absoluteDiagonal.getX() + 0.5,
                absoluteDiagonal.getY() + 0.25, absoluteDiagonal.getZ() + 0.2, new ItemStack(Items.STONE), 0, 0, 0);
        diagonal.getBlock().stepOn(helper.getLevel(), absoluteDiagonal, diagonal, lifted);
        helper.assertTrue(Math.abs(lifted.getZ() - (absoluteDiagonal.getZ() + 0.5)) < 0.001
                        && lifted.getY() > absoluteDiagonal.getY() + 0.25,
                "Diagonal conveyor should center and lift the item");

        BlockPos cornerPos = new BlockPos(5, 1, 1);
        BlockState corner = ModContent.block("coner_conveior").defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.EAST);
        helper.setBlock(cornerPos, corner);
        BlockPos absoluteCorner = helper.absolutePos(cornerPos);
        ItemEntity turning = new ItemEntity(helper.getLevel(), absoluteCorner.getX() + 0.5,
                absoluteCorner.getY() + 0.25, absoluteCorner.getZ() + 0.2, new ItemStack(Items.STONE), 0, 0, 0);
        corner.getBlock().stepOn(helper.getLevel(), absoluteCorner, corner, turning);
        helper.assertTrue(turning.getDeltaMovement().z > 0, "East-facing corner conveyor should turn a south-side item south");
        helper.runAfterDelay(5, () -> {
            helper.assertTrue(moving.getX() > startX, "Item should move in the conveyor's facing direction");
            helper.succeed();
        });
    }

    @GameTest
    public void machineMenusShiftClickAndEnforceSlotRules(GameTestHelper helper) {
        ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
        BlockPos decanterPos = new BlockPos(1, 1, 1);
        helper.setBlock(decanterPos, ModContent.block("block_teste"));
        ModMachines.MachineEntity decanter = helper.getBlockEntity(decanterPos, ModMachines.MachineEntity.class);
        var decanterMenu = (ModMachines.MachineMenu) decanter.createMenu(1, player.getInventory(), player);
        helper.assertFalse(decanterMenu.getSlot(3).mayPlace(new ItemStack(ModContent.item("asnium_ingot"))),
                "Decanter output slot should reject inserted items");
        helper.assertTrue(decanterMenu.getSlot(0).mayPlace(PotionContents.createItemStack(Items.POTION, Potions.WATER)),
                "Decanter potion slot should accept a water potion");
        helper.assertTrue(decanterMenu.getSlot(1).mayPlace(new ItemStack(ModContent.item("raw_asnium"))),
                "Decanter input should accept Raw Asnium");
        helper.assertFalse(decanterMenu.getSlot(1).mayPlace(new ItemStack(Items.STONE)),
                "Decanter input should reject unrelated items");
        helper.assertTrue(decanter.getSlotsForFace(Direction.NORTH).length == 4
                        && decanter.canPlaceItemThroughFace(1, new ItemStack(ModContent.item("raw_asnium")), Direction.NORTH)
                        && decanter.canPlaceItemThroughFace(3, new ItemStack(ModContent.item("asnium_ingot")), Direction.NORTH),
                "Sided inventory access should preserve the original unrestricted item-handler slots");
        player.getInventory().setItem(9, new ItemStack(ModContent.item("raw_asnium"), 2));
        ItemStack movedToMachine = decanterMenu.quickMoveStack(player, 4);
        helper.assertTrue(movedToMachine.getCount() == 2 && decanter.getItem(1).getCount() == 2
                        && player.getInventory().getItem(9).isEmpty(),
                "Shift-click should transfer player items into a valid machine input");
        decanter.setItem(3, new ItemStack(ModContent.item("asnium_ingot"), 4));
        decanterMenu.quickMoveStack(player, 3);
        boolean foundOutput = false;
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.is(ModContent.item("asnium_ingot")) && stack.getCount() == 4) foundOutput = true;
        }
        helper.assertTrue(decanter.getItem(3).isEmpty() && foundOutput,
                "Shift-click should transfer machine output to the player inventory");

        BlockPos minerPos = new BlockPos(5, 1, 1);
        helper.setBlock(minerPos, ModContent.block("miner_mk1_motor"));
        ModMachines.MachineEntity miner = helper.getBlockEntity(minerPos, ModMachines.MachineEntity.class);
        var minerMenu = (ModMachines.MachineMenu) miner.createMenu(2, player.getInventory(), player);
        helper.assertFalse(minerMenu.getSlot(0).mayPlace(new ItemStack(Items.RAW_IRON)), "Miner result slot should reject insertion");
        helper.assertTrue(minerMenu.getSlot(1).mayPlace(new ItemStack(ModContent.item("overclock"))), "Upgrade slot should accept Overclock");
        helper.assertFalse(minerMenu.getSlot(1).mayPlace(new ItemStack(Items.STONE)), "Upgrade slot should reject unrelated items");
        helper.assertTrue(minerMenu.getSlot(1).getMaxStackSize(new ItemStack(ModContent.item("overclock"))) == 1,
                "Upgrade slot should limit stacks to one");

        BlockPos smelterPos = new BlockPos(9, 1, 1);
        helper.setBlock(smelterPos, ModContent.block("furnace_smelter"));
        ModMachines.MachineEntity smelter = helper.getBlockEntity(smelterPos, ModMachines.MachineEntity.class);
        var smelterMenu = (ModMachines.MachineMenu) smelter.createMenu(3, player.getInventory(), player);
        helper.assertFalse(smelterMenu.getSlot(0).mayPlace(new ItemStack(Items.IRON_INGOT)), "Smelter result slot should reject insertion");
        helper.assertTrue(smelterMenu.getSlot(4).mayPlace(new ItemStack(Items.RAW_IRON)), "Smelter input should accept Raw Iron");
        helper.assertTrue(smelter.getSlotsForFace(Direction.UP).length == 5
                        && smelter.getSlotsForFace(Direction.DOWN).length == 5
                        && smelter.canTakeItemThroughFace(0, new ItemStack(Items.IRON_INGOT), Direction.DOWN),
                "Machine automation should expose the original inventory from every side");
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
        ModContent.block("miner_mk1").setPlacedBy(helper.getLevel(), helper.absolutePos(rootPos),
                helper.getBlockState(rootPos), helper.makeMockPlayer(GameType.SURVIVAL),
                new ItemStack(ModContent.block("miner_mk1").asItem()));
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
        var berylFood = ModContent.item("beryl_nut").components().get(DataComponents.FOOD);
        var paleberryFood = ModContent.item("paleberry").components().get(DataComponents.FOOD);
        helper.assertTrue(berylFood.equals(paleberryFood) && berylFood.nutrition() == 4
                        && Math.abs(berylFood.saturation() - 2.4F) < 0.001,
                "Paleberry should use the original Beryl Nut food stats");
        helper.assertTrue(new ItemStack(ModContent.item("beryl_nut")).getMaxStackSize() == 99
                        && new ItemStack(ModContent.item("paleberry")).getMaxStackSize() == 99,
                "The two original 128-item food stacks should use the 26.2 maximum of 99");
        helper.assertTrue(ModContent.item("coal").components().get(DataComponents.RARITY) == net.minecraft.world.item.Rarity.UNCOMMON,
                "Coal should retain its original Uncommon rarity");
        helper.succeed();
    }

    @GameTest
    public void partialBlocksKeepShapesOcclusionLightAndToolRequirements(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        BlockState decanter = ModContent.block("block_teste").defaultBlockState();
        BlockState conveyor = ModContent.block("horizontal_conveior").defaultBlockState();
        BlockState overclock = ModContent.block("overclock").defaultBlockState();
        helper.assertFalse(decanter.canOcclude(), "Decanter should not occlude adjacent faces");
        helper.assertTrue(Math.abs(decanter.getShape(helper.getLevel(), helper.absolutePos(pos)).bounds().maxY - 0.5) < 0.001,
                "Decanter selection shape should retain its half-block height");
        helper.assertTrue(Math.abs(conveyor.getShape(helper.getLevel(), helper.absolutePos(pos)).bounds().maxY - 0.25) < 0.001,
                "Horizontal conveyor shape should retain its quarter-block height");
        helper.assertTrue(overclock.getLightEmission() == 6, "Overclock should emit light level 6");
        helper.assertTrue(ModContent.block("glowstone_resource_node").defaultBlockState().getLightEmission() == 10,
                "Glowstone resource node should emit light level 10");
        helper.assertTrue(ModContent.block("iron_resource_node").defaultBlockState().getLightEmission() == 1
                        && ModContent.block("miner_mk1_motor").defaultBlockState().getLightEmission() == 1,
                "Resource nodes and miner parts should emit light level 1");
        helper.assertTrue(ModContent.block("asphalt").defaultBlockState().requiresCorrectToolForDrops()
                        && ModContent.block("asnium_lamp").defaultBlockState().requiresCorrectToolForDrops(),
                "Asphalt and the lamp should require the correct tool for drops");
        helper.assertTrue(!ModContent.block("miner_mk1_separador").defaultBlockState().canOcclude()
                        && ModContent.block("miner_mk1_motor").defaultBlockState().getShape(helper.getLevel(), helper.absolutePos(pos)).bounds().minX < -0.27
                        && ModContent.block("miner_mk1_separador").defaultBlockState().getShape(helper.getLevel(), helper.absolutePos(pos)).bounds().maxY > 1.79,
                "Miner MK1 pieces should retain their directional partial collision shapes");
        helper.assertTrue(!ModContent.block("furnace_input").defaultBlockState().canOcclude()
                        && ModContent.block("furnace_input").defaultBlockState().getShape(helper.getLevel(), helper.absolutePos(pos)).bounds().maxY > 1.3,
                "Furnace input should retain its partial shape above the block");
        helper.assertTrue(Math.abs(ModContent.block("block_teste").defaultBlockState().getDestroySpeed(helper.getLevel(), helper.absolutePos(pos)) - 0.1F) < 0.001
                        && Math.abs(ModContent.block("fence").defaultBlockState().getDestroySpeed(helper.getLevel(), helper.absolutePos(pos)) - 0.1F) < 0.001
                        && Math.abs(ModContent.block("fence_vertical").defaultBlockState().getDestroySpeed(helper.getLevel(), helper.absolutePos(pos)) - 0.1F) < 0.001,
                "Decanter and fence strengths should match the original 0.1");
        helper.assertTrue(Math.abs(ModContent.block("horizontal_conveior").defaultBlockState().getDestroySpeed(helper.getLevel(), helper.absolutePos(pos)) - 1.5F) < 0.001
                        && Math.abs(ModContent.block("miner_mk1").defaultBlockState().getDestroySpeed(helper.getLevel(), helper.absolutePos(pos)) - 1.5F) < 0.001
                        && Math.abs(ModContent.block("foundation").defaultBlockState().getDestroySpeed(helper.getLevel(), helper.absolutePos(pos)) - 0.7F) < 0.001
                        && Math.abs(ModContent.block("asphalt").defaultBlockState().getDestroySpeed(helper.getLevel(), helper.absolutePos(pos)) - 1.0F) < 0.001
                        && Math.abs(ModContent.block("asnium_lamp").defaultBlockState().getDestroySpeed(helper.getLevel(), helper.absolutePos(pos)) - 1.0F) < 0.001
                        && Math.abs(ModContent.block("miner_mk1_motor").defaultBlockState().getDestroySpeed(helper.getLevel(), helper.absolutePos(pos)) - 10.0F) < 0.001,
                "Conveyors, miner parts, foundation, asphalt, and lamp strengths should match the original");
        helper.succeed();
    }

    @GameTest
    public void minerMultiblockOnlyBuildsAfterPlayerPlacement(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        BlockState minerState = ModContent.block("miner_mk1").defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH);
        helper.setBlock(pos, minerState);
        helper.assertBlockPresent(ModContent.block("miner_mk1"), pos);
        helper.assertFalse(helper.getBlockState(pos.above()).is(ModContent.block("miner_mk1_motor")),
                "World or structure placement should not trigger the multiblock");
        BlockPos absolutePos = helper.absolutePos(pos);
        ModContent.block("miner_mk1").setPlacedBy(helper.getLevel(), absolutePos, minerState, null, ItemStack.EMPTY);
        helper.assertFalse(helper.getBlockState(pos.above()).is(ModContent.block("miner_mk1_motor")),
                "Non-player placement should not trigger the multiblock");
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ModContent.block("miner_mk1").setPlacedBy(helper.getLevel(), absolutePos, minerState, player,
                new ItemStack(ModContent.block("miner_mk1").asItem()));
        helper.assertBlockPresent(ModContent.block("miner_mk1_broca"), pos);
        helper.assertBlockPresent(ModContent.block("miner_mk1_motor"), pos.above());
        helper.assertBlockPresent(ModContent.block("miner_mk1_gerenciador_parte2"), pos.above(4));
        helper.succeed();
    }

    private static boolean hasDrop(ServerLevel level, BlockPos pos, net.minecraft.world.item.Item item) {
        return level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(1.0))
                .stream().anyMatch(entity -> entity.getItem().is(item));
    }

    private static boolean hasAnyDrop(ServerLevel level, BlockPos pos) {
        return !level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(1.0)).isEmpty();
    }
}
