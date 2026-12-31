package de.pvpfenster.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import de.pvpfenster.FensterScreen;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftMixin {
    /** Rechte Umschalttaste oeffnet das Fenster. */
    @Inject(method = "tick", at = @At("TAIL"))
    private void pvp$taste(CallbackInfo ci) {
        Minecraft mc = (Minecraft) (Object) this;
        if (mc.screen == null && mc.player != null
                && InputConstants.isKeyDown(mc.getWindow(), GLFW.GLFW_KEY_RIGHT_SHIFT)) {
            mc.setScreen(new FensterScreen());
        }
    }
}
