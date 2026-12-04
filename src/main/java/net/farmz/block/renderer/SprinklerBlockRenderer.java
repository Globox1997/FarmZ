package net.farmz.block.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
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
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

@Environment(EnvType.CLIENT)
public class SprinklerBlockRenderer implements BlockEntityRenderer<SprinklerBlockEntity, SprinklerBlockRenderer.SprinklerRenderState> {

    private static final Identifier TEXTURE = FarmMain.identifierOf("textures/entity/sprinkler.png");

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
    public SprinklerRenderState createRenderState() {
        return new SprinklerRenderState();
    }

    @Override
    public void extractRenderState(SprinklerBlockEntity entity, SprinklerRenderState state, float tickDelta, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(entity, state, tickDelta, cameraPosition, breakProgress);
        state.rotation = (float) Mth.lerp(tickDelta, entity.getLastRotation(), entity.getRotation());
        state.water = false;
        if (entity.getLevel() != null) {
            BlockState blockState = entity.getLevel().getBlockState(entity.getBlockPos());
            if (blockState.hasProperty(SprinklerBlock.WATER) && blockState.getValue(SprinklerBlock.WATER)) {
                state.water = true;
                state.waterColor = entity.getLevel() instanceof BlockAndTintGetter tintGetter ? BiomeColors.getAverageWaterColor(tintGetter, entity.getBlockPos()) : 3708358;
            }
        }
    }

    @Override
    public void submit(SprinklerRenderState state, PoseStack matrices, SubmitNodeCollector collector, CameraRenderState camera) {
        matrices.pushPose();

        RenderType renderType = RenderTypes.entityCutout(TEXTURE);
        matrices.translate(0.5D, -0.5D, 0.5D);
        submitPart(this.box, state, matrices, collector, renderType, -1);

        if (state.water) {
            submitPart(this.water, state, matrices, collector, renderType, state.waterColor);
        }

        matrices.rotate(Axis.YP.rotation(state.rotation));
        submitPart(this.moveable, state, matrices, collector, renderType, -1);

        matrices.popPose();
    }

    private static void submitPart(ModelPart part, SprinklerRenderState state, PoseStack matrices, SubmitNodeCollector collector, RenderType renderType, int color) {
        collector.submitModelPart(part, matrices, renderType, state.lightCoords, OverlayTexture.NO_OVERLAY, null, color);
        if (state.breakProgress != null) {
            collector.order(1).submitCrumblingOverlay(part, matrices, renderType, state.lightCoords, OverlayTexture.NO_OVERLAY, color, state.breakProgress);
        }
    }

    public static class SprinklerRenderState extends BlockEntityRenderState {
        public float rotation;
        public boolean water;
        public int waterColor;
    }
}
