package net.awyvrix.genetics.content.blocks.cloner;

import net.awyvrix.genetics.content.blocks.incubator.IncubatorBlock;
import net.awyvrix.genetics.content.inits.ModBlockEntities;
import net.awyvrix.genetics.content.inits.ModItems;
import net.awyvrix.genetics.content.inits.ModTriggers;
import net.awyvrix.genetics.content.sounds.ModSounds;
import net.awyvrix.genetics.util.VisualUtil;
import net.awyvrix.immersive.basic.BasicRenderers;
import net.awyvrix.immersive.basic.Elements;
import net.awyvrix.immersive.basic.SingleItemStorage;
import net.awyvrix.immersive.basic.SingleItemTransfer;
import net.awyvrix.immersive.core.Element;
import net.awyvrix.immersive.core.ImmersiveLayout;
import net.awyvrix.immersive.core.ImmersiveLayoutProvider;
import net.awyvrix.immersive.core.InteractionContext;
import net.awyvrix.immersive.elements.ButtonElement;
import net.awyvrix.immersive.elements.SlotElement;
import net.awyvrix.immersive.geometry.HitRegion;
import net.awyvrix.immersive.management.PersistenceManager;
import net.awyvrix.immersive.management.SyncManager;
import net.awyvrix.immersive.renderer.data.HoverResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import static net.awyvrix.genetics.util.ImmersiveUtil.getId;

public class ClonerBE extends BlockEntity implements ImmersiveLayoutProvider {
    public ClonerBE(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CLONER.get(), pos, state);
    }

    private final ImmersiveLayout layout = ImmersiveLayout.builder()
            .add(Elements.button(getId("process"))
                    .region(HitRegion.box(6.9, 1.8, 4.8, 9.1, 5.2, 5.2))
                    .hoverInfo(c -> new HoverResult(Component.translatable("immersive.gui.process"), true))
                    .onClick(this::process)
                    .render(c -> BasicRenderers.renderOutline(c, this)))

            .add(Elements.<ItemStack>slot(getId("crystal"))
                    .region(HitRegion.box(5, 6.25, 6.25, 11, 9.75, 9.75))
                    .hoverInfo(c -> new HoverResult(Component.translatable("immersive.gui.crystal"), true))
                    .storage(new SingleItemStorage(getId("crystal"), Items.AMETHYST_SHARD))
                    .handler(SingleItemTransfer.INSTANCE())
                    .render(c -> BasicRenderers.renderOutline(c, this)))

            .add(Elements.<ItemStack>slot(getId("matrix_sample"))
                    .region(HitRegion.box(11, 2.25, 6, 15.75, 10, 10))
                    .hoverInfo(c -> new HoverResult(Component.translatable("immersive.gui.cloner.sample"), true))
                    .storage(new SingleItemStorage(getId("matrix_sample"), ModItems.DNA_MATRIX.get()))
                    .handler(SingleItemTransfer.INSTANCE())
                    .render(c -> BasicRenderers.renderOutline(c, this)))

            .add(Elements.<ItemStack>slot(getId("material"))
                    .region(HitRegion.box(0.25, 2.25, 6, 5, 10, 10))
                    .hoverInfo(c -> new HoverResult(Component.translatable("immersive.gui.cloner.material"), true))
                    .storage(new SingleItemStorage(getId("material"), ModItems.DNA_MATRIX.get()))
                    .handler(SingleItemTransfer.INSTANCE())
                    .render(c -> BasicRenderers.renderOutline(c, this)))
            .build();

    public ItemInteractionResult interact(InteractionContext ctx) {
        for (Element element : layout.elements()) {
            if (element instanceof SlotElement<?> e) {
                if (!e.region().contains(ctx.state().getValue(IncubatorBlock.FACING), ctx.localHit())) continue;
                handleSlot(ctx, e);
                update();
                return ItemInteractionResult.SUCCESS;
            }
            if (element instanceof ButtonElement e) {
                if (!e.region().contains(ctx.state().getValue(IncubatorBlock.FACING), ctx.localHit())) continue;
                e.onClick().accept(ctx);
                update();
                return ItemInteractionResult.SUCCESS;
            }
        }
        update();
        return ItemInteractionResult.FAIL;
    }

    private void process(InteractionContext ctx) {
        if (getLevel() == null || getLevel().isClientSide()) return;
        SingleItemStorage crystal = layout.getStorage(getId("crystal"), SingleItemStorage.class);
        SingleItemStorage sample = layout.getStorage(getId("matrix_sample"), SingleItemStorage.class);
        SingleItemStorage material = layout.getStorage(getId("material"), SingleItemStorage.class);

        if (crystal == null || sample == null || material == null) return;
        if (crystal.isEmpty() || sample.isEmpty() || material.isEmpty()) {
            VisualUtil.playSound(level, worldPosition, ModSounds.FAIL.get());
            return;
        }
        material.set(sample.get());
        crystal.clear();
        update();
        VisualUtil.playSound(level, worldPosition, ModSounds.ENTER.get());
        VisualUtil.spawnParticles(level, worldPosition, ParticleTypes.WAX_OFF);
        ModTriggers.FLAG.get().trigger((ServerPlayer) ctx.player(), "clone_dna");
    }

    private void update() {
        if (getLevel() == null || getLevel().isClientSide) return;
        setChanged();
        SyncManager.syncDirty(this);
        getLevel().sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        PersistenceManager.save(layout, tag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        PersistenceManager.load(layout, tag);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);

        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    private <T> void handleSlot(InteractionContext ctx, SlotElement<T> element) {
        element.handler().handle(ctx, element.storage());
    }

    @Override
    public ImmersiveLayout layout() {
        return layout;
    }
}