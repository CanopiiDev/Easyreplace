package nl.fenix.uselessxray.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.Direction;

import nl.fenix.uselessxray.XrayState;

/** Zichtbare blokken tekenen hun zijkanten ook tegen (onzichtbare) steen aan; tegen hetzelfde blok blijft vanilla. */
@Mixin(Block.class)
public abstract class MixinBlock
{
    @Inject(method = "shouldDrawSide", at = @At("HEAD"), cancellable = true)
    private static void uselessxray$shouldDrawSide(BlockState state, BlockState otherState, Direction side,
                                                   CallbackInfoReturnable<Boolean> cir)
    {
        if (XrayState.isActive() && XrayState.shows(state) && otherState.getBlock() != state.getBlock())
        {
            cir.setReturnValue(true);
        }
    }
}
