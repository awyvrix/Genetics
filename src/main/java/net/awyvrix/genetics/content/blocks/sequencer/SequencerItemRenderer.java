package net.awyvrix.genetics.content.blocks.sequencer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.awyvrix.genetics.content.inits.ModBlocks;
import net.awyvrix.genetics.data.samples.BloodSample;
import net.awyvrix.genetics.util.BlockDataUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

import java.util.Map;

import static net.awyvrix.genetics.util.ModelRenderUtil.renderAll;

public class SequencerItemRenderer extends BlockEntityWithoutLevelRenderer {
    private final SequencerBE dummyBE = new SequencerBE(BlockPos.ZERO, ModBlocks.SEQUENCER.get().defaultBlockState());

    public SequencerItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        BlockState state = ModBlocks.SEQUENCER.get().defaultBlockState();
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(state, poseStack, buffer, packedLight, packedOverlay, ModelData.EMPTY, null);
        Level level = Minecraft.getInstance().level;

        if (buffer instanceof MultiBufferSource.BufferSource bufferSource) {
            bufferSource.endBatch();
        }

        if (level == null) return;
        RegistryAccess registries = level.registryAccess();

        Map<String, ItemStack> items = BlockDataUtil.getItems(stack, registries);
        Map<String, BloodSample> samples = BlockDataUtil.getSamples(stack, registries);
        renderAll(
            dummyBE.layout(), Direction.NORTH,
            items, samples,
            poseStack, buffer, packedLight, packedOverlay, 0.0f
        );
    }
}