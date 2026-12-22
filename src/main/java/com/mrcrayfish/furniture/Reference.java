package com.mrcrayfish.furniture;

import net.minecraft.resources.Identifier;

public class Reference
{
    public static final String MOD_ID = "cfm";

    public static Identifier id(String path)
    {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
