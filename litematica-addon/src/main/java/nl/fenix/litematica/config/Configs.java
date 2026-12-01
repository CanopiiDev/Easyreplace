package nl.fenix.litematica.config;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import com.google.common.collect.ImmutableList;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import fi.dy.masa.malilib.config.ConfigUtils;
import fi.dy.masa.malilib.config.IConfigBase;
import fi.dy.masa.malilib.config.IConfigHandler;
import fi.dy.masa.malilib.config.options.ConfigBooleanHotkeyed;
import fi.dy.masa.malilib.config.options.ConfigHotkey;
import fi.dy.masa.malilib.config.options.ConfigStringList;
import fi.dy.masa.malilib.hotkeys.IHotkey;
import fi.dy.masa.malilib.util.FileUtils;
import fi.dy.masa.malilib.util.JsonUtils;
import nl.fenix.litematica.Reference;
import nl.fenix.litematica.Substitutions;

public class Configs implements IConfigHandler
{
    private static final String CONFIG_FILE_NAME = Reference.MOD_ID + ".json";
    private static final String GENERIC_KEY = Reference.MOD_ID + ".config.generic";

    public static class Generic
    {
        /** Aan/uit voor alle vervangingen, met sneltoets (standaard M + X). */
        public static final ConfigBooleanHotkeyed ENABLED = new ConfigBooleanHotkeyed("easyPlaceSubstitutions", true, "M,X").apply(GENERIC_KEY);

        /** "schematic-blok -> item dat je plaatst", bv. "minecraft:grass_block -> minecraft:dirt". */
        public static final ConfigStringList SUBSTITUTIONS = new ConfigStringList("substitutionList", ImmutableList.of(
                "minecraft:grass_block -> minecraft:dirt",
                "minecraft:stone -> minecraft:cobblestone",
                "minecraft:podzol -> minecraft:dirt",
                "minecraft:mycelium -> minecraft:dirt",
                "minecraft:deepslate -> minecraft:cobbled_deepslate"
        )).apply(GENERIC_KEY);

        public static final ConfigHotkey OPEN_CONFIG_GUI = new ConfigHotkey("openConfigGui", "M,Z").apply(GENERIC_KEY);

        public static final List<IConfigBase> OPTIONS = ImmutableList.of(ENABLED, SUBSTITUTIONS, OPEN_CONFIG_GUI);
        public static final List<IHotkey> HOTKEYS = ImmutableList.of(ENABLED, OPEN_CONFIG_GUI);
    }

    public static void loadFromFile()
    {
        Path configFile = FileUtils.getConfigDirectoryAsPath().resolve(CONFIG_FILE_NAME);

        if (Files.exists(configFile) && Files.isReadable(configFile))
        {
            JsonElement element = JsonUtils.parseJsonFileAsPath(configFile);

            if (element != null && element.isJsonObject())
            {
                ConfigUtils.readConfigBase(element.getAsJsonObject(), "Generic", Generic.OPTIONS);
            }
            else
            {
                Reference.LOGGER.error("Kon '{}' niet lezen, standaardinstellingen worden gebruikt.", configFile.toAbsolutePath());
            }
        }

        Substitutions.invalidate();
    }

    public static void saveToFile()
    {
        Path dir = FileUtils.getConfigDirectoryAsPath();

        if (!Files.exists(dir))
        {
            FileUtils.createDirectoriesIfMissing(dir);
        }

        if (Files.isDirectory(dir))
        {
            JsonObject root = new JsonObject();
            ConfigUtils.writeConfigBase(root, "Generic", Generic.OPTIONS);
            JsonUtils.writeJsonToFileAsPath(root, dir.resolve(CONFIG_FILE_NAME));
        }
        else
        {
            Reference.LOGGER.error("Configmap '{}' bestaat niet.", dir.toAbsolutePath());
        }
    }

    @Override
    public void load()
    {
        loadFromFile();
    }

    @Override
    public void save()
    {
        saveToFile();
    }
}
