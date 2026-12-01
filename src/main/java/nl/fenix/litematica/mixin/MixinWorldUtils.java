package nl.fenix.litematica.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;

import fi.dy.masa.litematica.materials.MaterialCache;
import fi.dy.masa.litematica.util.WorldUtils;
import nl.fenix.litematica.Substitutions;

/**
 * Easy Place (de actieve implementatie in Litematica 0.21.x) en "Placement Restriction" vragen hier welk item
 * bij het schematic-blok hoort. Dat item wordt vervangen, dus Litematica pakt zelf dirt uit je inventory en plaatst het.
 */
@Mixin(value = WorldUtils.class, remap = false)
public abstract class MixinWorldUtils
{
    @WrapOperation(
            method = { "doEasyPlaceAction", "placementRestrictionInEffect" },
            at = @At(value = "INVOKE", target = "Lfi/dy/masa/litematica/materials/MaterialCache;getRequiredBuildItemForState"))
    private static ItemStack fenixlitematica$substitute(MaterialCache cache, BlockState state, Operation<ItemStack> original)
    {
        return Substitutions.apply(state, original.call(cache, state));
    }
}
