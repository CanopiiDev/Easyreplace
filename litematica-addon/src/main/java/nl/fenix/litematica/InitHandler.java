package nl.fenix.litematica;

import fi.dy.masa.malilib.config.ConfigManager;
import fi.dy.masa.malilib.event.InputEventHandler;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.hotkeys.KeyCallbackToggleBooleanConfigWithMessage;
import fi.dy.masa.malilib.interfaces.IInitializationHandler;
import fi.dy.masa.malilib.registry.Registry;
import fi.dy.masa.malilib.util.data.ModInfo;
import nl.fenix.litematica.config.ConfigGui;
import nl.fenix.litematica.config.Configs;
import nl.fenix.litematica.config.KeybindProvider;

public class InitHandler implements IInitializationHandler
{
    @Override
    public void registerModHandlers()
    {
        ConfigManager.getInstance().registerConfigHandler(Reference.MOD_ID, new Configs());
        InputEventHandler.getKeybindManager().registerKeybindProvider(KeybindProvider.INSTANCE);

        // Sneltoets voor aan/uit (met melding in beeld) en voor het instellingenmenu
        Configs.Generic.ENABLED.getKeybind().setCallback(new KeyCallbackToggleBooleanConfigWithMessage(Configs.Generic.ENABLED));
        Configs.Generic.OPEN_CONFIG_GUI.getKeybind().setCallback((action, key) -> {
            GuiBase.openGui(new ConfigGui());
            return true;
        });

        // Zichtbaar in de MaLiLib-configlijst (dropdown linksboven in het Litematica-menu) en via Mod Menu
        Registry.CONFIG_SCREEN.registerConfigScreenFactory(new ModInfo(Reference.MOD_ID, Reference.MOD_NAME, ConfigGui::new));
    }
}
