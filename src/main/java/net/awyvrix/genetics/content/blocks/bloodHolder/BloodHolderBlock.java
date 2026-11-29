package net.awyvrix.genetics.content.blocks.bloodHolder;

import net.awyvrix.genetics.client.BlackOutline;
import net.awyvrix.genetics.content.blocks.centrifuge.CentrifugeBE;
import net.awyvrix.genetics.util.TickableBE;
import net.awyvrix.immersive.core.InteractionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Clearable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.List;
import java.util.stream.Stream;

import static net.awyvrix.genetics.util.MathUtil.rotateShape;

public class BloodHolderBlock extends Block implements EntityBlock, BlackOutline {
    public static final VoxelShape SHAPE = Stream.of(
            Block.box(9.75, 1, 4.75, 11.25, 4, 6.25),
            Block.box(7.25, 1, 4.75, 8.75, 4, 6.25),
            Block.box(4.75, 1, 4.75, 6.25, 4, 6.25),
            Block.box(4.75, 1, 7.25, 6.25, 4, 8.75),
            Block.box(7.25, 1, 7.25, 8.75, 4, 8.75),
            Block.box(9.75, 1, 7.25, 11.25, 4, 8.75),
            Block.box(9.75, 1, 9.75, 11.25, 4, 11.25),
            Block.box(7.25, 1, 9.75, 8.75, 4, 11.25),
            Block.box(4.75, 1, 9.75, 6.25, 4, 11.25),
            Block.box(12, 1, 4, 13, 2, 12),
            Block.box(3, 0, 3, 13, 1, 13),
            Block.box(3, 1, 3, 13, 2, 4),
            Block.box(3, 1, 12, 13, 2, 13),
            Block.box(3, 1, 4, 4, 2, 12)
    ).reduce((v1, v2) -> Shapes.join(v1, v2, BooleanOp.OR)).get();

    public BloodHolderBlock(Properties props) {
        super(props);
        this.registerDefaultState(this.defaultBlockState());
    }

    @Override
    public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                           Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (level.isClientSide()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!(level.getBlockEntity(pos) instanceof BloodHolderBE bloodHolder)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (hand.equals(InteractionHand.OFF_HAND)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (stack.isEmpty()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        return bloodHolder.interact(new InteractionContext(level, pos, player, hand, stack, hitResult));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!player.isShiftKeyDown()) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            BlockEntity be = level.getBlockEntity(pos);
            ItemStack stack = new ItemStack(this);

            if (be != null) {
                be.saveToItem(stack, level.registryAccess());
                if (be instanceof Clearable clearable) {
                    clearable.clearContent();
                }
            }
            level.removeBlock(pos, false);

            if (!player.getInventory().add(stack)) {
                player.drop(stack, false);
            }
        }

        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        ItemStack dropStack = new ItemStack(this);
        BlockEntity be = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);

        if (be != null) be.saveToItem(dropStack, params.getLevel().registryAccess());
        return List.of(dropStack);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        BlockEntity be = level.getBlockEntity(pos);
        if (!level.isClientSide() && player.isCreative() && be instanceof BloodHolderBE holder) {
            if (!holder.layout().isCompletelyEmpty()) {
                ItemStack dropStack = new ItemStack(this);
                be.saveToItem(dropStack, level.registryAccess());

                ItemEntity itemEntity = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, dropStack);
                itemEntity.setDefaultPickUpDelay();
                level.addFreshEntity(itemEntity);
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState();
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.below()).isSolid();
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (!level.getBlockState(pos.below()).isSolid()) {
            return Blocks.AIR.defaultBlockState();
        }

        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
        return new BloodHolderBE(pPos, pState);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state, @NotNull BlockEntityType<T> type){
        if (!level.isClientSide) return TickableBE.getTickerHelper(level);
        else return TickableBE.getClientTickerHelper(level);
    }

    @Override
    public VoxelShape getMainOutlineShape(BlockState state) {
        return SHAPE;
    }
}