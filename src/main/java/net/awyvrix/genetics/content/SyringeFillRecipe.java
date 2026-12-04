package net.awyvrix.genetics.content;

import net.awyvrix.genetics.content.inits.ModItems;
import net.awyvrix.genetics.data.ModDataComponents;
import net.awyvrix.genetics.data.samples.MatrixSample;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class SyringeFillRecipe extends CustomRecipe {

    public SyringeFillRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        boolean hasMatrix = false;
        boolean hasEmptySyringe = false;

        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) continue;
            if (stack.is(ModItems.DNA_MATRIX.get()) && stack.has(ModDataComponents.MATRIX_SAMPLE.get())) {
                if (hasMatrix) return false;
                hasMatrix = true;
            }
            else if (stack.is(ModItems.SYRINGE.get()) && !stack.has(ModDataComponents.MATRIX_SAMPLE.get())) {
                if (hasEmptySyringe) return false;
                hasEmptySyringe = true;
            } 
            else return false;
        }

        return hasMatrix && hasEmptySyringe;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack matrixStack = ItemStack.EMPTY;
        ItemStack syringeStack = ItemStack.EMPTY;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.is(ModItems.DNA_MATRIX.get())) {
                matrixStack = stack;
            } else if (stack.is(ModItems.SYRINGE.get())) {
                syringeStack = stack;
            }
        }

        if (matrixStack.isEmpty() || syringeStack.isEmpty()) return ItemStack.EMPTY;
        ItemStack result = new ItemStack(ModItems.INJECT_SYRINGE.get());
        MatrixSample sampleData = matrixStack.get(ModDataComponents.MATRIX_SAMPLE.get());

        if (sampleData != null) {
            result.set(ModDataComponents.MATRIX_SAMPLE.get(), sampleData);
        }

        return result;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipeSerializers.SYRINGE_FILL.get();
    }
}