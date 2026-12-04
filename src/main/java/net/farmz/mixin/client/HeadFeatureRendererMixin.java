package net.farmz.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.farmz.FarmMain;
import net.farmz.init.ItemInit;
import net.farmz.item.model.FarmersHatModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(CustomHeadLayer.class)
public abstract class HeadFeatureRendererMixin<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {

    public HeadFeatureRendererMixin(RenderLayerParent<T, M> context) {
        super(context);
    }

    @Shadow
    @Final
    private float scaleX;
    @Shadow
    @Final
    private float scaleY;
    @Shadow
    @Final
    private float scaleZ;
    @Unique
    private static final ResourceLocation TEXTURE = FarmMain.identifierOf("textures/item/farmers_hat_3d.png");

    @Unique
    private static final FarmersHatModel farmersHatModel = new FarmersHatModel(FarmersHatModel.getTexturedModelData().bakeRoot());

    @Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V", at = @At("HEAD"), cancellable = true)
    private void renderMixin(PoseStack matrixStack, MultiBufferSource vertexConsumerProvider, int i, LivingEntity livingEntity, float f, float g, float h, float j, float k, float l,
                             CallbackInfo info) {
        ItemStack itemStack = livingEntity.getItemBySlot(EquipmentSlot.HEAD);
        if (!itemStack.isEmpty() && itemStack.getItem() == ItemInit.FARMERS_HAT) {
            matrixStack.pushPose();
            matrixStack.scale(this.scaleX, this.scaleY, this.scaleZ);
            ((HeadedModel) this.getParentModel()).getHead().translateAndRotate(matrixStack);
            matrixStack.translate(0.0D, -2.05D, 0.0D);
            matrixStack.scale(1.19F, 1.19F, 1.19F);
            VertexConsumer vertexConsumer = ItemRenderer.getArmorFoilBuffer(vertexConsumerProvider, HeadFeatureRendererMixin.farmersHatModel.renderType(TEXTURE), itemStack.hasFoil());
            HeadFeatureRendererMixin.farmersHatModel.renderToBuffer(matrixStack, vertexConsumer, i, OverlayTexture.NO_OVERLAY);
            matrixStack.popPose();
            info.cancel();
        }
    }
}
