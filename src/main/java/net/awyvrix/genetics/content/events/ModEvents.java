package net.awyvrix.genetics.content.events;

import net.awyvrix.genetics.Genetics;
import net.awyvrix.genetics.GeneticsConfig;
import net.awyvrix.genetics.content.inits.ModItems;
import net.awyvrix.genetics.content.inits.ModTriggers;
import net.awyvrix.genetics.content.processing.GeneBreeding;
import net.awyvrix.genetics.data.ModDataAttachments;
import net.awyvrix.genetics.data.ModDataComponents;
import net.awyvrix.genetics.data.custom.*;
import net.awyvrix.genetics.data.samples.BloodSample;
import net.awyvrix.genetics.data.samples.MatrixSample;
import net.awyvrix.genetics.genetics.Gene;
import net.awyvrix.genetics.registry.DropRegistry;
import net.awyvrix.genetics.util.MathUtil;
import net.minecraft.Util;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ServerLevelAccessor;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.event.entity.living.BabyEntitySpawnEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.*;

@EventBusSubscriber(modid = Genetics.MOD_ID)
public final class ModEvents {
    private static String rollAllele(RandomSource random, Gene gene) {
        Map<String, Double> alleles = gene.alleles();
        double totalWeight = 0.0;

        for (double weight : alleles.values()) {
            if (weight > 0) {
                totalWeight += weight;
            }
        }

        if (totalWeight <= 0.0) {
            List<String> keys = new ArrayList<>(alleles.keySet());
            return keys.get(random.nextInt(keys.size()));
        }

        double roll = random.nextDouble() * totalWeight;

        for (Map.Entry<String, Double> entry : alleles.entrySet()) {
            double weight = entry.getValue();

            if (weight <= 0) continue;
            roll -= weight;

            if (roll <= 0.0) return entry.getKey();
        }

        return alleles.keySet().iterator().next();
    }

    @SubscribeEvent
    public static void onFinalizeSpawn(FinalizeSpawnEvent event) {
        Mob mob = event.getEntity();
        ServerLevelAccessor level = event.getLevel();
        MobSpawnType spawnType = event.getSpawnType();
        RandomSource random = level.getRandom();
        Set<GeneType> types = DropRegistry.get(mob);

        if (types == null) return;
        if (spawnType == MobSpawnType.BREEDING && mob.hasData(ModDataAttachments.GENETICS_DATA)) return;
        int n = random.nextIntBetweenInclusive(1, types.size());
        List<GeneType> copy = new ArrayList<>(types);
        Util.shuffle(copy, random);
        List<GeneType> r = copy.subList(0, n);
        Map<GeneType, GeneEntry> dna = new HashMap<>();

        for (GeneType type : r) {
            Gene gene = Genetics.genesRegistry.get(type);

            AllelePair pair = new AllelePair(
                    new Allele(rollAllele(random, gene), random.nextBoolean()),
                    new Allele(rollAllele(random, gene), random.nextBoolean())
            );
            dna.put(type, new GeneEntry(new GeneValue(type, MathUtil.getExponentialRandom(random, 100, 7), pair), GeneState.PENDING));
        }
        mob.setData(ModDataAttachments.GENETICS_DATA, new GeneticsData(dna));
    }

    @SubscribeEvent
    public static void onBabySpawn(BabyEntitySpawnEvent event) {
        Mob parentA = event.getParentA();
        Mob parentB = event.getParentB();
        AgeableMob child = event.getChild();

        if (child == null) return;
        RandomSource random = child.getRandom();
        GeneticsData geneA = parentA.getData(ModDataAttachments.GENETICS_DATA);
        GeneticsData geneB = parentB.getData(ModDataAttachments.GENETICS_DATA);

        List<GeneEntry> genesA = new ArrayList<>(geneA.dna().values());
        List<GeneEntry> genesB = new ArrayList<>(geneB.dna().values());
        Util.shuffle(genesA, random);
        Util.shuffle(genesB, random);
        Map<GeneType, GeneEntry> dna = new HashMap<>();

        for (int i = 0; i < Math.max(geneA.dna().size(), geneB.dna().size()); i++) {
            GeneValue a = null;
            GeneValue b = null;

            if (genesA.size() > i) a = genesA.get(i).gene();
            if (genesB.size() > i) b = genesB.get(i).gene();
            GeneValue value = GeneBreeding.breed(a, b, random);
            dna.put(value.type(), new GeneEntry(value, GeneState.PENDING));
        }

        child.setData(ModDataAttachments.GENETICS_DATA, new GeneticsData(dna));
    }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        if (!(event.getTarget() instanceof LivingEntity entity)) return;
        if (event.getLevel().isClientSide()) return;
        Player player = event.getEntity();

        if (player.getCooldowns().isOnCooldown(ModItems.SYRINGE.get())) return;
        ItemStack stack = event.getItemStack();

        if (stack.is(ModItems.SYRINGE) && player.isShiftKeyDown()) {
            BloodSample sample = stack.get(ModDataComponents.BLOOD_SAMPLE);
            ItemStack syringe = new ItemStack(ModItems.SYRINGE.get());
            long gameTime = player.level().getGameTime();

            if (sample == null || sample.isEmpty()) {
                if (entity.hasData(ModDataAttachments.GENETICS_DATA)) {
                    BloodSample blood = entity.getData(ModDataAttachments.GENETICS_DATA).convertToBlood(100, 25, gameTime);

                    if (blood.isEmpty()) {
                        if (sample != null) syringe.set(ModDataComponents.BLOOD_SAMPLE, new BloodSample(100, Math.max(20, sample.freezeTime()), gameTime));
                        else syringe.set(ModDataComponents.BLOOD_SAMPLE, new BloodSample(100, 20, gameTime));
                    } else syringe.set(ModDataComponents.BLOOD_SAMPLE, blood);
                }
                else if (sample != null) syringe.set(ModDataComponents.BLOOD_SAMPLE, new BloodSample(100, Math.max(20, sample.freezeTime()), gameTime));
                else syringe.set(ModDataComponents.BLOOD_SAMPLE, new BloodSample(100, 20, gameTime));

                ModTriggers.FLAG.get().trigger((ServerPlayer) player, "blood_take");
                player.setItemInHand(InteractionHand.MAIN_HAND, syringe);
                player.getCooldowns().addCooldown(ModItems.SYRINGE.get(), 20);
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.SUCCESS);
            }

        } if (stack.is(ModItems.INJECT_SYRINGE) && !player.isShiftKeyDown()) {
            if (stack.has(ModDataComponents.MATRIX_SAMPLE)) {
                if (!GeneticsConfig.INJECT_TO_OTHER_PLAYERS.get() && entity instanceof ServerPlayer) return;
                MatrixSample matrix = stack.get(ModDataComponents.MATRIX_SAMPLE);
                GeneticsData target = entity.getData(ModDataAttachments.GENETICS_DATA).injectMatrix(matrix);

                if (entity.getType().equals(EntityType.SILVERFISH)) ModTriggers.FLAG.get().trigger((ServerPlayer) player, "lab_rat");
                entity.setData(ModDataAttachments.GENETICS_DATA, target);
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.SYRINGE.get()));
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.SUCCESS);
            }
        }
    }
}