package net.awyvrix.genetics.jei;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.awyvrix.genetics.Genetics;
import net.awyvrix.genetics.content.inits.ModBlocks;
import net.awyvrix.genetics.content.inits.ModItems;
import net.awyvrix.genetics.data.custom.GeneType;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class GeneSynthesisCategory implements IRecipeCategory<GeneSynthesisRecipe> {
    public static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "gene_synthesis");
    public static final RecipeType<GeneSynthesisRecipe> TYPE = new RecipeType<>(UID, GeneSynthesisRecipe.class);

    private final IDrawable icon;
    private final IDrawable slotDrawable;
    private final IDrawable arrowDrawable;

    public GeneSynthesisCategory(IGuiHelper helper) {
        this.icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(ModBlocks.INCUBATOR.get()));
        this.slotDrawable = helper.getSlotDrawable();
        this.arrowDrawable = helper.getRecipeArrow();
    }

    @Override
    public RecipeType<GeneSynthesisRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.genetics.gene_synthesis");
    }

    @Override
    public @Nullable IDrawable getIcon() {
        return icon;
    }

    @Override
    public int getWidth() {
        return 140;
    }

    @Override
    public int getHeight() {
        return 44;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, GeneSynthesisRecipe recipe, IFocusGroup focuses) {
        int startX = 10;
        int y = 14;
        for (int i = 0; i < recipe.inputs().size(); i++) {
            GeneType inputGene = recipe.inputs().get(i);
            builder.addSlot(RecipeIngredientRole.INPUT, startX + i * 20, y)
                    .setBackground(slotDrawable, -1, -1)
                    .addItemStack(JeiGeneHelper.createSampleStack(inputGene));
        }

        builder.addSlot(RecipeIngredientRole.OUTPUT, 110, y)
                .setBackground(slotDrawable, -1, -1)
                .addItemStack(JeiGeneHelper.createSampleStack(recipe.output()));
    }

    @Override
    public void draw(GeneSynthesisRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        arrowDrawable.draw(guiGraphics, 78, 14);
    }
}
