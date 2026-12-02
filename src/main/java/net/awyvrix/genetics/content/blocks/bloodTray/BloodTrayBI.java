package net.awyvrix.genetics.content.blocks.bloodTray;

import net.awyvrix.genetics.data.samples.BloodSample;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import java.util.List;

import static net.awyvrix.genetics.content.items.SyringeItem.chooseColor;

public class BloodTrayBI extends BlockItem {

    public BloodTrayBI(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        super.inventoryTick(stack, level, entity, slotId, isSelected);

        if (level.isClientSide() || !stack.has(DataComponents.BLOCK_ENTITY_DATA)) return;
        if (level.getGameTime() % 100 == 0) {
            long currentTick = level.getGameTime();
            RegistryOps<Tag> ops = level.registryAccess().createSerializationContext(NbtOps.INSTANCE);

            CustomData.update(DataComponents.BLOCK_ENTITY_DATA, stack, tag -> {
                for (String key : tag.getAllKeys()) {
                    if (key.startsWith("genetics:blood_sample")) {
                        BloodSample.CODEC.parse(ops, tag.get(key)).result().ifPresent(sample -> {
                            BloodSample updated = sample.increaseFreezeTime(1, currentTick);

                            BloodSample.CODEC.encodeStart(ops, updated).result().ifPresent(newTag -> {
                                tag.put(key, newTag);
                            });
                        });
                    }
                }
            });
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
        CustomData beData = stack.get(DataComponents.BLOCK_ENTITY_DATA);

        if (beData == null || context.level() == null) return;
        CompoundTag tag = beData.getUnsafe();
        long currentTick = context.level().getGameTime();
        RegistryOps<Tag> ops = context.registries().createSerializationContext(NbtOps.INSTANCE);

        List<String> sampleKeys = tag.getAllKeys().stream()
                .filter(key -> key.startsWith("genetics:blood_sample"))
                .sorted()
                .toList();

        if (sampleKeys.isEmpty()) {
            tooltipComponents.add(Component.translatable("bloodSample.empty").withStyle(ChatFormatting.RED));
            return;
        }

        if (!tooltipFlag.hasShiftDown()) {
            tooltipComponents.add(Component.translatable("generic.press_shift").withStyle(ChatFormatting.GREEN));
            return;
        }
        for (String key : sampleKeys) {
            Tag sampleTag = tag.get(key);
            BloodSample.CODEC.parse(ops, sampleTag).result().ifPresent(sample -> {
                BloodSample preview = sample.update(currentTick-10);

                String slotNum = key.replace("genetics:blood_sample", "");
                tooltipComponents.add(Component.translatable("block.genetics.blood_tray.slot").withStyle(ChatFormatting.GOLD)
                        .append(Component.literal(" #" + slotNum + ": ").withStyle(ChatFormatting.GREEN))
                        .append(Component.translatable("bloodSample.health.freshness").append(": ").withStyle(ChatFormatting.GOLD)
                                .append(Component.literal(preview.freshness() + "%").withStyle(chooseColor(preview.freshness())))
                                .append(" | ").withStyle(ChatFormatting.GOLD)
                                .append(Component.translatable("bloodSample.health.freeze_time").append(": ").withStyle(ChatFormatting.AQUA)))
                        .append(Component.literal(preview.freezeTime() + "%").withStyle(ChatFormatting.DARK_AQUA)));
            });
        }
    }


    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
    }
}
