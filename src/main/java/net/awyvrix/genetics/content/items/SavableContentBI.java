package net.awyvrix.genetics.content.items;

import net.awyvrix.genetics.content.inits.ModTriggers;
import net.awyvrix.genetics.data.samples.BloodSample;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import java.util.List;

public class SavableContentBI extends BlockItem {

    public SavableContentBI(Block block, Properties properties) {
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
                            BloodSample updated = sample.update(currentTick);

                            BloodSample.CODEC.encodeStart(ops, updated).result().ifPresent(newTag -> {
                                tag.put(key, newTag);
                            });
                            if (updated.freshness() <= 0 && entity instanceof ServerPlayer player) {
                                ModTriggers.FLAG.get().trigger(player, "bio_waste");
                            }
                            if (updated.freezeTime() >= 100 && entity instanceof ServerPlayer player) {
                                ModTriggers.FLAG.get().trigger(player, "cryonic");
                            }
                            if (updated.freezeTime() >= 100 && updated.freshness() <= 0 && entity instanceof ServerPlayer player) {
                                ModTriggers.FLAG.get().trigger(player, "temperature_damp");
                            }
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

        if (!checkEmpty(tag, "genetics:blood_sample")
                || !checkEmpty(tag, "genetics:matrix_sample")
                || !checkEmpty(tag, "genetics:matrix")
                || !checkEmpty(tag, "genetics:crystal"))
            tooltipComponents.add(Component.translatable("generic.content_saved").withStyle(ChatFormatting.GREEN));
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
    }

    private boolean checkEmpty(CompoundTag tag, String id) {
        return tag.getAllKeys().stream().noneMatch(key -> key.startsWith(id));
    }
}