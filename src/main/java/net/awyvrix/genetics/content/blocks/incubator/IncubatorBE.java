package net.awyvrix.genetics.content.blocks.incubator;

import net.awyvrix.genetics.Genetics;
import net.awyvrix.genetics.client.particles.ModParticles;
import net.awyvrix.genetics.content.inits.ModBlockEntities;
import net.awyvrix.genetics.content.inits.ModBlocks;
import net.awyvrix.genetics.content.inits.ModItems;
import net.awyvrix.genetics.content.inits.ModTriggers;
import net.awyvrix.genetics.content.processing.GeneBreeding;
import net.awyvrix.genetics.content.processing.incubation.Incubation;
import net.awyvrix.genetics.content.processing.incubation.IncubationConditions;
import net.awyvrix.genetics.content.processing.incubation.IncubationPrimalValue;
import net.awyvrix.genetics.content.sounds.ModSounds;
import net.awyvrix.genetics.data.ModDataComponents;
import net.awyvrix.genetics.data.custom.GeneValue;
import net.awyvrix.genetics.data.samples.MatrixSample;
import net.awyvrix.genetics.geneEffects.interfaces.Gene;
import net.awyvrix.genetics.util.MathUtil;
import net.awyvrix.genetics.util.TickableBE;
import net.awyvrix.genetics.util.VisualUtil;
import net.awyvrix.immersive.basic.Elements;
import net.awyvrix.immersive.basic.SingleItemStorage;
import net.awyvrix.immersive.basic.SingleItemTransfer;
import net.awyvrix.immersive.core.Element;
import net.awyvrix.immersive.core.ImmersiveLayout;
import net.awyvrix.immersive.core.ImmersiveLayoutProvider;
import net.awyvrix.immersive.core.InteractionContext;
import net.awyvrix.immersive.elements.ButtonElement;
import net.awyvrix.immersive.elements.SlotElement;
import net.awyvrix.immersive.geometry.HitRegion;
import net.awyvrix.immersive.management.PersistenceManager;
import net.awyvrix.immersive.management.SyncManager;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.*;

import static net.awyvrix.genetics.util.ImmersiveUtil.getId;

public class IncubatorBE extends BlockEntity implements TickableBE, ImmersiveLayoutProvider {
    private final Map<Direction, BlockPos> chambers = new HashMap<>();

    private final List<MatrixSample> incubationResult = new ArrayList<>();
    private final List<IncubationBatch> batches = new ArrayList<>();
    private IncubationConditions conditions = IncubationConditions.DEFAULT();
    private IncubationConditions targetConditions = IncubationConditions.DEFAULT();
    private ServerPlayer interactor = null;

    private int processTicks = 0;
    private int finaliseTicks = 0;
    private int stage = 0;
    private boolean isLocked = false;

    private final ImmersiveLayout layout = ImmersiveLayout.builder()
            .add(Elements.button(getId("process"))
                    .region(HitRegion.box(6.75, 2.75, 2.75, 9.25, 5.25, 3.25))
                    .onClick(this::process))

            .add(Elements.<ItemStack>slot(getId("matrix1"))
                    .region(HitRegion.box(2.9, 2.9, 2.9, 13.1, 13.1, 13.1))
                    .storage(new SingleItemStorage(getId("matrix1"), ModItems.DNA_MATRIX.get()))
                    .handler(SingleItemTransfer.INSTANCE()))
            .add(Elements.<ItemStack>slot(getId("matrix2"))
                    .region(HitRegion.box(2.9, 2.9, 2.9, 13.1, 13.1, 13.1))
                    .storage(new SingleItemStorage(getId("matrix2"), ModItems.DNA_MATRIX.get()))
                    .handler(SingleItemTransfer.INSTANCE()))
            .add(Elements.<ItemStack>slot(getId("matrix3"))
                    .region(HitRegion.box(2.9, 2.9, 2.9, 13.1, 13.1, 13.1))
                    .storage(new SingleItemStorage(getId("matrix3"), ModItems.DNA_MATRIX.get()))
                    .handler(SingleItemTransfer.INSTANCE()))
            .add(Elements.<ItemStack>slot(getId("matrix4"))
                    .region(HitRegion.box(2.9, 2.9, 2.9, 13.1, 13.1, 13.1))
                    .storage(new SingleItemStorage(getId("matrix4"), ModItems.DNA_MATRIX.get()))
                    .handler(SingleItemTransfer.INSTANCE()))


            .add(Elements.button(getId("temperature_up"))
                    .region(HitRegion.box(12, 2, 1.75, 14, 3, 2.125))
                    .onClick(c -> changeValue(c, IncubationPrimalValue.TEMP, 1, -10, 10)))

            .add(Elements.button(getId("temperature_down"))
                    .region(HitRegion.box(12, 0, 1.75, 14, 1, 2.125))
                    .onClick(c -> changeValue(c, IncubationPrimalValue.TEMP, -1, -10, 10)))


            .add(Elements.button(getId("ph_up"))
                    .region(HitRegion.box(7, 2, 1.75, 9, 3, 2.125))
                    .onClick(c -> changeValue(c, IncubationPrimalValue.PH, 1, 0, 10)))

            .add(Elements.button(getId("ph_down"))
                    .region(HitRegion.box(7, 0, 1.75, 9, 1, 2.125))
                    .onClick(c -> changeValue(c, IncubationPrimalValue.PH, -1, 0, 10)))


            .add(Elements.button(getId("hv_up"))
                    .region(HitRegion.box(2, 2, 1.75, 4, 3, 2.125))
                    .onClick(c -> changeValue(c, IncubationPrimalValue.HV, 1, 0, 10)))

            .add(Elements.button(getId("hv_down"))
                    .region(HitRegion.box(2, 0, 1.75, 4, 1, 2.125))
                    .onClick(c -> changeValue(c, IncubationPrimalValue.HV, -1, 0, 10)))
            .build();

    private double formatValue(double value) {
        return Math.round(value*10)/10.0;
    }

    public void changeValue(InteractionContext ctx, IncubationPrimalValue value, double d, int min, int max) {
        if (ctx.isClientSide()) return;
        if (ctx.player().isShiftKeyDown()) d /= 10;
        targetConditions = targetConditions.setPrimalValue(value, formatValue(changeValue(targetConditions.getPrimalValue(value), d, min, max)));
        ctx.player().displayClientMessage(Component.literal(value.name() + ": " +
                targetConditions.getPrimalValue(value)).withStyle(ChatFormatting.DARK_AQUA), true);
    }

    private double changeValue(double v, double d, int min, int max) {
        if (v+d < min || v+d > max) {
            VisualUtil.playSound(level, worldPosition, ModSounds.FAIL.get());
        } else VisualUtil.playSound(level, worldPosition, ModSounds.CLICK.get());
        return Math.clamp(v+d, min, max);
    }

    public IncubatorBE(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.INCUBATOR.get(), pos, blockState);
    }

    @Override
    public void clientTick() {
        if (level == null || !level.isClientSide) return;
        RandomSource random = level.getRandom();

        if (random.nextFloat() < 0.5f) {
            double x = worldPosition.getX() + 0.5 + random.nextDouble() * 0.6 - 0.3;
            double y = worldPosition.getY() + 0.15 + random.nextDouble() * 0.1;
            double z = worldPosition.getZ() + 0.5 + random.nextDouble() * 0.6 - 0.3;
            double ySpeed = 0.006 + random.nextDouble() * 0.01;

            level.addParticle(ModParticles.CHAMBER_BUBBLE.get(), x, y, z, 0.0, ySpeed, 0.0);
        }
    }

    @Override
    public void tick() {
        if (level == null || level.isClientSide()) return;
        switch (stage) {
            case 1 -> tickProcess();
            case 2 -> tickIncubation();
            case 3 -> finalise();
        }
        interpolate();
    }

    public ItemInteractionResult interact(InteractionContext ctx) {
        if (stage == 1) {
            VisualUtil.playSound(level, worldPosition, ModSounds.FAIL.get());
            return ItemInteractionResult.SUCCESS;
        }
        for (Element element : layout.elements()) {
            if (element instanceof ButtonElement e) {
                if (!e.region().contains(ctx.state().getValue(IncubatorBlock.FACING), ctx.localHit())) continue;
                e.onClick().accept(ctx);
                update();
                return ItemInteractionResult.SUCCESS;
            }
            if (element instanceof SlotElement<?> e) {
                if (isLocked) break;
                if (!e.region().contains(ctx.state().getValue(IncubatorBlock.FACING), ctx.localHit())) continue;
                InteractionResult result = handleSlot(ctx, e);

                if (result.equals(InteractionResult.FAIL)) continue;
                update();
                return ItemInteractionResult.SUCCESS;
            }
        }

        if (ctx.stack().isEmpty() && ctx.player().isShiftKeyDown()) {
            if (isLocked) return ItemInteractionResult.FAIL;
            updateChamber(ctx.face());
            return ItemInteractionResult.SUCCESS;
        }
        update();
        return ItemInteractionResult.FAIL;
    }

    private void tickProcess() {
        if (--processTicks <= 0) {
            VisualUtil.playSound(level, worldPosition, ModSounds.SUCCESS.get(), 0.3f, 1f);
            processTicks = 0;
            stage = 2;
        }
    }

    private void tickIncubation() {
        for (int i = batches.size() - 1; i >= 0; i--) {
            IncubationBatch batch = batches.get(i);

            if (!batch.tick(conditions)) continue;
            incubationResult.add(batch.result());
            batches.remove(i);
        }

        if (batches.isEmpty()) {
            VisualUtil.playSound(level, worldPosition, ModSounds.ENTER.get());
            finaliseTicks = 600;
            stage = 3;
            update();
        }
    }

    public void finalise() {
        if (finaliseTicks-- <= 0) {
            VisualUtil.playSound(level, worldPosition, ModSounds.SUCCESS.get());
            VisualUtil.spawnParticles(level, worldPosition, ParticleTypes.WAX_OFF);
            stage = 0;
            lockAll(false);
            convert();
            update();
        }
    }

    private void convert() {
        boolean flMurderer = false;
        boolean flBest = false;
        for (SingleItemStorage storage : layout.getStorages(SingleItemStorage.class)) {
            if (!storage.isEmpty()) continue;
            if (incubationResult.isEmpty()) break;
            MatrixSample sample = incubationResult.removeLast();

            for (GeneValue value : sample.genes()) {
                if (interactor == null) break;
                if (value.purity() <= 0) flMurderer = true;
                if (value.purity() >= 100) flBest = true;
            }

            ItemStack stack = new ItemStack(ModItems.DNA_MATRIX.get());
            stack.set(ModDataComponents.MATRIX_SAMPLE, sample);
            storage.set(stack);
        }

        if (flMurderer) ModTriggers.FLAG.get().trigger(interactor, "murderer");
        else ModTriggers.FLAG.get().trigger(interactor, "newlife");
        if (flBest) ModTriggers.FLAG.get().trigger(interactor, "bestparent");
    }

    int k = 0;
    public void process(InteractionContext ctx) {
        if (level == null || level.isClientSide()) return;
        if (stage == 2) {
            ctx.player().displayClientMessage(Component.translatable("block.incubator.press_to_abort").append(": " + k++).withStyle(ChatFormatting.DARK_RED), true);
            VisualUtil.playSound(level, worldPosition, ModSounds.CLICK.get(), 0.31f, (float) (1+(k/10.0)));
            if (k == 4) {
                ctx.player().displayClientMessage(Component.translatable("block.incubator.abort").withStyle(ChatFormatting.RED), true);
                VisualUtil.playSound(level, worldPosition, ModSounds.FAIL.get());
                k = 0;
                stage = 2;
                incubationResult.clear();
                batches.clear();
            }
            return;
        }

        if (isLocked) return;
        List<MatrixSample> candidates = new ArrayList<>();

        for (BlockPos pos : chambers.values()) {
            if (!(level.getBlockEntity(pos) instanceof IncubatorBE chamber)) continue;
            for (SingleItemStorage storage : chamber.layout().getStorages(SingleItemStorage.class)) {
                ItemStack stack = storage.get();
                if (stack.get(ModDataComponents.MATRIX_SAMPLE) != null) {
                    candidates.add(stack.get(ModDataComponents.MATRIX_SAMPLE));
                }
            }
        }

        if (candidates.size() > 8) {
            VisualUtil.playSound(level, worldPosition, ModSounds.FAIL.get());
            return;
        }
        List<MatrixSample> result = GeneBreeding.multiBreed(candidates, level.random);

        if (result == null || result.isEmpty()) {
            VisualUtil.playSound(level, worldPosition, ModSounds.FAIL.get());
            return;
        }
        batches.clear();
        incubationResult.clear();

        for (MatrixSample sample : result) {
            batches.add(createBatch(sample, getLevel().random));
        }

        processTicks = 180;
        stage = 1;
        lockAll(true);
        update();
        VisualUtil.playSound(level, worldPosition, ModSounds.ENTER.get());

        int k = 0;
        for (MatrixSample sample : candidates) {
            for (GeneValue value : sample.genes()) {
                if (value.purity() <= 0) k++;
            }
        }

        if (ctx.player() != null) interactor = (ServerPlayer) ctx.player();
        ModTriggers.FLAG.get().trigger((ServerPlayer) ctx.player(), "incubator_start");
        if (k >= 2) ModTriggers.FLAG.get().trigger((ServerPlayer) ctx.player(), "trash_vs_garbage");
    }

    public void lock(boolean flag) {
        if (level == null || level.isClientSide()) return;
        isLocked = flag;
    }

    private void lockAll(boolean flag) {
        if (level == null || level.isClientSide()) return;
        for (BlockPos pos : chambers.values()) {
            if (level.getBlockEntity(pos) instanceof IncubatorBE be) {
                be.lock(flag);
            }
        }
        isLocked = flag;
    }

    private IncubationBatch createBatch(MatrixSample sample, RandomSource random) {
        List<Incubation> incubations = new ArrayList<>(sample.size());

        for (GeneValue gene : sample.genes()) {
            Gene geneEffect = Genetics.genesRegistry.get(gene.type());
            incubations.add(geneEffect.createIncubation(random, gene));
        }

        return new IncubationBatch(incubations, sample.stability());
    }

    public Set<Direction> connections() {
        return chambers.keySet();
    }

    private void update() {
        if (getLevel() == null || getLevel().isClientSide) return;
        setChanged();
        SyncManager.syncDirty(this);
        getLevel().sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    private CompoundTag saveChambersToNBT() {
        CompoundTag chambersTag = new CompoundTag();
        this.chambers.forEach((direction, chamberBE) -> chambersTag.putLong(direction.getSerializedName(), chamberBE.asLong()));
        return chambersTag;
    }

    private void loadChambersFromNBT(CompoundTag chambersTag) {
        this.chambers.clear();

        for (Direction dir : Direction.values()) {
            String key = dir.getSerializedName();

            if (chambersTag.contains(key)) {
                this.chambers.put(dir, BlockPos.of(chambersTag.getLong(key)));
            }
        }
    }

    private boolean isInvalid(Direction dir) {
        return level == null || level.isClientSide || dir.getAxis().isVertical() ||
                dir.equals(level.getBlockState(worldPosition).getValue(IncubatorBlock.FACING));
    }

    @Nullable
    private IncubatorBE getNeighbor(Direction dir) {
        BlockPos pos = worldPosition.relative(dir);
        return level != null &&
                level.getBlockState(pos).getBlock() == ModBlocks.INCUBATOR.get() &&
                !level.getBlockState(pos).getValue(IncubatorBlock.FACING).equals(dir.getOpposite()) &&
                level.getBlockEntity(pos) instanceof IncubatorBE be ? be : null;
    }

    public void addChamber(Direction dir, IncubatorBE neighbor) {
        if (isInvalid(dir) || chambers.containsKey(dir)) return;
        chambers.put(dir, neighbor.getBlockPos());
        neighbor.addChamber(dir.getOpposite(), this);
        update();
    }

    public void addChamber(Direction dir) {
        if (isInvalid(dir) || chambers.containsKey(dir)) return;
        IncubatorBE neighbor = getNeighbor(dir);

        if (neighbor != null) {
            addChamber(dir, neighbor);
            VisualUtil.playSound(level, worldPosition, SoundEvents.CHAIN_STEP);
        }
    }

    public void removeChamber(Direction dir) {
        if (isInvalid(dir) || chambers.remove(dir) == null) return;
        IncubatorBE neighbor = getNeighbor(dir);

        if (neighbor != null) {
            neighbor.removeChamber(dir.getOpposite());
            VisualUtil.playSound(level, worldPosition, SoundEvents.CHAIN_STEP);
        }
        update();
    }

    public void removeAllChambers() {
        if (level == null || level.isClientSide()) return;
        Map<Direction, BlockPos> map = new HashMap<>(chambers);
        chambers.clear();
        for (BlockPos pos : map.values()) {
            if (level.getBlockEntity(pos) instanceof IncubatorBE be) {
                be.updateChamber();
            }
        }
    }

    public void updateChamber(Direction dir) {
        if (isInvalid(dir) || getNeighbor(dir) == null) return;
        if (chambers.containsKey(dir)) removeChamber(dir);
        else addChamber(dir);
    }

    public void updateChamber() {
        if (level == null || level.isClientSide) return;
        boolean changed = chambers.keySet().removeIf(dir -> {
            IncubatorBE neighbor = getNeighbor(dir);
            return neighbor == null || !neighbor.chambers.containsKey(dir.getOpposite());
        });

        if (changed) update();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        PersistenceManager.save(layout, tag);
        tag.put("Chambers", saveChambersToNBT());
        tag.putInt("processTicks", this.processTicks);
        tag.putInt("finaliseTicks", this.finaliseTicks);
        tag.putBoolean("isLocked", this.isLocked);
        saveConditions(tag, "conditions", conditions);
        saveConditions(tag, "targetConditions", targetConditions);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        PersistenceManager.load(layout, tag);

        if (tag.contains("Chambers")) loadChambersFromNBT(tag.getCompound("Chambers"));
        if (tag.contains("processTicks")) processTicks = tag.getInt("processTicks");
        if (tag.contains("finaliseTicks")) finaliseTicks = tag.getInt("finaliseTicks");
        if (tag.contains("isLocked")) isLocked = tag.getBoolean("isLocked");
        if (tag.contains("conditions")) conditions = loadConditions(tag, "conditions");
        if (tag.contains("targetConditions")) targetConditions = loadConditions(tag, "targetConditions");
    }

    private void saveConditions(CompoundTag tag, String id, IncubationConditions conditions) {
        IncubationConditions.CODEC.encodeStart(NbtOps.INSTANCE, conditions)
                .resultOrPartial(Genetics.LOGGER::error)
                .ifPresent(nbt -> tag.put(id, nbt));
    }

    private IncubationConditions loadConditions(CompoundTag tag, String id) {
        return IncubationConditions.CODEC.parse(NbtOps.INSTANCE, tag.get(id))
                .resultOrPartial(Genetics.LOGGER::error)
                .orElse(IncubationConditions.DEFAULT());
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public ImmersiveLayout layout() {
        return layout;
    }

    private static final class IncubationBatch {
        private final List<Incubation> incubations;
        private final List<GeneValue> results;
        private final int health;

        private IncubationBatch(List<Incubation> incubations, int health) {
            this.incubations = incubations;
            this.results = new ArrayList<>(incubations.size());
            this.health = health;
        }

        private boolean tick(IncubationConditions conditions) {
            for (int i = incubations.size() - 1; i >= 0; i--) {
                GeneValue result = incubations.get(i).tick(conditions);

                if (result == null) continue;
                results.add(result);
                incubations.remove(i);
            }

            return incubations.isEmpty();
        }

        private MatrixSample result() {
            return new MatrixSample(results, health);
        }
    }

    public IncubationConditions incubationConditions() {
        return conditions;
    }

    public IncubationConditions targetIncubationConditions() {
        return targetConditions;
    }

    private void interpolate() {
        if (conditions.temp() != targetConditions.temp())
            conditions = conditions.setPrimalValue(IncubationPrimalValue.TEMP, MathUtil.smoothLogInterpolation(conditions.temp(), targetConditions.temp(), 0.1f));

        if (conditions.hv() != targetConditions.hv())
            conditions = conditions.setPrimalValue(IncubationPrimalValue.HV, MathUtil.smoothLogInterpolation(conditions.hv(), targetConditions.hv(), 0.1f));

        if (conditions.ph() != targetConditions.ph())
            conditions = conditions.setPrimalValue(IncubationPrimalValue.PH, MathUtil.smoothLogInterpolation(conditions.ph(), targetConditions.ph(), 0.1f));
    }

    private <T> InteractionResult handleSlot(InteractionContext ctx, SlotElement<T> element) {
        return element.handler().handle(ctx, element.storage());
    }
}