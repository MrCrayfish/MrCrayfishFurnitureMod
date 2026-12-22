package com.mrcrayfish.furniture;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * The settings of the mod, read once from <code>config/cfm.properties</code>.
 */
public record FurnitureConfig(int maxMailQueue, int pullMailInterval, boolean drawCollisionShapes)
{
    private static FurnitureConfig instance = new FurnitureConfig(20, 20, false);

    public static FurnitureConfig get()
    {
        return instance;
    }

    static void load()
    {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("cfm.properties");
        try
        {
            if(Files.exists(file))
            {
                Properties values = new Properties();
                try(Reader reader = Files.newBufferedReader(file))
                {
                    values.load(reader);
                }
                instance = read(values);
            }
            else
            {
                Files.createDirectories(file.getParent());
                try(Writer writer = Files.newBufferedWriter(file))
                {
                    writer.write(instance.describe());
                }
            }
        }
        catch(IOException e)
        {
            FurnitureMod.LOGGER.error("Could not read {}, using the default settings", file, e);
        }
    }

    private static FurnitureConfig read(Properties values)
    {
        return new FurnitureConfig(
                positive(values, "maxMailQueue", instance.maxMailQueue),
                positive(values, "pullMailInterval", instance.pullMailInterval),
                Boolean.parseBoolean(values.getProperty("drawCollisionShapes", "false").trim()));
    }

    private static int positive(Properties values, String key, int fallback)
    {
        try
        {
            return Math.max(1, Integer.parseInt(values.getProperty(key, "").trim()));
        }
        catch(NumberFormatException e)
        {
            FurnitureMod.LOGGER.warn("Setting {} is not a number, using {}", key, fallback);
            return fallback;
        }
    }

    private String describe()
    {
        return """
                # The maximum amount of mail that can be in a player's mail queue.
                maxMailQueue=%d
                # The interval in ticks for mail boxes to pull mail from the player's queue.
                pullMailInterval=%d
                # Client only. Draws the collision shape rather than the selection shape when hovering blocks.
                drawCollisionShapes=%b
                """.formatted(this.maxMailQueue, this.pullMailInterval, this.drawCollisionShapes);
    }
}
