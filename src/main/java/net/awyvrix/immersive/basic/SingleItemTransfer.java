package net.awyvrix.immersive.basic;

import net.awyvrix.genetics.util.VisualUtil;
import net.awyvrix.immersive.core.InteractionContext;
import net.awyvrix.immersive.storage.Storage;
import net.awyvrix.immersive.storage.TransferHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class SingleItemTransfer implements TransferHandler<ItemStack> {

    @Override
    public boolean canInsert(InteractionContext ctx, Storage<ItemStack> storage) {
        ItemStack stack = ctx.stack();

        if (stack.isEmpty()) return false;
        if (!storage.isEmpty()) return false;
        return true;
    }

    @Override
    public boolean canExtract(InteractionContext ctx, Storage<ItemStack> storage) {
        ItemStack stack = ctx.stack();

        if (storage.isEmpty()) return false;
        if (!stack.isEmpty()) {
            if (stack.getCount() >= stack.getMaxStackSize()) return false;
            if (!ItemStack.isSameItemSameComponents(stack, storage.get())) return false;
        }
        return true;
    }

    @Override
    public InteractionResult insert(InteractionContext ctx, Storage<ItemStack> storage) {
        if (!canInsert(ctx, storage)) return InteractionResult.FAIL;
        if (!storage.canInsertCheck(ctx.stack())) return InteractionResult.FAIL;
        Level level = ctx.level();
        BlockPos pos = ctx.pos();
        ItemStack stack = ctx.stack();
        ItemStack toTarget = stack.copyWithCount(1);

        storage.set(toTarget);
        stack.shrink(1);
        ctx.player().setItemInHand(ctx.hand(), stack);

        VisualUtil.playSound(level, pos, SoundEvents.VAULT_INSERT_ITEM);
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult extract(InteractionContext ctx, Storage<ItemStack> storage) {
        if (!canExtract(ctx, storage)) return InteractionResult.FAIL;
        Level level = ctx.level();
        BlockPos pos = ctx.pos();

        ctx.player().addItem(storage.get());
        storage.clear();

        VisualUtil.playSound(level, pos, SoundEvents.VAULT_EJECT_ITEM);
        return InteractionResult.SUCCESS;
    }

    public static SingleItemTransfer INSTANCE() {
        return new SingleItemTransfer();
    }
}