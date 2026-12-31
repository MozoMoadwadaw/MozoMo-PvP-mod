package de.pvpfenster.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import de.pvpfenster.Config;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public class ItemInHandMixin {
    @Inject(method = "renderItem", at = @At("HEAD"))
    private void pvp$start(LivingEntity entity, ItemStack stack, ItemDisplayContext ctx, PoseStack pose,
                           SubmitNodeCollector collector, int light, CallbackInfo ci) {
        float s = Config.INSTANCE.groesse(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
        pose.pushPose();
        pose.scale(s, s, s);
    }

    @Inject(method = "renderItem", at = @At("RETURN"))
    private void pvp$ende(LivingEntity entity, ItemStack stack, ItemDisplayContext ctx, PoseStack pose,
                          SubmitNodeCollector collector, int light, CallbackInfo ci) {
        pose.popPose();
    }
}
