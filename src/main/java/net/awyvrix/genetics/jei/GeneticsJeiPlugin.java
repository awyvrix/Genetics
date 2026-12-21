package net.awyvrix.genetics.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.registration.*;
import net.awyvrix.genetics.Genetics;
import net.awyvrix.genetics.content.inits.ModBlocks;
import net.awyvrix.genetics.content.inits.ModItems;
import net.awyvrix.genetics.data.ModDataComponents;
import net.awyvrix.genetics.data.custom.Allele;
import net.awyvrix.genetics.data.custom.AllelePair;
import net.awyvrix.genetics.data.custom.GeneType;
import net.awyvrix.genetics.data.custom.GeneValue;
import net.awyvrix.genetics.data.samples.MatrixSample;
import net.awyvrix.genetics.genetics.Gene;
import net.awyvrix.genetics.registry.DropRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@JeiPlugin
public class GeneticsJeiPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "jei_plugin");
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        registration.registerSubtypeInterpreter(ModItems.DNA_MATRIX.get(), new ISubtypeInterpreter<>() {
            @Override
            public @Nullable Object getSubtypeData(ItemStack ingredient, UidContext context) {
                MatrixSample sample = ingredient.get(ModDataComponents.MATRIX_SAMPLE.get());

                if (sample == null || sample.genes().isEmpty()) return null;
                return sample.genes().getFirst().type();
            }

            @Override
            public String getLegacyStringSubtypeInfo(ItemStack ingredient, UidContext context) {
                MatrixSample sample = ingredient.get(ModDataComponents.MATRIX_SAMPLE.get());
                if (sample == null || sample.genes().isEmpty()) {
                    return "";
                }
                return sample.genes().getFirst().type().toString();
            }
        });
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        var guiHelper = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(
                new EntityGeneCategory(guiHelper),
                new GeneSynthesisCategory(guiHelper)
        );
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(ModItems.SYRINGE.get()), EntityGeneCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.INCUBATOR.get()), GeneSynthesisCategory.TYPE);
    }

    private ItemStack createSampleStack(GeneType type) {
        ItemStack stack = new ItemStack(ModItems.DNA_MATRIX.get());
        AllelePair pair = new AllelePair(new Allele("-", false), new Allele("-", false));
        GeneValue value = new GeneValue(type, 100, pair);
        stack.set(ModDataComponents.MATRIX_SAMPLE.get(), new MatrixSample(List.of(value), 100));
        return stack;
    }

    @Override
    public void registerExtraIngredients(IExtraIngredientRegistration registration) {
        List<ItemStack> geneStacks = new ArrayList<>();
        for (Gene gene : Genetics.genesRegistry.keySet()) {
            geneStacks.add(createSampleStack(gene.type()));
        }
        registration.addExtraIngredients(VanillaTypes.ITEM_STACK, geneStacks);
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        for (Gene gene : Genetics.genesRegistry.keySet()) {
            if (gene.description() == null) continue;
            ItemStack stack = createSampleStack(gene.type());
            registration.addIngredientInfo(stack, VanillaTypes.ITEM_STACK, Component.translatable(gene.description()));
        }

        List<EntityGeneRecipe> entityRecipes = DropRegistry.map().entrySet().stream()
                .filter(entry -> !entry.getValue().isEmpty())
                .map(entry -> new EntityGeneRecipe(entry.getKey(), new ArrayList<>(entry.getValue())))
                .toList();
        registration.addRecipes(EntityGeneCategory.TYPE, entityRecipes);

        List<GeneSynthesisRecipe> synthesisRecipes = Genetics.mergeRegistry.map().entrySet().stream()
                .filter(entry -> !entry.getValue().isEmpty())
                .map(entry -> new GeneSynthesisRecipe(new ArrayList<>(entry.getValue()), entry.getKey()))
                .toList();
        registration.addRecipes(GeneSynthesisCategory.TYPE, synthesisRecipes);

        List<ItemStack> allGeneStacks = Arrays.stream(GeneType.values())
                .map(JeiGeneHelper::createSampleStack)
                .toList();
        registration.getIngredientManager().addIngredientsAtRuntime(VanillaTypes.ITEM_STACK, allGeneStacks);
    }
}