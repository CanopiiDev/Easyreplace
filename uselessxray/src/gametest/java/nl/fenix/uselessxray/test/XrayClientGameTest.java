package nl.fenix.uselessxray.test;

import java.util.List;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.block.Blocks;

import nl.fenix.uselessxray.HighlightScanner;
import nl.fenix.uselessxray.Mode;
import nl.fenix.uselessxray.XrayState;
import nl.fenix.uselessxray.gui.XrayScreen;

/** Maakt een testwereld, verstopt dirt (en een diamond ore) in steen en maakt screenshots met en zonder x-ray. */
public class XrayClientGameTest implements FabricClientGameTest
{
    @Override
    public void runTest(ClientGameTestContext context)
    {
        try (TestSingleplayerContext singleplayer = context.worldBuilder().create())
        {
            singleplayer.getClientWorld().waitForChunksRender();

            // Steenblok voor de speler met een klei-kern en een diamond ore erin
            singleplayer.getServer().runCommand("execute as @p at @p run fill ~4 ~-2 ~-4 ~12 ~6 ~4 minecraft:stone");
            singleplayer.getServer().runCommand("execute as @p at @p run fill ~7 ~0 ~-1 ~9 ~2 ~1 minecraft:clay");
            singleplayer.getServer().runCommand("execute as @p at @p run setblock ~8 ~3 ~-2 minecraft:diamond_ore");
            singleplayer.getServer().runCommand("execute as @p at @p run tp @p ~ ~ ~ -90 10");
            singleplayer.getServer().runCommand("time set noon");
            context.waitTicks(20);
            singleplayer.getClientWorld().waitForChunksRender();
            context.takeScreenshot("uselessxray-1-uit");

            context.runOnClient(client -> {
                XrayState.setBlocks(List.of(Blocks.DIRT, Blocks.DIAMOND_ORE));
                check(XrayState.isSelected(Blocks.DIRT), "dirt moet aan kunnen");
                check(!XrayState.isSelected(Blocks.DIAMOND_ORE), "diamond ore mag niet aan kunnen");
                check(!XrayState.shows(Blocks.DIAMOND_ORE.getDefaultState()), "diamond ore mag niet getekend worden");
                XrayState.setBlocks(List.of(Blocks.DIRT, Blocks.TORCH));
                check(XrayState.shows(Blocks.WALL_TORCH.getDefaultState()), "wall torch hoort bij torch");

                XrayState.setBlocks(List.of(Blocks.CLAY));
                XrayState.setMode(Mode.HIGHLIGHT);
                XrayState.setActive(true);
            });
            context.waitTicks(40);
            int found = context.computeOnClient(client -> HighlightScanner.blockCount());
            check(found > 0, "highlight vond geen klei");
            context.takeScreenshot("uselessxray-2-highlight");

            context.runOnClient(client -> XrayState.setMode(Mode.XRAY));
            context.waitTicks(5);
            singleplayer.getClientWorld().waitForChunksRender();
            context.takeScreenshot("uselessxray-3-xray");

            context.setScreen(() -> new XrayScreen(null));
            context.waitTicks(5);
            context.takeScreenshot("uselessxray-4-menu");
            context.setScreen(() -> null);

            context.runOnClient(client -> {
                XrayState.setActive(false);
                XrayState.setMode(Mode.HIGHLIGHT);
            });
            context.waitTicks(5);
            singleplayer.getClientWorld().waitForChunksRender();
            context.takeScreenshot("uselessxray-5-weer-uit");
        }
    }

    private static void check(boolean condition, String message)
    {
        if (!condition)
        {
            throw new AssertionError(message);
        }
    }
}
