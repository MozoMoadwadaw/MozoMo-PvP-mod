package de.pvpfenster.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.pvpfenster.Config;
import de.pvpfenster.ItemIdHolder;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
public class ItemEntityRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/item/ItemEntity;Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;F)V",
            at = @At("TAIL"))
    private void pvp$id(ItemEntity entity, ItemEntityRenderState state, float delta, CallbackInfo ci) {
        ((ItemIdHolder) state).pvp$setItemId(
                BuiltInRegistries.ITEM.getKey(entity.getItem().getItem()).toString());
    }

    @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V",
            at = @At("HEAD"), cancellable = true)
    private void pvp$zeichnen(ItemEntityRenderState state, PoseStack pose, SubmitNodeCollector collector,
                              CameraRenderState camera, CallbackInfo ci) {
        Config c = Config.INSTANCE;
        float s = c.groesse(((ItemIdHolder) state).pvp$getItemId());
        if (c.bodenModus == 0 && s == 1f) return; // alles Vanilla
        if (state.item.isEmpty()) return;
        ci.cancel();

        AABB box = state.item.getModelBoundingBox();
        boolean duenn = box.getZsize() < 0.1;
        int anzahl = Math.min(3, Math.max(1, state.count));

        pose.pushPose();
        if (c.bodenModus == 2 && duenn) {
            pose.translate(0f, 0.02f, 0f);
            pose.mulPose(Axis.XP.rotationDegrees(90f));
            pose.scale(s, s, s);
            pose.translate(-box.getCenter().x, -box.getCenter().y, -box.minZ);
        } else {
            float winkel = 0f;
            if (c.bodenModus == 0) winkel = ItemEntity.getSpin(state.ageInTicks, state.bobOffset);
            if (c.bodenModus == 1) winkel = (float) Math.atan2(camera.pos.x - state.x, camera.pos.z - state.z);
            float huepfen = c.bodenModus == 0
                    ? (float) Math.sin(state.ageInTicks / 10f + state.bobOffset) * 0.1f + 0.1f : 0f;
            pose.translate(0f, 0.0625f + huepfen, 0f);
            pose.mulPose(Axis.YP.rotation(winkel));
            pose.scale(s, s, s);
            pose.translate(0.0, -box.minY, 0.0);
        }
        for (int i = 0; i < anzahl; i++) {
            pose.pushPose();
            // Stapel: Kopien leicht versetzt
            pose.translate(i * 0.06f, i * 0.04f, -i * 0.04f);
            state.item.submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
            pose.popPose();
        }
        pose.popPose();
    }
}
