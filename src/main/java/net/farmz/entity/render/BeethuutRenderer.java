package net.farmz.entity.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.farmz.FarmMain;
import net.farmz.entity.BeethuutEntity;
import net.farmz.entity.model.BeethuutModel;
import net.farmz.init.RenderInit;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

@Environment(EnvType.CLIENT)
public class BeethuutRenderer extends MobRenderer<BeethuutEntity, BeethuutModel<BeethuutEntity>> {
    private static final ResourceLocation TEXTURE = FarmMain.identifierOf("textures/entity/beethuut.png");

    public BeethuutRenderer(EntityRendererProvider.Context context) {
        super(context, new BeethuutModel<>(context.bakeLayer(RenderInit.BEETHUUT_LAYER)), 0.35F);
    }

    @Override
    public ResourceLocation getTextureLocation(BeethuutEntity beethuutEntity) {
        return TEXTURE;
    }
}

