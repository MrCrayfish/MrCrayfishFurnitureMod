package com.mrcrayfish.furniture.core;

import com.mrcrayfish.furniture.Reference;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

/**
 * Author: MrCrayfish
 */
public class ModSounds
{
    public static final SoundEvent BLOCK_CABINET_OPEN = register("block.cabinet.open");
    public static final SoundEvent BLOCK_CABINET_CLOSE = register("block.cabinet.close");
    public static final SoundEvent BLOCK_BEDSIDE_CABINET_OPEN = register("block.bedside_cabinet.open");
    public static final SoundEvent BLOCK_BEDSIDE_CABINET_CLOSE = register("block.bedside_cabinet.close");
    public static final SoundEvent BLOCK_BLINDS_OPEN = register("block.blinds.open");
    public static final SoundEvent BLOCK_BLINDS_CLOSE = register("block.blinds.close");
    public static final SoundEvent BLOCK_TRAMPOLINE_BOUNCE = register("block.trampoline.bounce");
    public static final SoundEvent BLOCK_GRILL_PLACE = register("block.grill.place");
    public static final SoundEvent BLOCK_GRILL_FLIP = register("block.grill.flip");
    public static final SoundEvent BLOCK_DIVING_BOARD_BOUNCE = register("block.diving_board.bounce");
    public static final SoundEvent BLOCK_FRIDGE_OPEN = register("block.fridge.open");
    public static final SoundEvent BLOCK_FRIDGE_CLOSE = register("block.fridge.close");

    public static void init() {}

    private static SoundEvent register(String name)
    {
        Identifier id = Reference.id(name);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
    }
}
