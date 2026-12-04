package net.awyvrix.genetics.genetics.custom;

import net.awyvrix.genetics.Genetics;
import net.awyvrix.genetics.content.processing.incubation.IncubationConditions;
import net.awyvrix.genetics.content.processing.incubation.IncubationDirection;
import net.awyvrix.genetics.content.processing.incubation.IncubationPrimalValue;
import net.awyvrix.genetics.data.ModDataAttachments;
import net.awyvrix.genetics.data.custom.GeneType;
import net.awyvrix.genetics.data.custom.GeneValue;
import net.awyvrix.genetics.data.custom.GeneticsData;
import net.awyvrix.genetics.genetics.Gene;
import net.awyvrix.genetics.genetics.GeneticsContext;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.material.FogType;
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

import java.util.Map;

import static net.awyvrix.genetics.util.AttributeUtil.setModifier;
import static net.awyvrix.genetics.util.MathUtil.mapValue;

public class FireResistance implements Gene {
    private static final ResourceLocation FIRE_OVERLAY_ID = ResourceLocation.fromNamespaceAndPath("minecraft", "fire_overlay");
    private static final ResourceLocation BURNING_TIME = ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "burning_time");

    @Override
    public void apply(GeneticsContext ctx) {
        setModifier(ctx.entity(), Attributes.BURNING_TIME, BURNING_TIME, -((double) ctx.purity() / 100));
    }

    @Override
    public void remove(GeneticsContext ctx) {
        setModifier(ctx.entity(), Attributes.BURNING_TIME, BURNING_TIME, false);
    }

    @Override
    public boolean context(GeneticsContext ctx) {
        MobEffectInstance instance = ctx.entity().getEffect(MobEffects.FIRE_RESISTANCE);

        if (instance != null) return instance.endsWithin(300);
        return true;
    }

    @Override
    public Map<String, Double> alleles() {
        return Map.of(
                "a", 90.0,
                "b", 10.0
        );
    }

    @Override
    public IncubationConditions incubationConditions() {
        return new IncubationConditions(8, 4, 7);
    }

    @Override
    public IncubationDirection direction() {
        return IncubationDirection.INCREASE;
    }

    @Override
    public IncubationPrimalValue incubationPrimalValue() {
        return IncubationPrimalValue.TEMP;
    }

    @Override
    public String description() {
        return "gene.genetics.fire_resistance.description";
    }

    @Override
    public void event(Event event) {
        if (event instanceof ViewportEvent.RenderFog e) {
            if (e.getCamera().getFluidInCamera() == FogType.LAVA) {
                if (!(e.getCamera().getEntity() instanceof Player player)) return;
                GeneticsData data = player.getData(ModDataAttachments.GENETICS_DATA);

                if (!data.contains(GeneType.FIRE_RESISTANCE)) return;
                GeneValue gene = data.get(GeneType.FIRE_RESISTANCE);
                gene.allele().process("b", () -> {
                    e.setNearPlaneDistance(2.0F);
                    e.setFarPlaneDistance((float) mapValue(6, 24, gene.purity()));
                    e.setCanceled(true);
                });
            }
        }

        if (event instanceof RenderGuiLayerEvent.Pre e) {
            if (FIRE_OVERLAY_ID.equals(e.getName())) {
                Minecraft mc = Minecraft.getInstance();
                if (mc.player != null) {
                    GeneticsData data = mc.player.getData(ModDataAttachments.GENETICS_DATA);

                    if (!data.contains(GeneType.FIRE_RESISTANCE)) return;
                    GeneValue gene = data.get(GeneType.FIRE_RESISTANCE);

                    if (gene.expressesAllele("b")) e.setCanceled(true);
                }
            }
        }
    }
}