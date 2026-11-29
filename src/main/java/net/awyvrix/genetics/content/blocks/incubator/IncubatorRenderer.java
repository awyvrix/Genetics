package net.awyvrix.genetics.content.blocks.incubator;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.awyvrix.genetics.Genetics;
import net.awyvrix.genetics.content.inits.ModBlocks;
import net.awyvrix.genetics.content.processing.incubation.IncubationConditions;
import net.awyvrix.genetics.util.MathUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.renderable.BakedModelRenderable;
import net.neoforged.neoforge.client.model.renderable.ITextureRenderTypeLookup;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.ArrayList;
import java.util.List;

import static net.awyvrix.genetics.util.MathUtil.convertPos;

public class IncubatorRenderer implements BlockEntityRenderer<IncubatorBE> {
    private final BakedModelRenderable model;
    private final ItemRenderer itemRenderer;

    private final List<Vec3> items = new ArrayList<>();
    private static final ITextureRenderTypeLookup TEXTURE_RENDER_TYPE_LOOKUP = texture -> RenderType.translucent();
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "textures/block/tech/incubator.png");

    public IncubatorRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();

        model = BakedModelRenderable.of(Minecraft.getInstance().getModelManager().getModel(ModelResourceLocation.standalone(
                ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "block/tech/incubator_connection"))));

        items.add(new Vec3(0.1, -0.1, 0.1));
        items.add(new Vec3(0.2, 0, 0.05));
        items.add(new Vec3(0.05, 0.05, -0.05));
        items.add(new Vec3(-0.2, 0.07, -0.07));
    }

    @Override
    public void render(IncubatorBE blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        for (Direction direction : blockEntity.connections()) {
            renderModel(MathUtil.rotateVec3(new Vec3(0, 2, -6.5), direction, 0, 0, 0), poseStack, bufferSource, packedLight, packedOverlay, partialTick);
        }
        IncubationConditions conditions = blockEntity.targetIncubationConditions();
        ItemStackHandler inventory = blockEntity.getInventory();
        Level level = blockEntity.getLevel();

        if (level == null) return;
        if (!level.getBlockState(blockEntity.getBlockPos()).is(ModBlocks.INCUBATOR)) return;
        BlockPos pos = blockEntity.getBlockPos();
        Direction direction = level.getBlockState(pos).getValue(IncubatorBlock.FACING);

        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);

            if (stack.isEmpty()) continue;
            renderItem(items.get(slot), stack, slot, poseStack, bufferSource, packedLight, packedOverlay, partialTick, level);
        }
        renderDisplay(poseStack, bufferSource, packedLight, packedOverlay, direction, (float) conditions.temp(), (float) conditions.hv(), (float) conditions.ph());
    }

    private void renderModel(Vec3 position, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay, float partialTick) {
        poseStack.pushPose();
        poseStack.translate(convertPos(position.x), convertPos(position.y), convertPos(position.z));
        model.render(poseStack, bufferSource, TEXTURE_RENDER_TYPE_LOOKUP, packedLight, packedOverlay, partialTick, new BakedModelRenderable.Context(ModelData.EMPTY));
        poseStack.popPose();
    }

    private void renderItem(Vec3 basePos, ItemStack stack, int slot, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay, float partialTick, Level level) {
        poseStack.pushPose();

        float time = (level.getGameTime() + partialTick) / 20f;
        float phase = slot * 2.1f;

        double x = 0.4 + Math.sin(time * 0.55 + phase) * 0.07;
        double y = 0.9 + Math.sin(time * 0.9 + phase) * 0.035;
        double z = 0.4 + Math.cos(time * 0.65 + phase) * 0.07;

        float yaw = time * 20f + slot * 97f;
        float pitch = (float)Math.sin(time * 0.8 + phase) * 8f;
        float roll = (float)Math.cos(time * 0.65 + phase) * 6f;

        poseStack.translate(x+basePos.x, y+basePos.y-0.4, z+basePos.z);
        poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
        poseStack.mulPose(Axis.XP.rotationDegrees(pitch));
        poseStack.mulPose(Axis.ZP.rotationDegrees(roll));
        poseStack.scale(0.25f, 0.25f, 0.25f);

        itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, packedLight, packedOverlay, poseStack, buffer, level, slot);

        poseStack.popPose();
    }

    private void renderDisplay(PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay,
                               Direction direction, float temperature, float hv, float ph) {
        renderDisplayElement(poseStack, buffer, packedLight, packedOverlay, direction, 0, 0, temperature, true);
        renderDisplayElement(poseStack, buffer, packedLight, packedOverlay, direction, 2, -5, hv, false);
        renderDisplayElement(poseStack, buffer, packedLight, packedOverlay, direction, 4, -10, ph, false);
    }

    private void renderDisplayElement(PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay,
                                      Direction direction, int textureX, int val, float value, boolean temperature) {
        int offset = temperature
                ? Math.clamp(Math.round(value), -10, 10)
                : Math.clamp(Math.round(value), 0, 10);

        float u0 = textureX / 32f;
        float u1 = (textureX + 2) / 32f;
        float v0 = (20 - offset) / 32f;
        float v1 = (21 - offset) / 32f;

        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(TEXTURE));
        PoseStack.Pose pose = poseStack.last();

        renderQuad(consumer, pose, direction, val, u0, v0, u1, v1, packedLight, packedOverlay);
    }

    private void renderQuad(VertexConsumer consumer, PoseStack.Pose pose, Direction direction, float val, float u0, float v0, float u1, float v1,
                            int light, int overlay) {
        addVertex(consumer, pose, direction, 14 + val, 1, 1.95f, u0, v0, light, overlay);
        addVertex(consumer, pose, direction, 12 + val, 1, 1.95f, u0, v1, light, overlay);
        addVertex(consumer, pose, direction, 12 + val, 2, 1.95f, u1, v1, light, overlay);
        addVertex(consumer, pose, direction, 14 + val, 2, 1.95f, u1, v0, light, overlay);
    }

    private void addVertex(VertexConsumer consumer, PoseStack.Pose pose, Direction direction, float x, float y, float z,
                           float u, float v, int light, int overlay) {
        Vec3 pos = MathUtil.rotateVec3(new Vec3(x, y, z), direction);

        consumer.addVertex(pose, convertPos(pos.x), convertPos(pos.y), convertPos(pos.z))
                .setColor(255, 255, 255, 255)
                .setUv(u, v)
                .setOverlay(overlay)
                .setLight(light)
                .setNormal(pose, 0, 1, 0);
    }
}