package net.awyvrix.genetics.content.processing.incubation;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import static net.awyvrix.genetics.util.MathUtil.mapValue;

/**
 * Defines the ideal values for incubation. The primary value may be redefined during incubation
 * All ideal incubation values must be rounded to whole numbers
 * @- Floating-point values are used for smooth interpolation between target values
 * For example, when changing the temp from {@code 5 to 10}, it gradually changes through
 * {@code 5.1,  5.2, 5.3}, and so on until it reaches {@code 10}
 * @- If ideal values are not rounded, 100% stability can never be reached
 */
public record IncubationConditions(double temp, double ph, double hv) {
    public IncubationConditions setPrimalValue(IncubationPrimalValue value, double v) {
        if (value.equals(IncubationPrimalValue.TEMP)) return new IncubationConditions(v, ph, hv);
        if (value.equals(IncubationPrimalValue.PH)) return new IncubationConditions(temp, v, hv);
        if (value.equals(IncubationPrimalValue.HV)) return new IncubationConditions(temp, ph, v);
        return this;
    }

    public IncubationConditions mapPrimalValue(IncubationPrimalValue value, int purity) {
        if (value.equals(IncubationPrimalValue.TEMP)) return new IncubationConditions(mapValue(-10, 10, purity), ph, hv);
        if (value.equals(IncubationPrimalValue.PH)) return new IncubationConditions(temp, mapValue(0, 10, purity), hv);
        if (value.equals(IncubationPrimalValue.HV)) return new IncubationConditions(temp, ph, mapValue(0, 10, purity));
        return this;
    }

    public double summary() {
        return Math.abs(temp)  + Math.abs(ph) + Math.abs(hv);
    }

    public double getPrimalValue(IncubationPrimalValue value) {
        if (value.equals(IncubationPrimalValue.TEMP)) return temp;
        if (value.equals(IncubationPrimalValue.PH)) return ph;
        if (value.equals(IncubationPrimalValue.HV)) return hv;
        return temp;
    }

    public IncubationConditions update(double t, double ph, double hv) {
        return new IncubationConditions(t, ph, hv);
    }

    public static IncubationConditions DEFAULT() {
        return new IncubationConditions(0, 0, 0);
    }

    public static final Codec<IncubationConditions> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.doubleRange(-10, 10).fieldOf("temp").forGetter(IncubationConditions::temp),
            Codec.doubleRange(0, 10).fieldOf("ph").forGetter(IncubationConditions::ph),
            Codec.doubleRange(0, 10).fieldOf("hv").forGetter(IncubationConditions::hv)
    ).apply(i, IncubationConditions::new));
}