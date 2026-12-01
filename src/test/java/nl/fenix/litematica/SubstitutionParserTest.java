package nl.fenix.litematica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class SubstitutionParserTest
{
    @Test
    void parsesArrowAndEqualsWithOptionalNamespace()
    {
        List<String> errors = new ArrayList<>();
        List<SubstitutionParser.Entry> entries = SubstitutionParser.parse(List.of(
                "minecraft:grass_block -> minecraft:dirt",
                "  Stone=cobblestone ",
                "mymod:fancy_stone -> mymod:fancy_cobble"), errors::add);

        assertEquals(List.of(
                new SubstitutionParser.Entry("minecraft:grass_block", "minecraft:dirt"),
                new SubstitutionParser.Entry("minecraft:stone", "minecraft:cobblestone"),
                new SubstitutionParser.Entry("mymod:fancy_stone", "mymod:fancy_cobble")), entries);
        assertTrue(errors.isEmpty());
    }

    @Test
    void skipsBlankCommentsAndSelfMappings()
    {
        List<String> errors = new ArrayList<>();
        List<SubstitutionParser.Entry> entries = SubstitutionParser.parse(List.of(
                "", "   ", "# gras -> dirt", "dirt -> minecraft:dirt"), errors::add);

        assertTrue(entries.isEmpty());
        assertTrue(errors.isEmpty());
    }

    @Test
    void reportsInvalidLines()
    {
        List<String> errors = new ArrayList<>();
        List<SubstitutionParser.Entry> entries = SubstitutionParser.parse(List.of(
                "grass_block dirt", "a -> b -> c", "grass block -> dirt", " -> dirt"), errors::add);

        assertTrue(entries.isEmpty());
        assertEquals(4, errors.size());
    }
}
