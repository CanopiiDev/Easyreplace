package nl.fenix.litematica.config;

import fi.dy.masa.malilib.hotkeys.IHotkey;
import fi.dy.masa.malilib.hotkeys.IKeybindManager;
import fi.dy.masa.malilib.hotkeys.IKeybindProvider;
import nl.fenix.litematica.Reference;

public class KeybindProvider implements IKeybindProvider
{
    public static final KeybindProvider INSTANCE = new KeybindProvider();

    private KeybindProvider()
    {
    }

    @Override
    public void addKeysToMap(IKeybindManager manager)
    {
        for (IHotkey hotkey : Configs.Generic.HOTKEYS)
        {
            manager.addKeybindToMap(hotkey.getKeybind());
        }
    }

    @Override
    public void addHotkeys(IKeybindManager manager)
    {
        manager.addHotkeysForCategory(Reference.MOD_NAME, Reference.MOD_ID + ".hotkeys.category.generic", Configs.Generic.HOTKEYS);
    }
}
