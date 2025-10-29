package com.mbrams.prisonworld.Renders;

import com.mbrams.prisonworld.Entities.RocketEntity;
import com.mbrams.prisonworld.PrisonWorld;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class RocketRenderer extends EntityRenderer<RocketEntity, RocketRenderer.RocketRenderState> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(PrisonWorld.MODID, "textures/entity/rocket.png");

    public RocketRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public RocketRenderState createRenderState() {
        return new RocketRenderState();
    }

    @Override
    public void extractRenderState(RocketEntity entity, RocketRenderState renderState, float partialTick) {
        renderState.x = (float) entity.getX();
        renderState.y = (float) entity.getY();
        renderState.z = (float) entity.getZ();
        renderState.yRot = entity.getYRot();
        renderState.xRot = entity.getXRot();
    }

    @Override
    public void render(RocketRenderState renderState, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        poseStack.pushPose();

        poseStack.translate(renderState.x, renderState.y, renderState.z);

        poseStack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180.0F - renderState.yRot));
        poseStack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(renderState.xRot));

        poseStack.scale(0.5F, 0.5F, 0.5F);

        renderBillboard(poseStack, bufferSource, packedLight);

        poseStack.popPose();
    }

    private void renderBillboard(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        VertexConsumer vertexConsumer = bufferSource.getBuffer(net.minecraft.client.renderer.RenderType.entityCutout(TEXTURE));
        PoseStack.Pose pose = poseStack.last();

        float half = 0.5F;

        addVertex(vertexConsumer, pose, -half, half, 0, 0, 0, packedLight);
        addVertex(vertexConsumer, pose, half, half, 0, 1, 0, packedLight);
        addVertex(vertexConsumer, pose, half, -half, 0, 1, 1, packedLight);
        addVertex(vertexConsumer, pose, -half, -half, 0, 0, 1, packedLight);
    }

    private void addVertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float z, float u, float v, int light) {
        consumer.addVertex(pose.pose(), x, y, z)
                .setColor(255, 255, 255, 255)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setUv2(light, light)
                .setNormal(pose, 0, 0, 1);
    }

    public ResourceLocation getTextureLocation(RocketEntity entity) {
        return TEXTURE;
    }

    public static class RocketRenderState extends EntityRenderState {
        public float x;
        public float y;
        public float z;
        public float yRot;
        public float xRot;
    }
}
