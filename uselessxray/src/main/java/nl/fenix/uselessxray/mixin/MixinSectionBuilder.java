package nl.fenix.uselessxray.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.chunk.SectionBuilder;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.fluid.FluidState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.BlockRenderView;

import nl.fenix.uselessxray.XrayState;

/** Bij het bouwen van een chunk: met de x-ray aan worden alleen de gekozen blokken (en vloeistoffen) getekend. */
@Mixin(SectionBuilder.class)
public abstract class MixinSectionBuilder
{
    @WrapWithCondition(method = "build", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/render/block/BlockRenderManager;renderBlock(Lnet/minecraft/block/BlockState;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/world/BlockRenderView;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;ZLnet/minecraft/util/math/random/Random;)V"))
    private boolean uselessxray$renderBlock(BlockRenderManager manager, BlockState state, BlockPos pos, BlockRenderView world,
                                            MatrixStack matrices, VertexConsumer consumer, boolean cull, Random random)
    {
        return !XrayState.isActive() || XrayState.shows(state);
    }

    @WrapWithCondition(method = "build", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/render/block/BlockRenderManager;renderFluid(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/world/BlockRenderView;Lnet/minecraft/client/render/VertexConsumer;Lnet/minecraft/block/BlockState;Lnet/minecraft/fluid/FluidState;)V"))
    private boolean uselessxray$renderFluid(BlockRenderManager manager, BlockPos pos, BlockRenderView world, VertexConsumer consumer,
                                            BlockState blockState, FluidState fluidState)
    {
        return !XrayState.isActive() || XrayState.shows(fluidState.getBlockState());
    }

    @WrapWithCondition(method = "build", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/render/chunk/SectionBuilder;addBlockEntity(Lnet/minecraft/client/render/chunk/SectionBuilder$RenderData;Lnet/minecraft/block/entity/BlockEntity;)V"))
    private boolean uselessxray$addBlockEntity(SectionBuilder builder, SectionBuilder.RenderData data, BlockEntity blockEntity)
    {
        return !XrayState.isActive() || XrayState.shows(blockEntity.getCachedState());
    }
}
