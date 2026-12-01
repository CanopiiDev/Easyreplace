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
 * Of UselessXray aan staat (en in welke modus) en welke blokken getoond worden. Wordt gelezen vanaf de chunk-bouw-threads,
 * dus de velden zijn volatile en de set wordt alleen in zijn geheel vervangen.
 */
public final class XrayState
{
    private static volatile boolean active;
    /** Wat de speler heeft aangezet (wordt opgeslagen). */
    private static volatile Set<Block> blocks = Set.of();
    /** Wat getekend wordt: de aangezette blokken plus varianten met hetzelfde item (bv. wall torch bij torch). */
    private static volatile Set<Block> visible = Set.of();
    private static volatile Mode mode = Mode.HIGHLIGHT;
    private static volatile int radius = 32;
    private static boolean savedChunkCulling = true;

    /** Radius-keuzes in het menu (blokken). */
    public static final int[] RADII = {16, 32, 48, 64};

    private XrayState()
    {
    }

    public static boolean isActive()
    {
        return active;
    }

    /** Klassieke x-ray actief (alleen dan grijpen de render-mixins in). */
    public static boolean isXray()
    {
        return active && mode == Mode.XRAY;
    }

    public static boolean isHighlight()
    {
        return active && mode == Mode.HIGHLIGHT;
    }

    public static Mode mode()
    {
        return mode;
    }

    public static int radius()
    {
        return radius;
    }

    public static void setRadius(int blocks)
    {
        radius = Math.max(8, Math.min(128, blocks));
        HighlightScanner.reset();
    }

    /** Wisselt de modus; staat hij aan, dan wordt hij in de nieuwe modus opnieuw aangezet. */
    public static void setMode(Mode newMode)
    {
        if (newMode == mode)
        {
            return;
        }

        boolean wasActive = active;
        setActive(false);
        mode = newMode;
        setActive(wasActive);
    }

    /** Blijft dit blok zichtbaar terwijl de x-ray aan staat? */
    public static boolean shows(BlockState state)
    {
        return visible.contains(state.getBlock());
    }

    /** De blokken die getoond worden (aangezet + varianten met hetzelfde item). */
    public static Set<Block> visibleBlocks()
    {
        return visible;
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
        HighlightScanner.reset();

        if (isXray())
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
        }

        if (mode == Mode.XRAY)
        {
            if (on)
            {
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
        else
        {
            active = on;
            HighlightScanner.reset();
        }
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
