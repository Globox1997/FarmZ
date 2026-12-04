package net.farmz.mixin.client;

import net.farmz.util.FarmersHatRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LivingEntityRenderState.class)
public class LivingEntityRenderStateMixin implements FarmersHatRenderState {

    @Unique
    @Nullable
    private Boolean farmersHatFoil;

    @Override
    public @Nullable Boolean farmz$getFarmersHatFoil() {
        return this.farmersHatFoil;
    }

    @Override
    public void farmz$setFarmersHatFoil(@Nullable Boolean foil) {
        this.farmersHatFoil = foil;
    }
}
