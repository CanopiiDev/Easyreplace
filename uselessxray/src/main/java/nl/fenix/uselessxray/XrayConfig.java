package nl.fenix.uselessxray;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.Block;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

/** {@code config/uselessxray.json}: welke blokken getoond worden, de modus (highlight/xray) en het bereik. */
public final class XrayConfig
{
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final List<String> DEFAULT_BLOCKS = List.of(
            "minecraft:dirt", "minecraft:gravel", "minecraft:sand", "minecraft:clay");

    private static boolean loadFailed;

    private XrayConfig()
    {
    }

    private static final class Data
    {
        List<String> blocks = new ArrayList<>(DEFAULT_BLOCKS);
        String mode = Mode.HIGHLIGHT.name();
        int radius = 32;
    }

    private static Path file()
    {
        return FabricLoader.getInstance().getConfigDir().resolve("uselessxray.json");
    }

    public static void load()
    {
        Data data = new Data();
        Path file = file();

        if (Files.exists(file))
        {
            try (Reader reader = Files.newBufferedReader(file))
            {
                Data read = GSON.fromJson(reader, Data.class);

                if (read != null && read.blocks != null)
                {
                    data = read;
                }
            }
            catch (IOException | JsonParseException e)
            {
                // Kapot bestand niet overschrijven: dan blijft wat de speler had staan
                loadFailed = true;
                UselessXray.LOGGER.error("Kon {} niet lezen, standaardlijst wordt gebruikt", file, e);
            }
        }

        List<Block> blocks = new ArrayList<>();

        for (String id : data.blocks)
        {
            Identifier identifier = Identifier.tryParse(id);

            if (identifier != null && Registries.BLOCK.containsId(identifier))
            {
                blocks.add(Registries.BLOCK.get(identifier));
            }
            else
            {
                UselessXray.LOGGER.warn("Onbekend blok '{}' in uselessxray.json", id);
            }
        }

        XrayState.setBlocks(blocks);
        XrayState.setRadius(data.radius);

        try
        {
            XrayState.setMode(Mode.valueOf(String.valueOf(data.mode).toUpperCase(java.util.Locale.ROOT)));
        }
        catch (IllegalArgumentException e)
        {
            UselessXray.LOGGER.warn("Onbekende modus '{}' in uselessxray.json, highlight wordt gebruikt", data.mode);
        }
    }

    public static void save()
    {
        if (loadFailed)
        {
            return;
        }

        Data data = new Data();
        data.blocks = XrayState.selected().stream()
                .map(block -> Registries.BLOCK.getId(block).toString())
                .sorted()
                .toList();
        data.mode = XrayState.mode().name().toLowerCase(java.util.Locale.ROOT);
        data.radius = XrayState.radius();

        try
        {
            Files.createDirectories(file().getParent());

            try (Writer writer = Files.newBufferedWriter(file()))
            {
                GSON.toJson(data, writer);
            }
        }
        catch (IOException e)
        {
            UselessXray.LOGGER.error("Kon uselessxray.json niet opslaan", e);
        }
    }
}
