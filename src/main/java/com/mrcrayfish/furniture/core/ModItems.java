package com.mrcrayfish.furniture.core;

import com.mrcrayfish.furniture.Reference;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

/**
 * Author: MrCrayfish
 */
public class ModItems
{
    private static final List<Item> ALL = new ArrayList<>();

    public static final Item SPATULA = register("spatula", Item::new, new Item.Properties().sword(ToolMaterial.IRON, 3, -1.4F));

    public static void init() {}

    /** Every item of the mod, in the order of the creative tab. */
    public static List<Item> all()
    {
        return Collections.unmodifiableList(ALL);
    }

    static Item register(String name, Function<Item.Properties, ? extends Item> factory, Item.Properties properties)
    {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Reference.id(name));
        Item item = Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
        ALL.add(item);
        return item;
    }
}
