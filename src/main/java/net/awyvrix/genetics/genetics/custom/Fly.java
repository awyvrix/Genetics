package net.awyvrix.genetics.genetics.custom;

import net.awyvrix.genetics.Genetics;
import net.awyvrix.genetics.content.processing.incubation.IncubationConditions;
import net.awyvrix.genetics.content.processing.incubation.IncubationDirection;
import net.awyvrix.genetics.content.processing.incubation.IncubationPrimalValue;
import net.awyvrix.genetics.data.ModDataAttachments;
import net.awyvrix.genetics.data.custom.GeneType;
import net.awyvrix.genetics.data.custom.GeneticsData;
import net.awyvrix.genetics.genetics.Gene;
import net.awyvrix.genetics.genetics.GeneticsContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.NeoForgeMod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static net.awyvrix.genetics.util.AttributeUtil.setModifier;
import static net.awyvrix.genetics.util.MathUtil.mapValue;

public class Fly implements Gene {
    private static final ResourceLocation FLY_MODIFIER = ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "fly_ticks");
    private static final ResourceLocation TEMP_FLY_MODIFIER = ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "fly_ticks_temporary");

    private final Map<UUID, Integer> flyTicks = new HashMap<>();
    private final Map<UUID, Integer> maxFlyTicks = new HashMap<>();

    @Override
    public void apply(GeneticsContext ctx) {
        LivingEntity entity = ctx.entity();

        if (ctx.purity() == 100) {
            setModifier(entity, NeoForgeMod.CREATIVE_FLIGHT, FLY_MODIFIER, true);
        } else {
            double max = mapValue(0, 600, ctx.purity());
            int maxFly = (int) Math.round(mapValue(0, max, ctx.purity()));
            maxFlyTicks.put(entity.getUUID(), maxFly);
        }
    }

    @Override
    public void tick(GeneticsContext ctx) {
        if (!(ctx.entity() instanceof ServerPlayer player)) return;
        GeneticsData data = player.getData(ModDataAttachments.GENETICS_DATA);

        if (!data.contains(GeneType.FLY)) return;
        UUID uuid = player.getUUID();

        if (!maxFlyTicks.containsKey(uuid)) {
            double max = mapValue(0, 600, data.get(GeneType.FLY).purity());
            int maxFly = (int) Math.round(mapValue(0, max, data.get(GeneType.FLY).purity()));
            maxFlyTicks.put(player.getUUID(), maxFly);
        }
        int fly = this.flyTicks.get(uuid);
        int maxFly = this.maxFlyTicks.get(uuid);

        if (player.onGround()) flyTicks.put(uuid, Math.min(fly+3, maxFly));
        else flyTicks.put(uuid, Math.min(fly-1, maxFly));

        if (fly <= 0) setModifier(player, NeoForgeMod.CREATIVE_FLIGHT, TEMP_FLY_MODIFIER, false);
        if (fly > 0) setModifier(player, NeoForgeMod.CREATIVE_FLIGHT, TEMP_FLY_MODIFIER, true);
    }

    @Override
    public void remove(GeneticsContext ctx) {
        LivingEntity entity = ctx.entity();
        if (ctx.purity() == 100) {
            setModifier(entity, NeoForgeMod.CREATIVE_FLIGHT, FLY_MODIFIER, true);
        } else {
            setModifier(entity, NeoForgeMod.CREATIVE_FLIGHT, TEMP_FLY_MODIFIER, true);
        }
    }

    @Override
    public boolean context(GeneticsContext ctx) {
        return false;
    }

    @Override
    public Map<String, Double> alleles() {
        return Map.of(
                "a", 75.0,
                "b", 20.0,
                "c", 5.0
        );
    }

    @Override
    public IncubationConditions incubationConditions() {
        return new IncubationConditions(10, 7, 9);
    }

    @Override
    public IncubationDirection direction() {
        return IncubationDirection.INCREASE;
    }

    @Override
    public IncubationPrimalValue incubationPrimalValue() {
        return IncubationPrimalValue.HV;
    }

    @Override
    public String description() {
        return "gene.genetics.fly.description";
    }
}