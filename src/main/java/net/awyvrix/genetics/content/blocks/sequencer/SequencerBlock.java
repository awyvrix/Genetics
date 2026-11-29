package net.awyvrix.genetics.content.blocks.sequencer;

import net.awyvrix.genetics.client.BlackOutline;
import net.awyvrix.genetics.content.blocks.bloodHolder.BloodHolderBE;
import net.awyvrix.genetics.util.TickableBE;
import net.awyvrix.immersive.core.InteractionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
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

public class SequencerBlock extends Block implements EntityBlock, BlackOutline {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final VoxelShape NORTH = Stream.of(
            Block.box(5, 0, 5, 11, 2, 11),
            Block.box(5, 4, 5, 11, 6, 11),
            Block.box(5, 6, 7, 11, 8, 9),
            Block.box(6, 2, 6, 10, 4, 10),
            Block.box(11, 1.5, 5, 12.5, 4.5, 6.5),
            Block.box(11, 1.5, 7.25, 12.5, 4.5, 8.75),
            Block.box(11, 1.5, 9.5, 12.5, 4.5, 11),
            Block.box(3.5, 1.5, 7.25, 5, 4.5, 8.75),
            Block.box(3.5, 1.5, 5, 5, 4.5, 6.5),
            Block.box(3.5, 1.5, 9.5, 5, 4.5, 11)
    ).reduce((v1, v2) -> Shapes.join(v1, v2, BooleanOp.OR)).get();

    public static final VoxelShape EAST = Stream.of(
            Block.box(5, 0, 5, 11, 2, 11),
            Block.box(5, 4, 5, 11, 6, 11),
            Block.box(7, 6, 5, 9, 8, 11),
            Block.box(6, 2, 6, 10, 4, 10),
            Block.box(9.5, 1.5, 11, 11, 4.5, 12.5),
            Block.box(7.25, 1.5, 11, 8.75, 4.5, 12.5),
            Block.box(5, 1.5, 11, 6.5, 4.5, 12.5),
            Block.box(7.25, 1.5, 3.5, 8.75, 4.5, 5),
            Block.box(9.5, 1.5, 3.5, 11, 4.5, 5),
            Block.box(5, 1.5, 3.5, 6.5, 4.5, 5)
    ).reduce((v1, v2) -> Shapes.join(v1, v2, BooleanOp.OR)).get();

    public SequencerBlock(Properties props) {
        super(props);
        this.registerDefaultState(this.defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                           Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (level.isClientSide()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!(level.getBlockEntity(pos) instanceof SequencerBE sequencerBE)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (hand.equals(InteractionHand.OFF_HAND)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        return sequencerBE.interact(new InteractionContext(level, pos, player, hand, stack, hitResult));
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
        if (!level.isClientSide() && player.isCreative() && be instanceof SequencerBE holder) {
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
        switch (state.getValue(SequencerBlock.FACING)) {
            case EAST, WEST -> {return EAST;}
            default -> {return NORTH;}
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
        super.createBlockStateDefinition(builder);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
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

    @SuppressWarnings("deprecation")
    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public BlockState rotate(BlockState state, LevelAccessor world, BlockPos pos, Rotation direction) {
        return state.setValue(FACING, direction.rotate(state.getValue(FACING)));
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
        return new SequencerBE(pPos, pState);
    }

    @Override
    public VoxelShape getMainOutlineShape(BlockState state) {
        return rotateShape(state.getValue(FACING), NORTH).optimize();
    }
}