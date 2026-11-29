package net.awyvrix.immersive.core;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public record InteractionContext(
        Level level,
        BlockPos pos,
        Player player,
        InteractionHand hand,
        ItemStack stack,
        BlockHitResult hit
) {
    public Vec3 localHit() {
        return hit.getLocation().subtract(Vec3.atLowerCornerOf(pos));
    }

    public Direction face() {
        return hit.getDirection();
    }

    public BlockState state() {
        return level.getBlockState(pos);
    }

    public boolean isClientSide() {
        return level.isClientSide();
    }
}