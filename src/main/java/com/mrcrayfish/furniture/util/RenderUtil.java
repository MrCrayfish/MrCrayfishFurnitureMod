package com.mrcrayfish.furniture.util;

/**
 * Author: MrCrayfish
 */
public class RenderUtil
{

    public static boolean isMouseInArea(int mouseX, int mouseY, int x, int y, int width, int height)
    {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }
}
