package com.minersdream.machine;

import com.minersdream.MinersDream;
import com.minersdream.block.ModContent;
import com.minersdream.recipe.ModRecipes;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.tags.TagKey;

public final class ModMachines {
    public enum Kind { DECANTER, MINER, SMELTER }

    private static BlockEntityType<DecanterEntity> decanterType;
    private static BlockEntityType<MinerEntity> minerType;
    private static BlockEntityType<SmelterEntity> smelterType;
    private static MenuType<MachineMenu> decanterMenu;
    private static MenuType<MachineMenu> minerMenu;
    private static MenuType<MachineMenu> smelterMenu;

    private ModMachines() {}

    public static void register() {
        decanterType = registerEntity("block_teste_entity", DecanterEntity::new, "block_teste");
        minerType = registerEntity("miner_mk1_block_entity", MinerEntity::new, "miner_mk1_motor");
        smelterType = registerEntity("furnace_smelter_block_entity", SmelterEntity::new, "furnace_smelter");
        decanterMenu = registerMenu("block_teste_menu", Kind.DECANTER);
        minerMenu = registerMenu("miner_mk1_menu", Kind.MINER);
        smelterMenu = registerMenu("furnace_smelter_menu", Kind.SMELTER);
    }

    private static <T extends BlockEntity> BlockEntityType<T> registerEntity(
            String name, BlockEntityType.BlockEntitySupplier<T> factory, String blockId) {
        return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
                MinersDream.id(name), new BlockEntityType<>(factory, Set.of(ModContent.block(blockId))));
    }

    private static MenuType<MachineMenu> registerMenu(String name, Kind kind) {
        return Registry.register(BuiltInRegistries.MENU, MinersDream.id(name),
                new MenuType<>((id, inventory) -> new MachineMenu(menuTypeFor(kind), id, inventory,
                        new SimpleContainer(5), kind, new SimpleContainerData(2)), FeatureFlags.DEFAULT_FLAGS));
    }

    private static MenuType<MachineMenu> menuTypeFor(Kind kind) {
        return switch (kind) {
            case DECANTER -> decanterMenu;
            case MINER -> minerMenu;
            case SMELTER -> smelterMenu;
        };
    }

    public static BlockEntity newEntity(Kind kind, BlockPos pos, BlockState state) {
        return switch (kind) {
            case DECANTER -> new DecanterEntity(pos, state);
            case MINER -> new MinerEntity(pos, state);
            case SMELTER -> new SmelterEntity(pos, state);
        };
    }

    public static MenuType<MachineMenu> decanterMenu() { return decanterMenu; }
    public static MenuType<MachineMenu> minerMenu() { return minerMenu; }
    public static MenuType<MachineMenu> smelterMenu() { return smelterMenu; }
    public static BlockEntityType<?> entityType(Kind kind) {
        return switch (kind) {
            case DECANTER -> decanterType;
            case MINER -> minerType;
            case SMELTER -> smelterType;
        };
    }

    public static void tick(Level level, BlockPos pos, BlockState state, MachineEntity entity) {
        if (!(level instanceof ServerLevel server)) return;
        boolean crafted = switch (entity.kind) {
            case DECANTER -> entity.craftDecanter(server);
            case MINER -> entity.mineResourceNode(server);
            case SMELTER -> entity.craft(server, ModRecipes.SMELTER_TYPE, 4, 0, 1, 3, 180, true);
        };
        if (crafted) {
            entity.setChanged();
            level.sendBlockUpdated(pos, state, state, 3);
        }
    }

    public abstract static class MachineEntity extends BlockEntity implements WorldlyContainer, MenuProvider {
        private static final TagKey<net.minecraft.world.level.block.Block> RESOURCE_NODES =
                TagKey.create(Registries.BLOCK, MinersDream.id("resource_nodes"));
        private static final TagKey<Item> CONVEYOR_BELTS = TagKey.create(Registries.ITEM, MinersDream.id("conveyor_belt"));
        protected final Kind kind;
        private final NonNullList<ItemStack> items;
        private int progress;
        private int maxProgress;

        protected MachineEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, Kind kind) {
            super(type, pos, state);
            this.kind = kind;
            this.items = NonNullList.withSize(kind == Kind.SMELTER ? 5 : 4, ItemStack.EMPTY);
            this.maxProgress = kind == Kind.DECANTER ? 73 : 180;
        }

        @Override protected void saveAdditional(ValueOutput output) {
            ContainerHelper.saveAllItems(output, items);
            output.putInt("progress", progress);
            super.saveAdditional(output);
        }

        @Override protected void loadAdditional(ValueInput input) {
            super.loadAdditional(input);
            ContainerHelper.loadAllItems(input, items);
            progress = input.getIntOr("progress", 0);
        }

        @Override public int getContainerSize() { return items.size(); }
        @Override public boolean isEmpty() { return items.stream().allMatch(ItemStack::isEmpty); }
        @Override public ItemStack getItem(int slot) { return slot >= 0 && slot < items.size() ? items.get(slot) : ItemStack.EMPTY; }
        @Override public ItemStack removeItem(int slot, int count) {
            if (slot < 0 || slot >= items.size()) return ItemStack.EMPTY;
            ItemStack stack = ContainerHelper.removeItem(items, slot, count);
            if (!stack.isEmpty()) setChanged();
            return stack;
        }
        @Override public ItemStack removeItemNoUpdate(int slot) {
            if (slot < 0 || slot >= items.size()) return ItemStack.EMPTY;
            return ContainerHelper.takeItem(items, slot);
        }
        @Override public void setItem(int slot, ItemStack stack) {
            if (slot < 0 || slot >= items.size()) return;
            items.set(slot, stack);
            int maxStackSize = getMaxStackSize(stack);
            if (stack.getCount() > maxStackSize) stack.setCount(maxStackSize);
            setChanged();
        }
        @Override public void clearContent() {
            for (int slot = 0; slot < items.size(); slot++) items.set(slot, ItemStack.EMPTY);
            setChanged();
        }
        @Override public boolean canPlaceItem(int slot, ItemStack stack) {
            return MachineMenu.canPlaceInMachine(kind, slot, stack);
        }
        @Override public int[] getSlotsForFace(Direction direction) {
            return java.util.stream.IntStream.range(0, getContainerSize()).toArray();
        }
        @Override public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction direction) {
            return slot >= 0 && slot < getContainerSize();
        }
        @Override public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction direction) { return true; }
        @Override public boolean stillValid(Player player) { return Container.stillValidBlockEntity(this, player); }

        private ContainerData progressData() {
            return new ContainerData() {
                @Override public int get(int index) { return index == 0 ? progress : maxProgress; }
                @Override public void set(int index, int value) {
                    if (index == 0) progress = value;
                    else if (index == 1) maxProgress = value;
                }
                @Override public int getCount() { return 2; }
            };
        }

        @Override public Component getDisplayName() {
            return Component.translatable(switch (kind) {
                case DECANTER -> "container.minersdream.block_teste";
                case MINER -> "container.minersdream.miner_mk1";
                case SMELTER -> "container.minersdream.furnace_smelter";
            });
        }

        @Override public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
            return new MachineMenu(menuTypeFor(kind), id, inventory, this, kind, progressData());
        }

        private boolean craftDecanter(ServerLevel level) {
            var potion = items.get(0).get(net.minecraft.core.component.DataComponents.POTION_CONTENTS);
            if (potion == null || !potion.is(net.minecraft.world.item.alchemy.Potions.WATER)
                    || !items.get(2).is(ModContent.item("asnium_pickaxe"))) {
                progress = 0;
                return false;
            }
            var match = level.recipeAccess().getRecipeFor(ModRecipes.DECANTER_TYPE,
                    new SingleRecipeInput(items.get(1)), level);
            if (match.isEmpty() || !canOutput(3, match.get().value().assemble(new SingleRecipeInput(items.get(1))))) {
                progress = 0;
                return false;
            }
            maxProgress = 73;
            if (++progress < maxProgress) { setChanged(); return false; }
            ItemStack result = match.get().value().assemble(new SingleRecipeInput(items.get(1)));
            addOutput(3, result);
            items.get(0).shrink(1);
            if (items.get(0).isEmpty()) items.set(0, new ItemStack(Items.GLASS_BOTTLE));
            items.get(1).shrink(1);
            items.get(2).hurtAndBreak(1, level, null, broken -> items.set(2, ItemStack.EMPTY));
            progress = 0;
            return true;
        }

        private boolean mineResourceNode(ServerLevel level) {
            if (!level.hasNeighborSignal(worldPosition)) { progress = 0; return false; }
            BlockPos nodePos = worldPosition.below(2);
            BlockState node = level.getBlockState(nodePos);
            if (!node.is(RESOURCE_NODES)) { progress = 0; return false; }
            ItemStack result = new ItemStack(resourceDrop(node.getBlock()));
            if (result.isEmpty() || !canRouteMinerOutput(level, result)) { progress = 0; return false; }
            int duration = 180;
            for (int slot = 1; slot <= 3; slot++) {
                if (items.get(slot).is(ModContent.item("overclock"))) duration = Math.max(1, duration / 2);
            }
            maxProgress = duration;
            if (++progress < duration) { setChanged(); return false; }
            if (!routeMinerOutput(level, result)) { progress = 0; return false; }
            progress = 0;
            level.levelEvent(2001, nodePos, net.minecraft.world.level.block.Block.getId(node));
            return true;
        }

        private BlockPos minerOutputPos(ServerLevel level) {
            Direction facing = level.getBlockState(worldPosition).getValue(HorizontalDirectionalBlock.FACING);
            Direction outputDirection = switch (facing) {
                case NORTH -> Direction.EAST;
                case EAST -> Direction.SOUTH;
                case SOUTH -> Direction.WEST;
                case WEST -> Direction.NORTH;
                default -> throw new IllegalStateException("Miner MK1 must face horizontally");
            };
            return worldPosition.relative(outputDirection, 3).below();
        }

        private Storage<ItemVariant> minerOutputStorage(ServerLevel level, BlockPos outputPos) {
            Direction facing = level.getBlockState(worldPosition).getValue(HorizontalDirectionalBlock.FACING);
            Direction side = switch (facing) {
                case NORTH -> Direction.WEST;
                case EAST -> Direction.NORTH;
                case SOUTH -> Direction.EAST;
                case WEST -> Direction.SOUTH;
                default -> throw new IllegalStateException("Miner MK1 must face horizontally");
            };
            return ItemStorage.SIDED.find(level, outputPos, side);
        }

        private boolean canRouteMinerOutput(ServerLevel level, ItemStack result) {
            BlockPos outputPos = minerOutputPos(level);
            Storage<ItemVariant> storage = minerOutputStorage(level, outputPos);
            if (storage != null && canInsert(storage, result)) return true;
            if (new ItemStack(level.getBlockState(outputPos).getBlock().asItem()).is(CONVEYOR_BELTS)) return true;
            return canOutput(0, result);
        }

        private boolean routeMinerOutput(ServerLevel level, ItemStack result) {
            BlockPos outputPos = minerOutputPos(level);
            Storage<ItemVariant> storage = minerOutputStorage(level, outputPos);
            if (storage != null && insert(storage, result)) return true;

            ItemStack conveyor = new ItemStack(level.getBlockState(outputPos).getBlock().asItem());
            if (conveyor.is(CONVEYOR_BELTS)) {
                ItemEntity dropped = new ItemEntity(level, outputPos.getX() + 0.5, outputPos.getY() + 1.0,
                        outputPos.getZ() + 0.5, result.copy());
                dropped.setPickUpDelay(10);
                dropped.setUnlimitedLifetime();
                return level.addFreshEntity(dropped);
            }

            if (!canOutput(0, result)) return false;
            addOutput(0, result);
            return true;
        }

        private static boolean canInsert(Storage<ItemVariant> storage, ItemStack stack) {
            try (Transaction transaction = Transaction.openOuter()) {
                return storage.insert(ItemVariant.of(stack), stack.getCount(), transaction) == stack.getCount();
            }
        }

        private static boolean insert(Storage<ItemVariant> storage, ItemStack stack) {
            try (Transaction transaction = Transaction.openOuter()) {
                if (storage.insert(ItemVariant.of(stack), stack.getCount(), transaction) != stack.getCount()) return false;
                transaction.commit();
                return true;
            }
        }

        private static net.minecraft.world.item.Item resourceDrop(net.minecraft.world.level.block.Block block) {
            if (block == ModContent.block("iron_resource_node")) return Items.RAW_IRON;
            if (block == ModContent.block("copper_resource_node")) return Items.RAW_COPPER;
            if (block == ModContent.block("gold_resource_node")) return Items.RAW_GOLD;
            if (block == ModContent.block("coal_resource_node")) return Items.COAL;
            if (block == ModContent.block("redstone_resource_node")) return Items.REDSTONE;
            if (block == ModContent.block("lapis_resource_node")) return Items.LAPIS_LAZULI;
            if (block == ModContent.block("diamond_resource_node")) return Items.DIAMOND;
            if (block == ModContent.block("emerald_resource_node")) return Items.EMERALD;
            if (block == ModContent.block("glowstone_resource_node")) return Items.GLOWSTONE_DUST;
            if (block == ModContent.block("quartz_resource_node")) return Items.QUARTZ;
            if (block == ModContent.block("ancient_debris_resource_node")) return Items.NETHERITE_SCRAP;
            if (block == ModContent.block("flint_resource_node")) return Items.FLINT;
            return Items.AIR;
        }

        private <T extends net.minecraft.world.item.crafting.Recipe<SingleRecipeInput>> boolean craft(
                ServerLevel level, net.minecraft.world.item.crafting.RecipeType<T> recipeType,
                int input, int output, int firstUpgrade, int lastUpgrade, int baseTime, boolean smelter) {
            ItemStack ingredient = items.get(input);
            var match = level.recipeAccess().getRecipeFor(recipeType, new SingleRecipeInput(ingredient), level);
            if (match.isEmpty()) { progress = 0; return false; }
            ItemStack result = match.get().value().assemble(new SingleRecipeInput(ingredient));
            if (!canOutput(output, result)) { progress = 0; return false; }
            int duration = baseTime;
            for (int slot = firstUpgrade; slot <= lastUpgrade; slot++) {
                if (items.get(slot).is(ModContent.item("overclock"))) duration = Math.max(1, duration / 2);
            }
            maxProgress = duration;
            if (++progress < duration) { setChanged(); return false; }
            addOutput(output, result);
            ingredient.shrink(1);
            progress = 0;
            return true;
        }

        private boolean canOutput(int slot, ItemStack result) {
            ItemStack existing = items.get(slot);
            return existing.isEmpty() || (ItemStack.isSameItemSameComponents(existing, result)
                    && existing.getCount() + result.getCount() <= Math.min(getMaxStackSize(), result.getMaxStackSize()));
        }

        private void addOutput(int slot, ItemStack result) {
            ItemStack existing = items.get(slot);
            if (existing.isEmpty()) items.set(slot, result.copy()); else existing.grow(result.getCount());
        }
    }

    private static final class DecanterEntity extends MachineEntity {
        DecanterEntity(BlockPos pos, BlockState state) { super(decanterType, pos, state, Kind.DECANTER); }
    }
    private static final class MinerEntity extends MachineEntity {
        MinerEntity(BlockPos pos, BlockState state) { super(minerType, pos, state, Kind.MINER); }
    }
    private static final class SmelterEntity extends MachineEntity {
        SmelterEntity(BlockPos pos, BlockState state) { super(smelterType, pos, state, Kind.SMELTER); }
    }

    public static final class MachineMenu extends AbstractContainerMenu {
        private final Container container;
        private final Kind kind;
        private final ContainerData data;

        public MachineMenu(MenuType<?> type, int id, Inventory inventory, Container container, Kind kind, ContainerData data) {
            super(type, id);
            this.container = container;
            this.kind = kind;
            this.data = data;
            checkContainerDataCount(data, 2);
            if (kind == Kind.DECANTER) {
                addSlot(new MachineSlot(container, kind, 0, 34, 40));
                addSlot(new MachineSlot(container, kind, 1, 57, 18));
                addSlot(new MachineSlot(container, kind, 2, 103, 18));
                addSlot(new MachineSlot(container, kind, 3, 80, 60));
            } else if (kind == Kind.MINER) {
                addSlot(new MachineSlot(container, kind, 0, 94, 45));
                addSlot(new MachineSlot(container, kind, 1, 73, 91));
                addSlot(new MachineSlot(container, kind, 2, 107, 91));
                addSlot(new MachineSlot(container, kind, 3, 141, 91));
            } else {
                addSlot(new MachineSlot(container, kind, 0, 116, 33));
                addSlot(new MachineSlot(container, kind, 1, 73, 89));
                addSlot(new MachineSlot(container, kind, 2, 107, 89));
                addSlot(new MachineSlot(container, kind, 3, 141, 89));
                addSlot(new MachineSlot(container, kind, 4, 28, 33));
            }
            int inventoryY = switch (kind) {
                case DECANTER -> 86;
                case MINER -> 140;
                case SMELTER -> 144;
            };
            int hotbarY = switch (kind) {
                case DECANTER -> 144;
                case MINER -> 198;
                case SMELTER -> 202;
            };
            for (int row = 0; row < 3; row++) {
                for (int column = 0; column < 9; column++) {
                    addSlot(new Slot(inventory, column + row * 9 + 9, 8 + column * 18, inventoryY + row * 18));
                }
            }
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column, 8 + column * 18, hotbarY));
            }
            addDataSlots(data);
        }

        @Override public ItemStack quickMoveStack(Player player, int index) {
            if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
            Slot sourceSlot = slots.get(index);
            if (!sourceSlot.hasItem()) return ItemStack.EMPTY;
            ItemStack sourceStack = sourceSlot.getItem();
            ItemStack original = sourceStack.copy();
            int machineSlotCount = kind == Kind.SMELTER ? 5 : 4;
            boolean moved = index < machineSlotCount
                    ? moveItemStackTo(sourceStack, machineSlotCount, slots.size(), true)
                    : moveItemStackTo(sourceStack, 0, machineSlotCount, false);
            if (!moved) return ItemStack.EMPTY;
            if (sourceStack.isEmpty()) sourceSlot.set(ItemStack.EMPTY);
            else sourceSlot.setChanged();
            sourceSlot.onTake(player, sourceStack);
            return original;
        }
        @Override public boolean stillValid(Player player) {
            return !(container instanceof BlockEntity blockEntity) || Container.stillValidBlockEntity(blockEntity, player);
        }
        public Kind kind() { return kind; }
        public boolean isCrafting() { return data.get(0) > 0; }
        public int progress() { return data.get(0); }
        public int scaledProgress() {
            int maximum = data.get(1);
            return maximum <= 0 ? 0 : Math.max(0, Math.min(26, data.get(0) * 26 / maximum));
        }

        private static boolean canPlaceInMachine(Kind kind, int slot, ItemStack stack) {
            if (stack.isEmpty()) return false;
            return switch (kind) {
                case DECANTER -> switch (slot) {
                    case 0 -> {
                        var potion = stack.get(net.minecraft.core.component.DataComponents.POTION_CONTENTS);
                        yield potion != null && potion.is(net.minecraft.world.item.alchemy.Potions.WATER);
                    }
                    case 1 -> stack.is(ModContent.item("raw_asnium"));
                    case 2 -> stack.is(ModContent.item("asnium_pickaxe"));
                    default -> false;
                };
                case MINER -> slot >= 1 && slot <= 3 && stack.is(ModContent.item("overclock"));
                case SMELTER -> (slot >= 1 && slot <= 3 && stack.is(ModContent.item("overclock")))
                        || (slot == 4 && stack.is(Items.RAW_IRON));
            };
        }

        private static boolean isUpgradeSlot(Kind kind, int slot) {
            return (kind == Kind.MINER || kind == Kind.SMELTER) && slot >= 1 && slot <= 3;
        }

        private static boolean isResultSlot(Kind kind, int slot) {
            return (kind == Kind.DECANTER && slot == 3) || (kind != Kind.DECANTER && slot == 0);
        }

        private static final class MachineSlot extends Slot {
            private final Kind kind;
            private final int machineIndex;

            private MachineSlot(Container container, Kind kind, int index, int x, int y) {
                super(container, index, x, y);
                this.kind = kind;
                this.machineIndex = index;
            }

            @Override public boolean mayPlace(ItemStack stack) {
                return !isResultSlot(kind, machineIndex) && canPlaceInMachine(kind, machineIndex, stack)
                        && super.mayPlace(stack);
            }

            @Override public int getMaxStackSize(ItemStack stack) {
                return isUpgradeSlot(kind, machineIndex) ? 1 : super.getMaxStackSize(stack);
            }
        }
    }
}
