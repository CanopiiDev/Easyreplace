package nl.fenix.uselessxray;

import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.TagKey;

import java.util.List;
import java.util.Locale;

/**
 * Ores (en ancient debris) kunnen nooit zichtbaar gemaakt worden: daarom heet de mod "Useless" Xray.
 * Herkend op naam (ook voor modded ores) en op tags (vanilla + {@code c:ores}).
 */
public final class OreFilter
{
    private static final List<TagKey<Block>> ORE_TAGS = List.of(
            ConventionalBlockTags.ORES,
            BlockTags.COAL_ORES, BlockTags.IRON_ORES, BlockTags.COPPER_ORES, BlockTags.GOLD_ORES,
            BlockTags.REDSTONE_ORES, BlockTags.LAPIS_ORES, BlockTags.DIAMOND_ORES, BlockTags.EMERALD_ORES);

    private OreFilter()
    {
    }

    /** Naamregel zonder Minecraft-klassen, bv. {@code minecraft:deepslate_iron_ore}. */
    public static boolean isOreId(String id)
    {
        String path = id.toLowerCase(Locale.ROOT);
        int colon = path.indexOf(':');

        if (colon >= 0)
        {
            path = path.substring(colon + 1);
        }

        return path.endsWith("_ore") || path.contains("_ore_") || path.startsWith("ore_")
                || path.equals("ore") || path.equals("ancient_debris");
    }

    public static boolean isOre(Block block)
    {
        if (isOreId(Registries.BLOCK.getId(block).toString()))
        {
            return true;
        }

        BlockState state = block.getDefaultState();

        for (TagKey<Block> tag : ORE_TAGS)
        {
            if (state.isIn(tag))
            {
                return true;
            }
        }

        return false;
    }
}
