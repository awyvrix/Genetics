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
                [0-100] - Speed Boost by (purity/2)%
                [0-100] - Speed Efficiency by purity%
            
              Modifiers:
                Allele:
                  A - Speed Buff 70%
                  B - Speed Buff 100%
                  C - Speed Buff 130%
                  D - Speed Buff 130% + Movement Efficiency
            """));

        add("gene.genetics.anthro.description", localization("""
              Default effects:
                {100} - Regeneration I
                {100} - Max Health + 20
                {100} - Attack Damage + 3
                {100} - Movement Speed + 0.08
                {100} - Sneak Speed + 0.2
            
              WARNING!
                Injecting gene with purity less than 100% causes poison
            """));

        add("gene.genetics.astrachid.description", localization("""
              Default effects:
                {x-y} - UNKNOWN
            
              WARNING!
                Causes lethal rejection
            """));

        add("gene.genetics.cat.description", localization("""
              Default effects:
                {x-y} - UNKNOWN
            
              WARNING!
                This gene cannot be injected
            """));

        add("gene.genetics.fox.description", localization("""
              Default effects:
                {x-y} - UNKNOWN
            
              WARNING!
                This gene cannot be injected
            """));

        add("gene.genetics.strength.description", localization("""
              Default effects:
                [0-100] - Damage Boost up to 2
            
              Modifiers:
                Allele:
                  A - No additional Effects
                  B - Damage boost up to 3
                  C - Damage boost up to 4 + Applies Hunger
                  D - Damage boost up to 4
            """));

        add("gene.genetics.regeneration.description", localization("""
              Default effects:
                {100} - Regeneration II
                [35 - 100) - Regeneration I
                (0; 35) - Poison I
            
              Modifiers:
                Allele:
                  A - Decreases effect level by 1
                  B - Applied effect only if damage taken
                  C - Increases effect level by 1 + Applies Hunger
                  D - Increases effect level by 1
            """));

        add("gene.genetics.fire_resistance.description", localization("""
              Default effects:
                {100} - Fire Resistance
                [0-100] - Decreases burning time by purity%
            
              Modifiers:
                Allele:
                  A - No additional Effects
                  B - Better vision in Lava + removes Burning Overlay
            """));

        add("gene.genetics.night_vision.description", localization("""
              Default effects:
                [60-100] - Night Vision
                [0-30) - Blindness
            
              Modifiers:
                Allele:
                  A - No additional Effects
            """));

        add("gene.genetics.haste.description", localization("""
              Default effects:
                [0-100] - Increases Mining Speed by purity/25
            
              Modifiers:
                Allele:
                  A - Speed Buff 70%
                  B - Speed Buff 100%
                  C - Speed Buff 130%

              Attention:
                Buffs only if correct tool is used
            """));

        add("gene.genetics.resistance.description", localization("""
              Default effects:
                [0-100] - Increases Armor [0-8]
                [0-100] - Increases Armor Toughness [0-3]
                [0-100] - Increases Knockback Resistance [0-20]%
            
              Modifiers:
                Allele:
                  A - Armor
                  B - Armor Toughness
                  C - Knockback Resistance
                  D - Armor Toughness + Knockback Resistance
                  E - Armor + Knockback Resistance
                  F - Armor + Armor Toughness + Knockback Resistance
            """));

        add("gene.genetics.saturation.description", localization("""
              Default effects:
                [0-100] - Increases Food Efficiency by purity%
            
              Modifiers:
                Allele:
                  A - No additional Effects
            """));

        add("gene.genetics.wither_resistance.description", localization("""
              Default effects:
                [0-100] - Reduces damage by purity% - up to 75%
            
              Modifiers:
                Allele:
                  A - No additional Effects
                  B - Allow blocking damage above up to 100%
            """));

        add("gene.genetics.explosion_resistance.description", localization("""
              Default effects:
                [0-100] - Reduces damage by purity% - up to 50%
            
              Modifiers:
                Allele:
                  A - No additional Effects
                  B - Allow blocking damage up to 80%
            """));

        add("gene.genetics.water_speed.description", localization("""
              Default effects:
                [0-100] - Reduces water slowness by purity% - up to 70%
            
              Modifiers:
                Allele:
                  A - No additional Effects
                  B - Allow to reduce water slowness up to 100%
            """));

        add("gene.genetics.jump_boost.description", localization("""
              Default effects:
                [0-100] - Jump boost by purity%
                [0-100] - Safe fall distance up to 6 blocks
            
              Modifiers:
                Allele:
                  A - Jump Boost
                  B - Jump Boost + Safe Fall
                  C - Safe Fall
            """));

        add("gene.genetics.night_vision.description", localization("""
              Default effects:
                {100} - Dolphin Grace II
                [65-100) - Dolphin Grace I
            
              Modifiers:
                Allele:
                  A - No additional Effects
            """));

        add("gene.genetics.conduit_power.description", localization("""
              Default effects:
                {100} - Conduit Power II
                [65-100) - Conduit Power I
            
              Modifiers:
                Allele:
                  A - No additional Effects
            """));

        add("gene.genetics.oxygen_bonus.description", localization("""
              Default effects:
                [0-100] - Increases oxygen by purity% - up to 50%
            
              Modifiers:
                Allele:
                  A - No additional Effects
                  B - Allow to increase oxygen up to 150%
            """));
    }
}