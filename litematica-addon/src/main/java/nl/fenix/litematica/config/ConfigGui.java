package nl.fenix.litematica.config;

import java.util.List;

import fi.dy.masa.malilib.gui.GuiConfigsBase;
import nl.fenix.litematica.Reference;

public class ConfigGui extends GuiConfigsBase
{
    public ConfigGui()
    {
        super(10, 50, Reference.MOD_ID, null, Reference.MOD_ID + ".gui.title.configs");
    }

    @Override
    protected int getConfigWidth()
    {
        return 260;
    }

    @Override
    public List<ConfigOptionWrapper> getConfigs()
    {
        return ConfigOptionWrapper.createFor(Configs.Generic.OPTIONS);
    }
}
