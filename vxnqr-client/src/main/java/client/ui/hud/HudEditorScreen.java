package client.ui.hud;

import client.core.Client;
import client.module.HudModule;
import client.ui.Theme;
import client.util.ColorUtil;
import client.util.RenderUtil;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.input.Keyboard;

import java.util.List;

/**
 * Drag enabled HUD elements. Snaps to screen edges and centre lines; hold SHIFT to disable snapping.
 * ESC returns to the ClickGUI.
 */
public final class HudEditorScreen extends GuiScreen {

    private static final float SNAP = 4;
    private static final float EDGE_MARGIN = 2;

    private final GuiScreen parent;
    private HudModule dragging;
    private float dragOffsetX;
    private float dragOffsetY;
    private boolean snappedX;
    private boolean snappedY;

    public HudEditorScreen(GuiScreen parent) {
        this.parent = parent;
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        ScaledResolution resolution = new ScaledResolution(mc);
        RenderUtil.rect(0, 0, width, height, 0x40000000);

        if (dragging != null) {
            drag(resolution, mouseX, mouseY);
            int guide = ColorUtil.withAlpha(Theme.accentA(), 0x90);
            if (snappedX) {
                RenderUtil.rect(width / 2f - 0.5f, 0, 1, height, guide);
            }
            if (snappedY) {
                RenderUtil.rect(0, height / 2f - 0.5f, width, 1, guide);
            }
        }

        HudModule hovered = elementAt(mouseX, mouseY);
        for (HudModule module : enabledElements()) {
            module.draw(resolution, partialTicks, true);
            boolean active = module == dragging || (dragging == null && module == hovered);
            int outline = active ? Theme.gradient(0) : 0x50FFFFFF;
            RenderUtil.roundedOutline(module.getX() - 2, module.getY() - 2, module.getWidth() + 4, module.getHeight() + 4, 3, 1f, outline);
            if (active) {
                float labelY = module.getY() - 12 < 0 ? module.getY() + module.getHeight() + 4 : module.getY() - 12;
                RenderUtil.text(module.getName(), module.getX(), labelY, Theme.TEXT, true);
            }
        }

        RenderUtil.centeredText("Drag elements  |  SHIFT: no snapping  |  ESC: back", width / 2f, height - 14, Theme.TEXT_DIM, true);
        RenderUtil.resetColor();
    }

    private void drag(ScaledResolution resolution, int mouseX, int mouseY) {
        float w = dragging.getWidth();
        float h = dragging.getHeight();
        float x = mouseX - dragOffsetX;
        float y = mouseY - dragOffsetY;
        snappedX = false;
        snappedY = false;
        if (!Keyboard.isKeyDown(Keyboard.KEY_LSHIFT) && !Keyboard.isKeyDown(Keyboard.KEY_RSHIFT)) {
            float sw = resolution.getScaledWidth();
            float sh = resolution.getScaledHeight();
            if (Math.abs(x - EDGE_MARGIN) < SNAP) {
                x = EDGE_MARGIN;
            } else if (Math.abs(x + w - (sw - EDGE_MARGIN)) < SNAP) {
                x = sw - EDGE_MARGIN - w;
            } else if (Math.abs(x + w / 2f - sw / 2f) < SNAP) {
                x = sw / 2f - w / 2f;
                snappedX = true;
            }
            if (Math.abs(y - EDGE_MARGIN) < SNAP) {
                y = EDGE_MARGIN;
            } else if (Math.abs(y + h - (sh - EDGE_MARGIN)) < SNAP) {
                y = sh - EDGE_MARGIN - h;
            } else if (Math.abs(y + h / 2f - sh / 2f) < SNAP) {
                y = sh / 2f - h / 2f;
                snappedY = true;
            }
        }
        dragging.setPosition(x, y);
        dragging.clamp(resolution);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        if (button != 0) {
            return;
        }
        HudModule module = elementAt(mouseX, mouseY);
        if (module != null) {
            dragging = module;
            dragOffsetX = mouseX - module.getX();
            dragOffsetY = mouseY - module.getY();
        }
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        dragging = null;
        snappedX = false;
        snappedY = false;
    }

    @Override
    protected void keyTyped(char character, int key) {
        if (key == Keyboard.KEY_ESCAPE) {
            mc.displayGuiScreen(parent);
        }
    }

    @Override
    public void onGuiClosed() {
        dragging = null;
        Client.INSTANCE.getConfigManager().save();
    }

    private List<HudModule> enabledElements() {
        List<HudModule> modules = Client.INSTANCE.getModuleManager().getHudModules();
        modules.removeIf(module -> !module.isEnabled());
        return modules;
    }

    /** Top-most (last drawn) element under the cursor, with a 2px grab margin. */
    private HudModule elementAt(int mouseX, int mouseY) {
        List<HudModule> modules = enabledElements();
        for (int i = modules.size() - 1; i >= 0; i--) {
            HudModule module = modules.get(i);
            if (RenderUtil.inside(mouseX, mouseY, module.getX() - 2, module.getY() - 2, module.getWidth() + 4, module.getHeight() + 4)) {
                return module;
            }
        }
        return null;
    }
}
