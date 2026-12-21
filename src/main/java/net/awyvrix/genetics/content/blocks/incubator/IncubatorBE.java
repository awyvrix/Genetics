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
import net.awyvrix.genetics.genetics.Gene;
import net.awyvrix.genetics.util.MathUtil;
import net.awyvrix.genetics.util.TickableBE;
import net.awyvrix.genetics.util.VisualUtil;
import net.awyvrix.immersive.basic.BasicRenderers;
import net.awyvrix.immersive.basic.Elements;
import net.awyvrix.immersive.basic.SingleItemStorage;
import net.awyvrix.immersive.basic.SingleItemTransfer;
import net.awyvrix.immersive.core.HittableElement;
import net.awyvrix.immersive.core.ImmersiveLayout;
import net.awyvrix.immersive.core.ImmersiveLayoutProvider;
import net.awyvrix.immersive.core.InteractionContext;
import net.awyvrix.immersive.elements.ButtonElement;
import net.awyvrix.immersive.elements.SlotElement;
import net.awyvrix.immersive.geometry.HitRegion;
import net.awyvrix.immersive.management.PersistenceManager;
import net.awyvrix.immersive.management.SyncManager;
import net.awyvrix.immersive.renderer.data.HoverContext;
import net.awyvrix.immersive.renderer.data.HoverResult;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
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
    private static final int MAX_PROCESSING_TICKS = 80;
    private static final int MAX_FINALISE_TICKS = 80;
    private static final int DISPLAY_SYNC_INTERVAL = 5;

    private static final HitRegion MATRIX_REGION = HitRegion.box(2.9, 2.9, 2.9, 13.1, 13.1, 13.1);

    private final Map<Direction, BlockPos> chambers = new HashMap<>();
    private final List<MatrixSample> incubationResult = new ArrayList<>();
    private final List<IncubationBatch> batches = new ArrayList<>();

    private IncubationConditions conditions = IncubationConditions.DEFAULT();
    private IncubationConditions targetConditions = IncubationConditions.DEFAULT();
    private ServerPlayer interactor;

    private int processTicks;
    private int finaliseTicks;
    private int stage;
    private int abortProgress;
    private int displaySyncTicks;
    private boolean isLocked;

    private IncubationDisplayData displayData;

    private final ImmersiveLayout layout = createLayout();

    public IncubatorBE(BlockPos pos, BlockState state) {
        super(ModBlockEntities.INCUBATOR.get(), pos, state);
    }

    // Layout
    private ImmersiveLayout createLayout() {
        return ImmersiveLayout.builder()
                .add(Elements.button(getId("process"))
                        .region(HitRegion.box(6.75, 2.75, 2.75, 9.25, 5.25, 3.25))
                        .hoverInfo(this::display)
                        .onClick(this::process)
                        .render(c -> BasicRenderers.renderOutline(c, this)))

                .add(matrixSlot("matrix1"))
                .add(matrixSlot("matrix2"))
                .add(matrixSlot("matrix3"))
                .add(matrixSlot("matrix4"))

                .add(valueButton("temperature_up",
                        HitRegion.box(12, 2, 1.75, 14, 3, 2.125),
                        IncubationPrimalValue.TEMP, 1, -10, 10)
                        .hoverInfo(c -> new HoverResult(Component.translatable("immersive.gui.incubator.increaseTemperature"), true)))
                .add(valueButton("temperature_down",
                        HitRegion.box(12, 0, 1.75, 14, 1, 2.125),
                        IncubationPrimalValue.TEMP, -1, -10, 10)
                        .hoverInfo(c -> new HoverResult(Component.translatable("immersive.gui.incubator.decreaseTemperature"), true)))

                .add(valueButton("ph_up",
                        HitRegion.box(7, 2, 1.75, 9, 3, 2.125),
                        IncubationPrimalValue.PH, 1, 0, 10)
                        .hoverInfo(c -> new HoverResult(Component.translatable("immersive.gui.incubator.increaseAcidy"), true)))
                .add(valueButton("ph_down",
                        HitRegion.box(7, 0, 1.75, 9, 1, 2.125),
                        IncubationPrimalValue.PH, -1, 0, 10)
                        .hoverInfo(c -> new HoverResult(Component.translatable("immersive.gui.incubator.decreaseAcidy"), true)))

                .add(valueButton("hv_up",
                        HitRegion.box(2, 2, 1.75, 4, 3, 2.125),
                        IncubationPrimalValue.HV, 1, 0, 10)
                        .hoverInfo(c -> new HoverResult(Component.translatable("immersive.gui.incubator.increaseUltraviolet"), true)))
                .add(valueButton("hv_down",
                        HitRegion.box(2, 0, 1.75, 4, 1, 2.125),
                        IncubationPrimalValue.HV, -1, 0, 10)
                        .hoverInfo(c -> new HoverResult(Component.translatable("immersive.gui.incubator.decreaseUltraviolet"), true)))
                .build();
    }

    private SlotElement<ItemStack> matrixSlot(String id) {
        return Elements.<ItemStack>slot(getId(id))
                .region(MATRIX_REGION)
                .storage(new SingleItemStorage(getId(id), ModItems.DNA_MATRIX.get()))
                .handler(SingleItemTransfer.INSTANCE())
                .render(c -> BasicRenderers.renderOutline(c, this));
    }

    private ButtonElement valueButton(String id, HitRegion region,
                                      IncubationPrimalValue value, double delta, int min, int max) {
        return Elements.button(getId(id))
                .region(region)
                .onClick(ctx -> changeValue(ctx, value, delta, min, max))
                .render(c -> BasicRenderers.renderOutline(c, this));
    }

    @Override
    public ImmersiveLayout layout() {
        return layout;
    }

    // Display
    private HoverResult display(HoverContext ctx) {
        return switch (stage) {
            case 0 -> new HoverResult(Component.translatable("immersive.gui.process"), true);
            case 1 -> progressHover("immersive.gui.incubator.stage1", processTicks, MAX_PROCESSING_TICKS);
            case 2 -> incubationHover();
            case 3 -> progressHover("immersive.gui.incubator.stage3", finaliseTicks, MAX_FINALISE_TICKS);
            default -> null;
        };
    }

    private HoverResult progressHover(String key, int ticks, int maxTicks) {
        int progress = maxTicks <= 0 ? 0 : (int) MathUtil.round((double) (maxTicks - ticks) / maxTicks * 100);

        return new HoverResult(
                Component.translatable(key).withStyle(ChatFormatting.DARK_AQUA)
                        .append(Component.literal(": " + progress + "%").withStyle(ChatFormatting.GREEN)),
                true
        );
    }

    private HoverResult incubationHover() {
        if (displayData == null) return null;
        MutableComponent text = Component.empty();
        append(text, "immersive.gui.incubator.tick", displayData.progress());
        append(text, "immersive.gui.incubator.health", displayData.health());
        append(text, "immersive.gui.incubator.purity", displayData.purity());
        append(text, "immersive.gui.incubator.stability", displayData.stability());
        text.append(Component.translatable("immersive.gui.incubator.allele_pair").withStyle(ChatFormatting.GOLD))
                .append(Component.literal(": " + displayData.alleleFirst() + "/" + displayData.alleleSecond())
                        .withStyle(ChatFormatting.GREEN))
                .append(Component.literal(" [" + displayData.alleleFirstValue() + "/" + displayData.alleleSecondValue() + "]")
                        .withStyle(ChatFormatting.GREEN));

        return new HoverResult(text, false);
    }

    private void append(MutableComponent text, String key, Object value) {
        text.append(Component.translatable(key).append(Component.literal(": ")).withStyle(ChatFormatting.GOLD))
                .append(Component.literal((String) value).withStyle(ChatFormatting.GREEN).append(" "));
    }

    private void refreshDisplayData() {
        if (batches.isEmpty()) {
            displayData = null;
            return;
        }

        Incubation incubation = batches.getFirst().incubation();
        if (incubation == null) {
            displayData = null;
            return;
        }

        displayData = new IncubationDisplayData(
                String.valueOf(MathUtil.round(incubation.progress())),
                String.valueOf(MathUtil.round(incubation.health())),
                String.valueOf(MathUtil.round(incubation.purity())),
                String.valueOf(MathUtil.round(incubation.stability()*100)),
                String.valueOf(incubation.alleleFirst()),
                String.valueOf(incubation.alleleSecond()),
                String.valueOf(MathUtil.round(incubation.alleleFirstValue())),
                String.valueOf(MathUtil.round(incubation.alleleSecondValue()))
        );
    }

    private void syncDisplayPeriodically() {
        if (++displaySyncTicks < DISPLAY_SYNC_INTERVAL) return;
        displaySyncTicks = 0;
        update();
    }

    private record IncubationDisplayData(
            String progress,
            String health,
            String purity,
            String stability,
            String alleleFirst,
            String alleleSecond,
            String alleleFirstValue,
            String alleleSecondValue
    ) {
        private void save(CompoundTag tag) {
            tag.putString("displayProgress", progress);
            tag.putString("displayHealth", health);
            tag.putString("displayPurity", purity);
            tag.putString("displayStability", stability);
            tag.putString("displayAlleleFirst", alleleFirst);
            tag.putString("displayAlleleSecond", alleleSecond);
            tag.putString("displayAlleleFirstValue", alleleFirstValue);
            tag.putString("displayAlleleSecondValue", alleleSecondValue);
        }

        private static IncubationDisplayData load(CompoundTag tag) {
            return new IncubationDisplayData(
                    tag.getString("displayProgress"),
                    tag.getString("displayHealth"),
                    tag.getString("displayPurity"),
                    tag.getString("displayStability"),
                    tag.getString("displayAlleleFirst"),
                    tag.getString("displayAlleleSecond"),
                    tag.getString("displayAlleleFirstValue"),
                    tag.getString("displayAlleleSecondValue")
            );
        }
    }

    // Interactions
    public ItemInteractionResult interact(InteractionContext ctx) {
        if (stage == 1) {
            VisualUtil.playSound(level, worldPosition, ModSounds.FAIL.get());
            return ItemInteractionResult.SUCCESS;
        }

        for (HittableElement element : layout.elements(HittableElement.class)) {
            if (!element.region().contains(ctx.state().getValue(IncubatorBlock.FACING), ctx.localHit())) continue;
            if (element instanceof ButtonElement button) {
                button.onClick().accept(ctx);
                update();
                return ItemInteractionResult.SUCCESS;
            }

            if (element instanceof SlotElement<?> slot) {
                if (isLocked) break;
                InteractionResult result = handleSlot(ctx, slot);

                if (result == InteractionResult.FAIL) continue;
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

    public void changeValue(InteractionContext ctx, IncubationPrimalValue value, double delta, int min, int max) {
        if (ctx.isClientSide()) return;
        if (ctx.player().isShiftKeyDown()) delta /= 10;
        double current = targetConditions.getPrimalValue(value);
        double changed = changeValue(current, delta, min, max);

        targetConditions = targetConditions.setPrimalValue(value, MathUtil.round(changed));

        ctx.player().displayClientMessage(
                Component.literal(value.name() + ": " + targetConditions.getPrimalValue(value))
                        .withStyle(ChatFormatting.DARK_AQUA), true
        );
        update();
    }

    private double changeValue(double current, double delta, int min, int max) {
        boolean invalid = current + delta < min || current + delta > max;
        VisualUtil.playSound(level, worldPosition,
                invalid ? ModSounds.FAIL.get() : ModSounds.CLICK.get());

        return Math.clamp(current + delta, min, max);
    }

    private <T> InteractionResult handleSlot(InteractionContext ctx, SlotElement<T> element) {
        return element.handler().handle(ctx, element.storage());
    }

    // Ticking
    @Override
    public void clientTick() {
        if (level == null || !level.isClientSide) return;
        RandomSource random = level.getRandom();

        if (random.nextFloat() >= 0.5f) return;
        double x = worldPosition.getX() + 0.5 + random.nextDouble() * 0.6 - 0.3;
        double y = worldPosition.getY() + 0.15 + random.nextDouble() * 0.1;
        double z = worldPosition.getZ() + 0.5 + random.nextDouble() * 0.6 - 0.3;
        double ySpeed = 0.006 + random.nextDouble() * 0.01;

        level.addParticle(ModParticles.CHAMBER_BUBBLE.get(), x, y, z, 0, ySpeed, 0);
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

    private void tickProcess() {
        if (--processTicks <= 0) {
            processTicks = 0;
            stage = 2;
            refreshDisplayData();

            VisualUtil.playSound(level, worldPosition, ModSounds.SUCCESS.get(), 0.3f, 1f);
            update();
            return;
        }

        syncDisplayPeriodically();
    }

    private void tickIncubation() {
        for (int i = batches.size() - 1; i >= 0; i--) {
            IncubationBatch batch = batches.get(i);

            if (!batch.tick(conditions)) continue;
            incubationResult.add(batch.result());
            batches.remove(i);
        }

        if (batches.isEmpty()) {
            displayData = null;
            finaliseTicks = MAX_FINALISE_TICKS;
            stage = 3;

            VisualUtil.playSound(level, worldPosition, ModSounds.ENTER.get());
            update();
            return;
        }

        refreshDisplayData();
        syncDisplayPeriodically();
    }

    private void finalise() {
        if (--finaliseTicks > 0) {
            syncDisplayPeriodically();
            return;
        }

        VisualUtil.playSound(level, worldPosition, ModSounds.SUCCESS.get());
        VisualUtil.spawnParticles(level, worldPosition, ParticleTypes.WAX_OFF);

        stage = 0;
        displayData = null;
        lockAll(false);
        convert();
        update();
    }

    // Incubation logic
    private void convert() {
        boolean murderer = false;
        boolean best = false;

        for (SingleItemStorage storage : layout.getStorages(SingleItemStorage.class)) {
            if (!storage.isEmpty() || incubationResult.isEmpty()) continue;
            MatrixSample sample = incubationResult.removeLast();
            for (GeneValue value : sample.genes()) {
                if (value.purity() <= 0) murderer = true;
                if (value.purity() >= 100) best = true;
            }

            ItemStack stack = new ItemStack(ModItems.DNA_MATRIX.get());
            stack.set(ModDataComponents.MATRIX_SAMPLE, sample);
            storage.set(stack);
        }

        if (interactor != null) {
            ModTriggers.FLAG.get().trigger(interactor, murderer ? "murderer" : "newlife");
            if (best) ModTriggers.FLAG.get().trigger(interactor, "bestparent");
        }

        incubationResult.clear();
        interactor = null;
    }

    public void process(InteractionContext ctx) {
        if (level == null || level.isClientSide()) return;

        if (stage == 2) {
            abortProgress++;
            ctx.player().displayClientMessage(Component.translatable("block.incubator.press_to_abort")
                    .append(": " + abortProgress).withStyle(ChatFormatting.DARK_RED), true);
            VisualUtil.playSound(level, worldPosition, ModSounds.CLICK.get(), 0.31f, (float) (1 + abortProgress / 10.0));

            if (abortProgress >= 4) {
                ctx.player().displayClientMessage(Component.translatable("block.incubator.abort").withStyle(ChatFormatting.RED), false);
                VisualUtil.playSound(level, worldPosition, ModSounds.FAIL.get());

                abortProgress = 0;
                incubationResult.clear();
                batches.clear();
                displayData = null;
                stage = 0;
                lockAll(false);
                update();
            }
            return;
        }

        if (isLocked) return;
        List<MatrixSample> candidates = collectCandidates();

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

        for (MatrixSample sample : result) batches.add(createBatch(sample, level.random));
        processTicks = MAX_PROCESSING_TICKS;
        stage = 1;
        abortProgress = 0;
        displayData = null;

        lockAll(true);
        update();

        VisualUtil.playSound(level, worldPosition, ModSounds.ENTER.get());

        int badGenes = 0;
        for (MatrixSample sample : candidates)
            for (GeneValue value : sample.genes())
                if (value.purity() <= 0) badGenes++;

        if (ctx.player() instanceof ServerPlayer player) {
            interactor = player;
            ModTriggers.FLAG.get().trigger(player, "incubator_start");

            if (badGenes >= 2) ModTriggers.FLAG.get().trigger(player, "trash_vs_garbage");
        }
    }

    private List<MatrixSample> collectCandidates() {
        List<MatrixSample> candidates = new ArrayList<>();

        for (BlockPos pos : chambers.values()) {
            if (!(level.getBlockEntity(pos) instanceof IncubatorBE chamber)) continue;

            for (SingleItemStorage storage : chamber.layout.getStorages(SingleItemStorage.class)) {
                MatrixSample sample = storage.get().get(ModDataComponents.MATRIX_SAMPLE);
                if (sample != null) candidates.add(sample);
            }
        }

        return candidates;
    }

    private IncubationBatch createBatch(MatrixSample sample, RandomSource random) {
        List<Incubation> incubations = new ArrayList<>(sample.size());

        for (GeneValue gene : sample.genes()) {
            Gene effect = Genetics.genesRegistry.get(gene.type());
            incubations.add(effect.createIncubation(random, gene));
        }

        return new IncubationBatch(incubations, sample.stability());
    }

    // Locking
    public void lock(boolean flag) {
        if (level == null || level.isClientSide()) return;
        isLocked = flag;
    }

    private void lockAll(boolean flag) {
        if (level == null || level.isClientSide()) return;

        for (BlockPos pos : chambers.values())
            if (level.getBlockEntity(pos) instanceof IncubatorBE be) be.lock(flag);

        isLocked = flag;
    }

    // Chambers
    public Set<Direction> connections() {
        return chambers.keySet();
    }

    private boolean isInvalid(Direction dir) {
        return level == null || level.isClientSide || dir.getAxis().isVertical()
                || dir == level.getBlockState(worldPosition).getValue(IncubatorBlock.FACING);
    }

    @Nullable
    private IncubatorBE getNeighbor(Direction dir) {
        if (level == null) return null;
        BlockPos pos = worldPosition.relative(dir);
        BlockState state = level.getBlockState(pos);

        if (!state.is(ModBlocks.INCUBATOR.get()) || state.getValue(IncubatorBlock.FACING) == dir.getOpposite()) return null;
        return level.getBlockEntity(pos) instanceof IncubatorBE be ? be : null;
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

        if (neighbor == null) return;
        addChamber(dir, neighbor);
        VisualUtil.playSound(level, worldPosition, SoundEvents.CHAIN_STEP);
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
        Map<Direction, BlockPos> previous = new HashMap<>(chambers);
        chambers.clear();

        for (BlockPos pos : previous.values())
            if (level.getBlockEntity(pos) instanceof IncubatorBE be) be.updateChamber();
        update();
    }

    public void unlockAll() {
        lockAll(false);
    }

    public void updateChamber(Direction dir) {
        if (isInvalid(dir) || getNeighbor(dir) == null) return;
        if (chambers.containsKey(dir)) removeChamber(dir);
        else addChamber(dir);
    }

    public void updateChamber() {
        if (level == null || level.isClientSide()) return;
        boolean changed = chambers.keySet().removeIf(dir -> {
            IncubatorBE neighbor = getNeighbor(dir);
            return neighbor == null || !neighbor.chambers.containsKey(dir.getOpposite());
        });

        if (changed) update();
    }

    // Conditions
    public IncubationConditions incubationConditions() {
        return conditions;
    }

    public IncubationConditions targetIncubationConditions() {
        return targetConditions;
    }

    private void interpolate() {
        for (IncubationPrimalValue value : IncubationPrimalValue.values()) {
            double current = conditions.getPrimalValue(value);
            double target = targetConditions.getPrimalValue(value);

            if (current != target) conditions = conditions.setPrimalValue(value, MathUtil.smoothLogInterpolation(current, target, 0.1f));
        }
    }

    // Synchronization / Data
    private void update() {
        if (level == null || level.isClientSide()) return;

        setChanged();
        SyncManager.syncDirty(this);
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);

        PersistenceManager.save(layout, tag);

        tag.put("Chambers", saveChambers());
        tag.putInt("stage", stage);
        tag.putInt("processTicks", processTicks);
        tag.putInt("finaliseTicks", finaliseTicks);
        tag.putBoolean("isLocked", isLocked);
        saveConditions(tag, "conditions", conditions);
        saveConditions(tag, "targetConditions", targetConditions);

        if (displayData != null) displayData.save(tag);
        tag.putBoolean("hasDisplayData", displayData != null);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        PersistenceManager.load(layout, tag);

        if (tag.contains("Chambers")) loadChambers(tag.getCompound("Chambers"));
        if (tag.contains("stage")) stage = tag.getInt("stage");
        if (tag.contains("processTicks")) processTicks = tag.getInt("processTicks");
        if (tag.contains("finaliseTicks")) finaliseTicks = tag.getInt("finaliseTicks");
        if (tag.contains("isLocked")) isLocked = tag.getBoolean("isLocked");

        if (tag.contains("conditions")) conditions = loadConditions(tag, "conditions");
        if (tag.contains("targetConditions")) targetConditions = loadConditions(tag, "targetConditions");
        displayData = tag.getBoolean("hasDisplayData") ? IncubationDisplayData.load(tag) : null;
    }

    private CompoundTag saveChambers() {
        CompoundTag tag = new CompoundTag();
        chambers.forEach((dir, pos) -> tag.putLong(dir.getSerializedName(), pos.asLong()));
        return tag;
    }

    private void loadChambers(CompoundTag tag) {
        chambers.clear();

        for (Direction dir : Direction.values()) {
            String key = dir.getSerializedName();
            if (tag.contains(key)) chambers.put(dir, BlockPos.of(tag.getLong(key)));
        }
    }

    private void saveConditions(CompoundTag tag, String id, IncubationConditions value) {
        IncubationConditions.CODEC.encodeStart(NbtOps.INSTANCE, value)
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

    // Incubation batch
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

        private Incubation incubation() {
            return incubations.isEmpty() ? null : incubations.getFirst();
        }
    }
}