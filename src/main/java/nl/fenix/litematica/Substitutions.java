package nl.fenix.litematica;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import nl.fenix.litematica.config.Configs;

/**
 * Bepaalt welk item Easy Place moet gebruiken. Litematica vraagt via
 * {@code MaterialCache#getRequiredBuildItemForState} welk item bij een schematic-blok hoort;
 * de mixins sturen dat antwoord hierlangs.
 */
public final class Substitutions
{
    private static List<String> parsedLines;
    private static Map<Block, Item> map = Map.of();

    private Substitutions()
    {
    }

    /** Wordt aangeroepen na het (her)laden van de config; de lijst wordt bij het volgende gebruik opnieuw gelezen. */
    public static void invalidate()
    {
        parsedLines = null;
    }

    /**
     * @param schematicState het blok in het schematic
     * @param required       het item dat Litematica zelf zou gebruiken
     * @return het vervangende item, of {@code required} als er niets te vervangen valt
     */
    public static ItemStack apply(BlockState schematicState, ItemStack required)
    {
        if (!Configs.Generic.ENABLED.getBooleanValue() || required.isEmpty())
        {
            return required;
        }

        Item replacement = current().get(schematicState.getBlock());

        if (replacement == null || replacement == required.getItem())
        {
            return required;
        }

        // Heb je het originele blok (bv. gras met silk touch) al in je hand, dan wordt dat gewoon gebruikt.
        if (isHolding(MinecraftClient.getInstance().player, required.getItem()))
        {
            return required;
        }

        return new ItemStack(replacement);
    }

    private static boolean isHolding(@Nullable PlayerEntity player, Item item)
    {
        return player != null && (player.getMainHandStack().isOf(item) || player.getOffHandStack().isOf(item));
    }

    private static Map<Block, Item> current()
    {
        List<String> lines = Configs.Generic.SUBSTITUTIONS.getStrings();

        if (!lines.equals(parsedLines))
        {
            rebuild(lines);
        }

        return map;
    }

    private static void rebuild(List<String> lines)
    {
        Map<Block, Item> result = new HashMap<>();

        for (SubstitutionParser.Entry entry : SubstitutionParser.parse(lines, Reference.LOGGER::warn))
        {
            Identifier blockId = Identifier.tryParse(entry.source());
            Identifier itemId = Identifier.tryParse(entry.replacement());

            if (blockId == null || !Registries.BLOCK.containsId(blockId))
            {
                Reference.LOGGER.warn("Onbekend blok '{}' in de vervangingslijst", entry.source());
                continue;
            }

            if (itemId == null || !Registries.ITEM.containsId(itemId) || Registries.ITEM.get(itemId) == Items.AIR)
            {
                Reference.LOGGER.warn("Onbekend item '{}' in de vervangingslijst", entry.replacement());
                continue;
            }

            result.put(Registries.BLOCK.get(blockId), Registries.ITEM.get(itemId));
        }

        map = Map.copyOf(result);
        parsedLines = List.copyOf(lines);
    }
}
