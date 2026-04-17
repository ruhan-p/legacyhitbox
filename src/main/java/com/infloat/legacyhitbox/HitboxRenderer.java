package com.infloat.legacyhitbox;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import org.lwjgl.opengl.GL11;

public final class HitboxRenderer {

    private HitboxRenderer() {}

    public static void renderHitbox(PlayerEntity player,
                                    float tickDelta,
                                    double camX, double camY, double camZ) {
        HitboxConfig cfg = HitboxConfig.getInstance();

        double ex = player.prevX + (player.x - player.prevX) * tickDelta;
        double ey = player.prevY + (player.y - player.prevY) * tickDelta;
        double ez = player.prevZ + (player.z - player.prevZ) * tickDelta;

        float margin = player.getTargetingMargin();
        Box bb = player.getBoundingBox().expand(margin, margin, margin);
        double dx = ex - player.x;
        double dy = ey - player.y;
        double dz = ez - player.z;

        // Bounding box corners in GL (camera-relative) space
        double x0 = bb.minX + dx - camX;
        double y0 = bb.minY + dy - camY;
        double z0 = bb.minZ + dz - camZ;
        double x1 = bb.maxX + dx - camX;
        double y1 = bb.maxY + dy - camY;
        double z1 = bb.maxZ + dz - camZ;

        double distX = ex - camX;
        double distY = ey - camY;
        double distZ = ez - camZ;
        double distance = Math.sqrt(distX * distX + distY * distY + distZ * distZ);

        final double NEAR_DIST     = 5.0;
        final float  MIN_THICKNESS = 0.5f;
        float scaledThickness = (float) Math.max(
                MIN_THICKNESS,
                cfg.thickness * NEAR_DIST / Math.max(NEAR_DIST, distance)
        );

        float a = cfg.alpha / 255f;

        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glLineWidth(scaledThickness);

        if (cfg.gradientEnabled) {
            float tr  = cfg.red         / 255f;
            float tg  = cfg.green       / 255f;
            float tb  = cfg.blue        / 255f;
            float br  = cfg.bottomRed   / 255f;
            float bg  = cfg.bottomGreen / 255f;
            float bb2 = cfg.bottomBlue  / 255f;

            GL11.glShadeModel(GL11.GL_SMOOTH);
            GL11.glBegin(GL11.GL_LINES);

            // Bottom face — bottom color
            GL11.glColor4f(br, bg, bb2, a);
            GL11.glVertex3d(x0, y0, z0);  GL11.glVertex3d(x1, y0, z0);
            GL11.glVertex3d(x1, y0, z0);  GL11.glVertex3d(x1, y0, z1);
            GL11.glVertex3d(x1, y0, z1);  GL11.glVertex3d(x0, y0, z1);
            GL11.glVertex3d(x0, y0, z1);  GL11.glVertex3d(x0, y0, z0);

            // Top face — top color
            GL11.glColor4f(tr, tg, tb, a);
            GL11.glVertex3d(x0, y1, z0);  GL11.glVertex3d(x1, y1, z0);
            GL11.glVertex3d(x1, y1, z0);  GL11.glVertex3d(x1, y1, z1);
            GL11.glVertex3d(x1, y1, z1);  GL11.glVertex3d(x0, y1, z1);
            GL11.glVertex3d(x0, y1, z1);  GL11.glVertex3d(x0, y1, z0);

            // Vertical edges — gradient from bottom color to top color
            GL11.glColor4f(br, bg, bb2, a);  GL11.glVertex3d(x0, y0, z0);
            GL11.glColor4f(tr, tg, tb,  a);  GL11.glVertex3d(x0, y1, z0);

            GL11.glColor4f(br, bg, bb2, a);  GL11.glVertex3d(x1, y0, z0);
            GL11.glColor4f(tr, tg, tb,  a);  GL11.glVertex3d(x1, y1, z0);

            GL11.glColor4f(br, bg, bb2, a);  GL11.glVertex3d(x1, y0, z1);
            GL11.glColor4f(tr, tg, tb,  a);  GL11.glVertex3d(x1, y1, z1);

            GL11.glColor4f(br, bg, bb2, a);  GL11.glVertex3d(x0, y0, z1);
            GL11.glColor4f(tr, tg, tb,  a);  GL11.glVertex3d(x0, y1, z1);

            GL11.glEnd();
        } else {
            float r = cfg.red   / 255f;
            float g = cfg.green / 255f;
            float b = cfg.blue  / 255f;

            GL11.glColor4f(r, g, b, a);
            GL11.glBegin(GL11.GL_LINES);

            // Bottom face
            GL11.glVertex3d(x0, y0, z0);  GL11.glVertex3d(x1, y0, z0);
            GL11.glVertex3d(x1, y0, z0);  GL11.glVertex3d(x1, y0, z1);
            GL11.glVertex3d(x1, y0, z1);  GL11.glVertex3d(x0, y0, z1);
            GL11.glVertex3d(x0, y0, z1);  GL11.glVertex3d(x0, y0, z0);

            // Top face
            GL11.glVertex3d(x0, y1, z0);  GL11.glVertex3d(x1, y1, z0);
            GL11.glVertex3d(x1, y1, z0);  GL11.glVertex3d(x1, y1, z1);
            GL11.glVertex3d(x1, y1, z1);  GL11.glVertex3d(x0, y1, z1);
            GL11.glVertex3d(x0, y1, z1);  GL11.glVertex3d(x0, y1, z0);

            // Four vertical edges
            GL11.glVertex3d(x0, y0, z0);  GL11.glVertex3d(x0, y1, z0);
            GL11.glVertex3d(x1, y0, z0);  GL11.glVertex3d(x1, y1, z0);
            GL11.glVertex3d(x1, y0, z1);  GL11.glVertex3d(x1, y1, z1);
            GL11.glVertex3d(x0, y0, z1);  GL11.glVertex3d(x0, y1, z1);

            GL11.glEnd();
        }

        GL11.glPopAttrib();
    }
}
