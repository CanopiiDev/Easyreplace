package nl.fenix.uselessxray;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.block.Block;
import net.minecraft.block.MapColor;

/** Kleur per blok: de kaartkleur van het blok (dirt bruin, zand geel, klei grijsblauw ...), iets feller gemaakt. */
public final class HighlightColors
{
    private static final Map<Block, Integer> CACHE = new ConcurrentHashMap<>();

    private HighlightColors()
    {
    }

    public static int colorOf(Block block)
    {
        return CACHE.computeIfAbsent(block, b -> {
            MapColor mapColor = b.getDefaultMapColor();
            int rgb = mapColor == null || mapColor == MapColor.CLEAR ? 0xFFFFFF : mapColor.color;
            return brighten(rgb);
        });
    }

    /** Donkere kleuren een stuk lichter, zodat ze in een donkere grot nog opvallen. */
    static int brighten(int rgb)
    {
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        r = r + (255 - r) / 3;
        g = g + (255 - g) / 3;
        b = b + (255 - b) / 3;
        return (r << 16) | (g << 8) | b;
    }
}
