package com.mrcrayfish.furniture.core;

import com.mrcrayfish.furniture.Reference;
import com.mrcrayfish.furniture.item.crafting.FreezerSolidifyRecipe;
import com.mrcrayfish.furniture.item.crafting.GrillCookingRecipe;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;

/**
 * Author: MrCrayfish
 */
public class ModRecipeSerializers
{
    public static final RecipeSerializer<GrillCookingRecipe> GRILL_COOKING = register("grill_cooking", GrillCookingRecipe::new);
    public static final RecipeSerializer<FreezerSolidifyRecipe> FREEZER_SOLIDIFY = register("freezer_solidify", FreezerSolidifyRecipe::new);
    public static final RecipeBookCategory GRILL_CATEGORY = category("grill");
    public static final RecipeBookCategory FREEZER_CATEGORY = category("freezer");

    public static void init() {}

    private static <T extends AbstractCookingRecipe> RecipeSerializer<T> register(String name, AbstractCookingRecipe.Factory<T> factory)
    {
        return Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, Reference.id(name),
                new RecipeSerializer<>(AbstractCookingRecipe.cookingMapCodec(factory), AbstractCookingRecipe.cookingStreamCodec(factory)));
    }

    private static RecipeBookCategory category(String name)
    {
        return Registry.register(BuiltInRegistries.RECIPE_BOOK_CATEGORY, Reference.id(name), new RecipeBookCategory());
    }
}
