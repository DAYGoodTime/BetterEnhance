package com.day.betterexperience.common.recipes;

import net.minecraft.init.Blocks;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.world.World;
import net.minecraftforge.oredict.RecipeSorter;

import com.day.betterexperience.BetterGTExperience;
import com.day.betterexperience.api.BGEMachineList;

import cpw.mods.fml.common.registry.GameRegistry;
import gregtech.api.enums.Mods;
import gregtech.api.util.GTModHandler;

final class MaxGlassRecipe extends ShapedRecipes {

    private static final int GRID_SIZE = 9;
    private static final int CENTER = 4;
    private static final int WOOL_COLORS = 16;

    private final ItemStack clearGlass;

    private MaxGlassRecipe(ItemStack clearGlass) {
        super(3, 3, exampleIngredients(clearGlass), BGEMachineList.MaxGlass.get(1));
        this.clearGlass = clearGlass;
    }

    static void register() {
        ItemStack clearGlass = GTModHandler.getModItem(Mods.TinkerConstruct.ID, "GlassBlock", 1, 0);
        if (clearGlass == null) return;

        RecipeSorter.register(
            BetterGTExperience.MODID + ":max_glass",
            MaxGlassRecipe.class,
            RecipeSorter.Category.SHAPED,
            "after:minecraft:shaped before:minecraft:shapeless");
        GameRegistry.addRecipe(new MaxGlassRecipe(clearGlass));
    }

    private static ItemStack[] exampleIngredients(ItemStack clearGlass) {
        // Show a valid set of colors in recipe viewers. Matching accepts any eight distinct colors.
        ItemStack[] ingredients = new ItemStack[GRID_SIZE];
        int color = 0;
        for (int slot = 0; slot < GRID_SIZE; slot++) {
            ingredients[slot] = slot == CENTER ? clearGlass.copy() : new ItemStack(Blocks.wool, 1, color++);
        }
        return ingredients;
    }

    @Override
    public boolean matches(InventoryCrafting inventory, World world) {
        if (inventory.getSizeInventory() != GRID_SIZE) return false;

        ItemStack center = inventory.getStackInRowAndColumn(1, 1);
        if (center == null || !clearGlass.isItemEqual(center)) return false;

        Item wool = Item.getItemFromBlock(Blocks.wool);
        boolean[] colorsUsed = new boolean[WOOL_COLORS];
        for (int slot = 0; slot < GRID_SIZE; slot++) {
            if (slot == CENTER) continue;
            ItemStack stack = inventory.getStackInRowAndColumn(slot % 3, slot / 3);
            if (stack == null || stack.getItem() != wool) return false;

            int color = stack.getItemDamage();
            if (color < 0 || color >= WOOL_COLORS || colorsUsed[color]) return false;
            colorsUsed[color] = true;
        }
        return true;
    }
}
