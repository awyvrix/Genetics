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

import static net.awyvrix.genetics.util.MathUtil.mapValue;

public final class DefaultGeneIncubation implements Incubation {
    private final RandomSource random;
    private final Gene geneEffect;
    private final GeneValue gene;

    private double stability = 1.0;
    private double health = 100.0;

    private final IncubationPrimalValue primalValue;
    private int purity;
    private final int startingPurity;
    private final double primal;
    private AllelePair allele;
    private boolean mutateFirst;
    private boolean mutateSecond;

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

        firstAlleleValue = geneEffect.alleles().get(allele.first().type());
        secondAlleleValue = geneEffect.alleles().get(allele.second().type());

        determineActiveAlleles();
        int min = primalValue.equals(IncubationPrimalValue.TEMP) ? -10 : 0;
        int max = 10;
        primal = geneEffect.direction().equals(IncubationDirection.INCREASE) ? mapValue(min, max, startingPurity) : -mapValue(min, max, startingPurity);
    }

    @Nullable
    @Override
    public GeneValue tick(IncubationConditions conditions) {
        if (isDead || progress >= 100) return null;
        double aggressiveness = calculateAggressiveness(conditions);
        double speed = 1 - mapValue(0, 1, aggressiveness, 30);
        progress += speed;

        calculateHealth(aggressiveness);
        calculatePurity(aggressiveness);
        calculateAlleles(conditions, aggressiveness);
        calculateStability();

        if (health <= 0) isDead = true;
        if (progress >= 100 || isDead) return finish();
        return null;
    }

    public GeneValue finish() {
        if (isDead) return new GeneValue(GeneType.FILLED, 0, null);

        processAlleles();
        return new GeneValue(gene.type(), (int) Math.floor(purity * stability), allele);
    }

    private double calculateAggressiveness(IncubationConditions conditions) {
        IncubationConditions ideal = geneEffect.incubationConditions();
        double dTemperature = Math.abs(conditions.temp() - ideal.temp());
        double dPh = Math.abs(conditions.ph() - ideal.ph());
        double dHv = Math.abs(conditions.hv() - ideal.hv());

        return conditions.update(dTemperature, dPh, dHv).mapPrimalValue(primalValue, startingPurity).summary();
    }

    private void calculateHealth(double aggressiveness) {
        health += 1 - mapValue(0, 3, aggressiveness, 30);
        health = Math.min(health, 100);
    }

    private void calculatePurity(double aggressiveness) {
        purity += (int) (1 - mapValue(0, 1, aggressiveness, 30));
    }

    private void calculateStability() {
        double first = mutateFirst ? calculateAlleleStability(firstAlleleValue) : 1.0;
        double second = mutateSecond ? calculateAlleleStability(secondAlleleValue) : 1.0;

        stability = Math.min(first, second);
    }

    private void calculateAlleles(IncubationConditions conditions, double aggressiveness) {
        if (mutateFirst) firstAlleleValue = mutate(conditions, firstAlleleValue, aggressiveness);
        if (mutateSecond) secondAlleleValue = mutate(conditions, secondAlleleValue, aggressiveness);
    }

    private double mutate(IncubationConditions conditions, double allele, double aggressiveness) {
        double delta = conditions.getPrimalValue(primalValue) - primal;
        double mutation = Math.clamp(delta / 10, -1.0, 1.0);

        if (random.nextInt() < 35 - mapValue(0, 10, aggressiveness, 30)) return allele;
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
        List<Double> values = geneEffect.alleles().values().stream().sorted().toList();

        if (values.size() < 2) return 1.0;
        double stability = 1.0;

        for (int i = 0; i < values.size() - 1; i++) {
            double low = values.get(i);
            double high = values.get(i + 1);

            if (value < low || value > high) continue;
            double midpoint = (low + high) / 2.0;
            double distance = Math.abs(value - midpoint);
            double halfRange = (high - low) / 2.0;

            double normalized = distance / halfRange;
            stability = 0.3 + 0.7 * normalized;
            break;
        }

        return Math.clamp(stability, 0.3, 1.0);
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