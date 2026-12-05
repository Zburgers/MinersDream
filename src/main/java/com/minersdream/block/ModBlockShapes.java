package com.minersdream.block;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Voxel shapes retained from the Forge port's partial block models. */
final class ModBlockShapes {
    private static final VoxelShape FENCE_N = or(
            Block.box(0, 0, 0, 2, 15, 2), Block.box(-0.25, 15, -0.25, 2.25, 16, 2.25),
            Block.box(0, 0, 14, 2, 15, 16), Block.box(-0.25, 15, 13.75, 2.25, 16, 16.25),
            Block.box(0.5, 6.5, 2, 1.5, 14.5, 14));
    private static final VoxelShape FENCE_E = or(
            Block.box(14, 0, 0, 16, 15, 2), Block.box(13.75, 15, -0.25, 16.25, 16, 2.25),
            Block.box(0, 0, 0, 2, 15, 2), Block.box(-0.25, 15, -0.25, 2.25, 16, 2.25),
            Block.box(2, 6.5, 0.5, 14, 14.5, 1.5));
    private static final VoxelShape FENCE_S = or(
            Block.box(14, 0, 14, 16, 15, 16), Block.box(13.75, 15, 13.75, 16.25, 16, 16.25),
            Block.box(14, 0, 0, 16, 15, 2), Block.box(13.75, 15, -0.25, 16.25, 16, 2.25),
            Block.box(14.5, 6.5, 2, 15.5, 14.5, 14));
    private static final VoxelShape FENCE_W = or(
            Block.box(0, 0, 14, 2, 15, 16), Block.box(-0.25, 15, 13.75, 2.25, 16, 16.25),
            Block.box(14, 0, 14, 16, 15, 16), Block.box(13.75, 15, 13.75, 16.25, 16, 16.25),
            Block.box(2, 6.5, 14.5, 14, 14.5, 15.5));

    private static final VoxelShape VERTICAL_FENCE_N = or(
            Block.box(0, -8, 0, 2, 7, 2), Block.box(-0.25, 7, -0.25, 2.25, 8, 2.25),
            Block.box(0, 0, 14, 2, 15, 16), Block.box(-0.25, 15, 13.75, 2.25, 16, 16.25),
            Block.box(0.5, 10.75, 12, 1.5, 12.75, 14), Block.box(0.5, -1.25, 2, 1.5, 2.75, 6),
            Block.box(0.5, 6.75, 10, 1.5, 10.75, 14), Block.box(0.5, 0.75, 4, 1.5, 4.75, 8),
            Block.box(0.5, -3.25, 2, 1.5, -1.25, 4), Block.box(0.5, 2.75, 6, 1.5, 6.75, 10),
            Block.box(0.5, 4.75, 8, 1.5, 8.75, 12));
    private static final VoxelShape VERTICAL_FENCE_E = or(
            Block.box(14, -8, 0, 16, 7, 2), Block.box(13.75, 7, -0.25, 16.25, 8, 2.25),
            Block.box(0, 0, 0, 2, 15, 2), Block.box(-0.25, 15, -0.25, 2.25, 16, 2.25),
            Block.box(2, 10.75, 0.5, 4, 12.75, 1.5), Block.box(10, -1.25, 0.5, 14, 2.75, 1.5),
            Block.box(2, 6.75, 0.5, 6, 10.75, 1.5), Block.box(8, 0.75, 0.5, 12, 4.75, 1.5),
            Block.box(12, -3.25, 0.5, 14, -1.25, 1.5), Block.box(6, 2.75, 0.5, 10, 6.75, 1.5),
            Block.box(4, 4.75, 0.5, 8, 8.75, 1.5));
    private static final VoxelShape VERTICAL_FENCE_S = or(
            Block.box(14, -8, 14, 16, 7, 16), Block.box(13.75, 7, 13.75, 16.25, 8, 16.25),
            Block.box(14, 0, 0, 16, 15, 2), Block.box(13.75, 15, -0.25, 16.25, 16, 2.25),
            Block.box(14.5, 10.75, 2, 15.5, 12.75, 4), Block.box(14.5, -1.25, 10, 15.5, 2.75, 14),
            Block.box(14.5, 6.75, 2, 15.5, 10.75, 6), Block.box(14.5, 0.75, 8, 15.5, 4.75, 12),
            Block.box(14.5, -3.25, 12, 15.5, -1.25, 14), Block.box(14.5, 2.75, 6, 15.5, 6.75, 10),
            Block.box(14.5, 4.75, 4, 15.5, 8.75, 8));
    private static final VoxelShape VERTICAL_FENCE_W = or(
            Block.box(0, -8, 14, 2, 7, 16), Block.box(-0.25, 7, 13.75, 2.25, 8, 16.25),
            Block.box(14, 0, 14, 16, 15, 16), Block.box(13.75, 15, 13.75, 16.25, 16, 16.25),
            Block.box(12, 10.75, 14.5, 14, 12.75, 15.5), Block.box(2, -1.25, 14.5, 6, 2.75, 15.5),
            Block.box(10, 6.75, 14.5, 14, 10.75, 15.5), Block.box(4, 0.75, 14.5, 8, 4.75, 15.5),
            Block.box(2, -3.25, 14.5, 4, -1.25, 15.5), Block.box(6, 2.75, 14.5, 10, 6.75, 15.5),
            Block.box(8, 4.75, 14.5, 12, 8.75, 15.5));

    private static final VoxelShape MINER_ZERO_N = or(
            Block.box(3, 8, 0, 13, 14, 1), Block.box(1, 4, 1, 15, 15, 15),
            Block.box(5, 2, 5, 11, 4, 11), Block.box(6, 1, 6, 10, 2, 10), Block.box(7, 0, 7, 9, 1, 9),
            Block.box(1, 15, 0, 15, 16, 1), Block.box(15, 0, 0, 16, 16, 1), Block.box(0, 0, 0, 1, 16, 1),
            Block.box(15, 0, 15, 16, 16, 16), Block.box(0, 0, 15, 1, 16, 16), Block.box(1, 15, 15, 15, 16, 16),
            Block.box(0, 15, 1, 1, 16, 15), Block.box(15, 15, 1, 16, 16, 15));
    private static final VoxelShape MINER_ZERO_E = or(
            Block.box(15, 8, 3, 16, 14, 13), Block.box(1, 4, 1, 15, 15, 15),
            Block.box(5, 2, 5, 11, 4, 11), Block.box(6, 1, 6, 10, 2, 10), Block.box(7, 0, 7, 9, 1, 9),
            Block.box(15, 15, 1, 16, 16, 15), Block.box(15, 0, 15, 16, 16, 16), Block.box(15, 0, 0, 16, 16, 1),
            Block.box(0, 0, 15, 1, 16, 16), Block.box(0, 0, 0, 1, 16, 1), Block.box(0, 15, 1, 1, 16, 15),
            Block.box(1, 15, 0, 15, 16, 1), Block.box(1, 15, 15, 15, 16, 16));
    private static final VoxelShape MINER_ZERO_S = or(
            Block.box(3, 8, 15, 13, 14, 16), Block.box(1, 4, 1, 15, 15, 15),
            Block.box(5, 2, 5, 11, 4, 11), Block.box(6, 1, 6, 10, 2, 10), Block.box(7, 0, 7, 9, 1, 9),
            Block.box(1, 15, 15, 15, 16, 16), Block.box(0, 0, 15, 1, 16, 16), Block.box(15, 0, 15, 16, 16, 16),
            Block.box(0, 0, 0, 1, 16, 1), Block.box(15, 0, 0, 16, 16, 1), Block.box(1, 15, 0, 15, 16, 1),
            Block.box(15, 15, 1, 16, 16, 15), Block.box(0, 15, 1, 1, 16, 15));
    private static final VoxelShape MINER_ZERO_W = or(
            Block.box(0, 8, 3, 1, 14, 13), Block.box(1, 4, 1, 15, 15, 15),
            Block.box(5, 2, 5, 11, 4, 11), Block.box(6, 1, 6, 10, 2, 10), Block.box(7, 0, 7, 9, 1, 9),
            Block.box(0, 15, 1, 1, 16, 15), Block.box(0, 0, 0, 1, 16, 1), Block.box(0, 0, 15, 1, 16, 16),
            Block.box(15, 0, 0, 16, 16, 1), Block.box(15, 0, 15, 16, 16, 16), Block.box(15, 15, 1, 16, 16, 15),
            Block.box(1, 15, 15, 15, 16, 16), Block.box(1, 15, 0, 15, 16, 1));

    private static final VoxelShape HORIZONTAL_NS = Block.box(2, 0, 0, 14, 4, 16);
    private static final VoxelShape HORIZONTAL_EW = Block.box(0, 0, 2, 16, 4, 14);
    private static final VoxelShape DIAGONAL_N = or(Block.box(3, 0, 0, 13, 4, 4), Block.box(3, 4, 4, 13, 8, 8),
            Block.box(3, 8, 8, 13, 12, 12), Block.box(3, 12, 12, 13, 16, 16));
    private static final VoxelShape DIAGONAL_E = or(Block.box(12, 0, 3, 16, 4, 13), Block.box(8, 4, 3, 12, 8, 13),
            Block.box(4, 8, 3, 8, 12, 13), Block.box(0, 12, 3, 4, 16, 13));
    private static final VoxelShape DIAGONAL_S = or(Block.box(3, 0, 12, 13, 4, 16), Block.box(3, 4, 8, 13, 8, 12),
            Block.box(3, 8, 4, 13, 12, 8), Block.box(3, 12, 0, 13, 16, 4));
    private static final VoxelShape DIAGONAL_W = or(Block.box(0, 0, 3, 4, 4, 13), Block.box(4, 4, 3, 8, 8, 13),
            Block.box(8, 8, 3, 12, 12, 13), Block.box(12, 12, 3, 16, 16, 13));
    private static final VoxelShape CORNER_N = Block.box(0, 0, 0, 14, 4, 14);
    private static final VoxelShape CORNER_E = Block.box(2, 0, 0, 16, 4, 14);
    private static final VoxelShape CORNER_S = Block.box(2, 0, 2, 16, 4, 16);
    private static final VoxelShape CORNER_W = Block.box(0, 0, 2, 14, 4, 16);
    private static final VoxelShape INPUT_N = or(Block.box(0, 0, 2, 4, 4, 14), Block.box(4, 0, 1, 16, 21, 15), Block.box(0, 16, 1, 4, 21, 15));
    private static final VoxelShape INPUT_E = or(Block.box(2, 0, 0, 14, 4, 4), Block.box(1, 0, 4, 15, 21, 16), Block.box(1, 16, 0, 15, 21, 4));
    private static final VoxelShape INPUT_S = or(Block.box(12, 0, 2, 16, 4, 14), Block.box(0, 0, 1, 12, 21, 15), Block.box(12, 16, 1, 16, 21, 15));
    private static final VoxelShape INPUT_W = or(Block.box(2, 0, 12, 14, 4, 16), Block.box(1, 0, 0, 15, 21, 12), Block.box(1, 16, 12, 15, 21, 16));
    private static final VoxelShape OVERCLOCK = Block.box(4.85001, 0.5, 4.50001, 11.35001, 19.5, 11.25001);
    private static final VoxelShape DECANTER = Block.box(0, 0, 0, 16, 8, 16);
    private static final VoxelShape MINER_MK1 = Block.box(1, 0, 1, 15, 14, 15);
    private static final VoxelShape MINER_BACK_N = or(
            Block.box(0, 1, 7, 6, 16, 16), Block.box(0, 1, 0, 6, 9, 7),
            Block.box(11.617763562373096, 2.00711, -0.38566356237309485, 13.992763562373096, 17.00711, 1.9393364376269053),
            Block.box(11.617763562373096, 2.00711, 14.114336437626907, 13.992763562373096, 17.00711, 16.439336437626906),
            Block.box(6.45355, 5.00711, 0.60355, 8.45355, 17.00711, 2.60355));
    private static final VoxelShape MINER_BROCA_N = or(
            Block.box(7, 5.5, 8, 7, 15.5, 8), Block.box(7.1, 3.5, 6.7, 9.1, 5.5, 8.7),
            Block.box(8.1, 1.5, 7.7, 8.1, 3.5, 7.7), Block.box(2, 0, 2, 14, 0.25, 14));
    private static final VoxelShape MINER_MANAGER_1_N = or(
            Block.box(-9.54645, 0.00711, 0.60355, -7.54645, 16.00711, 2.60355),
            Block.box(-9.82016, 8.99289, 3.97742, 3.17984, 15.99289, 11.82742),
            Block.box(3.17984, -0.00711, 3.97742, 12.67984, 15.99289, 11.82742));
    private static final VoxelShape MINER_MANAGER_2_N = or(
            Block.box(-4.82016, 13.99289, 1.97742, 7.17984, 18.99289, 13.82742),
            Block.box(-9.82016, -0.00711, 3.97742, 12.17984, 14.99289, 11.82742),
            Block.box(-9.54645, 0.00711, 0.60355, -7.54645, 14.00711, 2.60355),
            Block.box(7.24838, 13.99289, 12.20789, 9.24838, 22.99289, 14.20789));
    private static final VoxelShape MINER_MOTOR_N = or(
            Block.box(-4.38224, 0.00711, -0.48566, -2.00724, 16.00711, 1.83934),
            Block.box(-4.38224, 0.00711, 14.11434, -2.00724, 16.00711, 16.43934),
            Block.box(18.11776, 0.00711, 14.11434, 20.49276, 16.00711, 16.43934),
            Block.box(18.11776, 0.00711, -0.48566, 20.49276, 16.00711, 1.83934),
            Block.box(0, 0, 0, 16, 16, 16));
    private static final VoxelShape MINER_PLATFORM_N = or(
            Block.box(-5.13224, 11.99289, -1.23566, 28.11776, 11.99289, 17.11434),
            Block.box(2.61776, -0.00711, 3.01434, 12.86776, 11.99289, 12.86434),
            Block.box(18.01776, -0.00711, 14.11434, 20.39276, 10.99289, 16.43934),
            Block.box(-4.38224, -0.00711, 14.11434, -2.00724, 10.99289, 16.43934),
            Block.box(-9.54645, 0.00711, 0.60355, -7.54645, 16.00711, 2.60355),
            Block.box(-4.38224, -0.00711, -0.48566, -2.00724, 10.99289, 1.83934),
            Block.box(18.01776, -0.00711, -0.48566, 20.39276, 10.99289, 1.83934));
    private static final VoxelShape MINER_SEPARATOR_N = or(
            Block.box(-0.25686, 3.86653, 1.9362, 15.84314, 13.11653, 14.1112),
            Block.box(0.24314, 14.53074, 3.85042, 11.84314, 15.78074, 12.17542),
            Block.box(12.59314, 17.78074, 7.45042, 13.74314, 28.78074, 8.57542));
    private static final VoxelShape MINER_VACUUM_N = or(
            Block.box(-0.68024, 0.47258, 2.86434, 7.31976, 8.47258, 13.11434),
            Block.box(7.31976, 2.47258, 2.86434, 15.31976, 10.47258, 13.11434),
            Block.box(2.01776, 2.00711, -0.48566, 4.39276, 16.00711, 1.83934),
            Block.box(2.01776, 2.00711, 14.11434, 4.39276, 16.00711, 16.43934));

    private ModBlockShapes() {}

    static VoxelShape get(String blockId, BlockState state) {
        Direction facing = state.hasProperty(HorizontalDirectionalBlock.FACING)
                ? state.getValue(HorizontalDirectionalBlock.FACING) : Direction.NORTH;
        return switch (blockId) {
            case "block_teste" -> DECANTER;
            case "fence" -> directional(facing, FENCE_N, FENCE_E, FENCE_S, FENCE_W);
            case "fence_vertical" -> directional(facing, VERTICAL_FENCE_N, VERTICAL_FENCE_E, VERTICAL_FENCE_S, VERTICAL_FENCE_W);
            case "miner_zero" -> directional(facing, MINER_ZERO_N, MINER_ZERO_E, MINER_ZERO_S, MINER_ZERO_W);
            case "miner_mk1" -> MINER_MK1;
            case "miner_mk1_back" -> rotate(MINER_BACK_N, facing);
            case "miner_mk1_broca" -> rotate(MINER_BROCA_N, facing);
            case "miner_mk1_gerenciador_parte1" -> rotate(MINER_MANAGER_1_N, facing);
            case "miner_mk1_gerenciador_parte2" -> rotate(MINER_MANAGER_2_N, facing);
            case "miner_mk1_motor" -> rotate(MINER_MOTOR_N, facing);
            case "miner_mk1_plataforma" -> rotate(MINER_PLATFORM_N, facing);
            case "miner_mk1_separador" -> rotate(MINER_SEPARATOR_N, facing);
            case "miner_mk1_vacum" -> rotate(MINER_VACUUM_N, facing);
            case "overclock" -> OVERCLOCK;
            case "horizontal_conveior" -> (facing == Direction.EAST || facing == Direction.WEST) ? HORIZONTAL_EW : HORIZONTAL_NS;
            case "diagonal_conveior" -> directional(facing, DIAGONAL_N, DIAGONAL_E, DIAGONAL_S, DIAGONAL_W);
            case "coner_conveior" -> directional(facing, CORNER_N, CORNER_E, CORNER_S, CORNER_W);
            case "furnace_input" -> directional(facing, INPUT_N, INPUT_E, INPUT_S, INPUT_W);
            default -> Shapes.block();
        };
    }

    private static VoxelShape directional(Direction facing, VoxelShape north, VoxelShape east, VoxelShape south, VoxelShape west) {
        return switch (facing) {
            case EAST -> east;
            case SOUTH -> south;
            case WEST -> west;
            default -> north;
        };
    }

    private static VoxelShape or(VoxelShape first, VoxelShape second, VoxelShape... rest) {
        VoxelShape[] shapes = new VoxelShape[rest.length + 1];
        shapes[0] = second;
        System.arraycopy(rest, 0, shapes, 1, rest.length);
        return Shapes.or(first, shapes);
    }

    private static VoxelShape rotate(VoxelShape north, Direction facing) {
        if (facing == Direction.NORTH) return north;
        VoxelShape rotated = Shapes.empty();
        for (AABB box : north.toAabbs()) {
            double minX;
            double maxX;
            double minZ;
            double maxZ;
            switch (facing) {
                case EAST -> {
                    minX = 1 - box.maxZ;
                    maxX = 1 - box.minZ;
                    minZ = box.minX;
                    maxZ = box.maxX;
                }
                case SOUTH -> {
                    minX = 1 - box.maxX;
                    maxX = 1 - box.minX;
                    minZ = 1 - box.maxZ;
                    maxZ = 1 - box.minZ;
                }
                case WEST -> {
                    minX = box.minZ;
                    maxX = box.maxZ;
                    minZ = 1 - box.maxX;
                    maxZ = 1 - box.minX;
                }
                default -> { return north; }
            }
            rotated = Shapes.or(rotated, Shapes.create(minX, box.minY, minZ, maxX, box.maxY, maxZ));
        }
        return rotated;
    }
}
