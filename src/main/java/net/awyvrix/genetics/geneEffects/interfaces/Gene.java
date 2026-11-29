package net.awyvrix.genetics.geneEffects.interfaces;

import net.awyvrix.genetics.Genetics;
import net.awyvrix.genetics.content.data.custom.GeneType;
import net.awyvrix.genetics.content.data.custom.GeneValue;
import net.awyvrix.genetics.content.processing.incubation.*;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.Event;

import javax.annotation.Nullable;
import java.util.Map;

public interface Gene {
    /**
     * Called once when gene injected
     */
    void apply(LivingEntity entity, GeneValue gene);

    /**
     * What will happen every gene tick
     * @ (gene tick = 20 minecraft ticks = 1 second)
     */
    void tick(LivingEntity entity, GeneValue gene);

    /**
     * What will happen every Minecraft tick
     */
    default void minecraftTick(Level level) {}

    /**
     * What will happen when gene removed
     */
    void remove(LivingEntity entity, GeneValue gene);

    /**
     * When gene should call tick method
     */
    default boolean context(LivingEntity entity) {
        return true;
    }

    /**
     * Allele type -> frequency / genetic value
     * @throws IllegalArgumentException if the {@code Double} summary is not equals to 100
     */
    default Map<String, Double> alleles() {
        return Map.of("a", 100.0);
    }

    /**
     * Uses for JEI
     */
    default Component description() {
        return Component.empty();
    }

    /**
     * Provides any LivingEvent you register in your GenesInit
     */
    default void event(Event event) {}

    /**
     * @return GeneType
     */
    default GeneType type() {
        return Genetics.genesRegistry.get(this);
    }

    /**
     * Defines primal value that will be used for mutations
     * @return Best incubation values
     */
    default IncubationPrimalValue incubationPrimalValue() {
        return IncubationPrimalValue.TEMP;
    }

    /**
     * Defines best values for incubation. Primal value will be redefined while incubation
     * @return Best incubation values
     * @throws IllegalArgumentException if one of the {@code Int} is not in bounds or one of the values is not whole
     * @Param {@code Temperature}: [-10;10]
     * @Param {@code Ph}: [0;10]
     * @Param {@code Hv}: [0;10]
     */
    default IncubationConditions incubationConditions() {
        return IncubationConditions.DEFAULT();
    }

    /**
     * Called periodically by incubator
     * @return adapted Allele
     */
    default GeneValue adaptation(GeneValue value, IncubationConditions conditions) {
        return value;
    }

    default IncubationDirection direction() {
        return IncubationDirection.INCREASE;
    }

    @Nullable
    default Incubation createIncubation(RandomSource random, GeneValue value) {
        return new DefaultGeneIncubation(random, value);
    }
}