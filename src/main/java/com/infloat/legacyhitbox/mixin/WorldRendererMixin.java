package com.infloat.legacyhitbox.mixin;

import com.infloat.legacyhitbox.HitboxConfig;
import com.infloat.legacyhitbox.HitboxRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.CameraView;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(WorldRenderer.class)
public class WorldRendererMixin {

    @Inject(method = "renderEntities", at = @At("TAIL"))
    private void afterRenderEntities(Entity cameraEntity,
                                     CameraView camera,
                                     float tickDelta,
                                     CallbackInfo ci) {
        HitboxConfig cfg = HitboxConfig.getInstance();
        if (!cfg.enabled) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) return;

        // Interpolated camera (view-entity) position in world space
        double camX = cameraEntity.prevX + (cameraEntity.x - cameraEntity.prevX) * tickDelta;
        double camY = cameraEntity.prevY + (cameraEntity.y - cameraEntity.prevY) * tickDelta;
        double camZ = cameraEntity.prevZ + (cameraEntity.z - cameraEntity.prevZ) * tickDelta;

        // Render a hitbox for every player currently loaded in the world
        List<PlayerEntity> players = client.world.playerEntities;
        for (PlayerEntity player : players) {

            // Skip client in 1st person
            if (player == client.player && client.options.perspective == 0) continue;

            // Skip players that are invisible to the local player
            if (player.isInvisible() && player != client.player) continue;

            HitboxRenderer.renderHitbox(player, tickDelta, camX, camY, camZ);
        }
    }
}
