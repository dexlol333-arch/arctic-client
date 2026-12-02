package client.module;

import client.core.event.Subscribe;
import client.core.event.events.Render2DEvent;
import client.ui.hud.HudEditorScreen;
import client.util.RenderUtil;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.input.Keyboard;

/**
 * A draggable HUD element. Subclasses draw at (getX(), getY()) and must set width/height
 * every frame so the HUD editor knows the hit box.
 */
public abstract class HudModule extends Module {

    private float x;
    private float y;
    /** False until the first frame or a loaded config places the element. */
    private boolean positioned;

    protected float width;
    protected float height;

    protected HudModule(String name, String description, boolean enabledByDefault) {
        super(name, description, Category.HUD, Keyboard.KEY_NONE, enabledByDefault);
        setVisibleInArrayList(false);
    }

    @Subscribe
    public final void onRender2D(Render2DEvent event) {
        if (mc.currentScreen instanceof HudEditorScreen) {
            return; // the editor draws every element itself, with hit boxes
        }
        if (mc.gameSettings.showDebugInfo && hideInDebugScreen()) {
            return;
        }
        draw(event.getResolution(), event.getPartialTicks(), false);
    }

    public final void draw(ScaledResolution resolution, float partialTicks, boolean editor) {
        if (!positioned) {
            float[] position = defaultPosition(resolution);
            setPosition(position[0], position[1]);
        }
        clamp(resolution);
        GlStateManager.pushMatrix();
        render(resolution, partialTicks, editor);
        GlStateManager.popMatrix();
        RenderUtil.resetColor();
        GlStateManager.enableTexture2D();
    }

    /**
     * @param editor true while the HUD editor is open: draw a preview even if there is no live data.
     */
    protected abstract void render(ScaledResolution resolution, float partialTicks, boolean editor);

    protected abstract float[] defaultPosition(ScaledResolution resolution);

    protected boolean hideInDebugScreen() {
        return true;
    }

    public void clamp(ScaledResolution resolution) {
        float maxX = Math.max(0, resolution.getScaledWidth() - width);
        float maxY = Math.max(0, resolution.getScaledHeight() - height);
        x = Math.max(0, Math.min(maxX, x));
        y = Math.max(0, Math.min(maxY, y));
    }

    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
        this.positioned = true;
    }

    public boolean isPositioned() {
        return positioned;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public float getWidth() {
        return width;
    }

    public float getHeight() {
        return height;
    }

    protected boolean isRightAligned(ScaledResolution resolution) {
        return x + width / 2f > resolution.getScaledWidth() / 2f;
    }
}
