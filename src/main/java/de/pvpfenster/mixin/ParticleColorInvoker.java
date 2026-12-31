package de.pvpfenster.mixin;

import net.minecraft.client.particle.SingleQuadParticle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(SingleQuadParticle.class)
public interface ParticleColorInvoker {
    @Invoker("setColor")
    void pvp$setColor(float r, float g, float b);
}
