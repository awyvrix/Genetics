package net.awyvrix.genetics.content.items;

import net.awyvrix.genetics.content.inits.ModItems;
import net.awyvrix.genetics.data.ModDataAttachments;
import net.awyvrix.genetics.data.ModDataComponents;
import net.awyvrix.genetics.data.custom.GeneState;
import net.awyvrix.genetics.data.custom.GeneType;
import net.awyvrix.genetics.data.custom.GeneValue;
import net.awyvrix.genetics.data.custom.GeneticsData;
import net.awyvrix.genetics.data.samples.MatrixSample;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static net.awyvrix.genetics.util.GuiUtil.formatGenes;

public class InjectSyringeItem extends Item {
    public InjectSyringeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getLevel().isClientSide()) return InteractionResult.SUCCESS;
        Player player = context.getPlayer();

        if (!player.isShiftKeyDown()) return InteractionResult.SUCCESS;
        if (player.getCooldowns().isOnCooldown(ModItems.INJECT_SYRINGE.get()) || !(player instanceof ServerPlayer serverPlayer)) return InteractionResult.FAIL;
        MatrixSample sample = context.getItemInHand().get(ModDataComponents.MATRIX_SAMPLE);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.SYRINGE.get()));
        player.getCooldowns().addCooldown(ModItems.SYRINGE.get(), 120);
        player.getCooldowns().addCooldown(ModItems.INJECT_SYRINGE.get(), 120);

        if (sample == null) return InteractionResult.SUCCESS;
        GeneticsData data = player.getData(ModDataAttachments.GENETICS_DATA);
        Map<GeneType, GeneState> dna = new HashMap<>(data.dna());

        for (GeneValue gene : sample.genes()) {
            if (gene.purity() < 0) dna.remove(gene.type());
            else dna.put(gene.type(), new GeneState(gene, false));
        }

        player.setData(ModDataAttachments.GENETICS_DATA, new GeneticsData(dna));
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        if (!stack.has(ModDataComponents.MATRIX_SAMPLE)) {
            tooltipComponents.add(Component.translatable("bloodSample.empty").withStyle(ChatFormatting.RED));
            return;
        }
        MatrixSample sample = stack.get(ModDataComponents.MATRIX_SAMPLE);
        formatGenes(tooltipComponents, sample.genes());

        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }
}