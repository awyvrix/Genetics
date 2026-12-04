package net.awyvrix.genetics.genetics.custom;

import net.awyvrix.genetics.content.processing.incubation.IncubationConditions;
import net.awyvrix.genetics.content.processing.incubation.IncubationDirection;
import net.awyvrix.genetics.content.processing.incubation.IncubationPrimalValue;
import net.awyvrix.genetics.data.ModDataAttachments;
import net.awyvrix.genetics.data.custom.GeneType;
import net.awyvrix.genetics.data.custom.GeneValue;
import net.awyvrix.genetics.data.custom.GeneticsData;
import net.awyvrix.genetics.genetics.Gene;
import net.awyvrix.genetics.genetics.GeneticsContext;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

import java.util.Map;

import static net.awyvrix.genetics.util.MathUtil.mapValue;

public class WitherResistance implements Gene {

    @Override
    public boolean context(GeneticsContext ctx) {
        return false;
    }

    @Override
    public Map<String, Double> alleles() {
        return Map.of(
                "a", 75.0,
                "b", 25.0
        );
    }

    @Override
    public IncubationConditions incubationConditions() {
        return new IncubationConditions(9, 4, 9);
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
        return "gene.genetics.wither_resistance.description";
    }

    @Override
    public void event(Event event) {
        if (event instanceof LivingIncomingDamageEvent e) {
            LivingEntity entity = e.getEntity();
            DamageSource source = e.getSource();

            if (source.is(DamageTypes.EXPLOSION)) {
                GeneticsData data = entity.getData(ModDataAttachments.GENETICS_DATA);

                if (!data.contains(GeneType.EXPLOSION_RESISTANCE)) return;
                GeneValue gene = data.get(GeneType.EXPLOSION_RESISTANCE);
                double max = gene.expressesAllele("a") ? 0.5 : 0.8;
                float modifier = 1 - (float) mapValue(0, max, gene.purity());
                e.setAmount(e.getAmount() * modifier);
            }
        }
    }
}