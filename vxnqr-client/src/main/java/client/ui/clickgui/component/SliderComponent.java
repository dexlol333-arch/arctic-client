package client.ui.clickgui.component;

import client.module.setting.NumberSetting;
import client.ui.Theme;
import client.util.Animation;
import client.util.RenderUtil;
import org.lwjgl.input.Mouse;

public final class SliderComponent extends SettingComponent {

    private final NumberSetting setting;
    private final Animation fill = new Animation();
    private boolean dragging;

    public SliderComponent(NumberSetting setting) {
        this.setting = setting;
        fill.set(setting.getPercent());
    }

    @Override
    public float getHeight() {
        return 22;
    }

    @Override
    public boolean isVisible() {
        return setting.isVisible();
    }

    @Override
    protected void draw(float mouseX, float mouseY) {
        float trackX = x + 4;
        float trackW = width - 8;
        if (dragging) {
            if (!Mouse.isButtonDown(0)) {
                dragging = false; // released outside the window
            } else {
                double percent = Math.max(0, Math.min(1, (mouseX - trackX) / trackW));
                setting.set(setting.getMin() + percent * (setting.getMax() - setting.getMin()));
            }
        }
        boolean hover = hovered(mouseX, mouseY) || dragging;
        RenderUtil.text(setting.getName(), x + 4, y + 3, hover ? Theme.TEXT : Theme.TEXT_DIM, false);
        String value = setting.format();
        RenderUtil.text(value, x + width - 4 - RenderUtil.width(value), y + 3, Theme.TEXT, false);

        double t = fill.update(setting.getPercent(), 20);
        float trackY = y + 15;
        RenderUtil.roundedRect(trackX, trackY, trackW, 3, 1.5f, Theme.TRACK);
        float filled = (float) (trackW * t);
        RenderUtil.roundedGradient(trackX, trackY, Math.max(3, filled), 3, 1.5f, Theme.accentA(), Theme.accentB());
        RenderUtil.circle(trackX + filled, trackY + 1.5f, hover ? 3.5f : 3f, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(float mouseX, float mouseY, int button) {
        if (button == 0 && hovered(mouseX, mouseY)) {
            dragging = true;
            return true;
        }
        return false;
    }

    @Override
    public void mouseReleased(float mouseX, float mouseY, int button) {
        dragging = false;
    }

    @Override
    public void reset() {
        dragging = false;
    }
}
