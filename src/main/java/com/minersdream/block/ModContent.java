package com.minersdream.block;

import com.minersdream.MinersDream;
import com.minersdream.item.AsniumPickaxeItem;
import com.minersdream.machine.ModMachines;
import com.minersdream.item.LocateRodItem;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.MenuProvider;
import net.minecraft.network.chat.Component;
import net.fabricmc.fabric.api.registry.FuelValueEvents;

public final class ModContent {
    private static final LinkedHashMap<String, Block> BLOCKS = new LinkedHashMap<>();
    private static final LinkedHashMap<String, Item> ITEMS = new LinkedHashMap<>();
    private static final List<String> DIRECTIONAL = List.of(
            "block_teste", "fence_vertical", "fence", "miner_zero", "miner_mk1", "miner_mk1_separador",
            "miner_mk1_vacum", "miner_mk1_broca", "miner_mk1_back", "miner_mk1_motor",
            "miner_mk1_plataforma", "miner_mk1_gerenciador_parte1", "miner_mk1_gerenciador_parte2",
            "furnace_aquecedor_parte1", "furnace_aquecedor_parte2", "furnace_ejetor", "furnace_input",
            "furnace_smelter", "furnace_tubes", "horizontal_conveior", "diagonal_conveior", "coner_conveior");
    private static final List<String> BLOCK_IDS = List.of(
            "asnium_block", "asnium_ore", "deepslate_asnium_ore", "asphalt", "asnium_lamp",
            "iron_resource_node", "copper_resource_node", "gold_resource_node", "redstone_resource_node",
            "lapis_resource_node", "coal_resource_node", "diamond_resource_node", "emerald_resource_node",
            "quartz_resource_node", "glowstone_resource_node", "ancient_debris_resource_node", "flint_resource_node",
            "block_teste", "fence_vertical", "fence", "foundation", "miner_zero", "miner_mk1", "overclock",
            "miner_mk1_separador", "miner_mk1_vacum", "miner_mk1_broca", "miner_mk1_back", "miner_mk1_motor",
            "miner_mk1_plataforma", "miner_mk1_gerenciador_parte1", "miner_mk1_gerenciador_parte2",
            "furnace_aquecedor_parte1", "furnace_aquecedor_parte2", "furnace_ejetor", "furnace_input",
            "furnace_smelter", "furnace_tubes", "horizontal_conveior", "diagonal_conveior", "coner_conveior");

    private ModContent() {}

    public static void register() {
        for (String name : BLOCK_IDS) {
            BlockBehaviour.Properties properties = blockProperties(name);
            Block block;
            if (name.equals("asnium_lamp")) block = new LampBlock(properties);
            else if (name.equals("asphalt")) block = new AsphaltBlock(properties);
            else if (name.equals("miner_mk1")) block = new MinerBaseBlock(properties);
            else if (name.equals("horizontal_conveior")) block = new ConveyorBlock(properties, name);
            else if (name.equals("diagonal_conveior")) block = new ConveyorBlock(properties, name);
            else if (name.equals("coner_conveior")) block = new ConveyorBlock(properties, name);
            else if (machineKind(name) != null) block = new MachineBlock(properties, machineKind(name));
            else if (DIRECTIONAL.contains(name)) block = new ShapedFacingBlock(properties, name);
            else if (name.equals("overclock")) block = new ShapedBlock(properties, name);
            else block = new Block(properties);
            Registry.register(BuiltInRegistries.BLOCK, MinersDream.id(name), block);
            BLOCKS.put(name, block);
            Item item = new BlockItem(block, new Item.Properties().setId(MinersDream.itemKey(name)));
            Registry.register(BuiltInRegistries.ITEM, MinersDream.id(name), item);
            ITEMS.put(name, item);
        }

        registerItem("asnium_ingot", new Item.Properties().rarity(Rarity.RARE));
        registerItem("raw_asnium", new Item.Properties());
        Item.Properties pickaxeProperties = new Item.Properties().pickaxe(
                new ToolMaterial(net.minecraft.tags.BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 2652, 14.0F, 10.0F, 44,
                        net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM,
                                MinersDream.id("asnium_pickaxe_repairs"))), 1.0F, 1.0F);
        registerItem("asnium_pickaxe", pickaxeProperties,
                new AsniumPickaxeItem(pickaxeProperties.rarity(Rarity.EPIC).setId(MinersDream.itemKey("asnium_pickaxe"))));
        Item.Properties locatorProperties = new Item.Properties().rarity(Rarity.RARE).durability(250)
                .setId(MinersDream.itemKey("locate_rod"));
        registerItem("locate_rod", locatorProperties, new LocateRodItem(locatorProperties));
        registerItem("beryl_nut", food(4, 0.3F,
                new net.minecraft.world.effect.MobEffectInstance(MobEffects.HEALTH_BOOST, 6000, 1))
                .rarity(Rarity.UNCOMMON).stacksTo(99));
        registerItem("paleberry", food(4, 0.3F,
                new net.minecraft.world.effect.MobEffectInstance(MobEffects.HEALTH_BOOST, 6000, 1))
                .rarity(Rarity.UNCOMMON).stacksTo(99));
        registerItem("coal", new Item.Properties().rarity(Rarity.UNCOMMON));
        FuelValueEvents.BUILD.register((values, context) -> values.add(item("coal"), 6400));
        ModMachines.register();
    }

    private static BlockBehaviour.Properties blockProperties(String name) {
        Block template = name.equals("deepslate_asnium_ore") ? Blocks.DEEPSLATE
                : name.endsWith("_ore") || name.endsWith("_resource_node") ? Blocks.DEEPSLATE : Blocks.STONE;
        float strength = switch (name) {
            case "block_teste", "fence", "fence_vertical" -> 0.1F;
            case "foundation" -> 0.7F;
            case "asphalt", "asnium_lamp" -> 1.0F;
            case "miner_zero", "miner_mk1", "overclock", "horizontal_conveior", "diagonal_conveior", "coner_conveior" -> 1.5F;
            default -> name.endsWith("_resource_node") || name.startsWith("miner_mk1_") || name.startsWith("furnace_")
                    ? 10.0F : 2.0F;
        };
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.ofFullCopy(template).strength(strength);
        if (name.endsWith("_resource_node") || name.endsWith("_ore") || name.equals("asnium_block")
                || name.equals("asphalt") || name.equals("asnium_lamp") || name.equals("miner_zero")
                || name.equals("foundation")) {
            properties.requiresCorrectToolForDrops();
        }
        if (name.equals("asnium_lamp")) properties.lightLevel(state -> state.getValue(BlockStateProperties.LIT) ? 15 : 0);
        else if (name.equals("glowstone_resource_node")) properties.lightLevel(state -> 10);
        else if (name.endsWith("_resource_node") || name.startsWith("miner_mk1_") || name.startsWith("furnace_"))
            properties.lightLevel(state -> 1);
        else if (name.equals("overclock")) properties.lightLevel(state -> 6);
        if (List.of("block_teste", "fence", "fence_vertical", "miner_zero", "miner_mk1", "overclock")
                .contains(name) || name.startsWith("miner_mk1_") || name.startsWith("furnace_")
                || name.endsWith("_conveior")) properties.noOcclusion();
        return properties.setId(MinersDream.blockKey(name));
    }

    private static Item.Properties food(int nutrition, float saturation, net.minecraft.world.effect.MobEffectInstance effect) {
        var consumable = net.minecraft.world.item.component.Consumables.defaultFood()
                .onConsume(new net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect(effect)).build();
        return new Item.Properties().food(new net.minecraft.world.food.FoodProperties.Builder()
                .nutrition(nutrition).saturationModifier(saturation).build(), consumable);
    }

    private static void registerItem(String name, Item.Properties properties) {
        registerItem(name, properties, new Item(properties.setId(MinersDream.itemKey(name))));
    }

    private static void registerItem(String name, Item.Properties properties, Item item) {
        Registry.register(BuiltInRegistries.ITEM, MinersDream.id(name), item);
        ITEMS.put(name, item);
    }

    private static ModMachines.Kind machineKind(String name) {
        return switch (name) {
            case "block_teste" -> ModMachines.Kind.DECANTER;
            case "miner_mk1_motor" -> ModMachines.Kind.MINER;
            case "furnace_smelter" -> ModMachines.Kind.SMELTER;
            default -> null;
        };
    }

    public static Block block(String id) { return BLOCKS.get(id); }
    public static Item item(String id) { return ITEMS.get(id); }
    public static List<Item> items() { return List.copyOf(ITEMS.values()); }

    private static class FacingBlock extends HorizontalDirectionalBlock {
        FacingBlock(BlockBehaviour.Properties properties) {
            super(properties);
            registerDefaultState(defaultBlockState().setValue(FACING, net.minecraft.core.Direction.NORTH));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING);
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
        }

        @Override
        protected com.mojang.serialization.MapCodec<? extends HorizontalDirectionalBlock> codec() {
            return BlockBehaviour.simpleCodec(FacingBlock::new);
        }
    }

    private static final class LampBlock extends Block {
        private static final BooleanProperty LIT = BlockStateProperties.LIT;
        LampBlock(BlockBehaviour.Properties properties) {
            super(properties.lightLevel(state -> state.getValue(LIT) ? 15 : 0));
            registerDefaultState(defaultBlockState().setValue(LIT, false));
        }
        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(LIT); }
        @Override
        protected com.mojang.serialization.MapCodec<? extends Block> codec() { return BlockBehaviour.simpleCodec(LampBlock::new); }
        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (!level.isClientSide()) level.setBlock(pos, state.cycle(LIT), Block.UPDATE_ALL);
            return InteractionResult.SUCCESS;
        }
    }

    private static final class AsphaltBlock extends Block {
        AsphaltBlock(BlockBehaviour.Properties properties) { super(properties); }
        @Override
        protected com.mojang.serialization.MapCodec<? extends Block> codec() { return BlockBehaviour.simpleCodec(AsphaltBlock::new); }
        @Override
        public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
            if (entity instanceof LivingEntity living && !level.isClientSide() && !living.hasEffect(MobEffects.SPEED)) {
                living.addEffect(new MobEffectInstance(MobEffects.SPEED, 30, 1, true, false));
            }
            super.stepOn(level, pos, state, entity);
        }
    }

    private static final class MinerBaseBlock extends FacingBlock {
        MinerBaseBlock(BlockBehaviour.Properties properties) { super(properties); }

        @Override
        protected com.mojang.serialization.MapCodec<? extends HorizontalDirectionalBlock> codec() {
            return BlockBehaviour.simpleCodec(MinerBaseBlock::new);
        }

        @Override
        public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
            super.setPlacedBy(level, pos, state, placer, stack);
            if (level.isClientSide() || !(placer instanceof Player)) return;

            Direction facing = state.getValue(FACING);
            Direction back;
            Direction vacuum;
            Direction separator;
            switch (facing) {
                case EAST -> { back = Direction.NORTH; vacuum = Direction.SOUTH; separator = Direction.SOUTH; }
                case SOUTH -> { back = Direction.EAST; vacuum = Direction.WEST; separator = Direction.WEST; }
                case WEST -> { back = Direction.SOUTH; vacuum = Direction.NORTH; separator = Direction.NORTH; }
                default -> { back = Direction.WEST; vacuum = Direction.EAST; separator = Direction.EAST; }
            }
            placeFacingPart(level, pos.relative(back), "miner_mk1_back", facing);
            placeFacingPart(level, pos.relative(vacuum), "miner_mk1_vacum", facing);
            placeFacingPart(level, pos.relative(separator, 2), "miner_mk1_separador", facing);
            placeFacingPart(level, pos.above(), "miner_mk1_motor", facing);
            placeFacingPart(level, pos.above(2), "miner_mk1_plataforma", facing);
            placeFacingPart(level, pos.above(3), "miner_mk1_gerenciador_parte1", facing);
            placeFacingPart(level, pos.above(4), "miner_mk1_gerenciador_parte2", facing);
            level.setBlock(pos, ModContent.block("miner_mk1_broca").defaultBlockState().setValue(FACING, facing), Block.UPDATE_ALL);
        }

        @Override
        protected net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState state,
                net.minecraft.world.level.BlockGetter level, BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {
            return ModBlockShapes.get("miner_mk1", state);
        }

        private static void placeFacingPart(Level level, BlockPos pos, String id, Direction facing) {
            if (level.getBlockState(pos).isAir()) {
                level.setBlock(pos, ModContent.block(id).defaultBlockState().setValue(FACING, facing), Block.UPDATE_ALL);
            }
        }
    }

    private static final class MachineBlock extends FacingBlock implements EntityBlock {
        private final ModMachines.Kind kind;
        MachineBlock(BlockBehaviour.Properties properties, ModMachines.Kind kind) { super(properties); this.kind = kind; }
        @Override
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return ModMachines.newEntity(kind, pos, state); }
        @Override
        protected net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState state,
                net.minecraft.world.level.BlockGetter level, BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {
            return kind == ModMachines.Kind.DECANTER || kind == ModMachines.Kind.MINER
                    ? ModBlockShapes.get(kind == ModMachines.Kind.DECANTER ? "block_teste" : "miner_mk1_motor", state)
                    : super.getShape(state, level, pos, context);
        }
        @Override
        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
            if (level.isClientSide() || type != ModMachines.entityType(kind)) return null;
            return (world, pos, blockState, blockEntity) -> {
                if (blockEntity instanceof ModMachines.MachineEntity machine) ModMachines.tick(world, pos, blockState, machine);
            };
        }
        @Override
        protected com.mojang.serialization.MapCodec<? extends HorizontalDirectionalBlock> codec() { return BlockBehaviour.simpleCodec(p -> new MachineBlock(p, kind)); }
        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            BlockEntity entity = level.getBlockEntity(pos);
            if (entity instanceof MenuProvider provider && player instanceof ServerPlayer serverPlayer) serverPlayer.openMenu(provider);
            return InteractionResult.SUCCESS;
        }
    }

    private static class ShapedFacingBlock extends FacingBlock {
        private final String name;
        ShapedFacingBlock(BlockBehaviour.Properties properties, String name) { super(properties); this.name = name; }
        @Override
        protected com.mojang.serialization.MapCodec<? extends HorizontalDirectionalBlock> codec() {
            return BlockBehaviour.simpleCodec(p -> new ShapedFacingBlock(p, name));
        }
        @Override
        protected net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState state,
                net.minecraft.world.level.BlockGetter level, BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {
            return ModBlockShapes.get(name, state);
        }
    }

    private static final class ShapedBlock extends Block {
        private final String name;
        ShapedBlock(BlockBehaviour.Properties properties, String name) { super(properties); this.name = name; }
        @Override
        protected net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState state,
                net.minecraft.world.level.BlockGetter level, BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {
            return ModBlockShapes.get(name, state);
        }
        @Override
        protected com.mojang.serialization.MapCodec<? extends Block> codec() { return BlockBehaviour.simpleCodec(p -> new ShapedBlock(p, name)); }
    }

    private static final class ConveyorBlock extends FacingBlock {
        private final String name;
        ConveyorBlock(BlockBehaviour.Properties properties, String name) { super(properties); this.name = name; }
        @Override
        protected net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState state,
                net.minecraft.world.level.BlockGetter level, BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {
            return ModBlockShapes.get(name, state);
        }
        @Override
        protected com.mojang.serialization.MapCodec<? extends HorizontalDirectionalBlock> codec() {
            return BlockBehaviour.simpleCodec(p -> new ConveyorBlock(p, name));
        }
        @Override
        public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
            if (level.isClientSide() || !(entity instanceof ItemEntity item)) {
                super.stepOn(level, pos, state, entity);
                return;
            }

            Direction facing = state.getValue(FACING);
            entity.setXRot(0.0F);
            entity.setYRot(0.0F);
            item.setPickUpDelay(10);
            double x = entity.getX();
            double y = entity.getY();
            double z = entity.getZ();
            if (name.equals("horizontal_conveior")) {
                switch (facing) {
                    case EAST -> { entity.setPos(x, y, pos.getZ() + 0.5); entity.push(0.01, 0, 0); }
                    case SOUTH -> { entity.setPos(pos.getX() + 0.5, y, z); entity.push(0, 0, 0.01); }
                    case WEST -> { entity.setPos(x, y, pos.getZ() + 0.5); entity.push(-0.01, 0, 0); }
                    default -> { entity.setPos(pos.getX() + 0.5, y, z); entity.push(0, 0, -0.01); }
                }
            } else if (name.equals("diagonal_conveior")) {
                switch (facing) {
                    case EAST -> entity.setPos(x - 0.25, y + 0.25, pos.getZ() + 0.5);
                    case SOUTH -> entity.setPos(pos.getX() + 0.5, y + 0.25, z - 0.25);
                    case WEST -> entity.setPos(x + 0.25, y + 0.25, pos.getZ() + 0.5);
                    default -> entity.setPos(pos.getX() + 0.5, y + 0.25, z + 0.25);
                }
            } else {
                double centerX = pos.getX() + 0.5;
                double centerZ = pos.getZ() + 0.5;
                switch (facing) {
                    case EAST -> { if (z < centerZ) entity.push(0, 0, 0.01); else entity.push(0.01, 0, 0); }
                    case SOUTH -> { if (x < centerX) entity.push(0, 0, 0.01); else entity.push(-0.01, 0, 0); }
                    case WEST -> { if (z > centerZ) entity.push(0, 0, -0.01); else entity.push(-0.01, 0, 0); }
                    default -> { if (x > centerX) entity.push(0, 0, -0.01); else entity.push(0.01, 0, 0); }
                }
            }
            super.stepOn(level, pos, state, entity);
        }
    }
}
