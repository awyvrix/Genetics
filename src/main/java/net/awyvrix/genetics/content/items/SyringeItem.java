package net.awyvrix.genetics.content.items;

import net.awyvrix.genetics.content.inits.ModTriggers;
import net.awyvrix.genetics.data.ModDataComponents;
import net.awyvrix.genetics.data.samples.BloodSample;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

import static net.awyvrix.genetics.util.GuiUtil.formatGenes;

public class SyringeItem extends Item {
    public SyringeItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        BloodSample sample = stack.get(ModDataComponents.BLOOD_SAMPLE);

        if (sample == null || sample.isEmpty()) {
            tooltipComponents.add(Component.translatable("bloodSample.empty").withStyle(ChatFormatting.RED));
            return;
        }

        sample = sample.update(context.level().getGameTime());
        formatHealth(tooltipComponents, chooseDescription(sample.freshness()), chooseColor(sample.freshness()), sample.freshness());

        if (sample.freezeTime() > 0) tooltipComponents.add(Component.translatable("bloodSample.frozen").append(": ").withStyle(ChatFormatting.AQUA)
                .append(Component.literal(sample.freezeTime() + "%").withStyle(ChatFormatting.DARK_AQUA)));
        else tooltipComponents.add(Component.translatable("bloodSample.unfrozen").withStyle(ChatFormatting.GRAY));

        if (sample.size() > 1) tooltipComponents.add(Component.literal("Filled with blood. Mixed genes").withStyle(ChatFormatting.GREEN));
        else formatGenes(tooltipComponents, sample.genes());

        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }

    private void formatHealth(List<Component> tooltipComponents, String key, ChatFormatting chatFormatting, int val) {
        tooltipComponents.add(Component.translatable("bloodSample.state").append(": ").withStyle(ChatFormatting.AQUA)
                .append(Component.translatable(key).append(" (" + val + "%)").withStyle(chatFormatting)));
    }

    public static ChatFormatting chooseColor(int stability) {
        if (stability >= 80) return ChatFormatting.GREEN;
        if (stability >= 60) return ChatFormatting.DARK_GREEN;
        if (stability >= 30) return ChatFormatting.YELLOW;
        if (stability >= 10) return ChatFormatting.DARK_RED;
        if (stability >= 1) return ChatFormatting.RED;
        return ChatFormatting.GRAY;
    }

    public static String chooseDescription(int stability) {
        if (stability >= 80) return "bloodSample.state.fresh";
        if (stability >= 60) return "bloodSample.state.normal";
        if (stability >= 30) return "bloodSample.state.oxidized";
        if (stability >= 10) return "bloodSample.state.coagulated";
        if (stability >= 1) return "bloodSample.state.degradated";
        return "bloodSample.state.biowaste";
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (level.isClientSide()) return;
        if (level.getGameTime() % 100 != 0) return;
        if (!stack.has(ModDataComponents.BLOOD_SAMPLE)) return;
        BloodSample sample = stack.get(ModDataComponents.BLOOD_SAMPLE);
        stack.set(ModDataComponents.BLOOD_SAMPLE, sample.update(level.getGameTime()));

        if (sample.freshness() <= 0 && entity instanceof ServerPlayer player) {
            ModTriggers.FLAG.get().trigger(player, "bio_waste");
        }
        if (sample.freezeTime() >= 98 && entity instanceof ServerPlayer player) {
            System.out.println("fcr");
            ModTriggers.FLAG.get().trigger(player, "cryonic");
        }
        if (sample.freezeTime() >= 98 && sample.freshness() <= 0 && entity instanceof ServerPlayer player) {
            ModTriggers.FLAG.get().trigger(player, "temperature_damp");
        }
        super.inventoryTick(stack, level, entity, slotId, isSelected);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
    }
}