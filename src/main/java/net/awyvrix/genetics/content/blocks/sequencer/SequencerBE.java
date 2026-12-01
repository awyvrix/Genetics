package net.awyvrix.genetics.content.blocks.sequencer;

import net.awyvrix.genetics.content.blocks.incubator.IncubatorBlock;
import net.awyvrix.genetics.content.data.ModDataComponents;
import net.awyvrix.genetics.content.data.custom.GeneValue;
import net.awyvrix.genetics.content.data.samples.BloodSample;
import net.awyvrix.genetics.content.data.samples.MatrixSample;
import net.awyvrix.genetics.content.inits.ModBlockEntities;
import net.awyvrix.genetics.content.inits.ModItems;
import net.awyvrix.genetics.content.sounds.ModSounds;
import net.awyvrix.genetics.util.VisualUtil;
import net.awyvrix.immersive.BloodSampleStorage;
import net.awyvrix.immersive.BloodSampleTransfer;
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
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

import static net.awyvrix.genetics.util.ImmersiveUtil.getId;

public class SequencerBE extends BlockEntity implements ImmersiveLayoutProvider {
    public SequencerBE(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SEQUENCER.get(), pos, state);
    }

    private final ImmersiveLayout layout = ImmersiveLayout.builder()
            .add(Elements.button(getId("sequence"))
                    .region(HitRegion.box(6.5, -0.25, 4.75, 9.5, 2.25, 5.25))
                    .onClick(c -> sequence()))

            .add(Elements.button(getId("desequence"))
                    .region(HitRegion.box(6.5, 3.75, 4.75, 9.5, 6.25, 5.25))
                    .onClick(c -> desequence()))

            .add(Elements.<ItemStack>slot(getId("crystal"))
                    .region(HitRegion.box(4.75, 5.75, 6.75, 11.25, 8.25, 9.25))
                    .storage(new SingleItemStorage(getId("crystal"), Items.AMETHYST_SHARD))
                    .handler(SingleItemTransfer.INSTANCE()))

            .add(Elements.<ItemStack>slot(getId("matrix"))
                    .region(HitRegion.box(5.75, 1.75, 5.75, 10.25, 4.25, 10.25))
                    .storage(new SingleItemStorage(getId("matrix"), ModItems.DNA_MATRIX.get()))
                    .handler(SingleItemTransfer.INSTANCE()))

            .add(Elements.<BloodSample>slot(getId("sample1"))
                    .region(HitRegion.box(10.75, 1.25, 4.75, 12.75, 4.75, 6.75))
                    .storage(new BloodSampleStorage(getId("sample1")))
                    .handler(BloodSampleTransfer.INSTANCE()))

            .add(Elements.<BloodSample>slot(getId("sample2"))
                    .region(HitRegion.box(10.75, 1.25, 7, 12.75, 4.75, 9))
                    .storage(new BloodSampleStorage(getId("sample2")))
                    .handler(BloodSampleTransfer.INSTANCE()))

            .add(Elements.<BloodSample>slot(getId("sample3"))
                    .region(HitRegion.box(10.75, 1.25, 9.25, 12.75, 4.75, 11.25))
                    .storage(new BloodSampleStorage(getId("sample3")))
                    .handler(BloodSampleTransfer.INSTANCE()))

            .add(Elements.<BloodSample>slot(getId("sample4"))
                    .region(HitRegion.box(3.5, 1.25, 9.25, 5.5, 4.75, 11.25))
                    .storage(new BloodSampleStorage(getId("sample4")))
                    .handler(BloodSampleTransfer.INSTANCE()))

            .add(Elements.<BloodSample>slot(getId("sample5"))
                    .region(HitRegion.box(3.5, 1.25, 7, 5.5, 4.75, 9))
                    .storage(new BloodSampleStorage(getId("sample5")))
                    .handler(BloodSampleTransfer.INSTANCE()))

            .add(Elements.<BloodSample>slot(getId("sample6"))
                    .region(HitRegion.box(3.5, 1.25, 4.75, 5.5, 4.75, 6.75))
                    .storage(new BloodSampleStorage(getId("sample6")))
                    .handler(BloodSampleTransfer.INSTANCE()))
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

    private void sequence() {
        if (getLevel() == null || getLevel().isClientSide()) return;
        SingleItemStorage crystal = layout.getStorage(getId("crystal"), SingleItemStorage.class);
        SingleItemStorage matrix = layout.getStorage(getId("matrix"), SingleItemStorage.class);

        if (crystal == null || matrix == null) return;
        if (crystal.isEmpty() || !matrix.isEmpty()) {
            VisualUtil.playSound(level, worldPosition, ModSounds.FAIL.get());
            return;
        }
        int count = 0;
        int totalHealth = 0;
        List<GeneValue> genes = new ArrayList<>();

        for (BloodSampleStorage storage : layout.getStorages(BloodSampleStorage.class)) {
            if (storage.isEmpty()) continue;
            BloodSample sample = storage.get();

            totalHealth += sample.freshness();
            count++;
            int rest = 6-genes.size();

            if (rest == 0) break;
            for (int i = 0; i < rest && i < sample.size(); i++) {
                genes.add(sample.genes().getLast());
                sample = sample.removeLast();
            }
            storage.set(sample);
        }
        if (count == 0) {
            VisualUtil.playSound(level, worldPosition, ModSounds.FAIL.get());
            return;
        }
        MatrixSample newMatrix = new MatrixSample(genes, totalHealth / count);
        newMatrix = newMatrix.mapPurity();

        ItemStack stack = new ItemStack(ModItems.DNA_MATRIX.get());
        stack.set(ModDataComponents.MATRIX_SAMPLE, newMatrix);
        matrix.set(stack);
        crystal.clear();

        VisualUtil.playSound(level, worldPosition, ModSounds.ENTER.get());
        VisualUtil.spawnParticles(level, worldPosition, ParticleTypes.WAX_OFF);
        update();
    }

    private void desequence() {
        if (getLevel() == null || getLevel().isClientSide()) return;
        SingleItemStorage crystal = layout.getStorage(getId("crystal"), SingleItemStorage.class);
        SingleItemStorage matrix = layout.getStorage(getId("matrix"), SingleItemStorage.class);

        if (crystal == null || matrix == null) return;
        if (matrix.isEmpty()) {
            VisualUtil.playSound(level, worldPosition, ModSounds.FAIL.get());
            return;
        }
        MatrixSample matrixSample = matrix.get().get(ModDataComponents.MATRIX_SAMPLE);

        if (!matrix.get().has(ModDataComponents.MATRIX_SAMPLE)) return;
        for (BloodSampleStorage storage : layout.getStorages(BloodSampleStorage.class)) {
            if (!storage.isEmpty()) continue;
            GeneValue value = matrixSample.getLast();

            if (value == null) break;
            storage.set(new BloodSample(matrixSample.getLast(), matrixSample.stability(), 20));
            matrixSample = matrixSample.removeLast();
        }
        if (!matrix.isEmpty()) {
            matrix.clear();
        } else {
            ItemStack stack = new ItemStack(ModItems.DNA_MATRIX.get());
            stack.set(ModDataComponents.MATRIX_SAMPLE, matrixSample);
            matrix.set(stack);
        }

        VisualUtil.playSound(level, worldPosition, ModSounds.ENTER.get());
        VisualUtil.spawnParticles(level, worldPosition, ParticleTypes.WAX_OFF);
        update();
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