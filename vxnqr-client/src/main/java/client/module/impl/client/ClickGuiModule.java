package client.module.impl.client;

import client.module.Category;
import client.module.Module;
import client.module.setting.BooleanSetting;
import client.module.setting.NumberSetting;
import client.ui.clickgui.ClickGuiScreen;
import org.lwjgl.input.Keyboard;

/** Not a toggle: enabling it opens the ClickGUI and immediately switches itself off again. */
public final class ClickGuiModule extends Module {

    private final BooleanSetting blur = add(new BooleanSetting("Blur", true));
    private final NumberSetting hueA = add(new NumberSetting("Accent Hue A", 265, 0, 360, 1));
    private final NumberSetting hueB = add(new NumberSetting("Accent Hue B", 195, 0, 360, 1));
    private final NumberSetting saturation = add(new NumberSetting("Saturation", 0.6, 0, 1, 0.05));
    private final NumberSetting gradientSpeed = add(new NumberSetting("Gradient Speed", 1.0, 0.1, 3.0, 0.1));

    private ClickGuiScreen screen;

    public ClickGuiModule() {
        super("ClickGUI", "Opens this menu. Theme and blur settings.", Category.CLIENT, Keyboard.KEY_RSHIFT, false);
        setVisibleInArrayList(false);
    }

    @Override
    protected void onEnable() {
        if (mc.thePlayer != null && !(mc.currentScreen instanceof ClickGuiScreen)) {
            if (screen == null) {
                screen = new ClickGuiScreen(); // kept so panel state survives reopening
            }
            mc.displayGuiScreen(screen);
        }
        setEnabled(false);
    }

    public boolean isBlur() {
        return blur.isOn();
    }

    public float getHueA() {
        return hueA.getFloat();
    }

    public float getHueB() {
        return hueB.getFloat();
    }

    public float getSaturation() {
        return saturation.getFloat();
    }

    public double getGradientSpeed() {
        return gradientSpeed.get();
    }
}
