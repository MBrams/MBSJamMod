package com.mbrams.prisonworld.Renders;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CylinderRenderer  {
    private static final Map<UUID, CylinderData> activeCylinders = new HashMap<>();

    public static void createCylinderForPlayer(UUID playerId, Vec3 position, float radius, float height, int color) {
        activeCylinders.put(playerId, new CylinderData(position, radius, height, color, System.currentTimeMillis()));
    }

    public static void removeCylinder(UUID playerId) {
        activeCylinders.remove(playerId);
    }

    public static void renderAllCylinders(PoseStack poseStack, MultiBufferSource buffer, float partialTicks) {
        for (CylinderData data : activeCylinders.values()) {
            renderCylinder(poseStack, buffer, data);
        }
    }

    private static void renderCylinder(PoseStack poseStack, MultiBufferSource buffer, CylinderData data) {
        long currentTime = System.currentTimeMillis();
        float aliveTime = (currentTime - data.createTime) / 500.0f;

        if (aliveTime > 5.0f) {
            removeCylinder(data.playerId);
            return;
        }

        Vec3 cameraPos = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        Vec3 cylinderPos = data.position;

        poseStack.pushPose();
        poseStack.translate(cylinderPos.x - cameraPos.x, cylinderPos.y - cameraPos.y, cylinderPos.z - cameraPos.z);

        Matrix4f matrix = poseStack.last().pose();

        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.LINES);

        float alpha = 1.0f - (aliveTime / 5.0f);

        float r = ((data.color >> 16) & 0xFF) / 255.0f;
        float g = ((data.color >> 8) & 0xFF) / 255.0f;
        float b = (data.color & 0xFF) / 255.0f;

        float glowIntensity = 0.7f + 0.3f * (float) Math.sin(aliveTime * 8f);

        float glowR = r * glowIntensity;
        float glowG = g * glowIntensity;
        float glowB = b * glowIntensity;

        renderCylinderGeometry(matrix, vertexConsumer, data.radius, data.height, glowR, glowG, glowB, alpha);

        poseStack.popPose();
    }

    private static void renderCylinderGeometry(Matrix4f matrix, VertexConsumer consumer,
                                               float radius, float height,
                                               float r, float g, float b, float alpha) {
        int segments = 32;

        renderCircleRing(matrix, consumer, height, radius, r, g, b, alpha, segments);

        renderCircleRing(matrix, consumer, 0, radius, r, g, b, alpha, segments);

        renderVerticalLines(matrix, consumer, radius, height, r, g, b, alpha, segments);
    }

    private static void renderCircleRing(Matrix4f matrix, VertexConsumer consumer, float y,
                                         float radius,
                                         float r, float g, float b, float alpha, int segments) {
        for (int i = 0; i < segments; i++) {
            double angle1 = 2 * Math.PI * i / segments;
            double angle2 = 2 * Math.PI * (i + 1) / segments;

            float x1 = (float) (radius * Math.cos(angle1));
            float z1 = (float) (radius * Math.sin(angle1));
            float x2 = (float) (radius * Math.cos(angle2));
            float z2 = (float) (radius * Math.sin(angle2));

            consumer.addVertex(matrix, x1, y, z1)
                    .setColor(r, g, b, alpha)
                    .setNormal(0, 1, 0);
            consumer.addVertex(matrix, x2, y, z2)
                    .setColor(r, g, b, alpha)
                    .setNormal(0, 1, 0);
        }
    }

    private static void renderVerticalLines(Matrix4f matrix, VertexConsumer consumer,
                                            float radius, float height,
                                            float r, float g, float b, float alpha, int segments) {
        for (int i = 0; i < segments; i++) {
            double angle = 2 * Math.PI * i / segments;
            float x = (float) (radius * Math.cos(angle));
            float z = (float) (radius * Math.sin(angle));

            consumer.addVertex(matrix, x, 0, z)
                    .setColor(r, g, b, alpha)
                    .setNormal(0, 1, 0);
            consumer.addVertex(matrix, x, height, z)
                    .setColor(r, g, b, alpha)
                    .setNormal(0, 1, 0);
        }
    }

    private static class CylinderData {
        public final UUID playerId;
        public final Vec3 position;
        public final float radius;
        public final float height;
        public final int color;
        public final long createTime;

        public CylinderData(Vec3 position, float radius, float height, int color, long createTime) {
            this.playerId = UUID.randomUUID();
            this.position = position;
            this.radius = radius;
            this.height = height;
            this.color = color;
            this.createTime = createTime;
        }
    }
}
