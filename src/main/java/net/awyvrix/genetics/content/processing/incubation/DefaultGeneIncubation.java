package net.awyvrix.genetics.content.processing.incubation;

import net.awyvrix.genetics.Genetics;
import net.awyvrix.genetics.content.data.custom.Allele;
import net.awyvrix.genetics.content.data.custom.AllelePair;
import net.awyvrix.genetics.content.data.custom.GeneType;
import net.awyvrix.genetics.content.data.custom.GeneValue;
import net.awyvrix.genetics.geneEffects.interfaces.Gene;
import net.minecraft.util.RandomSource;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.List;

import static net.awyvrix.genetics.Genetics.LOGGER;
import static net.awyvrix.genetics.util.MathUtil.mapValue;

public final class DefaultGeneIncubation implements Incubation {
    private final RandomSource random;
    private final Gene geneEffect;
    private final GeneValue gene;

    private double stability = 1.0;
    private double health = 100.0;

    private final IncubationDirection direction;
    private final IncubationPrimalValue primalValue;
    private double purity;
    private final int startingPurity;
    private final double primal;
    private AllelePair allele;
    private boolean mutateFirst;
    private boolean mutateSecond;

    private final int targetProgress = 3600;
    private double progress;
    private boolean isDead;

    private double firstAlleleValue;
    private double secondAlleleValue;

    public DefaultGeneIncubation(RandomSource random, GeneValue value) {
        this.random = random;
        geneEffect = Genetics.genesRegistry.get(value.type());
        gene = value;

        primalValue = geneEffect.incubationPrimalValue();
        startingPurity = value.purity();
        purity = value.purity();
        allele = value.allele();
        direction = geneEffect.direction();

        firstAlleleValue = geneEffect.alleles().get(allele.first().type());
        secondAlleleValue = geneEffect.alleles().get(allele.second().type());

        determineActiveAlleles();
        int min = primalValue.equals(IncubationPrimalValue.TEMP) ? -10 : 0;
        int max = 10;
        primal = direction.equals(IncubationDirection.INCREASE) ? mapValue(min, max, startingPurity) : -mapValue(min, max, startingPurity);
    }

    int tick = 0;

    @Nullable
    @Override
    public GeneValue tick(IncubationConditions conditions) {
        if (isDead || progress >= targetProgress) return null;
        tick++;
        double aggressiveness = calculateAggressiveness(conditions);
        double speed = 1 - mapValue(0, 1, aggressiveness, 30) * (1-stability);
        progress += speed;

        calculateHealth(aggressiveness);
        calculatePurity(aggressiveness);
        calculateAlleles(conditions, aggressiveness);
        calculateStability();

        if (tick % 10 == 0) LOGGER.info("p={} | hp={} | st={} | prt={} | agr={} | [temp={}, ph={}, hv={}], all=[{}, type={}, prf=[{}; {}]]",
                (int) progress, (int) health, formatValue(stability), formatValue(purity), formatValue(aggressiveness),
                formatValue(conditions.temp()), formatValue(conditions.ph()), formatValue(conditions.hv()), formatValue(allele), gene.type()
        , formatValue(firstAlleleValue), formatValue(secondAlleleValue));

        if (health <= 0) isDead = true;
        if (progress >= targetProgress || isDead) return finish();
        return null;
    }

    private double formatValue(double value) {
        return Math.round(value*10)/10.0;
    }

    private String formatValue(AllelePair value) {
        String n = value.first().isDominant() ? value.first().type().toUpperCase() : value.first().type().toLowerCase();
        n+= "; ";
        n += value.second().isDominant() ? value.second().type().toUpperCase() : value.second().type().toLowerCase();
        return n;
    }

    public GeneValue finish() {
        if (isDead) return new GeneValue(GeneType.FILLED, 0, new AllelePair(new Allele("a", false), new Allele("a", false)));

        processAlleles();
        return new GeneValue(gene.type(), (int) Math.floor(purity * formatValue(stability)), allele);
    }

    private double calculateAggressiveness(IncubationConditions conditions) {
        IncubationConditions ideal = geneEffect.incubationConditions().mapPrimalValue(primalValue, direction, startingPurity);
        double dTemperature = Math.abs(conditions.temp() - ideal.temp());
        double dPh = Math.abs(conditions.ph() - ideal.ph());
        double dHv = Math.abs(conditions.hv() - ideal.hv());

        return new IncubationConditions(dTemperature, dPh, dHv).summary();
    }

    private void calculateHealth(double aggressiveness) {
        health += 1 - (mapValue(0, 1.5, aggressiveness, 10));
        health = Math.min(health, 100);
    }

    private void calculatePurity(double aggressiveness) {
        purity += ((1 - mapValue(0, 2, aggressiveness, 20))/targetProgress*40)*stability;
        purity = Math.clamp(purity, -10, 100);
    }

    private void calculateStability() {
        double first = mutateFirst ? calculateAlleleStability(firstAlleleValue) : 1.0;
        double second = mutateSecond ? calculateAlleleStability(secondAlleleValue) : 1.0;

        stability = Math.min(first, second);
    }

    private void calculateAlleles(IncubationConditions conditions, double aggressiveness) {
        if (mutateFirst) firstAlleleValue = Math.clamp(mutate(conditions, firstAlleleValue, aggressiveness), -50, 150);
        if (mutateSecond) secondAlleleValue = Math.clamp(mutate(conditions, secondAlleleValue, aggressiveness), -50, 150);
    }

    private double mutate(IncubationConditions conditions, double allele, double aggressiveness) {
        double delta = conditions.getPrimalValue(primalValue) - primal;
        double mutation = Math.clamp(delta / 10, -1.0, 1.0);

        if (random.nextIntBetweenInclusive(0, 100) < 35 - mapValue(0, 10, aggressiveness, 30)) return allele;
        return allele + mutation;
    }

    private void determineActiveAlleles() {
        boolean firstDominant = allele.first().isDominant();
        boolean secondDominant = allele.second().isDominant();

        if (firstDominant && secondDominant) {
            mutateFirst = true;
            mutateSecond = true;
        } else if (firstDominant) {
            mutateFirst = true;
            mutateSecond = false;
        } else if (secondDominant) {
            mutateFirst = false;
            mutateSecond = true;
        } else if (random.nextBoolean()) {
            mutateFirst = true;
            mutateSecond = false;
        } else {
            mutateFirst = false;
            mutateSecond = true;
        }
    }

    private double calculateAlleleStability(double value) {
        List<Double> values = geneEffect.alleles().values().stream().distinct().sorted().toList();

        if (values.size() < 2) return 1.0;
        double min = values.get(0), max = values.get(values.size() - 1);

        if (value < min) return Math.max(0, 1 - (min - value) / (values.get(1) - min) * 0.7);
        if (value > max) return Math.max(0, 1 - (value - max) / (max - values.get(values.size() - 2)) * 0.7);

        for (int i = 0; i < values.size() - 1; i++) {
            double low = values.get(i), high = values.get(i + 1);

            if (value < low || value > high) continue;
            double midpoint = (low + high) / 2.0;
            double normalized = Math.abs(value - midpoint) / ((high - low) / 2.0);
            return 0.3 + 0.7 * normalized;
        }
        return 1.0;
    }

    private void processAlleles() {
        allele = new AllelePair(processAllele(firstAlleleValue, allele.first()), processAllele(secondAlleleValue, allele.second()));
    }

    private Allele processAllele(double value, Allele original) {
        return geneEffect.alleles().entrySet().stream()
                .min(Comparator.comparingDouble(
                        entry -> Math.abs(entry.getValue() - value)
                ))
                .map(entry -> new Allele(
                        entry.getKey(),
                        original.isDominant()
                ))
                .orElseThrow();
    }
}