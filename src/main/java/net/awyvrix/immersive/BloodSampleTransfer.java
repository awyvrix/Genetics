package net.awyvrix.immersive;

import net.awyvrix.genetics.content.data.ModDataComponents;
import net.awyvrix.genetics.content.data.samples.BloodSample;
import net.awyvrix.genetics.content.inits.ModItems;
import net.awyvrix.genetics.util.VisualUtil;
import net.awyvrix.immersive.core.InteractionContext;
import net.awyvrix.immersive.storage.Storage;
import net.awyvrix.immersive.storage.TransferHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class BloodSampleTransfer implements TransferHandler<BloodSample> {

    @Override
    public boolean canInsert(InteractionContext ctx, Storage<BloodSample> storage) {
        ItemStack stack = ctx.stack();

        if (!stack.has(ModDataComponents.BLOOD_SAMPLE)) return false;
        if (!storage.isEmpty()) return false;
        return true;
    }

    @Override
    public boolean canExtract(InteractionContext ctx, Storage<BloodSample> storage) {
        ItemStack stack = ctx.stack();

        if (!stack.is(ModItems.SYRINGE)) return false;
        if (stack.has(ModDataComponents.BLOOD_SAMPLE) && !stack.get(ModDataComponents.BLOOD_SAMPLE).isEmpty()) return false;
        if (storage.isEmpty() || storage.get() == null) return false;
        return true;
    }

    @Override
    public InteractionResult insert(InteractionContext ctx, Storage<BloodSample> storage) {
        if (!canInsert(ctx, storage)) return InteractionResult.FAIL;
        if (!storage.canInsertCheck(ctx.stack().get(ModDataComponents.BLOOD_SAMPLE))) return InteractionResult.FAIL;
        Level level = ctx.level();
        BlockPos pos = ctx.pos();
        ItemStack stack = ctx.stack();

        storage.set(stack.get(ModDataComponents.BLOOD_SAMPLE));
        stack.remove(ModDataComponents.BLOOD_SAMPLE);
        ctx.player().setItemInHand(ctx.hand(), stack);

        VisualUtil.playSound(level, pos, SoundEvents.VAULT_INSERT_ITEM);
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult extract(InteractionContext ctx, Storage<BloodSample> storage) {
        if (!canExtract(ctx, storage)) return InteractionResult.FAIL;
        Level level = ctx.level();
        BlockPos pos = ctx.pos();
        ItemStack stack = ctx.stack();

        stack.set(ModDataComponents.BLOOD_SAMPLE, storage.get());
        ctx.player().setItemInHand(ctx.hand(), stack);
        storage.clear();

        VisualUtil.playSound(level, pos, SoundEvents.VAULT_EJECT_ITEM);
        return InteractionResult.SUCCESS;
    }

    public static BloodSampleTransfer INSTANCE() {
        return new BloodSampleTransfer();
    }
}