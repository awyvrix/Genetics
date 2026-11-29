package net.awyvrix.genetics.content.items;

import net.awyvrix.genetics.content.data.ModDataComponents;
import net.awyvrix.genetics.content.data.samples.MatrixSample;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

import static net.awyvrix.genetics.content.items.SyringeItem.chooseColor;
import static net.awyvrix.genetics.util.GuiUtil.formatGenes;

public class MatrixItem extends Item {
    public MatrixItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        if (!stack.has(ModDataComponents.MATRIX_SAMPLE)) return;
        MatrixSample sample = stack.get(ModDataComponents.MATRIX_SAMPLE);

        if (sample == null || sample.isEmpty()) {
            tooltipComponents.add(Component.translatable("matrixSample.empty"));
            return;
        }
        tooltipComponents.add(Component.translatable("matrixSample.stability").append(": ").withStyle(ChatFormatting.AQUA)
                .append(Component.literal(sample.stability() + "%").withStyle(chooseColor(sample.stability()))));
        formatGenes(tooltipComponents, sample.genes());

        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }
}