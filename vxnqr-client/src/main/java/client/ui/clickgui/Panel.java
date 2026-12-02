package client.ui.clickgui;

import client.module.Category;
import client.module.Module;
import client.ui.Glass;
import client.ui.Theme;
import client.util.Animation;
import client.util.ColorUtil;
import client.util.RenderUtil;

import java.util.ArrayList;
import java.util.List;

/** One draggable glass column per category. Right click the header to collapse. */
final class Panel {

    static final float WIDTH = 118;
    static final float HEADER = 20;
    private static final float RADIUS = 6;

    private final Category category;
    private final List<ModuleButton> buttons = new ArrayList<>();
    private final Animation open = new Animation();
    private boolean expanded = true;
    private float x;
    private float y;

    Panel(Category category, List<Module> modules, float x, float y) {
        this.category = category;
        this.x = x;
        this.y = y;
        for (Module module : modules) {
            buttons.add(new ModuleButton(module));
        }
        open.set(1);
    }

    Category getCategory() {
        return category;
    }

    float getX() {
        return x;
    }

    float getY() {
        return y;
    }

    void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }

    void toggleExpanded() {
        expanded = !expanded;
    }

    private float contentHeight() {
        float total = 0;
        for (ModuleButton button : buttons) {
            total += button.getHeight();
        }
        return total + 4;
    }

    private float visibleContentHeight() {
        return contentHeight() * (float) open.get();
    }

    void render(float mouseX, float mouseY) {
        open.update(expanded ? 1 : 0, 14);
        float body = visibleContentHeight();

        Glass.panel(x, y, WIDTH, HEADER + body, RADIUS);
        int left = ColorUtil.withAlpha(Theme.accentA(), 0xD0);
        int right = ColorUtil.withAlpha(Theme.accentB(), 0xD0);
        if (body < 1) {
            RenderUtil.roundedGradient(x, y, WIDTH, HEADER, RADIUS, left, right);
        } else {
            RenderUtil.roundedTop(x, y, WIDTH, HEADER, RADIUS, left, right);
        }
        float textY = y + (HEADER - RenderUtil.fontHeight()) / 2f + 1;
        RenderUtil.text(category.getDisplayName(), x + 7, textY, 0xFFFFFFFF, true);
        String count = Integer.toString(buttons.size());
        RenderUtil.text(count, x + WIDTH - 7 - RenderUtil.width(count), textY, 0xC0FFFFFF, true);

        if (body > 0.5f) {
            ClickGuiScreen.pushScissor(x, y + HEADER, WIDTH, body);
            float cy = y + HEADER + 2;
            for (ModuleButton button : buttons) {
                button.render(x, cy, WIDTH, mouseX, mouseY);
                cy += button.getHeight();
            }
            RenderUtil.popScissor();
        }
    }

    boolean isOverHeader(float mouseX, float mouseY) {
        return RenderUtil.inside(mouseX, mouseY, x, y, WIDTH, HEADER);
    }

    boolean isOver(float mouseX, float mouseY) {
        return RenderUtil.inside(mouseX, mouseY, x, y, WIDTH, HEADER + visibleContentHeight());
    }

    /** @return true if the click landed on this panel (consumed even if no control reacted). */
    boolean mouseClicked(float mouseX, float mouseY, int button) {
        if (!isOver(mouseX, mouseY)) {
            return false;
        }
        if (expanded && open.get() > 0.95) {
            for (ModuleButton moduleButton : buttons) {
                if (moduleButton.mouseClicked(mouseX, mouseY, button)) {
                    break;
                }
            }
        }
        return true;
    }

    void mouseReleased(float mouseX, float mouseY, int button) {
        for (ModuleButton moduleButton : buttons) {
            moduleButton.mouseReleased(mouseX, mouseY, button);
        }
    }

    boolean keyTyped(char character, int key) {
        for (ModuleButton moduleButton : buttons) {
            if (moduleButton.keyTyped(character, key)) {
                return true;
            }
        }
        return false;
    }

    /** Module under the cursor, for the description tooltip. */
    Module hoveredModule(float mouseX, float mouseY) {
        if (!expanded || !isOver(mouseX, mouseY)) {
            return null;
        }
        for (ModuleButton moduleButton : buttons) {
            if (moduleButton.isOverRow(mouseX, mouseY)) {
                return moduleButton.getModule();
            }
        }
        return null;
    }

    void reset() {
        for (ModuleButton moduleButton : buttons) {
            moduleButton.reset();
        }
    }
}
