package client.ui.clickgui.component;

import client.util.RenderUtil;

/**
 * One row inside an expanded module. Layout is recomputed every frame; the last drawn bounds
 * are kept for click handling.
 */
public abstract class SettingComponent {

    protected float x;
    protected float y;
    protected float width;

    public abstract float getHeight();

    public abstract boolean isVisible();

    public final void render(float x, float y, float width, float mouseX, float mouseY) {
        this.x = x;
        this.y = y;
        this.width = width;
        draw(mouseX, mouseY);
    }

    protected abstract void draw(float mouseX, float mouseY);

    /** @return true if the click was consumed. */
    public boolean mouseClicked(float mouseX, float mouseY, int button) {
        return false;
    }

    public void mouseReleased(float mouseX, float mouseY, int button) {
    }

    /** @return true if the key was consumed (stops ESC from closing the GUI). */
    public boolean keyTyped(char character, int key) {
        return false;
    }

    /** Called when the GUI closes, to drop transient state such as drags or key listening. */
    public void reset() {
    }

    protected boolean hovered(float mouseX, float mouseY) {
        return RenderUtil.inside(mouseX, mouseY, x, y, width, getHeight());
    }

    protected float textY() {
        return y + (getHeight() - RenderUtil.fontHeight()) / 2f + 1;
    }
}
