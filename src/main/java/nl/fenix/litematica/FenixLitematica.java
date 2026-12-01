package nl.fenix.litematica;

import fi.dy.masa.malilib.event.InitializationHandler;
import net.fabricmc.api.ModInitializer;

public class FenixLitematica implements ModInitializer
{
    @Override
    public void onInitialize()
    {
        // Zelfde patroon als Litematica: alles wordt via MaLiLib geregistreerd zodra de client klaar is.
        InitializationHandler.getInstance().registerInitializationHandler(new InitHandler());
    }
}
