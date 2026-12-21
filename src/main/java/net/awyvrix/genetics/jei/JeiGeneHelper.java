package net.awyvrix.genetics.jei;

import net.awyvrix.genetics.content.inits.ModItems;
import net.awyvrix.genetics.data.ModDataComponents;
import net.awyvrix.genetics.data.custom.Allele;
import net.awyvrix.genetics.data.custom.AllelePair;
import net.awyvrix.genetics.data.custom.GeneType;
import net.awyvrix.genetics.data.custom.GeneValue;
import net.awyvrix.genetics.data.samples.MatrixSample;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class JeiGeneHelper {
    private static final Map<EntityType<?>, LivingEntity> ENTITY_CACHE = new HashMap<>();

    public static ItemStack createSampleStack(GeneType type) {
        ItemStack stack = new ItemStack(ModItems.DNA_MATRIX.get());
        AllelePair pair = new AllelePair(new Allele("-", false), new Allele("-", false));
        GeneValue value = new GeneValue(type, 100, pair);
        stack.set(ModDataComponents.MATRIX_SAMPLE.get(), new MatrixSample(List.of(value), 100));
        return stack;
    }

    public static void renderEntity(GuiGraphics guiGraphics, EntityType<?> type, int x, int y, int baseScale) {
        Minecraft mc = Minecraft.getInstance();

        if (mc.level == null) return;
        LivingEntity entity = ENTITY_CACHE.computeIfAbsent(type, t -> {
            Entity created = t.create(mc.level);
            return created instanceof LivingEntity living ? living : null;
        });

        if (entity == null) return;
        float maxDim = Math.max(entity.getBbWidth(), entity.getBbHeight());
        int scale = (int) (baseScale / Math.max(maxDim, 0.8f));

        Quaternionf pose = new Quaternionf().rotateZ((float) Math.PI);
        Quaternionf cameraOrientation = new Quaternionf().rotateX((float) Math.toRadians(15));
        pose.mul(cameraOrientation);

        entity.yBodyRot = 215.0F;
        entity.setYRot(215.0F);
        entity.yHeadRot = 215.0F;
        entity.yHeadRotO = 215.0F;

        InventoryScreen.renderEntityInInventory(
                guiGraphics,
                (float) x,
                (float) y,
                (float) scale,
                new Vector3f(0, 0, 0),
                pose,
                cameraOrientation,
                entity
        );
    }
}
