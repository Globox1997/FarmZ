package net.farmz.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.farmz.init.ItemInit;
import net.farmz.util.FarmersHatRenderState;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at = @At("TAIL"))
    private void extractRenderStateMixin(LivingEntity entity, LivingEntityRenderState state, float partialTicks, CallbackInfo info) {
        ItemStack itemStack = entity.getItemBySlot(EquipmentSlot.HEAD);
        state.setData(FarmersHatRenderState.FARMERS_HAT_FOIL, !itemStack.isEmpty() && itemStack.getItem() == ItemInit.FARMERS_HAT ? itemStack.hasFoil() : null);
    }
}
