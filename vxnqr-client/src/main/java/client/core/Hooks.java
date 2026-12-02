package client.core;

import client.core.event.events.KeyEvent;
import client.core.event.events.MouseEvent;
import client.core.event.events.Render2DEvent;
import client.core.event.events.TickEvent;
import client.module.impl.render.Crosshair;
import client.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;

/**
 * The only class the patched vanilla sources call into. Every method is a no-op until the
 * client has started, so a hook that fires early (or after a failed start) is harmless.
 */
public final class Hooks {

    private Hooks() {
    }

    /** Minecraft#startGame, last statement. */
    public static void onStart() {
        Client.INSTANCE.start();
    }

    /** Minecraft#shutdownMinecraftApplet, first statement. */
    public static void onShutdown() {
        Client.INSTANCE.stop();
    }

    /** Minecraft#runTick, first statement. 20 Hz, also in menus. */
    public static void onTick() {
        if (!Client.INSTANCE.isStarted()) {
            return;
        }
        Client.INSTANCE.getEventBus().post(new TickEvent());
    }

    /** Minecraft#runTick keyboard loop, after KeyBinding.setKeyBindState(k, ...). */
    public static void onKey(int key, boolean pressed) {
        if (!Client.INSTANCE.isStarted() || !pressed || key <= 0) {
            return;
        }
        if (Minecraft.getMinecraft().currentScreen != null) {
            return;
        }
        Client.INSTANCE.getEventBus().post(new KeyEvent(key));
        Client.INSTANCE.getModuleManager().handleKeybind(key);
    }

    /** Minecraft#runTick mouse loop, after KeyBinding.setKeyBindState(i - 100, ...). */
    public static void onMouse(int button, boolean pressed) {
        if (!Client.INSTANCE.isStarted() || button < 0) {
            return;
        }
        if (Minecraft.getMinecraft().currentScreen != null) {
            return;
        }
        Client.INSTANCE.getEventBus().post(new MouseEvent(button, pressed));
    }

    /** GuiIngame#renderGameOverlay, last statement. */
    public static void onRender2D(float partialTicks) {
        if (!Client.INSTANCE.isStarted()) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings.hideGUI) {
            return;
        }
        ScaledResolution resolution = new ScaledResolution(mc);
        GlStateManager.pushMatrix();
        Client.INSTANCE.getEventBus().post(new Render2DEvent(partialTicks, resolution));
        GlStateManager.popMatrix();
        RenderUtil.resetColor();
        GlStateManager.enableTexture2D();
        GlStateManager.enableAlpha();
    }

    /**
     * GuiIngame#renderGameOverlay crosshair condition. Draws the custom crosshair and returns true
     * when the Crosshair module is on, so the vanilla crosshair is skipped.
     */
    public static boolean drawCustomCrosshair() {
        if (!Client.INSTANCE.isStarted()) {
            return false;
        }
        Crosshair crosshair = Client.INSTANCE.getModuleManager().get(Crosshair.class);
        if (crosshair == null || !crosshair.isEnabled()) {
            return false;
        }
        Minecraft mc = Minecraft.getMinecraft();
        crosshair.draw(new ScaledResolution(mc));
        // Restore what vanilla expects right after its crosshair block.
        mc.getTextureManager().bindTexture(Gui.icons);
        GlStateManager.enableBlend();
        RenderUtil.resetColor();
        return true;
    }
}
