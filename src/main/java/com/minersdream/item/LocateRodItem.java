package com.minersdream.item;

import com.minersdream.MinersDream;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.Vec3;

public final class LocateRodItem extends Item {
    public static final TagKey<Block> RESOURCE_NODES = TagKey.create(net.minecraft.core.registries.Registries.BLOCK, MinersDream.id("resource_nodes"));

    public LocateRodItem(Item.Properties properties) { super(properties); }
    public LocateRodItem() { super(new Item.Properties()); }

    @Override public InteractionResult useOn(UseOnContext context) {
        var player = context.getPlayer();
        boolean canUsePlayerCooldown = player != null && (!(player instanceof ServerPlayer serverPlayer) || serverPlayer.connection != null);
        if (canUsePlayerCooldown && player.getCooldowns().isOnCooldown(context.getItemInHand())) {
            return InteractionResult.PASS;
        }
        if (canUsePlayerCooldown) player.getCooldowns().addCooldown(context.getItemInHand(), 20);
        if (context.getLevel().isClientSide()) return InteractionResult.SUCCESS;
        BlockPos origin = context.getClickedPos();
        Vec3 target = context.getPlayer() == null ? Vec3.atCenterOf(origin) : context.getPlayer().position();
        BlockPos nearest = findNearestResourceNode(context.getLevel(), origin, target);
        double nearestDistance = nearest == null ? Double.MAX_VALUE : nearest.distToCenterSqr(target);
        if (player instanceof ServerPlayer serverPlayer && serverPlayer.connection != null) {
            if (nearest == null) serverPlayer.sendSystemMessage(Component.translatable("message.minersdream.locate.none"));
            else serverPlayer.sendSystemMessage(Component.translatable("message.minersdream.locate.found",
                    Math.round(Math.sqrt(nearestDistance))));
        }
        return InteractionResult.SUCCESS;
    }

    public static BlockPos findNearestResourceNode(LevelReader level, BlockPos origin, Vec3 target) {
        BlockPos nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        int minX = origin.getX() - 32;
        int maxX = origin.getX() + 32;
        int minY = Math.max(origin.getY() - 32, level.getMinY());
        int maxY = Math.min(origin.getY() + 32, level.getMaxY() - 1);
        int minZ = origin.getZ() - 32;
        int maxZ = origin.getZ() + 32;
        for (int chunkX = Math.floorDiv(minX, 16); chunkX <= Math.floorDiv(maxX, 16); chunkX++) {
            for (int chunkZ = Math.floorDiv(minZ, 16); chunkZ <= Math.floorDiv(maxZ, 16); chunkZ++) {
                if (!level.hasChunk(chunkX, chunkZ)) continue;
                int fromX = Math.max(minX, chunkX * 16);
                int toX = Math.min(maxX, chunkX * 16 + 15);
                int fromZ = Math.max(minZ, chunkZ * 16);
                int toZ = Math.min(maxZ, chunkZ * 16 + 15);
                for (int x = fromX; x <= toX; x++) {
                    for (int y = minY; y <= maxY; y++) {
                        for (int z = fromZ; z <= toZ; z++) {
                            BlockPos pos = new BlockPos(x, y, z);
                            if (!level.getBlockState(pos).is(RESOURCE_NODES)) continue;
                            double distance = pos.distToCenterSqr(target);
                            if (distance < nearestDistance) {
                                nearestDistance = distance;
                                nearest = pos;
                            }
                        }
                    }
                }
            }
        }
        return nearest;
    }
}
