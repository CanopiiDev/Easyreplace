package nl.fenix.uselessxray;

import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import nl.fenix.uselessxray.gui.XrayScreen;

public class UselessXray implements ClientModInitializer
{
    public static final String MOD_ID = "uselessxray";
    public static final Logger LOGGER = LoggerFactory.getLogger("UselessXray");
    private static final String CATEGORY = "key.categories.uselessxray";

    private static KeyBinding toggleKey;
    private static KeyBinding menuKey;

    @Override
    public void onInitializeClient()
    {
        toggleKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.uselessxray.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, CATEGORY));
        menuKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.uselessxray.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_H, CATEGORY));

        // Pas laden als alle mods hun blokken geregistreerd hebben
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> XrayConfig.load());
        ClientTickEvents.END_CLIENT_TICK.register(UselessXray::onTick);
        ClientTickEvents.END_CLIENT_TICK.register(HighlightScanner::tick);
        WorldRenderEvents.LAST.register(HighlightRenderer::render);
    }

    private static void onTick(MinecraftClient client)
    {
        while (toggleKey.wasPressed())
        {
            toggle(client);
        }

        while (menuKey.wasPressed())
        {
            client.setScreen(new XrayScreen(client.currentScreen));
        }
    }

    public static String modeKey(Mode mode)
    {
        return mode == Mode.HIGHLIGHT ? "uselessxray.mode.highlight" : "uselessxray.mode.xray";
    }

    public static void toggle(MinecraftClient client)
    {
        XrayState.setActive(!XrayState.isActive());

        if (client.player != null)
        {
            Text state = XrayState.isActive()
                    ? Text.translatable("uselessxray.message.on",
                            Text.translatable(modeKey(XrayState.mode())), XrayState.selected().size()).formatted(Formatting.GREEN)
                    : Text.translatable("uselessxray.message.off").formatted(Formatting.RED);
            client.player.sendMessage(state, true);
        }
    }
}
