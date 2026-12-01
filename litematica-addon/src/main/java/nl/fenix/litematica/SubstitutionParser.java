package nl.fenix.litematica;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.regex.Pattern;

/**
 * Leest de regels uit de vervangingslijst, zonder Minecraft-klassen (zodat het los te testen is).
 * Vorm: {@code schematic-blok -> item}, bv. {@code minecraft:grass_block -> minecraft:dirt}.
 * Ook {@code =} als scheiding en ids zonder {@code minecraft:} worden geaccepteerd. Lege regels en
 * regels die met {@code #} beginnen worden overgeslagen.
 */
public final class SubstitutionParser
{
    private static final Pattern ID = Pattern.compile("[a-z0-9_.-]+:[a-z0-9_./-]+");

    public record Entry(String source, String replacement)
    {
    }

    private SubstitutionParser()
    {
    }

    public static List<Entry> parse(List<String> lines, Consumer<String> errors)
    {
        List<Entry> result = new ArrayList<>();

        for (String raw : lines)
        {
            String line = raw == null ? "" : raw.trim();

            if (line.isEmpty() || line.startsWith("#"))
            {
                continue;
            }

            String[] parts;

            if (line.contains("->"))
            {
                parts = line.split("->", -1);
            }
            else if (line.contains("="))
            {
                parts = line.split("=", -1);
            }
            else
            {
                errors.accept("Geen '->' gevonden in regel: " + line);
                continue;
            }

            if (parts.length != 2)
            {
                errors.accept("Gebruik precies één '->' per regel: " + line);
                continue;
            }

            String source = normalize(parts[0]);
            String replacement = normalize(parts[1]);

            if (!ID.matcher(source).matches() || !ID.matcher(replacement).matches())
            {
                errors.accept("Ongeldig blok- of item-id in regel: " + line);
                continue;
            }

            if (source.equals(replacement))
            {
                continue;
            }

            result.add(new Entry(source, replacement));
        }

        return result;
    }

    static String normalize(String id)
    {
        String s = id.trim().toLowerCase(Locale.ROOT);
        return s.isEmpty() || s.contains(":") ? s : "minecraft:" + s;
    }
}
