package net.awyvrix.genetics.triggers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.awyvrix.genetics.content.inits.ModTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

public class FlagActionTrigger extends SimpleCriterionTrigger<FlagActionTrigger.TriggerInstance> {

    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player, String flag) {
        this.trigger(player, instance -> instance.matches(flag));
    }

    public record TriggerInstance(Optional<ContextAwarePredicate> player, String flag)
            implements SimpleCriterionTrigger.SimpleInstance {

        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
                Codec.STRING.optionalFieldOf("flag", "none").forGetter(TriggerInstance::flag)
        ).apply(instance, TriggerInstance::new));

        public boolean matches(String flag) {
            return flag.equals(this.flag);
        }

        public static Criterion<TriggerInstance> create(String requiredFlag) {
            return ModTriggers.FLAG.get().createCriterion(
                new TriggerInstance(Optional.empty(), requiredFlag)
            );
        }
    }
}