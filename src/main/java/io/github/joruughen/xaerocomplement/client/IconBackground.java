package io.github.joruughen.xaerocomplement.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.resources.Identifier;

/**
 * State shared by the mixins that remove the coloured box Xaero draws behind a waypoint's symbol, so that structure
 * waypoints show only the nether star. Render thread only.
 */
public final class IconBackground {
    private static boolean hidden;

    /** Marks the start of the drawing of a waypoint's icon. */
    public static void begin(Identifier origin) {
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
        public VertexConsumer addVertex(float x, float y, float z) {
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            return this;
        }

        @Override
        public VertexConsumer setColor(int color) {
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv3(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            return this;
        }

        @Override
        public VertexConsumer setLineWidth(float width) {
            return this;
        }
    };

    private IconBackground() {
    }
}
