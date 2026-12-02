package client.ui.clickgui.component;

import client.module.Module;
import client.module.impl.client.ClickGuiModule;
import client.ui.Theme;
import client.util.RenderUtil;
import org.lwjgl.input.Keyboard;

/**
 * Click to listen, then press a key. ESC cancels, DELETE or BACKSPACE unbinds.
 * The ClickGUI module can't be unbound, or there would be no way back into the menu.
 */
public final class KeybindComponent extends SettingComponent {

    private final Module module;
    private boolean listening;

    public KeybindComponent(Module module) {
        this.module = module;
    }

    @Override
    public float getHeight() {
        return 14;
    }

    @Override
    public boolean isVisible() {
        return true;
    }

    @Override
    protected void draw(float mouseX, float mouseY) {
        boolean hover = hovered(mouseX, mouseY);
        RenderUtil.text("Bind", x + 4, textY(), hover ? Theme.TEXT : Theme.TEXT_DIM, false);
        String text;
        if (listening) {
            int dots = (int) (System.currentTimeMillis() / 300 % 4);
            text = "Press a key" + "...".substring(0, dots);
        } else {
            text = keyName(module.getKey());
        }
        float pillWidth = RenderUtil.width(text) + 8;
        float pillX = x + width - 4 - pillWidth;
        RenderUtil.roundedRect(pillX, y + 2, pillWidth, getHeight() - 4, 3, listening ? 0x40FFFFFF : 0x1EFFFFFF);
        RenderUtil.text(text, pillX + 4, textY(), listening ? Theme.gradient(0) : Theme.TEXT, false);
    }

    @Override
    public boolean mouseClicked(float mouseX, float mouseY, int button) {
        if (button == 0 && hovered(mouseX, mouseY)) {
            listening = !listening;
            return true;
        }
        return false;
    }

    @Override
    public boolean keyTyped(char character, int key) {
        if (!listening) {
            return false;
        }
        listening = false;
        if (key == Keyboard.KEY_ESCAPE) {
            return true;
        }
        if (key == Keyboard.KEY_DELETE || key == Keyboard.KEY_BACK) {
            if (!(module instanceof ClickGuiModule)) {
                module.setKey(Keyboard.KEY_NONE);
            }
            return true;
        }
        module.setKey(key);
        return true;
    }

    @Override
    public void reset() {
        listening = false;
    }

    private static String keyName(int key) {
        if (key == Keyboard.KEY_NONE) {
            return "None";
        }
        String name = Keyboard.getKeyName(key);
        return name == null ? "#" + key : name;
    }
}
