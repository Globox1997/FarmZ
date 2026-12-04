package net.farmz.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.farmz.FarmMain;
import net.farmz.item.model.FarmersHatModel;
import net.farmz.util.FarmersHatRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(CustomHeadLayer.class)
public abstract class HeadFeatureRendererMixin<S extends LivingEntityRenderState, M extends EntityModel<S> & HeadedModel> extends RenderLayer<S, M> {

    public HeadFeatureRendererMixin(RenderLayerParent<S, M> context) {
        super(context);
    }

    @Shadow
    @Final
    private CustomHeadLayer.Transforms transforms;

    @Unique
    private static final Identifier TEXTURE = FarmMain.identifierOf("textures/item/farmers_hat_3d.png");

    @Unique
    private static final FarmersHatModel farmersHatModel = new FarmersHatModel(FarmersHatModel.getTexturedModelData().bakeRoot());

    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;FF)V", at = @At("HEAD"), cancellable = true)
    private void renderMixin(PoseStack matrixStack, SubmitNodeCollector submitNodeCollector, int i, LivingEntityRenderState state, float yRot, float xRot, CallbackInfo info) {
        Boolean foil = state.getData(FarmersHatRenderState.FARMERS_HAT_FOIL);
        if (foil != null) {
            matrixStack.pushPose();
            matrixStack.scale(this.transforms.horizontalScale(), this.transforms.verticalScale(), this.transforms.horizontalScale());
            M parentModel = this.getParentModel();
            parentModel.root().translateAndRotate(matrixStack);
            parentModel.translateToHead(matrixStack);
            matrixStack.translate(0.0D, -2.05D, 0.0D);
            matrixStack.scale(1.19F, 1.19F, 1.19F);
            submitNodeCollector.submitModel(HeadFeatureRendererMixin.farmersHatModel, Unit.INSTANCE, matrixStack, foil ? RenderTypes.armorCutoutNoCullGlint(TEXTURE) : RenderTypes.armorCutoutNoCull(TEXTURE), i, OverlayTexture.NO_OVERLAY, state.outlineColor);
            matrixStack.popPose();
            info.cancel();
        }
    }
}
