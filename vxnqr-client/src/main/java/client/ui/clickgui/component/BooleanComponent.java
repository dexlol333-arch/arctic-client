package client.ui.clickgui.component;

import client.module.setting.BooleanSetting;
import client.ui.Theme;
import client.util.Animation;
import client.util.ColorUtil;
import client.util.RenderUtil;

/** Animated pill switch. */
public final class BooleanComponent extends SettingComponent {

    private static final float TRACK_W = 16;
    private static final float TRACK_H = 8;

    private final BooleanSetting setting;
    private final Animation knob = new Animation();

    public BooleanComponent(BooleanSetting setting) {
        this.setting = setting;
        knob.set(setting.isOn() ? 1 : 0);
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
        double t = knob.update(setting.isOn() ? 1 : 0, 16);
        RenderUtil.text(setting.getName(), x + 4, textY(), hovered(mouseX, mouseY) ? Theme.TEXT : Theme.TEXT_DIM, false);

        float trackX = x + width - TRACK_W - 4;
        float trackY = y + (getHeight() - TRACK_H) / 2f;
        RenderUtil.roundedRect(trackX, trackY, TRACK_W, TRACK_H, TRACK_H / 2f, Theme.TRACK);
        if (t > 0.01) {
            RenderUtil.roundedGradient(trackX, trackY, TRACK_W, TRACK_H, TRACK_H / 2f,
                    ColorUtil.fade(Theme.accentA(), t), ColorUtil.fade(Theme.accentB(), t));
        }
        float knobX = (float) (trackX + TRACK_H / 2f + (TRACK_W - TRACK_H) * t);
        RenderUtil.circle(knobX, trackY + TRACK_H / 2f, TRACK_H / 2f - 1, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(float mouseX, float mouseY, int button) {
        if (button == 0 && hovered(mouseX, mouseY)) {
            setting.toggle();
            return true;
        }
        return false;
    }
}
