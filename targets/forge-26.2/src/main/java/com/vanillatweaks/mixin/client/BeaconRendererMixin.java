package com.vanillatweaks.mixin.client;

import com.vanillatweaks.beacon.DirectionalBeaconClientCache;
import com.vanillatweaks.beacon.DirectionalBeaconPath;
import com.vanillatweaks.beacon.DirectionalBeaconSegment;
import com.vanillatweaks.config.ServerConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.blockentity.state.BeaconRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.HashSet;
import java.util.Set;

@Mixin(BeaconRenderer.class)
abstract class BeaconRendererMixin {
    @Inject(method = "submit(Lnet/minecraft/client/renderer/blockentity/state/BeaconRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At("HEAD"), cancellable = true)
    private void vanillatweaks$submit(BeaconRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera, CallbackInfo ci) {
        DirectionalBeaconPath path = DirectionalBeaconClientCache.get(state.blockPos);
        if (ServerConfig.DIRECTIONAL_BEACON.get() && path != null) {
            Set<BlockPos> redirectCenters = new HashSet<>();
            for (DirectionalBeaconSegment candidate : path.segments()) if (candidate.redirector() != null) redirectCenters.add(candidate.redirector());
            for (int i = 0; i < path.segments().size(); i++) {
                DirectionalBeaconSegment segment = path.segments().get(i);
                if (!segment.visible() || segment.length() <= 0) continue;
                BlockPos delta = segment.start().subtract(state.blockPos);
                boolean startsAtRedirect = redirectCenters.contains(segment.start());
                boolean entersHiddenGlass = i + 1 < path.segments().size() && !path.segments().get(i + 1).visible();
                float visualLength = segment.length() + (segment.redirector() != null && !startsAtRedirect ? .5F : 0F) - (entersHiddenGlass ? .5F : 0F);
                if (visualLength <= 0) continue;
                pose.pushPose();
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
                BeaconRenderer.submitBeaconBeam(pose, collector, BeaconRenderer.BEAM_LOCATION, 1F, state.animationTime,
                        0, segment.length(), segment.color(), .2F * state.beamRadiusScale, .25F * state.beamRadiusScale);
                pose.popPose();
            }
            ci.cancel(); return;
        }
        if (!ServerConfig.BEACON_TINTED_GLASS.get() || Minecraft.getInstance().level == null) return;
        var level = Minecraft.getInstance().level;
        int hiddenFrom = Integer.MAX_VALUE;
        BlockPos.MutableBlockPos cursor = state.blockPos.mutable().move(0, 1, 0);
        while (cursor.getY() <= level.getMaxY()) {
            if (level.getBlockState(cursor).is(Blocks.TINTED_GLASS)) { hiddenFrom = cursor.getY() - state.blockPos.getY(); break; }
            cursor.move(0, 1, 0);
        }
        if (hiddenFrom == Integer.MAX_VALUE) return;
        int beamStart = 0;
        for (int i = 0; i < state.sections.size() && beamStart < hiddenFrom; i++) {
            var section = state.sections.get(i);
            int length = Math.min(i == state.sections.size() - 1 ? BeaconRenderer.MAX_RENDER_Y : section.height(), hiddenFrom - beamStart);
            if (length > 0) BeaconRenderer.submitBeaconBeam(pose, collector, BeaconRenderer.BEAM_LOCATION, 1F, state.animationTime,
                    beamStart, length, section.color(), .2F * state.beamRadiusScale, .25F * state.beamRadiusScale);
            beamStart += section.height();
        }
        ci.cancel();
    }
}
