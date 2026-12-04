package net.awyvrix.genetics.content.blocks.sequencer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.awyvrix.genetics.content.blocks.cloner.ClonerBlock;
import net.awyvrix.genetics.content.inits.ModBlocks;
import net.awyvrix.genetics.data.samples.BloodSample;
import net.awyvrix.immersive.BloodSampleStorage;
import net.awyvrix.immersive.core.ImmersiveLayout;
import net.awyvrix.immersive.elements.SlotElement;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.Map;

import static net.awyvrix.genetics.util.ImmersiveUtil.getId;
import static net.awyvrix.genetics.util.ModelRenderUtil.renderAll;

public class SequencerRenderer implements BlockEntityRenderer<SequencerBE> {
    public SequencerRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(SequencerBE blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        BlockState state = blockEntity.getBlockState();

        if (state.getBlock() != ModBlocks.SEQUENCER.get()) return;
        Direction direction = state.getValue(ClonerBlock.FACING);
        ImmersiveLayout layout = blockEntity.layout();

        Map<String, ItemStack> items = new HashMap<>();
        SlotElement<ItemStack> crystal = layout.getSlot(getId("crystal"));
        SlotElement<ItemStack> matrix = layout.getSlot(getId("matrix"));

        if (crystal != null && !crystal.storage().isEmpty()) items.put(getId("crystal").toString(), crystal.storage().get());
        if (matrix != null && !matrix.storage().isEmpty()) items.put(getId("matrix").toString(), matrix.storage().get());
        Map<String, BloodSample> samples = new HashMap<>();

        for (BloodSampleStorage storage : layout.getStorages(BloodSampleStorage.class)) {
            if (!storage.isEmpty()) {
                samples.put(storage.id().toString(), storage.get());
            }
        }

        renderAll(layout, direction, items, samples, poseStack, bufferSource, packedLight, packedOverlay, partialTick);
    }
}