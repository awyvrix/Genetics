package net.awyvrix.genetics.content.processing;

import net.awyvrix.genetics.Genetics;
import net.awyvrix.genetics.data.custom.Allele;
import net.awyvrix.genetics.data.custom.AllelePair;
import net.awyvrix.genetics.data.custom.GeneType;
import net.awyvrix.genetics.data.custom.GeneValue;
import net.awyvrix.genetics.data.samples.MatrixSample;
import net.awyvrix.genetics.geneEffects.interfaces.Gene;
import net.minecraft.util.RandomSource;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public final class GeneBreeding {

    @Nullable
    public static List<MatrixSample> multiBreed(List<MatrixSample> rawGenes, RandomSource random) {
        List<MatrixSample> genes = new ArrayList<>(rawGenes);

        //System.out.println("Candidates size: " + genes.size() + " | Items: " + genes);

        if (genes.size() < 2 || genes.size() > 8) return null;
        List<MatrixSample> result = new ArrayList<>();

        while (!genes.isEmpty()) {
            MatrixSample child = breed(genes.removeFirst(), genes.removeFirst(), random);
            if (child != null) result.add(child);
            /*
            for (int j = 0; j < rollQuantity(random); j++) {
                result.add(child);
            }
             */
        }

        return result;
    }

    @Nullable
    public static MatrixSample breed(MatrixSample a, MatrixSample b, RandomSource random) {
        System.out.println("a: " + a + " b:" + b);
        if (a.isEmpty() || b.isEmpty()) return null;
        int maxSize = Math.max(a.size(), b.size());
        List<GeneValue> result = new ArrayList<>(maxSize);

        for (int i = 0; i < maxSize; i++) {
            GeneValue geneA = i < a.size() ? a.gene(i) : null;
            GeneValue geneB = i < b.size() ? b.gene(i) : null;
            result.add(breed(geneA, geneB, random));
        }


        return new MatrixSample(result, (a.stability() + b.stability()) / 2);
    }

    public static GeneValue breed(GeneValue a, GeneValue b, RandomSource random) {
        if (a == null) return b;
        if (b == null) return a;

        GeneType type = breedGenes(a, b, random);
        int purity = Math.clamp(breedPurity(a.purity(), b.purity(), random), -10, 100);
        AllelePair allele = breedAlleles(a, b, type, random);

        return new GeneValue(type, purity, allele);
    }

    private static GeneType breedGenes(GeneValue a, GeneValue b, RandomSource random) {
        GeneType type = a.type() == b.type() ? a.type() : Genetics.mergeRegistry.get(a.type(), b.type());
        if (type == null) return random.nextBoolean() ? a.type() : b.type();
        return type;
    }

    private static int breedPurity(int a, int b, RandomSource random) {
        int min = Math.min(a, b);
        int max = Math.max(a, b);

        if (min == max) return min;
        return random.nextInt(min, max + 1);
    }

    private static AllelePair breedAlleles(GeneValue a, GeneValue b, GeneType resultType, RandomSource random) {
        Gene resultGene = Genetics.genesRegistry.get(resultType);
        AllelePair first = convertAlleles(a.allele(), a.type(), resultGene);
        AllelePair second = convertAlleles(b.allele(), b.type(), resultGene);

        Allele firstAllele = random.nextBoolean()
                ? first.first()
                : first.second();

        Allele secondAllele = random.nextBoolean()
                ? second.first()
                : second.second();

        return new AllelePair(firstAllele, secondAllele);
    }

    private static AllelePair convertAlleles(AllelePair pair, GeneType sourceType, Gene targetGene) {
        Gene sourceGene = Genetics.genesRegistry.get(sourceType);
        return new AllelePair(convertAllele(pair.first(), sourceGene, targetGene), convertAllele(pair.second(), sourceGene, targetGene));
    }

    private static Allele convertAllele(Allele allele, Gene sourceGene, Gene targetGene) {
        Map<String, Double> targetAlleles = targetGene.alleles();

        if (targetAlleles.containsKey(allele.type())) return allele;
        Map<String, Double> sourceAlleles = sourceGene.alleles();
        double sourceValue = sourceAlleles.containsKey(allele.type()) ? sourceAlleles.get(allele.type()) : 50;

        String nearest = targetAlleles.entrySet().stream()
                .min(Comparator.comparingDouble(
                        entry -> Math.abs(entry.getValue() - sourceValue)
                ))
                .map(Map.Entry::getKey)
                .orElseThrow();

        return new Allele(nearest, false);
    }

    public static int rollQuantity(RandomSource random) {
        int r = random.nextInt(0, 100);
        if (r <= 1) return 4;
        if (r <= 3) return 3;
        if (r <= 10) return 2;
        return 1;
    }
}