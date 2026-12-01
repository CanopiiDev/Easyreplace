package nl.fenix.uselessxray.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.MinecraftClient;

import nl.fenix.uselessxray.XrayState;

/** Geen ambient occlusion met de x-ray aan (anders worden hoeken donker door de onzichtbare blokken ernaast). */
@Mixin(MinecraftClient.class)
public abstract class MixinMinecraftClient
{
    @Inject(method = "isAmbientOcclusionEnabled", at = @At("HEAD"), cancellable = true)
    private static void uselessxray$noAo(CallbackInfoReturnable<Boolean> cir)
    {
        if (XrayState.isActive())
        {
            cir.setReturnValue(false);
        }
    }
}
