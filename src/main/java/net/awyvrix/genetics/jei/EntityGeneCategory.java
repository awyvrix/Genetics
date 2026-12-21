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
import net.awyvrix.genetics.content.inits.ModItems;
import net.awyvrix.genetics.data.custom.GeneType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import org.jetbrains.annotations.Nullable;

public class EntityGeneCategory implements IRecipeCategory<EntityGeneRecipe> {
    public static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "entity_genes");
    public static final RecipeType<EntityGeneRecipe> TYPE = new RecipeType<>(UID, EntityGeneRecipe.class);

    private final IDrawable icon;
    private final IDrawable slotDrawable;
    private final IDrawable arrowDrawable;

    public EntityGeneCategory(IGuiHelper helper) {
        this.icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(ModItems.DNA_MATRIX.get()));
        this.slotDrawable = helper.getSlotDrawable();
        this.arrowDrawable = helper.getRecipeArrow();
    }

    @Override
    public RecipeType<EntityGeneRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.genetics.entity_genes");
    }

    @Override
    public @Nullable IDrawable getIcon() {
        return icon;
    }

    @Override
    public int getWidth() {
        return 160;
    }

    @Override
    public int getHeight() {
        return 64;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, EntityGeneRecipe recipe, IFocusGroup focuses) {
        SpawnEggItem spawnEgg = SpawnEggItem.byId(recipe.entityType());
        if (spawnEgg != null) {
            builder.addInvisibleIngredients(RecipeIngredientRole.INPUT)
                    .addItemStack(new ItemStack(spawnEgg));
        }

        int startX = 88;
        int startY = 14;
        for (int i = 0; i < recipe.genes().size(); i++) {
            GeneType gene = recipe.genes().get(i);
            int col = i % 3;
            int row = i / 3;

            builder.addSlot(RecipeIngredientRole.OUTPUT, startX + col * 18, startY + row * 18)
                    .setBackground(slotDrawable, -1, -1)
                    .addItemStack(JeiGeneHelper.createSampleStack(gene));
        }
    }

    @Override
    public void draw(EntityGeneRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        guiGraphics.fill(4, 4, 52, 52, 0x44000000);

        JeiGeneHelper.renderEntity(guiGraphics, recipe.entityType(), 28, 46, 28);
        Component entityName = recipe.entityType().getDescription();
        guiGraphics.drawString(Minecraft.getInstance().font, entityName, 4, 55, 0xFF404040, false);

        arrowDrawable.draw(guiGraphics, 58, 22);
    }
}
