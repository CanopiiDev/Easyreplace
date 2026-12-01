package nl.fenix.uselessxray.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.block.BlockState;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockRenderView;

import nl.fenix.uselessxray.XrayState;

/** Volle helderheid met de x-ray aan, anders zijn blokken diep onder de grond zwart. */
@Mixin(WorldRenderer.class)
public abstract class MixinWorldRenderer
{
    @Inject(method = "getLightmapCoordinates(Lnet/minecraft/world/BlockRenderView;Lnet/minecraft/block/BlockState;Lnet/minecraft/util/math/BlockPos;)I",
            at = @At("HEAD"), cancellable = true)
    private static void uselessxray$fullBright(BlockRenderView world, BlockState state, BlockPos pos, CallbackInfoReturnable<Integer> cir)
    {
        if (XrayState.isActive())
        {
            cir.setReturnValue(LightmapTextureManager.MAX_LIGHT_COORDINATE);
        }
    }
}
