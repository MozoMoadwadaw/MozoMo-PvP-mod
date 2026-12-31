package de.pvpfenster.mixin;

import de.pvpfenster.Config;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleEngine.class)
public class ParticleEngineMixin {
    @Inject(method = "createParticle", at = @At("HEAD"), cancellable = true)
    private void pvp$aus(ParticleOptions o, double x, double y, double z, double vx, double vy, double vz,
                         CallbackInfoReturnable<Particle> cir) {
        if (Config.INSTANCE.partikelAus && o.getType() == ParticleTypes.TOTEM_OF_UNDYING) {
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "createParticle", at = @At("RETURN"))
    private void pvp$farbe(ParticleOptions o, double x, double y, double z, double vx, double vy, double vz,
                           CallbackInfoReturnable<Particle> cir) {
        Config c = Config.INSTANCE;
        if (c.partikelFarbe && o.getType() == ParticleTypes.TOTEM_OF_UNDYING
                && cir.getReturnValue() instanceof SingleQuadParticle p) {
            ((ParticleColorInvoker) p).pvp$setColor(c.pR / 255f, c.pG / 255f, c.pB / 255f);
        }
    }
}
