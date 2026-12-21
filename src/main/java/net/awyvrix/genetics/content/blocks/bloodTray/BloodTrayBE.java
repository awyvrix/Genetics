package net.awyvrix.genetics.content.blocks.bloodTray;

import net.awyvrix.genetics.content.inits.ModBlockEntities;
import net.awyvrix.genetics.data.samples.BloodSample;
import net.awyvrix.genetics.util.GuiUtil;
import net.awyvrix.genetics.util.TickableBE;
import net.awyvrix.immersive.BloodSampleStorage;
import net.awyvrix.immersive.BloodSampleTransfer;
import net.awyvrix.immersive.basic.BasicRenderers;
import net.awyvrix.immersive.basic.Elements;
import net.awyvrix.immersive.core.Element;
import net.awyvrix.immersive.core.ImmersiveLayout;
import net.awyvrix.immersive.core.ImmersiveLayoutProvider;
import net.awyvrix.immersive.core.InteractionContext;
import net.awyvrix.immersive.elements.SlotElement;
import net.awyvrix.immersive.geometry.HitRegion;
import net.awyvrix.immersive.management.PersistenceManager;
import net.awyvrix.immersive.management.SyncManager;
import net.awyvrix.immersive.renderer.data.HoverResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import static net.awyvrix.genetics.util.ImmersiveUtil.getId;

public class BloodTrayBE extends BlockEntity implements ImmersiveLayoutProvider, TickableBE {
    public BloodTrayBE(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BLOOD_TRAY.get(), pos, state);
    }

    private final ImmersiveLayout layout = ImmersiveLayout.builder()
            .add(Elements.<BloodSample>slot(getId("blood_sample1"))
                    .region(HitRegion.box(9.5, 0.75, 4.5, 11.5, 4.25, 6.5))
                    .storage(new BloodSampleStorage(getId("blood_sample1")))
                    .handler(BloodSampleTransfer.INSTANCE())
                    .render(c -> BasicRenderers.renderOutline(c, this))
                    .hoverInfo(c -> formatStorage(getId("blood_sample1"), "")))

            .add(Elements.<BloodSample>slot(getId("blood_sample2"))
                    .region(HitRegion.box(7, 0.75, 4.5, 9, 4.25, 6.5))
                    .storage(new BloodSampleStorage(getId("blood_sample2")))
                    .handler(BloodSampleTransfer.INSTANCE())
                    .render(c -> BasicRenderers.renderOutline(c, this))
                    .hoverInfo(c -> formatStorage(getId("blood_sample2"), "")))

            .add(Elements.<BloodSample>slot(getId("blood_sample3"))
                    .region(HitRegion.box(4.5, 0.75, 4.5, 6.5, 4.25, 6.5))
                    .storage(new BloodSampleStorage(getId("blood_sample3")))
                    .handler(BloodSampleTransfer.INSTANCE())
                    .render(c -> BasicRenderers.renderOutline(c, this))
                    .hoverInfo(c -> formatStorage(getId("blood_sample3"), "")))

            .add(Elements.<BloodSample>slot(getId("blood_sample4"))
                    .region(HitRegion.box(4.5, 0.75, 7, 6.5, 4.25, 9))
                    .storage(new BloodSampleStorage(getId("blood_sample4")))
                    .handler(BloodSampleTransfer.INSTANCE())
                    .render(c -> BasicRenderers.renderOutline(c, this))
                    .hoverInfo(c -> formatStorage(getId("blood_sample4"), "")))

            .add(Elements.<BloodSample>slot(getId("blood_sample5"))
                    .region(HitRegion.box(7, 0.75, 7, 9, 4.25, 9))
                    .storage(new BloodSampleStorage(getId("blood_sample5")))
                    .handler(BloodSampleTransfer.INSTANCE())
                    .render(c -> BasicRenderers.renderOutline(c, this))
                    .hoverInfo(c -> formatStorage(getId("blood_sample5"), "")))

            .add(Elements.<BloodSample>slot(getId("blood_sample6"))
                    .region(HitRegion.box(9.5, 0.75, 7, 11.5, 4.25, 9))
                    .storage(new BloodSampleStorage(getId("blood_sample6")))
                    .handler(BloodSampleTransfer.INSTANCE())
                    .render(c -> BasicRenderers.renderOutline(c, this))
                    .hoverInfo(c -> formatStorage(getId("blood_sample6"), "")))

            .add(Elements.<BloodSample>slot(getId("blood_sample7"))
                    .region(HitRegion.box(9.5, 0.75, 9.5, 11.5, 4.25, 11.5))
                    .storage(new BloodSampleStorage(getId("blood_sample7")))
                    .handler(BloodSampleTransfer.INSTANCE())
                    .render(c -> BasicRenderers.renderOutline(c, this))
                    .hoverInfo(c -> formatStorage(getId("blood_sample7"), "")))

            .add(Elements.<BloodSample>slot(getId("blood_sample8"))
                    .region(HitRegion.box(7, 0.75, 9.5, 9, 4.25, 11.5))
                    .storage(new BloodSampleStorage(getId("blood_sample8")))
                    .handler(BloodSampleTransfer.INSTANCE())
                    .render(c -> BasicRenderers.renderOutline(c, this))
                    .hoverInfo(c -> formatStorage(getId("blood_sample8"), "")))

            .add(Elements.<BloodSample>slot(getId("blood_sample9"))
                    .region(HitRegion.box(4.5, 0.75, 9.5, 6.5, 4.25, 11.5))
                    .storage(new BloodSampleStorage(getId("blood_sample9")))
                    .handler(BloodSampleTransfer.INSTANCE())
                    .render(c -> BasicRenderers.renderOutline(c, this))
                    .hoverInfo(c -> formatStorage(getId("blood_sample9"), "")))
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
                if (!e.region().contains(ctx.localHit())) continue;
                handleSlot(ctx, e);
                update();
                return ItemInteractionResult.SUCCESS;
            }
        }
        return ItemInteractionResult.FAIL;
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

    private int tick;

    @Override
    public void tick() {
        if (level == null || level.isClientSide()) return;
        tick++;

        if (tick % 100 == 0) {
            tick = 0;
            for (BloodSampleStorage storage : layout.getStorages(BloodSampleStorage.class)) {
                if (storage.isEmpty()) continue;
                BloodSample newS = storage.get().increaseFreezeTime(1, level.getGameTime());
                storage.set(newS);
                update();
            }
        }
    }
}