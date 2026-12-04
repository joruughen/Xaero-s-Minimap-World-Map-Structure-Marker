package io.github.joruughen.xaerocomplement.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.resources.ResourceLocation;

/**
 * State shared by the mixins that remove the coloured box Xaero draws behind a waypoint's symbol, so that structure
 * waypoints show only the nether star. Render thread only.
 */
public final class IconBackground {
    private static boolean hidden;

    /** Marks the start of the drawing of a waypoint's icon. */
    public static void begin(ResourceLocation origin) {
        hidden = ReadOnlyWaypoints.isStructure(origin);
    }

    public static void end() {
        hidden = false;
    }

    /** Whether the background being drawn right now has to be skipped. */
    public static boolean isHidden() {
        return hidden;
    }

    /** Swallows the vertices of a background that would otherwise be added to Xaero's shared buffer. */
    public static final VertexConsumer DISCARD = new VertexConsumer() {
        @Override
        public VertexConsumer vertex(double x, double y, double z) {
            return this;
        }

        @Override
        public VertexConsumer color(int red, int green, int blue, int alpha) {
            return this;
        }

        @Override
        public VertexConsumer uv(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer overlayCoords(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer uv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            return this;
        }

        @Override
        public void endVertex() {
        }

        @Override
        public void defaultColor(int red, int green, int blue, int alpha) {
        }

        @Override
        public void unsetDefaultColor() {
        }
    };

    private IconBackground() {
    }
}
