package net.awyvrix.genetics.util;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public final class AttributeUtil {
    public static void setModifier(LivingEntity entity, Holder<Attribute> attribute, ResourceLocation modifier, boolean enabled) {
        var atb = entity.getAttribute(attribute);

        if (atb == null) return;
        if (enabled) {
            if (atb.getModifier(modifier) == null)
                atb.addPermanentModifier(new AttributeModifier(modifier, 1, AttributeModifier.Operation.ADD_VALUE));
        } else {
            atb.removeModifier(modifier);
        }
    }

    public static void setModifier(LivingEntity entity, Holder<Attribute> attribute, ResourceLocation modifier, double amount) {
        var atb = entity.getAttribute(attribute);

        if (atb == null) return;
        if (atb.getModifier(modifier) == null) atb.addPermanentModifier(new AttributeModifier(modifier, amount, AttributeModifier.Operation.ADD_VALUE));
    }
}
