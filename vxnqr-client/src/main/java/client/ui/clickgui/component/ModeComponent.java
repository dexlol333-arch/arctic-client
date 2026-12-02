package client.ui.clickgui.component;

import client.module.setting.ModeSetting;
import client.ui.Theme;
import client.util.RenderUtil;

/** Left click: next mode. Right click: previous mode. */
public final class ModeComponent extends SettingComponent {

    private final ModeSetting setting;

    public ModeComponent(ModeSetting setting) {
        this.setting = setting;
    }

    @Override
    public float getHeight() {
        return 14;
    }

    @Override
    public boolean isVisible() {
        return setting.isVisible();
    }

    @Override
    protected void draw(float mouseX, float mouseY) {
        boolean hover = hovered(mouseX, mouseY);
        RenderUtil.text(setting.getName(), x + 4, textY(), hover ? Theme.TEXT : Theme.TEXT_DIM, false);
        String mode = setting.get();
        float modeWidth = RenderUtil.width(mode) + 8;
        float pillX = x + width - 4 - modeWidth;
        RenderUtil.roundedRect(pillX, y + 2, modeWidth, getHeight() - 4, 3, hover ? 0x30FFFFFF : 0x1EFFFFFF);
        RenderUtil.text(mode, pillX + 4, textY(), Theme.gradient(0), false);
    }

    @Override
    public boolean mouseClicked(float mouseX, float mouseY, int button) {
        if ((button == 0 || button == 1) && hovered(mouseX, mouseY)) {
            setting.cycle(button == 0);
            return true;
        }
        return false;
    }
}
