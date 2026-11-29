package net.awyvrix.genetics.content.items;

import net.minecraft.world.item.Item;

public class InjectSyringeItem extends Item {
    public InjectSyringeItem(Properties properties) {
        super(properties);
    }

    /*
    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getLevel().isClientSide()) return InteractionResult.SUCCESS;
        Player player = context.getPlayer();

        if (player.isShiftKeyDown()) return InteractionResult.SUCCESS;
        ItemStack offStack = player.getItemInHand(InteractionHand.OFF_HAND);

        if (offStack.is(ModItems.CELL.get()) && offStack.has(ModDataComponents.CELL_SAMPLE)) {
            if (offStack.get(ModDataComponents.CELL_SAMPLE).id().equals(player.getStringUUID())) {
                if (!player.getCooldowns().isOnCooldown(ModItems.INJECT_SYRINGE.get()) && player instanceof ServerPlayer serverPlayer) {
                    MatrixSample sample = context.getItemInHand().get(ModDataComponents.MATRIX_SAMPLE);
                    offStack.shrink(1);

                    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.SYRINGE.get()));
                    player.getCooldowns().addCooldown(ModItems.SYRINGE.get(), 120);
                    player.getCooldowns().addCooldown(ModItems.INJECT_SYRINGE.get(), 120);

                    if (sample == null) return InteractionResult.SUCCESS;
                    PlayerData data = player.getData(ModDataAttachments.PLAYER_DATA);

                    if (data.dna() == null) return InteractionResult.SUCCESS;
                    Map<GeneType, Integer> dna = new HashMap<>(data.dna());
                    Map<GeneType, Boolean> applied = new HashMap<>(data.applied());

                    for (GeneValue gene : sample.genes()) {
                        if (gene.purity() < 0) {
                            dna.remove(gene.type());
                            applied.put(gene.type(), false);
                            genesManager.removeTick(serverPlayer, gene.type());
                        } else {
                            if (dna.containsKey(gene.type())) {
                                dna.replace(gene.type(), gene.purity());
                            } else {
                                dna.put(gene.type(), gene.purity());
                            }
                        }
                    }

                    player.setData(ModDataAttachments.PLAYER_DATA, new PlayerData(dna, applied));
                }
            } else {
                player.displayClientMessage(Component.literal("Wrong player cell").withStyle(ChatFormatting.RED), false);
            }
        } else {
            player.displayClientMessage(Component.literal("Cell required").withStyle(ChatFormatting.RED), false);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        if (!stack.has(ModDataComponents.MATRIX_SAMPLE)) return;
        MatrixSample sample = stack.get(ModDataComponents.MATRIX_SAMPLE);
        formatGenes(tooltipComponents, sample.genes());

        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }

     */
}