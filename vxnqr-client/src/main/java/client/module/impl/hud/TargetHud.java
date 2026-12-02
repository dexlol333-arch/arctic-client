package client.module.impl.hud;

import client.core.Client;
import client.module.HudModule;
import client.module.setting.BooleanSetting;
import client.module.setting.NumberSetting;
import client.ui.Glass;
import client.ui.Theme;
import client.util.Animation;
import client.util.ColorUtil;
import client.util.RenderUtil;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.EntityLivingBase;

import java.util.Locale;

/**
 * Shows the last entity you hit: head, name, animated health bar, distance.
 * Health is whatever the server sends to the client; some servers hide or spoof it.
 */
public final class TargetHud extends HudModule {

    private static final float WIDTH = 140;
    private static final float HEIGHT = 40;

    private final NumberSetting timeout = add(new NumberSetting("Timeout (s)", 4, 1, 15, 0.5));
    private final NumberSetting maxDistance = add(new NumberSetting("Max Distance", 12, 4, 64, 1));
    private final BooleanSetting head = add(new BooleanSetting("Head", true));

    private final Animation healthBar = new Animation();
    private final Animation visibility = new Animation();
    private EntityLivingBase lastShown;

    public TargetHud() {
        super("TargetHUD", "Info about the entity you last hit.", false);
    }

    @Override
    protected void render(ScaledResolution resolution, float partialTicks, boolean editor) {
        width = WIDTH;
        height = HEIGHT;

        EntityLivingBase target = Client.INSTANCE.getTargetTracker()
                .getTarget((long) (timeout.get() * 1000), maxDistance.get());
        if (target == null && editor) {
            target = mc.thePlayer; // preview
        }
        if (target != null) {
            if (target != lastShown) {
                healthBar.set(target.getHealth() / Math.max(1f, target.getMaxHealth()));
            }
            lastShown = target;
        }
        double alpha = visibility.update(target != null ? 1 : 0, 14);
        if (alpha <= 0.02 || lastShown == null) {
            return;
        }
        EntityLivingBase shown = lastShown;

        float x = getX();
        float y = getY();
        Glass.panel(x, y, WIDTH, HEIGHT, 6, alpha);

        float textX = x + 6;
        if (head.isOn() && shown instanceof AbstractClientPlayer) {
            int size = 28;
            GlStateManager.enableBlend();
            GlStateManager.color(1f, 1f, 1f, (float) alpha);
            mc.getTextureManager().bindTexture(((AbstractClientPlayer) shown).getLocationSkin());
            Gui.drawScaledCustomSizeModalRect((int) x + 6, (int) y + 6, 8, 8, 8, 8, size, size, 64, 64);   // face
            Gui.drawScaledCustomSizeModalRect((int) x + 6, (int) y + 6, 40, 8, 8, 8, size, size, 64, 64);  // hat layer
            GlStateManager.disableBlend();
            RenderUtil.resetColor();
            textX = x + 6 + size + 6;
        }

        float health = shown.getHealth();
        float maxHealth = Math.max(1f, shown.getMaxHealth());
        double fraction = healthBar.update(Math.max(0, Math.min(1, health / maxHealth)), 8);

        RenderUtil.text(shown.getName(), textX, y + 7, ColorUtil.fade(Theme.TEXT, alpha), true);

        String hp = String.format(Locale.ROOT, "%.1f HP", health);
        String distance = shown == mc.thePlayer ? "0.0m"
                : String.format(Locale.ROOT, "%.1fm", mc.thePlayer.getDistanceToEntity(shown));
        RenderUtil.text(hp, textX, y + 18, ColorUtil.fade(ColorUtil.health(health / maxHealth), alpha), true);
        RenderUtil.text(distance, x + WIDTH - 6 - RenderUtil.width(distance), y + 18,
                ColorUtil.fade(Theme.TEXT_DIM, alpha), true);

        float barX = textX;
        float barWidth = x + WIDTH - 6 - barX;
        float barY = y + HEIGHT - 9;
        RenderUtil.roundedRect(barX, barY, barWidth, 4, 2, ColorUtil.fade(Theme.TRACK, alpha));
        RenderUtil.roundedGradient(barX, barY, (float) (barWidth * fraction), 4, 2,
                ColorUtil.fade(Theme.accentA(), alpha), ColorUtil.fade(Theme.accentB(), alpha));
    }

    @Override
    protected float[] defaultPosition(ScaledResolution resolution) {
        return new float[]{resolution.getScaledWidth() / 2f + 20, resolution.getScaledHeight() / 2f + 20};
    }
}
