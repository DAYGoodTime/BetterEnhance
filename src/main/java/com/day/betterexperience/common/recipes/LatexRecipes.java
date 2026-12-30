package com.day.betterexperience.common.recipes;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import com.day.betterexperience.api.ModRecipeLoader;

import gregtech.api.enums.Materials;
import gregtech.api.gui.modularui.GTUITextures;
import gregtech.api.modularui2.GTGuiTextures;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.RecipeMapBackend;
import gregtech.api.recipe.RecipeMapBuilder;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTRecipe;
import gregtech.api.util.GTUtility;

public final class LatexRecipes implements ModRecipeLoader {

    public static final int DIELECTRIC_CIRCUIT = 24;

    public static final RecipeMap<RecipeMapBackend> RECIPES = RecipeMapBuilder
        .<RecipeMapBackend>of("betterexperience.recipe.latex", properties -> new RecipeMapBackend(properties) {

            @Override
            protected boolean filterFindRecipe(GTRecipe recipe, ItemStack[] items, FluidStack[] fluids,
                ItemStack specialSlot, boolean dontCheckStackSizes) {
                // Circuit 24 selects the full-dust recipes even when a standard recipe is cached.
                boolean usesDielectricCircuit = Arrays.stream(recipe.mInputs)
                    .anyMatch(LatexRecipes::isDielectricCircuit);
                boolean dielectricSelected = Arrays.stream(items)
                    .anyMatch(LatexRecipes::isDielectricCircuit);
                return usesDielectricCircuit == dielectricSelected
                    && super.filterFindRecipe(recipe, items, fluids, specialSlot, dontCheckStackSizes);
            }
        })
        .maxIO(6, 1, 1, 0)
        .minInputs(1, 1)
        .progressBar(GTUITextures.PROGRESSBAR_ARROW)
        .progressBarMUI2(GTGuiTextures.PROGRESSBAR_ARROW_STANDARD)
        .build();

    @Override
    public String name() {
        return "Latex Recipes";
    }

    @Override
    public void loadRecipes() {
        FluidStack rubber = Materials.Rubber.getMolten(1);
        FluidStack silicone = Materials.RubberSilicone.getMolten(1);
        FluidStack styreneButadiene = Materials.StyreneButadieneRubber.getMolten(1);
        ItemStack[] dielectricList = new ItemStack[] { Materials.PolyvinylChloride.getDust(1),
            Materials.Polydimethylsiloxane.getDust(1), Materials.PolyvinylChloride.getDustSmall(1),
            Materials.Polydimethylsiloxane.getDustSmall(1), };
        for (GTRecipe original : RecipeMaps.cableRecipes.getAllRecipes()) {
            GTRecipe recipe = original.copy();
            List<ItemStack> inputs = new ArrayList<>(Arrays.asList(recipe.mInputs));
            inputs.removeIf(GTUtility::isAnyIntegratedCircuit);
            if (inputs.stream()
                .anyMatch(input -> isMatchDielectric(input, dielectricList))) {
                inputs.add(GTUtility.getIntegratedCircuit(DIELECTRIC_CIRCUIT));
            }
            recipe.setInputs(inputs.toArray(ItemStack[]::new));
            for (FluidStack input : recipe.mFluidInputs) {
                if (input.isFluidEqual(rubber) || input.isFluidEqual(silicone)
                    || input.isFluidEqual(styreneButadiene)) {
                    input.amount -= input.amount / 2;
                }
            }
            recipe.setNeiDesc(original.getNeiDesc());
            RECIPES.getBackend()
                .compileRecipe(recipe);
        }
    }

    private static boolean isDielectricCircuit(ItemStack input) {
        return GTUtility.isAnyIntegratedCircuit(input) && input.getItemDamage() == DIELECTRIC_CIRCUIT;
    }

    private static boolean isMatchDielectric(ItemStack stack, ItemStack[] dielectrics) {
        return Arrays.stream(dielectrics)
            .anyMatch(input -> GTUtility.areStacksEqual(input, stack));
    }
}
