package de.pvpfenster.mixin;

import de.pvpfenster.ItemIdHolder;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ItemEntityRenderState.class)
public class ItemStateMixin implements ItemIdHolder {
    @Unique private String pvp$id = "";
    @Override public String pvp$getItemId() { return pvp$id; }
    @Override public void pvp$setItemId(String id) { pvp$id = id; }
}
