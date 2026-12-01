package nl.fenix.uselessxray;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;

/**
 * Of de x-ray aan staat en welke blokken zichtbaar blijven. Wordt gelezen vanaf de chunk-bouw-threads,
 * dus de velden zijn volatile en de set wordt alleen in zijn geheel vervangen.
 */
public final class XrayState
{
    private static volatile boolean active;
    /** Wat de speler heeft aangezet (wordt opgeslagen). */
    private static volatile Set<Block> blocks = Set.of();
    /** Wat getekend wordt: de aangezette blokken plus varianten met hetzelfde item (bv. wall torch bij torch). */
    private static volatile Set<Block> visible = Set.of();
    private static boolean savedChunkCulling = true;

    private XrayState()
    {
    }

    public static boolean isActive()
    {
        return active;
    }

    /** Blijft dit blok zichtbaar terwijl de x-ray aan staat? */
    public static boolean shows(BlockState state)
    {
        return visible.contains(state.getBlock());
    }

    public static boolean isSelected(Block block)
    {
        return blocks.contains(block);
    }

    public static Set<Block> selected()
    {
        return blocks;
    }

    /** Zet de lijst (ores worden er altijd uit gefilterd). Slaat niet op. */
    public static void setBlocks(Collection<Block> newBlocks)
    {
        Set<Block> result = new HashSet<>();

        for (Block block : newBlocks)
        {
            if (!OreFilter.isOre(block))
            {
                result.add(block);
            }
        }

        Set<Item> items = new HashSet<>();

        for (Block block : result)
        {
            if (block.asItem() != Items.AIR)
            {
                items.add(block.asItem());
            }
        }

        Set<Block> shown = new HashSet<>(result);

        for (Block block : Registries.BLOCK)
        {
            if (items.contains(block.asItem()) && !OreFilter.isOre(block))
            {
                shown.add(block);
            }
        }

        blocks = Set.copyOf(result);
        visible = Set.copyOf(shown);

        if (active)
        {
            reloadWorld();
        }
    }

    public static void setSelected(Block block, boolean selected)
    {
        Set<Block> copy = new HashSet<>(blocks);

        if (selected)
        {
            copy.add(block);
        }
        else
        {
            copy.remove(block);
        }

        setBlocks(copy);
        XrayConfig.save();
    }

    public static void setActive(boolean on)
    {
        if (on == active)
        {
            return;
        }

        MinecraftClient mc = MinecraftClient.getInstance();

        if (on)
        {
            // Tags zijn pas bekend in een wereld: filter ores nog een keer
            setBlocks(Set.copyOf(blocks));
            savedChunkCulling = mc.chunkCullingEnabled;
            mc.chunkCullingEnabled = false; // anders worden grotten achter "onzichtbare" steen weggelaten
        }
        else
        {
            mc.chunkCullingEnabled = savedChunkCulling;
        }

        active = on;
        reloadWorld();
    }

    /** Chunks opnieuw bouwen. Bij een lijstwijziging alleen nodig als de x-ray aan staat. */
    private static void reloadWorld()
    {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.worldRenderer != null && mc.world != null)
        {
            mc.worldRenderer.reload();
        }
    }
}
