package client.ui.clickgui;

import client.module.Module;
import client.module.setting.BooleanSetting;
import client.module.setting.ModeSetting;
import client.module.setting.NumberSetting;
import client.module.setting.Setting;
import client.ui.Theme;
import client.ui.clickgui.component.BooleanComponent;
import client.ui.clickgui.component.KeybindComponent;
import client.ui.clickgui.component.ModeComponent;
import client.ui.clickgui.component.SettingComponent;
import client.ui.clickgui.component.SliderComponent;
import client.util.Animation;
import client.util.ColorUtil;
import client.util.RenderUtil;

import java.util.ArrayList;
import java.util.List;

/** Module row. Left click toggles, right click expands its settings. */
final class ModuleButton {

    static final float HEIGHT = 16;

    private final Module module;
    private final List<SettingComponent> components = new ArrayList<>();
    private final Animation hover = new Animation();
    private final Animation enabled = new Animation();
    private final Animation expand = new Animation();
    private boolean expanded;

    private float x;
    private float y;
    private float width;

    ModuleButton(Module module) {
        this.module = module;
        for (Setting<?> setting : module.getSettings()) {
            if (setting instanceof BooleanSetting) {
                components.add(new BooleanComponent((BooleanSetting) setting));
            } else if (setting instanceof NumberSetting) {
                components.add(new SliderComponent((NumberSetting) setting));
            } else if (setting instanceof ModeSetting) {
                components.add(new ModeComponent((ModeSetting) setting));
            }
        }
        components.add(new KeybindComponent(module));
        enabled.set(module.isEnabled() ? 1 : 0);
    }

    Module getModule() {
        return module;
    }

    private float settingsHeight() {
        float total = 0;
        for (SettingComponent component : components) {
            if (component.isVisible()) {
                total += component.getHeight();
            }
        }
        return total + 2;
    }

    float getHeight() {
        return HEIGHT + settingsHeight() * (float) expand.get();
    }

    void render(float x, float y, float width, float mouseX, float mouseY) {
        this.x = x;
        this.y = y;
        this.width = width;
        double hoverT = hover.update(isOverRow(mouseX, mouseY) ? 1 : 0, 18);
        double enabledT = enabled.update(module.isEnabled() ? 1 : 0, 14);
        double expandT = expand.update(expanded ? 1 : 0, 14);

        if (enabledT > 0.01) {
            RenderUtil.roundedGradient(x + 3, y + 1, width - 6, HEIGHT - 2, 4,
                    ColorUtil.fade(Theme.accentA(), enabledT * 0.85), ColorUtil.fade(Theme.accentB(), enabledT * 0.85));
        }
        if (hoverT > 0.01) {
            RenderUtil.roundedRect(x + 3, y + 1, width - 6, HEIGHT - 2, 4, ColorUtil.fade(Theme.ROW_HOVER, hoverT));
        }
        float textY = y + (HEIGHT - RenderUtil.fontHeight()) / 2f + 1;
        RenderUtil.text(module.getName(), x + 8, textY, ColorUtil.interpolate(Theme.TEXT_DIM, 0xFFFFFFFF, enabledT), true);
        RenderUtil.text(expanded ? "-" : "+", x + width - 12, textY, Theme.TEXT_DIM, false);

        if (expandT > 0.01) {
            float visibleHeight = settingsHeight() * (float) expandT;
            ClickGuiScreen.pushScissor(x, y + HEIGHT, width, visibleHeight);
            RenderUtil.rect(x + 3, y + HEIGHT, width - 6, visibleHeight, 0x18000000);
            float cy = y + HEIGHT + 1;
            for (SettingComponent component : components) {
                if (!component.isVisible()) {
                    continue;
                }
                component.render(x + 4, cy, width - 8, mouseX, mouseY);
                cy += component.getHeight();
            }
            RenderUtil.popScissor();
        }
    }

    boolean isOverRow(float mouseX, float mouseY) {
        return RenderUtil.inside(mouseX, mouseY, x, y, width, HEIGHT);
    }

    boolean mouseClicked(float mouseX, float mouseY, int button) {
        if (isOverRow(mouseX, mouseY)) {
            if (button == 0) {
                module.toggle();
            } else if (button == 1) {
                expanded = !expanded;
            }
            return true;
        }
        // Only interact with settings that are actually fully shown.
        if (expanded && expand.get() > 0.95 && RenderUtil.inside(mouseX, mouseY, x, y + HEIGHT, width, settingsHeight())) {
            for (SettingComponent component : components) {
                if (component.isVisible() && component.mouseClicked(mouseX, mouseY, button)) {
                    return true;
                }
            }
            return true;
        }
        return false;
    }

    void mouseReleased(float mouseX, float mouseY, int button) {
        for (SettingComponent component : components) {
            component.mouseReleased(mouseX, mouseY, button);
        }
    }

    boolean keyTyped(char character, int key) {
        for (SettingComponent component : components) {
            if (component.keyTyped(character, key)) {
                return true;
            }
        }
        return false;
    }

    void reset() {
        for (SettingComponent component : components) {
            component.reset();
        }
    }
}
