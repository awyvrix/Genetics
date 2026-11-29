package net.awyvrix.genetics.geneEffects;

import net.awyvrix.genetics.Genetics;
import net.awyvrix.genetics.content.data.ModDataAttachments;
import net.awyvrix.genetics.content.data.custom.GeneType;
import net.awyvrix.genetics.content.data.custom.GeneValue;
import net.awyvrix.genetics.content.data.custom.GeneticsData;
import net.awyvrix.genetics.geneEffects.interfaces.Gene;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForgeMod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static net.awyvrix.genetics.util.AttributeUtil.setModifier;
import static net.awyvrix.genetics.util.MathUtil.mapValue;

public class Fly implements Gene {
    private static final ResourceLocation FLY_MODIFIER = ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "fly_ticks");
    private static final ResourceLocation TEMP_FLY_MODIFIER = ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "fly_ticks_temporary");

    private int tick;
    private final Map<UUID, Integer> flyTicks = new HashMap<>();
    private final Map<UUID, Integer> maxFlyTicks = new HashMap<>();

    @Override
    public void apply(LivingEntity entity, GeneValue gene) {
        if (gene.purity() == 100) {
            setModifier(entity, NeoForgeMod.CREATIVE_FLIGHT, FLY_MODIFIER, true);
        } else {
            double max = mapValue(0, 600, gene.purity());
            int maxFly = (int) Math.round(mapValue(0, max, gene.purity()));
            maxFlyTicks.put(entity.getUUID(), maxFly);
        }
    }

    @Override
    public void tick(LivingEntity entity, GeneValue gene) {

    }

    @Override
    public void minecraftTick(Level level) {
        tick++;
        if (tick % 20 != 0) return;
        for (Player player : level.players()) {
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
        tick = 0;
    }

    @Override
    public void remove(LivingEntity entity, GeneValue gene) {
        if (gene.purity() == 100) {
            setModifier(entity, NeoForgeMod.CREATIVE_FLIGHT, FLY_MODIFIER, true);
        } else {
            setModifier(entity, NeoForgeMod.CREATIVE_FLIGHT, TEMP_FLY_MODIFIER, true);
        }
    }

    @Override
    public boolean context(LivingEntity entity) {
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
    public Component description() {
        return Component.translatable("gene.genetics.fly.description");
    }
}