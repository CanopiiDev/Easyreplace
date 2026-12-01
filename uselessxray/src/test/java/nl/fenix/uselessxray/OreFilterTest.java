package nl.fenix.uselessxray;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class OreFilterTest
{
    @Test
    void recognisesVanillaAndModdedOres()
    {
        for (String id : new String[] {
                "minecraft:iron_ore", "minecraft:deepslate_diamond_ore", "minecraft:nether_gold_ore",
                "minecraft:nether_quartz_ore", "minecraft:ancient_debris", "create:zinc_ore", "mymod:ore_tin", "mymod:tin_ore_nether" })
        {
            assertTrue(OreFilter.isOreId(id), id);
        }
    }

    @Test
    void ordinaryResourcesAreNotOres()
    {
        for (String id : new String[] {
                "minecraft:dirt", "minecraft:gravel", "minecraft:clay", "minecraft:heavy_core", "minecraft:raw_iron_block",
                "minecraft:stone", "minecraft:coal_block", "minecraft:sand" })
        {
            assertFalse(OreFilter.isOreId(id), id);
        }
    }
}
