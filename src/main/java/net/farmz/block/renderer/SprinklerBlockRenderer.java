package net.farmz.block.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.farmz.FarmMain;
import net.farmz.block.SprinklerBlock;
import net.farmz.block.entity.SprinklerBlockEntity;
import net.farmz.init.RenderInit;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public class SprinklerBlockRenderer implements BlockEntityRenderer<SprinklerBlockEntity> {

    private static final ResourceLocation TEXTURE = FarmMain.identifierOf("textures/entity/sprinkler.png");

    private final ModelPart moveable;
    private final ModelPart box;
    private final ModelPart water;

    public SprinklerBlockRenderer(BlockEntityRendererProvider.Context ctx) {
        ModelPart modelPart = ctx.bakeLayer(RenderInit.SPRINKLER_LAYER);
        this.moveable = modelPart.getChild("moveable");
        this.box = modelPart.getChild("box");
        this.water = modelPart.getChild("water");
    }

    public static LayerDefinition getTexturedModelData() {
        MeshDefinition modelData = new MeshDefinition();
        PartDefinition modelPartData = modelData.getRoot();
        modelPartData.addOrReplaceChild("moveable",
                CubeListBuilder.create().texOffs(0, 47).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(43, 11).addBox(-1.0F, 5.0F, -7.0F, 2.0F, 2.0F, 14.0F, new CubeDeformation(0.0F))
                        .texOffs(22, 47).addBox(-2.0F, 4.0F, -9.0F, 4.0F, 4.0F, 2.0F, new CubeDeformation(0.1F)).texOffs(9, 47).addBox(-2.0F, 4.0F, 7.0F, 4.0F, 4.0F, 2.0F, new CubeDeformation(0.1F)).texOffs(43, 0)
                        .addBox(7.0F, 4.0F, -2.0F, 2.0F, 4.0F, 4.0F, new CubeDeformation(0.1F)).texOffs(0, 0).addBox(-9.0F, 4.0F, -2.0F, 2.0F, 4.0F, 4.0F, new CubeDeformation(0.1F)).texOffs(37, 28)
                        .addBox(-7.0F, 5.0F, -1.0F, 15.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 16.0F, 0.0F));

        modelPartData.addOrReplaceChild("water", CubeListBuilder.create().texOffs(37, 35).addBox(-6.0F, -8.0F, -6.0F, 12.0F, 1.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 25.0F, 0.0F));
        modelPartData.addOrReplaceChild("box", CubeListBuilder.create().texOffs(0, 0).addBox(-7.0F, -16.0F, -7.0F, 14.0F, 10.0F, 14.0F, new CubeDeformation(0.0F)).texOffs(0, 25).addBox(-6.0F, -15.0F, -6.0F, 12.0F, 9.0F,
                12.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));
        return LayerDefinition.create(modelData, 128, 128);
    }

    @Override
    public void render(SprinklerBlockEntity entity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumerProvider, int light, int overlay) {
        matrices.pushPose();

        VertexConsumer vertexConsumer = vertexConsumerProvider.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        matrices.translate(0.5D, -0.5D, 0.5D);
        box.render(matrices, vertexConsumer, light, overlay);
        moveable.yRot = (float) Mth.lerp(tickDelta, entity.getLastRotation(), entity.getRotation());
        moveable.render(matrices, vertexConsumer, light, overlay);

        if (entity.getLevel() != null && entity.getLevel().getBlockState(entity.getBlockPos()).hasProperty(SprinklerBlock.WATER) && entity.getLevel().getBlockState(entity.getBlockPos()).getValue(SprinklerBlock.WATER)) {
            int i = entity.getLevel() != null ? BiomeColors.getAverageWaterColor(entity.getLevel(), entity.getBlockPos()) : -1;
            water.render(matrices, vertexConsumer, light, overlay, i);
        }

        matrices.popPose();
    }
}
