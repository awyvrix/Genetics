package net.awyvrix.genetics.util;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.awyvrix.genetics.Genetics;
import net.awyvrix.genetics.data.samples.BloodSample;
import net.awyvrix.immersive.BloodSampleStorage;
import net.awyvrix.immersive.basic.SingleItemStorage;
import net.awyvrix.immersive.core.ImmersiveLayout;
import net.awyvrix.immersive.elements.SlotElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.renderable.BakedModelRenderable;
import net.neoforged.neoforge.client.model.renderable.ITextureRenderTypeLookup;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static net.awyvrix.genetics.content.inits.ModelsInit.*;
import static net.awyvrix.genetics.util.ImmersiveUtil.getId;
import static net.awyvrix.genetics.util.MathUtil.voxelsToPos;

public final class ModelRenderUtil {
    public static final Map<BakedModelRenderable, ITextureRenderTypeLookup> renderTypeLookupMap = new HashMap<>();
    public static final Set<String> ids = new HashSet<>();

    public static BakedModelRenderable load(String model, ITextureRenderTypeLookup lookup) {
        ResourceLocation location = ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, model);
        BakedModelRenderable m = BakedModelRenderable.of(Minecraft.getInstance().getModelManager().getModel(ModelResourceLocation.standalone(location)));
        renderTypeLookupMap.put(m, lookup);
        ids.add(model);
        return m;
    }

    public static void render(BakedModelRenderable model, Vec3 position, float yRotation, float zRotation,
                              Vec3 scale, Vec3 offset, PoseStack poseStack, MultiBufferSource bufferSource,
                              int packedLight, int packedOverlay, float partialTick) {
        poseStack.pushPose();
        poseStack.translate(position.x, position.y, position.z);

        if (yRotation != 0) poseStack.mulPose(Axis.YP.rotationDegrees(yRotation));
        if (zRotation != 0) poseStack.mulPose(Axis.ZP.rotationDegrees(zRotation));
        if (scale.x != 1 || scale.y != 1 || scale.z != 1) poseStack.scale((float) scale.x, (float) scale.y, (float) scale.z);
        if (!offset.equals(Vec3.ZERO)) poseStack.translate(offset.x, offset.y, offset.z);
        ITextureRenderTypeLookup type = texture -> RenderType.solid();

        if (renderTypeLookupMap.containsKey(model))  type = renderTypeLookupMap.get(model);
        model.render(poseStack, bufferSource, type, packedLight, packedOverlay,
                partialTick, new BakedModelRenderable.Context(ModelData.EMPTY));
        poseStack.popPose();
    }

    public static void renderAll(
            ImmersiveLayout layout, Direction direction,
            Map<String, ItemStack> items, Map<String, BloodSample> samples,
            PoseStack poseStack, MultiBufferSource bufferSource,
            int packedLight, int packedOverlay, float partialTick
    ) {
        float yRotation = -direction.toYRot();

        ItemStack crystalStack = items.get(getId("crystal").toString());
        if (crystalStack != null && !crystalStack.isEmpty()) {
            ModelRenderUtil.render(AMETHYST_MODEL, voxelsToPos(MathUtil.rotateVec3(new Vec3(8, 7.25, 8), direction)),
                    yRotation, 0, new Vec3(1, 1, 1), new Vec3(-0.5, -0.0625, -0.5),
                    poseStack, bufferSource, packedLight, packedOverlay, partialTick);
        }

        ItemStack matrixStack = items.get(getId("matrix").toString());
        if (matrixStack != null && !matrixStack.isEmpty()) {
            ModelRenderUtil.render(MATRIX_MODEL, voxelsToPos(MathUtil.rotateVec3(new Vec3(8, 7, 8), direction)),
                    yRotation, 0, new Vec3(3.2, 2, 3.2), new Vec3(-0.5, -0.1875, -0.5),
                    poseStack, bufferSource, packedLight, packedOverlay, partialTick);
        }

        var storages = layout.getStorages(BloodSampleStorage.class);

        for (BloodSampleStorage storage : storages) {
            SlotElement<BloodSample> slot = layout.getSlot(storage.id());

            if (slot == null) continue;
            BloodSample sample = samples.get(storage.id().toString());

            if (sample != null && !sample.isEmpty()) {
                Vec3 pos = voxelsToPos(MathUtil.rotateVec3(slot.region().center(), direction));
                ModelRenderUtil.render(BLOOD_MODEL, pos, yRotation, 0, new Vec3(1.2, 1.2, 1.2), new Vec3(-0.5, -0.065, -0.5),
                        poseStack, bufferSource, packedLight, packedOverlay, partialTick);
            }
        }

        if (bufferSource instanceof MultiBufferSource.BufferSource bs) {
            bs.endBatch(RenderType.solid());
        }

        for (BloodSampleStorage storage : storages) {
            SlotElement<BloodSample> slot = layout.getSlot(storage.id());

            if (slot == null) continue;
            Vec3 pos = voxelsToPos(MathUtil.rotateVec3(slot.region().center(), direction));
            ModelRenderUtil.render(SLOT_MODEL, pos, yRotation, 0, new Vec3(1, 1, 1), new Vec3(-0.5, -0.0935, -0.5),
                    poseStack, bufferSource, packedLight, packedOverlay, partialTick);
        }
        for (SingleItemStorage storage : layout.getStorages(SingleItemStorage.class)) {
            SlotElement<SingleItemStorage> slot = layout.getSlot(storage.id());

            if (slot == null) continue;
            Vec3 pos = voxelsToPos(MathUtil.rotateVec3(slot.region().center(), direction));

            if (storage.validItem().equals(Items.AMETHYST_SHARD)) {
                ModelRenderUtil.render(SLOT_MODEL, pos, yRotation, 0, new Vec3(2.6, 1, 2.6), new Vec3(-0.5, -0.35, -0.5),
                        poseStack, bufferSource, packedLight, packedOverlay, partialTick);
            }
        }
    }

    public static void renderBlood(
            ImmersiveLayout layout, Direction direction,
            Map<String, BloodSample> samples,
            PoseStack poseStack, MultiBufferSource bufferSource,
            int packedLight, int packedOverlay, float partialTick
    ) {
        float yRotation = -direction.toYRot();
        var storages = layout.getStorages(BloodSampleStorage.class);

        for (BloodSampleStorage storage : storages) {
            SlotElement<BloodSample> slot = layout.getSlot(storage.id());

            if (slot == null) continue;
            BloodSample sample = samples.get(storage.id().toString());

            if (sample != null && !sample.isEmpty()) {
                Vec3 pos = voxelsToPos(MathUtil.rotateVec3(slot.region().center(), direction));
                ModelRenderUtil.render(BLOOD_MODEL, pos, yRotation, 0, new Vec3(1.2, 1.2, 1.2), new Vec3(-0.5, -0.065, -0.5),
                        poseStack, bufferSource, packedLight, packedOverlay, partialTick);
            }
        }

        if (bufferSource instanceof MultiBufferSource.BufferSource bs) {
            bs.endBatch(RenderType.solid());
        }

        for (BloodSampleStorage storage : storages) {
            SlotElement<BloodSample> slot = layout.getSlot(storage.id());

            if (slot == null) continue;
            Vec3 pos = voxelsToPos(MathUtil.rotateVec3(slot.region().center(), direction));
            ModelRenderUtil.render(SLOT_MODEL, pos, yRotation, 0, new Vec3(1, 1, 1), new Vec3(-0.5, -0.0935, -0.5),
                    poseStack, bufferSource, packedLight, packedOverlay, partialTick);
        }
    }
}