package com.day.betterexperience.client.hivetracker;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.AxisAlignedBB;

import org.lwjgl.opengl.GL11;

import com.day.betterexperience.client.hivetracker.HiveScanner.Target;

final class HiveOverlay {

    private static final int MAX_MARKERS = 32;
    private static final int BACKGROUND = 0xAC101018;
    private static final int ATTRIBUTES = GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT
        | GL11.GL_LINE_BIT
        | GL11.GL_DEPTH_BUFFER_BIT
        | GL11.GL_COLOR_BUFFER_BIT
        | GL11.GL_TEXTURE_BIT;

    private HiveOverlay() {}

    static void drawMarkers(Minecraft mc, List<Target> matches, boolean nearestOnly) {
        if (matches.isEmpty()) return;
        GL11.glPushAttrib(ATTRIBUTES);
        try {
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glDepthMask(false);
            GL11.glDisable(GL11.GL_FOG);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_CULL_FACE);

            // Draw the closest marker last, on top of any overlapping labels.
            int count = nearestOnly ? 1 : Math.min(matches.size(), MAX_MARKERS);
            for (int i = count - 1; i >= 0; i--) {
                Target target = matches.get(i);
                double x = target.x - RenderManager.renderPosX;
                double y = target.y - RenderManager.renderPosY;
                double z = target.z - RenderManager.renderPosZ;
                GL11.glDisable(GL11.GL_TEXTURE_2D);
                GL11.glLineWidth(i == 0 ? 2.5F : 1.5F);
                RenderGlobal.drawOutlinedBoundingBox(
                    AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1),
                    target.type.color);
                GL11.glEnable(GL11.GL_TEXTURE_2D);
                drawLabel(mc.fontRenderer, target, x + 0.5, y + 1.15, z + 0.5);
            }
        } finally {
            GL11.glPopAttrib();
        }
    }

    private static void drawLabel(FontRenderer font, Target target, double x, double y, double z) {
        float scale = (float) Math.max(0.018, Math.sqrt(target.distanceSq) * 0.002);
        String label = label(target);
        int left = -font.getStringWidth(label) / 2;
        GL11.glPushMatrix();
        try {
            GL11.glTranslated(x, y, z);
            GL11.glRotatef(-RenderManager.instance.playerViewY, 0, 1, 0);
            GL11.glRotatef(RenderManager.instance.playerViewX, 1, 0, 0);
            GL11.glScalef(-scale, -scale, scale);
            Gui.drawRect(left - 3, -13, -left + 3, -1, BACKGROUND);
            font.drawString(label, left, -11, target.type.color);
        } finally {
            GL11.glPopMatrix();
        }
    }

    private static String label(Target target) {
        return target.type.displayName() + "  " + Math.round(Math.sqrt(target.distanceSq)) + " m";
    }

    static void drawHud(Minecraft mc, ScaledResolution resolution, HiveScanner scanner, HiveSettings options,
        KeyBinding settings) {
        FontRenderer font = mc.fontRenderer;
        int cy = resolution.getScaledHeight() / 2;
        GL11.glPushAttrib(ATTRIBUTES);
        try {
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glDepthMask(false);
            if (scanner.matches.isEmpty()) {
                String status;
                if (options.selected.isEmpty()) {
                    status = I18n
                        .format("hivetracker.hud.unselected", GameSettings.getKeyDisplayString(settings.getKeyCode()));
                } else {
                    status = I18n.format(scanner.isScanning() ? "hivetracker.hud.scanning" : "hivetracker.hud.empty");
                }
                Gui.drawRect(5, cy - 8, 15 + font.getStringWidth(status), cy + 8, BACKGROUND);
                font.drawStringWithShadow(status, 10, cy - 4, 0xFFE36F);
                return;
            }

            Target nearest = scanner.matches.get(0);
            String title = I18n.format("hivetracker.hud.target", label(nearest), scanner.matches.size());
            String coords = "X " + nearest.x + "  Y " + nearest.y + "  Z " + nearest.z;
            int width = Math.max(font.getStringWidth(title), font.getStringWidth(coords));
            Gui.drawRect(5, cy - 14, 32 + width, cy + 14, BACKGROUND);
            font.drawStringWithShadow(title, 27, cy - 10, nearest.type.color);
            font.drawStringWithShadow(coords, 27, cy + 2, 0xFFFFFF);
            drawArrow(nearest, cy);
        } finally {
            GL11.glPopAttrib();
        }
    }

    private static void drawArrow(Target target, int cy) {
        double dx = target.x + 0.5 - RenderManager.renderPosX;
        double dz = target.z + 0.5 - RenderManager.renderPosZ;
        float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz)) - RenderManager.instance.playerViewY;
        GL11.glPushMatrix();
        try {
            GL11.glTranslatef(16, cy, 0);
            GL11.glRotatef(yaw, 0, 0, 1);
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL11.glDisable(GL11.GL_CULL_FACE);
            Tessellator tessellator = Tessellator.instance;
            tessellator.startDrawing(GL11.GL_TRIANGLE_FAN);
            tessellator.setColorOpaque_I(target.type.color);
            tessellator.addVertex(0, -7, 0);
            tessellator.addVertex(5, 5, 0);
            tessellator.addVertex(0, 2, 0);
            tessellator.addVertex(-5, 5, 0);
            tessellator.draw();
        } finally {
            GL11.glPopMatrix();
        }
    }
}
