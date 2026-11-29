package net.awyvrix.immersive.storage;

import net.awyvrix.immersive.core.InteractionContext;
import net.minecraft.world.InteractionResult;

public interface TransferHandler<T> {
    boolean canInsert(InteractionContext ctx, Storage<T> storage);
    boolean canExtract(InteractionContext ctx, Storage<T> storage);

    InteractionResult insert(InteractionContext ctx, Storage<T> storage);
    InteractionResult extract(InteractionContext ctx, Storage<T> storage);

    default InteractionResult handle(InteractionContext ctx, Storage<T> storage) {
        if (canInsert(ctx, storage)) return insert(ctx, storage);
        if (canExtract(ctx, storage)) return extract(ctx, storage);
        return InteractionResult.FAIL;
    }
}