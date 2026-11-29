package net.awyvrix.genetics.content.blocks.incubator;

import net.awyvrix.genetics.Genetics;
import net.awyvrix.genetics.client.particles.ModParticles;
import net.awyvrix.genetics.content.data.custom.GeneValue;
import net.awyvrix.genetics.content.data.samples.MatrixSample;
import net.awyvrix.genetics.content.inits.ModBlockEntities;
import net.awyvrix.genetics.content.inits.ModBlocks;
import net.awyvrix.genetics.content.processing.GeneBreeding;
import net.awyvrix.genetics.content.processing.incubation.Incubation;
import net.awyvrix.genetics.content.processing.incubation.IncubationConditions;
import net.awyvrix.genetics.content.processing.incubation.IncubationPrimalValue;
import net.awyvrix.genetics.content.sounds.ModSounds;
import net.awyvrix.genetics.geneEffects.interfaces.Gene;
import net.awyvrix.genetics.util.MathUtil;
import net.awyvrix.genetics.util.TickableBE;
import net.awyvrix.genetics.util.VisualUtil;
import net.awyvrix.immersive.basic.Elements;
import net.awyvrix.immersive.core.Element;
import net.awyvrix.immersive.core.ImmersiveLayout;
import net.awyvrix.immersive.core.ImmersiveLayoutProvider;
import net.awyvrix.immersive.core.InteractionContext;
import net.awyvrix.immersive.elements.ButtonElement;
import net.awyvrix.immersive.geometry.HitRegion;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

import javax.annotation.Nullable;
import java.util.*;

public class IncubatorBE extends BlockEntity implements TickableBE, ImmersiveLayoutProvider {
    private final Map<Direction, BlockPos> chambers = new HashMap<>();

    private final List<MatrixSample> incubationResult = new ArrayList<>();
    private final List<IncubationBatch> batches = new ArrayList<>();
    private IncubationConditions conditions = IncubationConditions.DEFAULT();
    private IncubationConditions targetConditions = IncubationConditions.DEFAULT();

    private int processTicks = 0;
    private int stage = 0;

    private final ImmersiveLayout layout = ImmersiveLayout.builder()
            .add(Elements.button(ResourceLocation.fromNamespaceAndPath(
                    Genetics.MOD_ID, "temperature_up"))
                    .region(HitRegion.box(12, 2, 1.75, 14, 3, 2.125))
                    .onClick(c -> targetConditions = targetConditions.setPrimalValue(IncubationPrimalValue.TEMP, changeValue((int) targetConditions.temp(), 1, -10, 10))))

            .add(Elements.button(ResourceLocation.fromNamespaceAndPath(
                            Genetics.MOD_ID, "temperature_down"))
                    .region(HitRegion.box(12, 0, 1.75, 14, 1, 2.125))
                    .onClick(c -> targetConditions = targetConditions.setPrimalValue(IncubationPrimalValue.TEMP, changeValue((int) targetConditions.temp(), -1, -10, 10))))


            .add(Elements.button(ResourceLocation.fromNamespaceAndPath(
                            Genetics.MOD_ID, "hv_up"))
                    .region(HitRegion.box(7, 2, 1.75, 9, 3, 2.125))
                    .onClick(c -> targetConditions = targetConditions.setPrimalValue(IncubationPrimalValue.HV, changeValue((int) targetConditions.hv(), 1, 0, 10))))

            .add(Elements.button(ResourceLocation.fromNamespaceAndPath(
                            Genetics.MOD_ID, "hv_down"))
                    .region(HitRegion.box(7, 0, 1.75, 9, 1, 2.125))
                    .onClick(c -> targetConditions = targetConditions.setPrimalValue(IncubationPrimalValue.HV, changeValue((int) targetConditions.hv(), -1, 0, 10))))


            .add(Elements.button(ResourceLocation.fromNamespaceAndPath(
                            Genetics.MOD_ID, "ph_up"))
                    .region(HitRegion.box(2, 2, 1.75, 4, 3, 2.125))
                    .onClick(c -> targetConditions = targetConditions.setPrimalValue(IncubationPrimalValue.PH, changeValue((int) targetConditions.ph(), 1, 0, 10))))

            .add(Elements.button(ResourceLocation.fromNamespaceAndPath(
                            Genetics.MOD_ID, "ph_down"))
                    .region(HitRegion.box(2, 0, 1.75, 4, 1, 2.125))
                    .onClick(c -> targetConditions = targetConditions.setPrimalValue(IncubationPrimalValue.PH, changeValue((int) targetConditions.ph(), -1, 0, 10))))
            .build();

    private int changeValue(int v, int d, int min, int max) {
        if (v+d < min || v+d > max) d = 0;
        VisualUtil.playSound(level, worldPosition, ModSounds.CLICK.get());
        return v+d;
    }

    public IncubatorBE(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.INCUBATOR.get(), pos, blockState);
    }

    private final ItemStackHandler inventory = new ItemStackHandler(4) {
        @Override
        protected int getStackLimit(int slot, ItemStack stack) {
            return 16;
        }

        @Override
        protected void onContentsChanged(int slot) {
            update();
        }
    };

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
        }
        interpolate();
    }

    public ItemInteractionResult interact(InteractionContext ctx) {
        if (stage != 0) return ItemInteractionResult.FAIL;
        for (Element element : layout.elements()) {
            if (element instanceof ButtonElement e) {
                if (!e.region().contains(ctx.state().getValue(IncubatorBlock.FACING), ctx.localHit())) continue;
                e.onClick().accept(ctx);
                update();
                return ItemInteractionResult.SUCCESS;
            }
        }
        update();
        return ItemInteractionResult.FAIL;
    }

    private void tickProcess() {
        System.out.println(">>>"+processTicks);
        if (--processTicks <= 0) {
            processTicks = 0;
            stage = 2;
        }
    }

    private void tickIncubation() {
        System.out.println(">>> incubation");
        for (int i = batches.size() - 1; i >= 0; i--) {
            IncubationBatch batch = batches.get(i);

            if (!batch.tick(conditions)) continue;
            incubationResult.add(batch.result());
            batches.remove(i);
        }

        if (batches.isEmpty()) {
            convert();
            stage = 0;
        }
    }

    public void process() {
        if (getLevel() == null || getLevel().isClientSide()) return;
        List<MatrixSample> candidates = new ArrayList<>();

        for (Direction direction : chambers.keySet()) {
            if (!(getLevel().getBlockEntity(worldPosition.relative(direction)) instanceof IncubatorBE chamber)) return;
            candidates.addAll(chamber.genes());
        }

        if (candidates.size() > 8) return;
        List<MatrixSample> result = GeneBreeding.multiBreed(candidates, getLevel().random);

        if (result == null || result.isEmpty()) return;
        batches.clear();
        incubationResult.clear();

        for (MatrixSample sample : result) {
            batches.add(createBatch(sample, getLevel().random));
        }

        processTicks = 18;
        stage = 1;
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

    public void update() {
        if (getLevel() != null && !getLevel().isClientSide) getLevel().sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        setChanged();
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

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public List<MatrixSample> genes() {
        /*List<MatrixSample> result = new ArrayList<>();

        for (ImmersiveSlot<?> slot : slots()) {
            if (!(slot instanceof ItemStackSlot itemSlot)) continue;
            ItemStack stack = itemSlot.getSlot();

            if (!canInsertCheck(stack, ModItems.DNA_MATRIX.get(), ModDataComponents.MATRIX_SAMPLE)) continue;
            if (stack.get(ModDataComponents.MATRIX_SAMPLE).isEmpty()) continue;
            result.add(stack.get(ModDataComponents.MATRIX_SAMPLE));
        }
        return result;

         */
        return null;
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

        if (neighbor != null) addChamber(dir, neighbor);
    }

    public void removeChamber(Direction dir) {
        if (isInvalid(dir) || chambers.remove(dir) == null) return;
        IncubatorBE neighbor = getNeighbor(dir);

        if (neighbor != null) neighbor.removeChamber(dir.getOpposite());
        update();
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
        tag.put("Inventory", inventory.serializeNBT(registries));
        tag.put("Chambers", saveChambersToNBT());
        tag.putInt("ProcessTicks", this.processTicks);

        IncubationConditions.CODEC.encodeStart(NbtOps.INSTANCE, conditions)
                .resultOrPartial(Genetics.LOGGER::error)
                .ifPresent(nbt -> tag.put("conditions", nbt));

        IncubationConditions.CODEC.encodeStart(NbtOps.INSTANCE, targetConditions)
                .resultOrPartial(Genetics.LOGGER::error)
                .ifPresent(nbt -> tag.put("targetConditions", nbt));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);

        if (tag.contains("Inventory")) {
            CompoundTag inventoryTag = tag.getCompound("Inventory");
            inventoryTag.putInt("Size", 4);
            inventory.deserializeNBT(registries, inventoryTag);
        }

        if (tag.contains("Chambers")) loadChambersFromNBT(tag.getCompound("Chambers"));
        processTicks = tag.getInt("ProcessTicks");

        if (tag.contains("conditions")) {
            conditions = IncubationConditions.CODEC.parse(NbtOps.INSTANCE, tag.get("conditions"))
                    .resultOrPartial(Genetics.LOGGER::error)
                    .orElse(IncubationConditions.DEFAULT());
        }

        if (tag.contains("targetConditions")) {
            targetConditions = IncubationConditions.CODEC.parse(NbtOps.INSTANCE, tag.get("targetConditions"))
                    .resultOrPartial(Genetics.LOGGER::error)
                    .orElse(IncubationConditions.DEFAULT());
        }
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

    public boolean isCompletelyEmpty() {
        /*
        for (ImmersiveSlot<?> slot : slots()) {
            if (slot instanceof ItemStackSlot itemSlot) {
                if (!itemSlot.getSlot().isEmpty()) return false;
            }
        }

         */
        return true;
    }

    public void convert() {
        if (!isCompletelyEmpty()) return;
        if (incubationResult.isEmpty()) return;
/*
        for (ImmersiveSlot<?> slot : slots()) {
            if (!(slot instanceof ItemStackSlot itemSlot)) continue;
            if (incubationResult.isEmpty()) break;
            ItemStack stack = new ItemStack(ModItems.DNA_MATRIX.get());
            stack.set(ModDataComponents.MATRIX_SAMPLE, incubationResult.removeLast());

            itemSlot.setSlot(stack);
        }
        update();

 */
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
}