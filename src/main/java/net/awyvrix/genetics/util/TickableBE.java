package net.awyvrix.genetics.util;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;

public interface TickableBE {
    default void tick() {};
    default void clientTick() {};

    static <T extends BlockEntity>BlockEntityTicker<T> getTickerHelper(Level level) {
        return level.isClientSide() ? null : (level0, pos0, state0, blockEntity) -> ((TickableBE)blockEntity).tick();
    }

    static <T extends BlockEntity>BlockEntityTicker<T> getClientTickerHelper(Level level) {
        return !level.isClientSide() ? null : (level0, pos0, state0, blockEntity) -> ((TickableBE)blockEntity).clientTick();
    }
}