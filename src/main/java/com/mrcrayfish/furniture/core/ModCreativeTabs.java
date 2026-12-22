package com.mrcrayfish.furniture.core;

import com.mrcrayfish.furniture.Reference;
import com.mrcrayfish.furniture.item.CreativeItem;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

/**
 * Author: MrCrayfish
 */
public class ModCreativeTabs
{
    public static final CreativeModeTab MAIN = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Reference.id("creative_tab"),
            FabricCreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModBlocks.CHAIR_OAK))
                    .title(Component.translatable("itemGroup.cfm"))
                    .displayItems((parameters, output) -> ModItems.all().forEach(item -> {
                        if(item instanceof CreativeItem creativeItem)
                        {
                            creativeItem.fill(output::accept);
                            return;
                        }
                        output.accept(item);
                    }))
                    .build());

    public static void init() {}
}
