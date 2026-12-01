package nl.fenix.litematica.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;

import fi.dy.masa.litematica.materials.MaterialCache;
import fi.dy.masa.litematica.util.EasyPlaceUtils;
import nl.fenix.litematica.Substitutions;

/**
 * De nieuwe Easy Place-code van Litematica (nu nog uitgeschakeld in 0.21.x). Optioneel (require = 0), zodat de
 * addon blijft werken als Litematica die code ooit aanzet of weghaalt.
 */
@Mixin(value = EasyPlaceUtils.class, remap = false)
public abstract class MixinEasyPlaceUtils
{
    @WrapOperation(
            method = { "handleEasyPlace", "placementRestrictionInEffect" },
            at = @At(value = "INVOKE", target = "Lfi/dy/masa/litematica/materials/MaterialCache;getRequiredBuildItemForState"),
            require = 0)
    private static ItemStack fenixlitematica$substitute(MaterialCache cache, BlockState state, Operation<ItemStack> original)
    {
        return Substitutions.apply(state, original.call(cache, state));
    }
}
