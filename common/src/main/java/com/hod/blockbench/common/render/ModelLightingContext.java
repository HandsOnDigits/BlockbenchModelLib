package com.hod.blockbench.common.render;

import com.hod.blockbench.model.ModelVector3;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * Supplies world-aware lighting for Blockbench model rendering.
 *
 * The supplied PoseStack is expected to contain camera-relative
 * world transformations, as it does in Minecraft's world renderers.
 */
public record ModelLightingContext(
    BlockAndTintGetter level,
    Vec3 cameraPosition
) {
    public ModelLightingContext {
        if (level == null) {
            throw new IllegalArgumentException("Level cannot be null.");
        }

        if (cameraPosition == null) {
            throw new IllegalArgumentException(
                "Camera position cannot be null."
            );
        }
    }

    /**
     * Samples packed sky and block light at a transformed model vertex.
     */
    public int getPackedLight(PoseStack.Pose pose, ModelVector3 position) {
        Vector3f transformed = pose
            .pose()
            .transformPosition(
                position.x() / 16.0F,
                position.y() / 16.0F,
                position.z() / 16.0F,
                new Vector3f()
            );

        BlockPos worldPosition = BlockPos.containing(
            transformed.x + cameraPosition.x,
            transformed.y + cameraPosition.y,
            transformed.z + cameraPosition.z
        );

        return LevelRenderer.getLightColor(level, worldPosition);
    }
}
