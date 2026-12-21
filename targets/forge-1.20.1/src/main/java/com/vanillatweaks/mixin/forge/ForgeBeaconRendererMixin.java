package com.vanillatweaks.mixin.forge;

import com.vanillatweaks.config.ServerConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import com.vanillatweaks.beacon.DirectionalBeaconClientCache;
import com.vanillatweaks.beacon.DirectionalBeaconPath;
import com.vanillatweaks.beacon.DirectionalBeaconSegment;
import com.mojang.math.Axis;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.HashSet;
import java.util.Set;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BeaconRenderer.class)
abstract class ForgeBeaconRendererMixin {
    @Unique private int vanillatweaks$hiddenFrom = Integer.MAX_VALUE;

    @Inject(method = "render(Lnet/minecraft/world/level/block/entity/BeaconBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V", at = @At("HEAD"))
    private void vanillatweaks$findTintedGlass(BeaconBlockEntity beacon, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay, CallbackInfo ci) {
        vanillatweaks$hiddenFrom = Integer.MAX_VALUE;
        if (!ServerConfig.BEACON_TINTED_GLASS.get()) return;
        Level level = beacon.getLevel();
        BlockPos origin = beacon.getBlockPos();
        BlockPos.MutableBlockPos cursor = origin.mutable().move(0, 1, 0);
        while (cursor.getY() < level.getMaxBuildHeight()) {
            if (level.getBlockState(cursor).is(Blocks.TINTED_GLASS)) {
                vanillatweaks$hiddenFrom = cursor.getY() - origin.getY();
                return;
            }
            cursor.move(0, 1, 0);
        }
    }

    @Inject(method = "render(Lnet/minecraft/world/level/block/entity/BeaconBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V", at = @At("HEAD"), cancellable = true)
    private void vanillatweaks$renderDirectional(BeaconBlockEntity beacon, float partialTick, PoseStack pose,
                                                  MultiBufferSource buffers, int light, int overlay, CallbackInfo ci) {
        if (!ServerConfig.DIRECTIONAL_BEACON.get()) return;
        DirectionalBeaconPath path = DirectionalBeaconClientCache.get(beacon.getBlockPos());
        if (path == null) return;
        long time = beacon.getLevel().getGameTime();
        Set<BlockPos> redirectCenters = new HashSet<>();
        for (DirectionalBeaconSegment candidate : path.segments())
            if (candidate.redirector() != null) redirectCenters.add(candidate.redirector());
        for (int segmentIndex = 0; segmentIndex < path.segments().size(); segmentIndex++) {
            DirectionalBeaconSegment segment = path.segments().get(segmentIndex);
            if (!segment.visible() || segment.length() <= 0) continue;
            BlockPos delta = segment.start().subtract(beacon.getBlockPos());
            boolean startsAtRedirect = redirectCenters.contains(segment.start());
            boolean endsAtRedirect = segment.redirector() != null;
            boolean entersHiddenGlass = segmentIndex + 1 < path.segments().size()
                    && !path.segments().get(segmentIndex + 1).visible();
            // Block scanning is center-to-center. Stop at the near face of Tinted Glass,
            // rather than drawing the final half block inside it.
            float visualLength = segment.length()
                    + (endsAtRedirect && !startsAtRedirect ? .5F : 0F)
                    - (entersHiddenGlass ? .5F : 0F);
            pose.pushPose();
            // A redirected segment pivots at the cluster block's geometric center.
            pose.translate(delta.getX() + .5, delta.getY() + (startsAtRedirect ? .5 : 0), delta.getZ() + .5);
            switch (segment.direction()) {
                case DOWN -> pose.mulPose(Axis.XP.rotationDegrees(180));
                case NORTH -> pose.mulPose(Axis.XP.rotationDegrees(-90));
                case SOUTH -> pose.mulPose(Axis.XP.rotationDegrees(90));
                case EAST -> pose.mulPose(Axis.ZP.rotationDegrees(-90));
                case WEST -> pose.mulPose(Axis.ZP.rotationDegrees(90));
                default -> { }
            }
            pose.scale(1F, visualLength / segment.length(), 1F);
            pose.translate(-.5, 0, -.5);
            BeaconRenderer.renderBeaconBeam(pose, buffers, BeaconRenderer.BEAM_LOCATION, partialTick, 1F, time,
                    0, segment.length(), new float[]{(segment.color()>>16&255)/255f,(segment.color()>>8&255)/255f,(segment.color()&255)/255f}, .2F, .25F);
            pose.popPose();
        }
        ci.cancel();
    }

    @Redirect(method = "render(Lnet/minecraft/world/level/block/entity/BeaconBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/blockentity/BeaconRenderer;renderBeaconBeam(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;FJII[F)V"))
    private void vanillatweaks$truncateBeam(PoseStack pose, MultiBufferSource buffers, float partialTick,
                                            long time, int yOffset, int height, float[] colors) {
        int visibleHeight = yOffset >= vanillatweaks$hiddenFrom
                ? 0 : Math.min(height, vanillatweaks$hiddenFrom - yOffset);
        if (visibleHeight > 0) {
            BeaconRenderer.renderBeaconBeam(pose, buffers, BeaconRenderer.BEAM_LOCATION,
                    partialTick, 1F, time, yOffset, visibleHeight, colors, .2F, .25F);
        }
    }
}
