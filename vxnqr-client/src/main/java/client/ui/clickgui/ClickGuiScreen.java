package client.ui.clickgui;

import client.core.Client;
import client.module.Category;
import client.module.Module;
import client.module.impl.client.ClickGuiModule;
import client.ui.Glass;
import client.ui.Theme;
import client.ui.hud.HudEditorScreen;
import client.util.Animation;
import client.util.BlurUtil;
import client.util.ColorUtil;
import client.util.RenderUtil;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Glass ClickGUI: one panel per category, scale-in open animation, optional world blur,
 * mouse-wheel scrolling, module description tooltips and an "Edit HUD" button.
 */
public final class ClickGuiScreen extends GuiScreen {

    private static final float OPEN_SCALE_FROM = 0.92f;

    /** Current open-animation transform, used to map GUI coords to scissor coords. */
    private static float scale = 1f;
    private static float centerX;
    private static float centerY;

    private final List<Panel> panels = new ArrayList<>();
    private final Animation openAnimation = new Animation();

    private Panel dragging;
    private float dragOffsetX;
    private float dragOffsetY;

    private float hudButtonX;
    private float hudButtonY;
    private float hudButtonW;
    private float hudButtonH;

    public ClickGuiScreen() {
        float x = 10;
        for (Category category : Category.values()) {
            List<Module> modules = Client.INSTANCE.getModuleManager().getByCategory(category);
            if (modules.isEmpty()) {
                continue;
            }
            Panel panel = new Panel(category, modules, x, 12);
            float[] saved = Client.INSTANCE.getConfigManager().getPanelPosition(category.name());
            if (saved != null) {
                panel.setPosition(saved[0], saved[1]);
            }
            panels.add(panel);
            x += Panel.WIDTH + 8;
        }
    }

    @Override
    public void initGui() {
        openAnimation.set(0);
        dragging = null;
        ClickGuiModule settings = Client.INSTANCE.getModuleManager().get(ClickGuiModule.class);
        if (settings != null && settings.isBlur()) {
            BlurUtil.enable();
        }
    }

    @Override
    public void onGuiClosed() {
        BlurUtil.disable();
        dragging = null;
        for (Panel panel : panels) {
            panel.reset();
            Client.INSTANCE.getConfigManager().setPanelPosition(panel.getCategory().name(), panel.getX(), panel.getY());
        }
        Client.INSTANCE.getConfigManager().save();
        scale = 1f;
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    // ------------------------------------------------------------------ rendering

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        double t = openAnimation.update(1, 12);
        RenderUtil.rect(0, 0, width, height, ColorUtil.rgba(0, 0, 0, (int) (60 * t)));

        scale = (float) (OPEN_SCALE_FROM + (1 - OPEN_SCALE_FROM) * t);
        centerX = width / 2f;
        centerY = height / 2f;
        float localX = toLocalX(mouseX);
        float localY = toLocalY(mouseY);

        if (dragging != null) {
            dragging.setPosition(localX - dragOffsetX, localY - dragOffsetY);
        }

        GlStateManager.pushMatrix();
        GlStateManager.translate(centerX, centerY, 0);
        GlStateManager.scale(scale, scale, 1);
        GlStateManager.translate(-centerX, -centerY, 0);
        for (Panel panel : panels) {
            panel.render(localX, localY);
        }
        GlStateManager.popMatrix();

        drawHudButton(mouseX, mouseY);
        drawTooltip(localX, localY, mouseX, mouseY);
        RenderUtil.resetColor();
    }

    private void drawHudButton(int mouseX, int mouseY) {
        String label = "Edit HUD";
        hudButtonW = RenderUtil.width(label) + 20;
        hudButtonH = 18;
        hudButtonX = width / 2f - hudButtonW / 2f;
        hudButtonY = height - hudButtonH - 10;
        boolean hover = RenderUtil.inside(mouseX, mouseY, hudButtonX, hudButtonY, hudButtonW, hudButtonH);
        Glass.panel(hudButtonX, hudButtonY, hudButtonW, hudButtonH, hudButtonH / 2f);
        if (hover) {
            RenderUtil.roundedGradient(hudButtonX, hudButtonY, hudButtonW, hudButtonH, hudButtonH / 2f,
                    ColorUtil.withAlpha(Theme.accentA(), 0x90), ColorUtil.withAlpha(Theme.accentB(), 0x90));
        }
        RenderUtil.centeredText(label, width / 2f, hudButtonY + (hudButtonH - RenderUtil.fontHeight()) / 2f + 1, Theme.TEXT, true);
    }

    private void drawTooltip(float localX, float localY, int mouseX, int mouseY) {
        if (dragging != null) {
            return;
        }
        Module hovered = null;
        for (int i = panels.size() - 1; i >= 0 && hovered == null; i--) {
            Panel panel = panels.get(i);
            if (panel.isOver(localX, localY)) {
                hovered = panel.hoveredModule(localX, localY);
                break; // top-most panel under the cursor wins
            }
        }
        if (hovered == null || hovered.getDescription() == null || hovered.getDescription().isEmpty()) {
            return;
        }
        String text = hovered.getDescription();
        float w = RenderUtil.width(text) + 10;
        float h = RenderUtil.fontHeight() + 7;
        float x = Math.min(mouseX + 10, width - w - 2);
        float y = Math.min(mouseY + 10, height - h - 2);
        Glass.panel(x, y, w, h, 4);
        RenderUtil.text(text, x + 5, y + 4, Theme.TEXT, true);
    }

    // ------------------------------------------------------------------ input

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) throws IOException {
        if (button == 0 && RenderUtil.inside(mouseX, mouseY, hudButtonX, hudButtonY, hudButtonW, hudButtonH)) {
            mc.displayGuiScreen(new HudEditorScreen(this));
            return;
        }
        float localX = toLocalX(mouseX);
        float localY = toLocalY(mouseY);
        for (int i = panels.size() - 1; i >= 0; i--) {
            Panel panel = panels.get(i);
            if (panel.isOverHeader(localX, localY)) {
                if (button == 0) {
                    dragging = panel;
                    dragOffsetX = localX - panel.getX();
                    dragOffsetY = localY - panel.getY();
                } else if (button == 1) {
                    panel.toggleExpanded();
                }
                bringToFront(panel);
                return;
            }
            if (panel.mouseClicked(localX, localY, button)) {
                bringToFront(panel);
                return;
            }
        }
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        dragging = null;
        float localX = toLocalX(mouseX);
        float localY = toLocalY(mouseY);
        for (Panel panel : panels) {
            panel.mouseReleased(localX, localY, state);
        }
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) {
            float delta = wheel > 0 ? 18 : -18;
            for (Panel panel : panels) {
                panel.setPosition(panel.getX(), panel.getY() + delta);
            }
        }
    }

    @Override
    protected void keyTyped(char character, int key) throws IOException {
        for (Panel panel : panels) {
            if (panel.keyTyped(character, key)) {
                return; // a keybind component consumed it
            }
        }
        ClickGuiModule module = Client.INSTANCE.getModuleManager().get(ClickGuiModule.class);
        if (key == Keyboard.KEY_ESCAPE || (module != null && key == module.getKey())) {
            mc.displayGuiScreen(null);
        }
    }

    // ------------------------------------------------------------------ helpers

    private void bringToFront(Panel panel) {
        panels.remove(panel);
        panels.add(panel);
    }

    private static float toLocalX(float screenX) {
        return (screenX - centerX) / scale + centerX;
    }

    private static float toLocalY(float screenY) {
        return (screenY - centerY) / scale + centerY;
    }

    /** Scissor in panel-local coordinates; applies the open-animation transform first. */
    static void pushScissor(float x, float y, float w, float h) {
        float sx = centerX + (x - centerX) * scale;
        float sy = centerY + (y - centerY) * scale;
        RenderUtil.pushScissor(sx, sy, w * scale, h * scale);
    }
}
