package net.awyvrix.genetics.datagen;

import net.awyvrix.genetics.Genetics;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

import static net.awyvrix.genetics.util.LocaleUtil.localization;

public class ModEnUsProvider extends LanguageProvider {
    public ModEnUsProvider(PackOutput output) {
        super(output, Genetics.MOD_ID, "en_us");
    }

    @Override
    protected void addTranslations() {
        add("gene.genetics.speed.description", localization("""
                Default effects:
                  [0-100] - Movement Speed: purity / 2%
                  [0-100] - Movement Efficiency: purity%

                Alleles:
                  A - Movement Speed ×0.7
                  B - Movement Speed ×1.0
                  C - Movement Speed ×1.3
                  D - Movement Speed ×1.3 + Movement Efficiency

                Incubation:
                  Ideal: Temperature 8, pH 7, HV 6
                  Primary: Temperature (INCREASE)
                """));

        add("gene.genetics.anthro.description", localization("""
                Default effects:
                  {100} - Regeneration I
                  {100} - Max Health +20
                  {100} - Attack Damage +3
                  {100} - Movement Speed +0.08
                  {100} - Sneak Speed +0.2
                  [0-100) - Poison

                WARNING:
                  Injecting this gene below 100% purity causes poison.
                """));

        add("gene.genetics.astrachid.description", localization("""
                Default effects:
                  {100} - Lethal rejection

                WARNING:
                  Causes lethal rejection. This gene is not viable for injection.
                """));

        add("gene.genetics.cat.description", localization("""
                Default effects:
                  {0-100} - Rejection; gene is removed and causes damage

                WARNING:
                  This gene cannot be injected.
                """));

        add("gene.genetics.fox.description", localization("""
                Default effects:
                  {0-100} - Rejection; gene is removed and causes damage

                WARNING:
                  This gene cannot be injected.
                """));

        add("gene.genetics.strength.description", localization("""
                Default effects:
                  [0-100] - Attack Damage: up to +2

                Alleles:
                  A - Attack Damage: up to +2
                  B - Attack Damage: up to +3
                  C - Attack Damage: up to +4 + Hunger
                  D - Attack Damage: up to +4

                Incubation:
                  Ideal: Temperature 9, pH 6, HV 8
                  Primary: Temperature (INCREASE)
                """));

        add("gene.genetics.regeneration.description", localization("""
                Default effects:
                  {100} - Regeneration II
                  [35-100) - Regeneration I
                  (0-35) - Poison I

                Alleles:
                  A - Decreases effect level by 1
                  B - Applies the effect only after damage is taken
                  C - Increases effect level by 1 + Hunger
                  D - Increases effect level by 1

                Incubation:
                  Ideal: Temperature 8, pH 7, HV 8
                  Primary: Temperature (INCREASE)
                """));

        add("gene.genetics.fire_resistance.description", localization("""
                Default effects:
                  {100} - Fire Resistance
                  [0-100] - Reduces burning time by purity%

                Alleles:
                  A - No additional effects
                  B - Better vision in lava + removes the fire overlay

                Incubation:
                  Ideal: Temperature 8, pH 4, HV 7
                  Primary: Temperature (INCREASE)
                """));

        add("gene.genetics.night_vision.description", localization("""
                Default effects:
                  [60-100] - Night Vision
                  [0-30) - Blindness

                Alleles:
                  A - No additional effects

                Incubation:
                  Ideal: Temperature 6, pH 7, HV 4
                  Primary: HV (INCREASE)
                """));

        add("gene.genetics.haste.description", localization("""
                Default effects:
                  [0-100] - Mining Efficiency: purity / 25

                Alleles:
                  A - Mining Efficiency ×0.7
                  B - Mining Efficiency ×1.0
                  C - Mining Efficiency ×1.3

                Incubation:
                  Ideal: Temperature 6, pH 4, HV 1
                  Primary: Temperature (INCREASE)

                NOTE:
                  The bonus applies only when using the correct tool.
                """));

        add("gene.genetics.resistance.description", localization("""
                Default effects:
                  [0-100] - Armor: up to +8
                  [0-100] - Armor Toughness: up to +3
                  [0-100] - Knockback Resistance: up to +20%

                Alleles:
                  A - Armor
                  B - Armor Toughness
                  C - Knockback Resistance
                  D - Armor Toughness + Knockback Resistance
                  E - Armor + Knockback Resistance
                  F - Armor + Armor Toughness + Knockback Resistance

                Incubation:
                  Ideal: Temperature 8, pH 6, HV 9
                  Primary: Temperature (INCREASE)
                """));

        add("gene.genetics.saturation.description", localization("""
                Default effects:
                  [0-100] - Increases food efficiency by purity%

                Alleles:
                  A - Reduced food efficiency
                  B - Standard food efficiency
                  C - Enhanced food efficiency

                Incubation:
                  Ideal: Temperature 6, pH 7, HV 5
                  Primary: pH (INCREASE)
                """));

        add("gene.genetics.wither_resistance.description", localization("""
                Default effects:
                  [0-100] - Reduces wither damage by purity%, up to 75%

                Alleles:
                  A - Damage reduction capped at 75%
                  B - Damage reduction capped at 100%

                Incubation:
                  Ideal: Temperature 9, pH 4, HV 9
                  Primary: Temperature (INCREASE)
                """));

        add("gene.genetics.explosion_resistance.description", localization("""
                Default effects:
                  [0-100] - Reduces explosion damage by purity%, up to 50%

                Alleles:
                  A - Damage reduction capped at 50%
                  B - Damage reduction capped at 80%

                Incubation:
                  Ideal: Temperature 8, pH 5, HV 8
                  Primary: Temperature (INCREASE)
                """));

        add("gene.genetics.water_speed.description", localization("""
                Default effects:
                  [0-100] - Reduces water movement penalty by purity%, up to 70%

                Alleles:
                  A - Water Movement Efficiency up to 70%
                  B - Water Movement Efficiency up to 100%

                Incubation:
                  Ideal: Temperature 7, pH 8, HV 6
                  Primary: HV (INCREASE)
                """));

        add("gene.genetics.jump_boost.description", localization("""
                Default effects:
                  [0-100] - Jump Strength: up to +0.58
                  [0-100] - Safe Fall Distance: up to +6 blocks

                Alleles:
                  A - Jump Strength
                  B - Jump Strength + Safe Fall Distance
                  C - Safe Fall Distance

                Incubation:
                  Ideal: Temperature 8, pH 7, HV 5
                  Primary: Temperature (INCREASE)
                """));

        add("gene.genetics.dolphin_grace.description", localization("""
                Default effects:
                  {100} - Dolphin's Grace II
                  [65-100) - Dolphin's Grace I

                Alleles:
                  A - No additional effects

                Incubation:
                  Ideal: Temperature 7, pH 8, HV 6
                  Primary: HV (INCREASE)
                """));

        add("gene.genetics.conduit_power.description", localization("""
                Default effects:
                  {100} - Conduit Power II
                  [65-100) - Conduit Power I

                Alleles:
                  A - No additional effects

                Incubation:
                  Ideal: Temperature 7, pH 8, HV 7
                  Primary: HV (INCREASE)
                """));

        add("gene.genetics.oxygen_bonus.description", localization("""
                Default effects:
                  [0-100] - Increases oxygen supply by purity%, up to 50%

                Alleles:
                  A - Oxygen Bonus up to 50%
                  B - Oxygen Bonus up to 150%

                Incubation:
                  Ideal: Temperature 7, pH 8, HV 7
                  Primary: HV (INCREASE)
                """));

        add("gene.genetics.fly.description", localization("""
                Default effects:
                  [0-100) - Limited flight time, scaled by purity
                  {100} - Creative flight

                Alleles:
                  A - Basic flight adaptation
                  B - Improved flight adaptation
                  C - Advanced flight adaptation

                Incubation:
                  Ideal: Temperature 10, pH 7, HV 9
                  Primary: HV (INCREASE)
                """));

        add("gene.genetics.slow_falling.description", localization("""
                Default effects:
                  [60-100) - Slow Falling I
                  {100} - Slow Falling II

                Alleles:
                  A - Standard adaptation
                  B - Enhanced adaptation

                Incubation:
                  Ideal: Temperature 7, pH 7, HV 6
                  Primary: HV (INCREASE)
                """));
    }
}
