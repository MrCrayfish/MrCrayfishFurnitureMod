package com.mrcrayfish.furniture.item.crafting;

import com.mrcrayfish.furniture.core.ModBlocks;
import com.mrcrayfish.furniture.core.ModRecipeSerializers;
import com.mrcrayfish.furniture.core.ModRecipeTypes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

/**
 * Author: MrCrayfish
 */
public class GrillCookingRecipe extends AbstractCookingRecipe
{
    public GrillCookingRecipe(Recipe.CommonInfo commonInfo, CookingBookInfo bookInfo, Ingredient ingredient, ItemStackTemplate result, float experience, int cookingTime)
    {
        super(commonInfo, bookInfo, ingredient, result, experience, cookingTime);
    }

    @Override
    protected Item furnaceIcon()
    {
        return ModBlocks.GRILL_RED.asItem();
    }

    @Override
    public RecipeType<GrillCookingRecipe> getType()
    {
        return ModRecipeTypes.GRILL_COOKING;
    }

    @Override
    public RecipeSerializer<GrillCookingRecipe> getSerializer()
    {
        return ModRecipeSerializers.GRILL_COOKING;
    }

    @Override
    public RecipeBookCategory recipeBookCategory()
    {
        return ModRecipeSerializers.GRILL_CATEGORY;
    }

    @Override
    public boolean isSpecial()
    {
        return true;
    }
}
