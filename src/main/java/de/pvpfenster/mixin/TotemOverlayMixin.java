package de.pvpfenster.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.pvpfenster.Config;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public class TotemOverlayMixin {
    @Inject(method = "renderItemActivationAnimation", at = @At("HEAD"), cancellable = true)
    private void pvp$start(PoseStack pose, float delta, SubmitNodeCollector collector, CallbackInfo ci) {
        if (Config.INSTANCE.totemAus) {
            ci.cancel();
            return;
        }
        pose.pushPose();
        pose.translate(Config.INSTANCE.totemX, Config.INSTANCE.totemY, 0f);
    }

    @Inject(method = "renderItemActivationAnimation", at = @At("RETURN"))
    private void pvp$ende(PoseStack pose, float delta, SubmitNodeCollector collector, CallbackInfo ci) {
        if (!Config.INSTANCE.totemAus) pose.popPose();
    }

    @WrapOperation(method = "renderItemActivationAnimation",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V"))
    private void pvp$groesse(PoseStack pose, float x, float y, float z, Operation<Void> original) {
        float s = Config.INSTANCE.totemGroesse;
        original.call(pose, x * s, y * s, z * s);
        pose.mulPose(Axis.ZP.rotationDegrees(Config.INSTANCE.totemDrehung));
    }
}
