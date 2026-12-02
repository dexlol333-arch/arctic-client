package client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * 2D primitives in GUI-scaled coordinates. Every shape restores texture/blend/alpha state and
 * resets the GlStateManager colour cache, because vertex colours bypass that cache.
 *
 * Vertex order follows Gui.drawRect (bottom-left, bottom-right, top-right, top-left) so shapes
 * survive face culling if it is enabled.
 */
public final class RenderUtil {

    private static final Minecraft mc = Minecraft.getMinecraft();
    private static final int CORNER_SEGMENTS = 8;
    private static final Deque<int[]> SCISSOR_STACK = new ArrayDeque<>();

    private RenderUtil() {
    }

    // ------------------------------------------------------------------ state

    private static void begin() {
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.disableAlpha();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.shadeModel(GL11.GL_SMOOTH);
    }

    private static void end() {
        GlStateManager.shadeModel(GL11.GL_FLAT);
        GlStateManager.enableAlpha();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        resetColor();
    }

    public static void resetColor() {
        GlStateManager.resetColor();
        GlStateManager.color(1f, 1f, 1f, 1f);
    }

    private static void vertex(WorldRenderer renderer, double x, double y, int color) {
        renderer.pos(x, y, 0).color((color >> 16) & 255, (color >> 8) & 255, color & 255, (color >>> 24) & 255).endVertex();
    }

    // ------------------------------------------------------------------ rectangles

    public static void rect(float x, float y, float w, float h, int color) {
        quad(x, y, w, h, color, color, color, color);
    }

    public static void gradientH(float x, float y, float w, float h, int left, int right) {
        quad(x, y, w, h, left, right, right, left);
    }

    public static void gradientV(float x, float y, float w, float h, int top, int bottom) {
        quad(x, y, w, h, top, top, bottom, bottom);
    }

    private static void quad(float x, float y, float w, float h, int topLeft, int topRight, int bottomRight, int bottomLeft) {
        if (w <= 0 || h <= 0) {
            return;
        }
        begin();
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer renderer = tessellator.getWorldRenderer();
        renderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        vertex(renderer, x, y + h, bottomLeft);
        vertex(renderer, x + w, y + h, bottomRight);
        vertex(renderer, x + w, y, topRight);
        vertex(renderer, x, y, topLeft);
        tessellator.draw();
        end();
    }

    // ------------------------------------------------------------------ rounded shapes

    public static void roundedRect(float x, float y, float w, float h, float radius, int color) {
        rounded(x, y, w, h, radius, radius, radius, radius, color, color);
    }

    public static void roundedGradient(float x, float y, float w, float h, float radius, int left, int right) {
        rounded(x, y, w, h, radius, radius, radius, radius, left, right);
    }

    /** Rounded top corners only, square bottom (panel headers). */
    public static void roundedTop(float x, float y, float w, float h, float radius, int left, int right) {
        rounded(x, y, w, h, radius, radius, 0, 0, left, right);
    }

    public static void circle(float centerX, float centerY, float radius, int color) {
        roundedRect(centerX - radius, centerY - radius, radius * 2, radius * 2, radius, color);
    }

    /** Filled rounded rectangle with a horizontal colour gradient. Radii: top-left, top-right, bottom-right, bottom-left. */
    public static void rounded(float x, float y, float w, float h, float rTL, float rTR, float rBR, float rBL, int left, int right) {
        if (w <= 0 || h <= 0) {
            return;
        }
        float[] points = outline(x, y, w, h, rTL, rTR, rBR, rBL);
        begin();
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer renderer = tessellator.getWorldRenderer();
        renderer.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION_COLOR);
        vertex(renderer, x + w / 2f, y + h / 2f, ColorUtil.interpolate(left, right, 0.5));
        for (int i = 0; i < points.length; i += 2) {
            vertex(renderer, points[i], points[i + 1], ColorUtil.interpolate(left, right, (points[i] - x) / w));
        }
        vertex(renderer, points[0], points[1], ColorUtil.interpolate(left, right, (points[0] - x) / w));
        tessellator.draw();
        end();
    }

    public static void roundedOutline(float x, float y, float w, float h, float radius, float lineWidth, int color) {
        if (w <= 0 || h <= 0) {
            return;
        }
        float[] points = outline(x, y, w, h, radius, radius, radius, radius);
        begin();
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        GL11.glHint(GL11.GL_LINE_SMOOTH_HINT, GL11.GL_NICEST);
        GL11.glLineWidth(lineWidth);
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer renderer = tessellator.getWorldRenderer();
        renderer.begin(GL11.GL_LINE_LOOP, DefaultVertexFormats.POSITION_COLOR);
        for (int i = 0; i < points.length; i += 2) {
            vertex(renderer, points[i], points[i + 1], color);
        }
        tessellator.draw();
        GL11.glLineWidth(1f);
        GL11.glDisable(GL11.GL_LINE_SMOOTH);
        end();
    }

    /** Polygon outline, counter-clockwise on screen: bottom-left, bottom-right, top-right, top-left corner. */
    private static float[] outline(float x, float y, float w, float h, float rTL, float rTR, float rBR, float rBL) {
        float max = Math.min(w, h) / 2f;
        rTL = clamp(rTL, max);
        rTR = clamp(rTR, max);
        rBR = clamp(rBR, max);
        rBL = clamp(rBL, max);
        float[] points = new float[4 * (CORNER_SEGMENTS + 1) * 2];
        int i = 0;
        // Screen y points down, so decreasing angles walk counter-clockwise on screen.
        i = arc(points, i, x + rBL, y + h - rBL, rBL, 180, 90);
        i = arc(points, i, x + w - rBR, y + h - rBR, rBR, 90, 0);
        i = arc(points, i, x + w - rTR, y + rTR, rTR, 0, -90);
        arc(points, i, x + rTL, y + rTL, rTL, -90, -180);
        return points;
    }

    private static int arc(float[] points, int index, float centerX, float centerY, float radius, float fromDeg, float toDeg) {
        for (int s = 0; s <= CORNER_SEGMENTS; s++) {
            double angle = Math.toRadians(fromDeg + (toDeg - fromDeg) * s / (double) CORNER_SEGMENTS);
            points[index++] = (float) (centerX + Math.cos(angle) * radius);
            points[index++] = (float) (centerY + Math.sin(angle) * radius);
        }
        return index;
    }

    private static float clamp(float radius, float max) {
        return Math.max(0f, Math.min(max, radius));
    }

    // ------------------------------------------------------------------ scissor

    /** Clip to a GUI-scaled rectangle, intersected with any active clip. Always pair with popScissor. */
    public static void pushScissor(float x, float y, float w, float h) {
        int factor = new ScaledResolution(mc).getScaleFactor();
        int left = (int) Math.floor(x * factor);
        int bottom = (int) Math.floor(mc.displayHeight - (y + h) * factor);
        int[] box = {left, bottom, Math.max(0, (int) Math.ceil(w * factor)), Math.max(0, (int) Math.ceil(h * factor))};
        int[] parent = SCISSOR_STACK.peek();
        if (parent != null) {
            box = intersect(parent, box);
        }
        SCISSOR_STACK.push(box);
        applyScissor(box);
    }

    public static void popScissor() {
        if (SCISSOR_STACK.isEmpty()) {
            return;
        }
        SCISSOR_STACK.pop();
        int[] parent = SCISSOR_STACK.peek();
        if (parent == null) {
            GL11.glDisable(GL11.GL_SCISSOR_TEST);
        } else {
            applyScissor(parent);
        }
    }

    private static void applyScissor(int[] box) {
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(box[0], box[1], box[2], box[3]);
    }

    private static int[] intersect(int[] a, int[] b) {
        int x1 = Math.max(a[0], b[0]);
        int y1 = Math.max(a[1], b[1]);
        int x2 = Math.min(a[0] + a[2], b[0] + b[2]);
        int y2 = Math.min(a[1] + a[3], b[1] + b[3]);
        return new int[]{x1, y1, Math.max(0, x2 - x1), Math.max(0, y2 - y1)};
    }

    // ------------------------------------------------------------------ text

    /**
     * Draws text with blending so alpha works. Text with alpha below 10 is skipped, because
     * FontRenderer treats near-zero alpha as fully opaque.
     */
    public static float text(String text, float x, float y, int color, boolean shadow) {
        if (text == null || text.isEmpty() || ((color >>> 24) & 255) < 10) {
            return x;
        }
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        int end = mc.fontRendererObj.drawString(text, x, y, color, shadow);
        GlStateManager.disableBlend();
        return end;
    }

    public static float centeredText(String text, float centerX, float y, int color, boolean shadow) {
        return text(text, centerX - width(text) / 2f, y, color, shadow);
    }

    public static int width(String text) {
        return text == null ? 0 : mc.fontRendererObj.getStringWidth(text);
    }

    public static int fontHeight() {
        return mc.fontRendererObj.FONT_HEIGHT;
    }

    public static boolean inside(float mouseX, float mouseY, float x, float y, float w, float h) {
        return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
    }
}
