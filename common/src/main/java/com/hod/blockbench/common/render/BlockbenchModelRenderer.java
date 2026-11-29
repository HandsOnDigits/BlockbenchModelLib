package com.hod.blockbench.common.render;

import com.hod.blockbench.animation.AnimationTransform;
import com.hod.blockbench.common.geometry.ModelGeometry;
import com.hod.blockbench.common.geometry.ModelGeometryHierarchy;
import com.hod.blockbench.common.geometry.ModelGeometryNode;
import com.hod.blockbench.common.geometry.ModelTriangle;
import com.hod.blockbench.common.geometry.ModelVertex;
import com.hod.blockbench.common.render.texture.ModelTextureRegistration;
import com.hod.blockbench.model.ModelVector3;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.IntFunction;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

public final class BlockbenchModelRenderer {

    public static final float BLOCKBENCH_UNITS_PER_BLOCK = 16.0f;

    private BlockbenchModelRenderer() {}

    // ---------------------------------------------------------------------
    // Flat geometry
    // ---------------------------------------------------------------------

    public static void render(
        ModelGeometry geometry,
        PoseStack poseStack,
        ModelTextureRegistration textures,
        MultiBufferSource buffers,
        int packedLight,
        int packedOverlay
    ) {
        render(
            geometry,
            poseStack,
            textures,
            buffers,
            false,
            packedLight,
            packedOverlay
        );
    }

    public static void render(
        ModelGeometry geometry,
        PoseStack poseStack,
        ModelTextureRegistration textures,
        MultiBufferSource buffers,
        boolean doubleSided,
        int packedLight,
        int packedOverlay
    ) {
        render(
            geometry,
            poseStack,
            textures,
            buffers,
            (index, location) ->
                doubleSided
                    ? RenderType.entityCutoutNoCull(location)
                    : RenderType.entityCutout(location),
            packedLight,
            packedOverlay
        );
    }

    public static void render(
        ModelGeometry geometry,
        PoseStack poseStack,
        ModelTextureRegistration textures,
        MultiBufferSource buffers,
        BiFunction<Integer, ResourceLocation, RenderType> renderTypes,
        int packedLight,
        int packedOverlay
    ) {
        Objects.requireNonNull(geometry);
        Objects.requireNonNull(poseStack);
        Objects.requireNonNull(textures);
        Objects.requireNonNull(buffers);
        Objects.requireNonNull(renderTypes);

        Map<Integer, VertexConsumer> consumers = new HashMap<>();

        IntFunction<VertexConsumer> consumerProvider = index ->
            consumers.computeIfAbsent(index, textureIndex -> {
                ResourceLocation location = textures.require(textureIndex);
                RenderType renderType = Objects.requireNonNull(
                    renderTypes.apply(textureIndex, location)
                );
                return buffers.getBuffer(renderType);
            });

        renderTriangles(
            geometry.triangles(),
            poseStack,
            consumerProvider,
            packedLight,
            packedOverlay,
            null
        );
    }

    public static void render(
        ModelGeometry geometry,
        PoseStack poseStack,
        IntFunction<VertexConsumer> consumers,
        int packedLight,
        int packedOverlay
    ) {
        Objects.requireNonNull(geometry);
        Objects.requireNonNull(poseStack);
        Objects.requireNonNull(consumers);

        renderTriangles(
            geometry.triangles(),
            poseStack,
            consumers,
            packedLight,
            packedOverlay,
            null
        );
    }

    public static void render(
        ModelGeometry geometry,
        PoseStack poseStack,
        VertexConsumer consumer,
        int packedLight,
        int packedOverlay
    ) {
        Objects.requireNonNull(consumer);

        render(
            geometry,
            poseStack,
            ignored -> consumer,
            packedLight,
            packedOverlay
        );
    }

    // ---------------------------------------------------------------------
    // Hierarchical geometry
    // ---------------------------------------------------------------------

    public static void render(
        ModelGeometryHierarchy geometry,
        PoseStack poseStack,
        ModelTextureRegistration textures,
        MultiBufferSource buffers,
        boolean doubleSided,
        int packedLight,
        int packedOverlay
    ) {
        render(
            geometry,
            poseStack,
            textures,
            buffers,
            doubleSided,
            Map.of(),
            packedLight,
            packedOverlay,
            null
        );
    }

    public static void render(
        ModelGeometryHierarchy geometry,
        PoseStack poseStack,
        ModelTextureRegistration textures,
        MultiBufferSource buffers,
        boolean doubleSided,
        Map<String, AnimationTransform> animations,
        int packedLight,
        int packedOverlay
    ) {
        render(
            geometry,
            poseStack,
            textures,
            buffers,
            doubleSided,
            animations,
            packedLight,
            packedOverlay,
            null
        );
    }

    public static void render(
        ModelGeometryHierarchy geometry,
        PoseStack poseStack,
        ModelTextureRegistration textures,
        MultiBufferSource buffers,
        boolean doubleSided,
        Map<String, AnimationTransform> animations,
        int packedLight,
        int packedOverlay,
        ModelLightingContext lightingContext
    ) {
        Objects.requireNonNull(geometry);
        Objects.requireNonNull(poseStack);
        Objects.requireNonNull(textures);
        Objects.requireNonNull(buffers);
        Objects.requireNonNull(animations);

        Map<Integer, VertexConsumer> consumers = new HashMap<>();

        IntFunction<VertexConsumer> consumerProvider = index ->
            consumers.computeIfAbsent(index, textureIndex -> {
                ResourceLocation location = textures.require(textureIndex);

                RenderType renderType = doubleSided
                    ? RenderType.entityCutoutNoCull(location)
                    : RenderType.entityCutout(location);

                return buffers.getBuffer(renderType);
            });

        renderHierarchy(
            geometry,
            poseStack,
            consumerProvider,
            animations,
            packedLight,
            packedOverlay,
            lightingContext
        );
    }

    public static void render(
        ModelGeometryHierarchy geometry,
        PoseStack poseStack,
        IntFunction<VertexConsumer> consumers,
        int packedLight,
        int packedOverlay
    ) {
        Objects.requireNonNull(geometry);
        Objects.requireNonNull(poseStack);
        Objects.requireNonNull(consumers);

        renderHierarchy(
            geometry,
            poseStack,
            consumers,
            Map.of(),
            packedLight,
            packedOverlay,
            null
        );
    }

    public static void render(
        ModelGeometryHierarchy geometry,
        PoseStack poseStack,
        VertexConsumer consumer,
        int packedLight,
        int packedOverlay
    ) {
        Objects.requireNonNull(consumer);

        render(
            geometry,
            poseStack,
            ignored -> consumer,
            packedLight,
            packedOverlay
        );
    }

    private static void renderHierarchy(
        ModelGeometryHierarchy geometry,
        PoseStack poseStack,
        IntFunction<VertexConsumer> consumers,
        Map<String, AnimationTransform> animations,
        int packedLight,
        int packedOverlay,
        ModelLightingContext lightingContext
    ) {
        renderTriangles(
            geometry.rootTriangles(),
            poseStack,
            consumers,
            packedLight,
            packedOverlay,
            lightingContext
        );

        for (ModelGeometryNode root : geometry.roots()) {
            renderNode(
                root,
                poseStack,
                consumers,
                animations,
                packedLight,
                packedOverlay,
                lightingContext
            );
        }
    }

    private static void renderNode(
        ModelGeometryNode node,
        PoseStack poseStack,
        IntFunction<VertexConsumer> consumers,
        Map<String, AnimationTransform> animations,
        int packedLight,
        int packedOverlay,
        ModelLightingContext lightingContext
    ) {
        poseStack.pushPose();

        try {
            applyNodeTransform(node, poseStack, animations.get(node.uuid()));

            renderTriangles(
                node.triangles(),
                poseStack,
                consumers,
                packedLight,
                packedOverlay,
                lightingContext
            );

            for (ModelGeometryNode child : node.children()) {
                renderNode(
                    child,
                    poseStack,
                    consumers,
                    animations,
                    packedLight,
                    packedOverlay,
                    lightingContext
                );
            }
        } finally {
            poseStack.popPose();
        }
    }

    // ---------------------------------------------------------------------
    // Animation transforms
    // ---------------------------------------------------------------------

    private static void applyNodeTransform(
        ModelGeometryNode node,
        PoseStack poseStack,
        AnimationTransform animation
    ) {
        ModelVector3 origin =
            node.origin() != null ? node.origin() : ModelVector3.ZERO;

        ModelVector3 baseRotation =
            node.rotation() != null ? node.rotation() : ModelVector3.ZERO;

        ModelVector3 position =
            animation != null ? animation.position() : ModelVector3.ZERO;

        ModelVector3 animatedRotation =
            animation != null ? animation.rotation() : ModelVector3.ZERO;

        ModelVector3 scale =
            animation != null
                ? animation.scale()
                : new ModelVector3(1.0f, 1.0f, 1.0f);

        float units = BLOCKBENCH_UNITS_PER_BLOCK;

        poseStack.translate(
            origin.x() / units,
            origin.y() / units,
            origin.z() / units
        );

        poseStack.mulPose(
            Axis.ZP.rotationDegrees(baseRotation.z() + animatedRotation.z())
        );
        poseStack.mulPose(
            Axis.YP.rotationDegrees(baseRotation.y() + animatedRotation.y())
        );
        poseStack.mulPose(
            Axis.XP.rotationDegrees(baseRotation.x() + animatedRotation.x())
        );

        poseStack.translate(
            position.x() / units,
            position.y() / units,
            position.z() / units
        );

        poseStack.scale(scale.x(), scale.y(), scale.z());

        poseStack.translate(
            -origin.x() / units,
            -origin.y() / units,
            -origin.z() / units
        );
    }

    // ---------------------------------------------------------------------
    // Triangle submission
    // ---------------------------------------------------------------------

    private static void renderTriangles(
        java.util.List<ModelTriangle> triangles,
        PoseStack poseStack,
        IntFunction<VertexConsumer> consumers,
        int packedLight,
        int packedOverlay,
        ModelLightingContext lightingContext
    ) {
        PoseStack.Pose pose = poseStack.last();

        for (ModelTriangle triangle : triangles) {
            VertexConsumer consumer = Objects.requireNonNull(
                consumers.apply(triangle.texture())
            );

            renderTriangle(
                triangle,
                pose,
                consumer,
                packedLight,
                packedOverlay,
                lightingContext
            );
        }
    }

    private static void renderTriangle(
        ModelTriangle triangle,
        PoseStack.Pose pose,
        VertexConsumer consumer,
        int packedLight,
        int packedOverlay,
        ModelLightingContext lightingContext
    ) {
        for (ModelVertex vertex : triangle.vertices()) {
            renderVertex(
                vertex,
                pose,
                consumer,
                packedLight,
                packedOverlay,
                lightingContext
            );
        }

        renderVertex(
            triangle.vertices().get(2),
            pose,
            consumer,
            packedLight,
            packedOverlay,
            lightingContext
        );
    }

    private static void renderVertex(
        ModelVertex vertex,
        PoseStack.Pose pose,
        VertexConsumer consumer,
        int packedLight,
        int packedOverlay,
        ModelLightingContext lightingContext
    ) {
        ModelVector3 position = vertex.position();
        ModelVector3 normal = vertex.normal();

        int vertexLight =
            lightingContext != null
                ? lightingContext.getPackedLight(pose, position)
                : packedLight;

        consumer
            .addVertex(
                pose,
                position.x() / BLOCKBENCH_UNITS_PER_BLOCK,
                position.y() / BLOCKBENCH_UNITS_PER_BLOCK,
                position.z() / BLOCKBENCH_UNITS_PER_BLOCK
            )
            .setColor(1.0f, 1.0f, 1.0f, 1.0f)
            .setUv(vertex.u(), vertex.v())
            .setOverlay(packedOverlay)
            .setLight(vertexLight)
            .setNormal(pose, normal.x(), normal.y(), normal.z());
    }
}
