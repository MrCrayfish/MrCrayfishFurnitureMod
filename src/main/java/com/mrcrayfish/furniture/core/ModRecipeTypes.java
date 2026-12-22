package com.mrcrayfish.furniture.core;

import com.mrcrayfish.furniture.Reference;
import com.mrcrayfish.furniture.item.crafting.FreezerSolidifyRecipe;
import com.mrcrayfish.furniture.item.crafting.GrillCookingRecipe;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;

/**
 * Author: MrCrayfish
 */
public class ModRecipeTypes
{
    public static final RecipeType<GrillCookingRecipe> GRILL_COOKING = create("grill_cooking");
    public static final RecipeType<FreezerSolidifyRecipe> FREEZER_SOLIDIFY = create("freezer_solidify");

    public static void init() {}

    private static <T extends Recipe<?>> RecipeType<T> create(String name)
    {
        return Registry.register(BuiltInRegistries.RECIPE_TYPE, Reference.id(name), new RecipeType<T>()
        {
            @Override
            public String toString()
            {
                return name;
            }
        });
    }
}
