package net.awyvrix.genetics.util;

import net.awyvrix.genetics.data.custom.Allele;
import net.awyvrix.genetics.data.custom.GeneValue;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.List;

import static net.awyvrix.genetics.content.items.SyringeItem.chooseColor;

public class GuiUtil {
    public static void formatGenes(List<Component> tooltipComponents, List<GeneValue> genes) {

        if (genes == null || genes.isEmpty()) {
            tooltipComponents.add(Component.translatable("matrixSample.empty").withStyle(ChatFormatting.RED));
        } else {
            for (int i = 0; i < genes.size(); i++) {
                GeneValue gene = genes.get(i);

                if (gene.type() == null) continue;
                String type = gene.type().getSerializedName();

                Allele first = gene.allele().first();
                Allele second = gene.allele().second();
                String f = first.isDominant() ? first.type().toUpperCase() : first.type();
                String s = second.isDominant() ? second.type().toUpperCase() : second.type();

                tooltipComponents.add(
                        Component.translatable("matrixSample.gene").append(": ").withStyle(ChatFormatting.GOLD)
                                .append(Component.literal(String.valueOf(i + 1)).withStyle(ChatFormatting.AQUA))
                                .append(Component.literal(" | ").withStyle(ChatFormatting.GOLD))
                                .append(Component.literal(type).withStyle(ChatFormatting.GREEN))
                );
                tooltipComponents.add(
                        Component.literal("  ").append(Component.translatable("matrixSample.allele").append(": ").withStyle(ChatFormatting.GOLD)
                                .append(Component.literal(f + "/" + s).withStyle(ChatFormatting.DARK_PURPLE))
                                .append(Component.literal(" | ").append(Component.translatable("matrixSample.purity").append(": ")).withStyle(ChatFormatting.GOLD))
                                .append(Component.literal(gene.purity() + "%").withStyle(chooseColor(gene.purity()))))
                );
            }
        }
    }

    public static Component formatGenes(List<GeneValue> genes, boolean displayMixed) {

        if (genes == null || genes.isEmpty()) return Component.translatable("immersive.gui.empty").withStyle(ChatFormatting.RED);
        MutableComponent c = Component.empty();

        if (genes.size() > 1 && !displayMixed) return Component.translatable("immersive.gui.blood_mixed").withStyle(ChatFormatting.GREEN);
        if (displayMixed) {
            for (int i = 0; i < genes.size(); i++) {
                GeneValue gene = genes.get(i);

                if (gene.type() == null) continue;
                String type = gene.type().getSerializedName();

                Allele first = gene.allele().first();
                Allele second = gene.allele().second();
                String f = first.isDominant() ? first.type().toUpperCase() : first.type();
                String s = second.isDominant() ? second.type().toUpperCase() : second.type();

                c.append(
                        Component.translatable("matrixSample.gene").append(": ").withStyle(ChatFormatting.GOLD)
                                .append(Component.literal(String.valueOf(i + 1)).withStyle(ChatFormatting.AQUA))
                                .append(Component.literal(" | ").withStyle(ChatFormatting.GOLD))
                                .append(Component.literal(type).withStyle(ChatFormatting.GREEN))
                );
                c.append(
                        Component.literal("  ").append(Component.translatable("matrixSample.allele").append(": ").withStyle(ChatFormatting.GOLD)
                                .append(Component.literal(f + "/" + s).withStyle(ChatFormatting.DARK_PURPLE))
                                .append(Component.literal(" | ").append(Component.translatable("matrixSample.purity").append(": ")).withStyle(ChatFormatting.GOLD))
                                .append(Component.literal(gene.purity() + "%").withStyle(chooseColor(gene.purity()))))
                );
            }
        } else {
            GeneValue gene = genes.getFirst();
            String type = gene.type().getSerializedName();

            Allele first = gene.allele().first();
            Allele second = gene.allele().second();
            String f = first.isDominant() ? first.type().toUpperCase() : first.type();
            String s = second.isDominant() ? second.type().toUpperCase() : second.type();

            c.append(Component.literal(type).withStyle(ChatFormatting.GREEN));
            c.append(
                    Component.literal(" | ").withStyle(ChatFormatting.DARK_AQUA)
                            .append(Component.literal(f + "/" + s).withStyle(ChatFormatting.DARK_PURPLE))
                            .append(Component.literal(" | ").withStyle(ChatFormatting.DARK_AQUA))
                            .append(Component.literal(gene.purity() + "%").withStyle(chooseColor(gene.purity())))
            );
        }
        return c;
    }
}