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
        if (context.getLevel().isClientSide()) return InteractionResult.SUCCESS;
        BlockPos origin = context.getClickedPos();
        Vec3 target = context.getPlayer() == null ? Vec3.atCenterOf(origin) : context.getPlayer().position();
        BlockPos nearest = findNearestResourceNode(context.getLevel(), origin, target);
        double nearestDistance = nearest == null ? Double.MAX_VALUE : nearest.distToCenterSqr(target);
        if (context.getPlayer() instanceof ServerPlayer player) {
            if (nearest == null) player.sendSystemMessage(Component.translatable("message.minersdream.locate.none"));
            else player.sendSystemMessage(Component.translatable("message.minersdream.locate.found",
                    Math.round(Math.sqrt(nearestDistance))));
        }
        return InteractionResult.SUCCESS;
    }

    public static BlockPos findNearestResourceNode(LevelReader level, BlockPos origin, Vec3 target) {
        BlockPos nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-32, -32, -32), origin.offset(32, 32, 32))) {
            if (level.getBlockState(pos).is(RESOURCE_NODES)) {
                double distance = pos.distToCenterSqr(target);
                if (distance < nearestDistance) {
                    nearestDistance = distance;
                    nearest = pos.immutable();
                }
            }
        }
        return nearest;
    }
}
