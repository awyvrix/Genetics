package net.awyvrix.genetics.content.blocks.centrifuge;

import net.awyvrix.genetics.content.blocks.incubator.IncubatorBlock;
import net.awyvrix.genetics.content.inits.ModBlockEntities;
import net.awyvrix.genetics.content.inits.ModTriggers;
import net.awyvrix.genetics.content.sounds.ModSounds;
import net.awyvrix.genetics.data.samples.BloodSample;
import net.awyvrix.genetics.util.GuiUtil;
import net.awyvrix.genetics.util.VisualUtil;
import net.awyvrix.immersive.BloodSampleStorage;
import net.awyvrix.immersive.BloodSampleTransfer;
import net.awyvrix.immersive.basic.BasicRenderers;
import net.awyvrix.immersive.basic.Elements;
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
import net.awyvrix.immersive.storage.Storage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import static net.awyvrix.genetics.util.ImmersiveUtil.getId;

public class CentrifugeBE extends BlockEntity implements ImmersiveLayoutProvider {
    public CentrifugeBE(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CENTRIFUGE.get(), pos, state);
    }

    private final ImmersiveLayout layout = ImmersiveLayout.builder()
            .add(Elements.button(getId("process"))
                    .region(HitRegion.box(6, 1, 4.5, 8, 3, 6.5))
                    .hoverInfo(c -> new HoverResult(Component.translatable("immersive.gui.process"), true))
                    .onClick(this::process)
                    .render(c -> BasicRenderers.renderOutline(c, this)))

            .add(Elements.<BloodSample>slot(getId("material"))
                    .region(HitRegion.box(8.65, 0.4, 3.4, 10.35, 3.6, 5.1))
                    .hoverInfo(c -> formatStorage(getId("material"), "[I]"))
                    .storage(new BloodSampleStorage(getId("material")))
                    .handler(BloodSampleTransfer.INSTANCE())
                    .render(c -> BasicRenderers.renderOutline(c, this)))

            .add(Elements.<BloodSample>slot(getId("blood_sample1"))
                    .region(HitRegion.box(7, 3.75, 4.75, 9, 7.25, 6.75))
                    .hoverInfo(c -> formatStorage(getId("blood_sample1"), "[O]"))
                    .storage(new BloodSampleStorage(getId("blood_sample1")))
                    .handler(BloodSampleTransfer.INSTANCE())
                    .render(c -> BasicRenderers.renderOutline(c, this)))

            .add(Elements.<BloodSample>slot(getId("blood_sample2"))
                    .region(HitRegion.box(9, 3.75, 5, 11, 7.25, 7))
                    .hoverInfo(c -> formatStorage(getId("blood_sample2"), "[O]"))
                    .storage(new BloodSampleStorage(getId("blood_sample2")))
                    .handler(BloodSampleTransfer.INSTANCE())
                    .render(c -> BasicRenderers.renderOutline(c, this)))

            .add(Elements.<BloodSample>slot(getId("blood_sample3"))
                    .region(HitRegion.box(9.25, 3.75, 7, 11.25, 7.25, 9))
                    .hoverInfo(c -> formatStorage(getId("blood_sample3"), "[O]"))
                    .storage(new BloodSampleStorage(getId("blood_sample3")))
                    .handler(BloodSampleTransfer.INSTANCE())
                    .render(c -> BasicRenderers.renderOutline(c, this)))

            .add(Elements.<BloodSample>slot(getId("blood_sample4"))
                    .region(HitRegion.box(9, 3.75, 9, 11, 7.25, 11))
                    .hoverInfo(c -> formatStorage(getId("blood_sample4"), "[O]"))
                    .storage(new BloodSampleStorage(getId("blood_sample4")))
                    .handler(BloodSampleTransfer.INSTANCE())
                    .render(c -> BasicRenderers.renderOutline(c, this)))

            .add(Elements.<BloodSample>slot(getId("blood_sample5"))
                    .region(HitRegion.box(7, 3.75, 9.25, 9, 7.25, 11.25))
                    .hoverInfo(c -> formatStorage(getId("blood_sample5"), "[O]"))
                    .storage(new BloodSampleStorage(getId("blood_sample5")))
                    .handler(BloodSampleTransfer.INSTANCE())
                    .render(c -> BasicRenderers.renderOutline(c, this)))

            .add(Elements.<BloodSample>slot(getId("blood_sample6"))
                    .region(HitRegion.box(5, 3.75, 9, 7, 7.25, 11))
                    .hoverInfo(c -> formatStorage(getId("blood_sample6"), "[O]"))
                    .storage(new BloodSampleStorage(getId("blood_sample6")))
                    .handler(BloodSampleTransfer.INSTANCE())
                    .render(c -> BasicRenderers.renderOutline(c, this)))

            .add(Elements.<BloodSample>slot(getId("blood_sample7"))
                    .region(HitRegion.box(4.75, 3.75, 7, 6.75, 7.25, 9))
                    .hoverInfo(c -> formatStorage(getId("blood_sample7"), "[O]"))
                    .storage(new BloodSampleStorage(getId("blood_sample7")))
                    .handler(BloodSampleTransfer.INSTANCE())
                    .render(c -> BasicRenderers.renderOutline(c, this)))

            .add(Elements.<BloodSample>slot(getId("blood_sample8"))
                    .region(HitRegion.box(5, 3.75, 5, 7, 7.25, 7))
                    .hoverInfo(c -> formatStorage(getId("blood_sample8"), "[O]"))
                    .storage(new BloodSampleStorage(getId("blood_sample8")))
                    .handler(BloodSampleTransfer.INSTANCE())
                    .render(c -> BasicRenderers.renderOutline(c, this)))
            .build();

    public HoverResult formatStorage(ResourceLocation id, String key) {
        if (level == null) return new HoverResult(Component.translatable("immersive.gui.blood"), true);
        BloodSampleStorage storage = layout.getStorage(id, BloodSampleStorage.class);

        if (storage == null) return new HoverResult(Component.translatable("immersive.gui.blood"), true);
        BloodSample sample = storage.get().update(level.getGameTime());
        return new HoverResult(Component.translatable(key).append(" ").append(GuiUtil.formatGenes(sample.genes(), false)), true);
    }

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
        return ItemInteractionResult.FAIL;
    }

    private void process(InteractionContext ctx) {
        if (getLevel() == null || getLevel().isClientSide()) return;
        BloodSampleStorage material = layout.getStorage(getId("material"), BloodSampleStorage.class);

        if (material == null) return;
        if (material.isEmpty() || material.get().size() == 1) {
            VisualUtil.playSound(level, worldPosition, ModSounds.FAIL.get());
            return;
        }
        BloodSample sample = material.get();
        for (BloodSampleStorage storage : layout.getStorages(BloodSampleStorage.class)) {
            if (!storage.isEmpty()) continue;
            if (sample.genes().isEmpty()) {
                material.clear();
                break;
            }
            storage.set(new BloodSample(sample.genes().getLast(), sample.freshness(), sample.freezeTime()));
            sample = sample.removeLast();
            material.set(sample);
        }
        update();
        VisualUtil.playSound(level, worldPosition, ModSounds.ENTER.get());
        VisualUtil.spawnParticles(level, worldPosition, ParticleTypes.WAX_OFF);
        ModTriggers.FLAG.get().trigger((ServerPlayer) ctx.player(), "centrifuge_craft");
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