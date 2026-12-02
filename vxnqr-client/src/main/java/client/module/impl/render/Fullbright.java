package client.module.impl.render;

import client.core.event.Subscribe;
import client.core.event.events.TickEvent;
import client.module.Category;
import client.module.Module;
import client.module.setting.NumberSetting;
import org.lwjgl.input.Keyboard;

/** Raises the gamma option above the vanilla slider maximum (1.0). */
public final class Fullbright extends Module {

    private static final float VANILLA_MAX_GAMMA = 1.0f;

    private final NumberSetting gamma = add(new NumberSetting("Gamma", 10, 1, 16, 0.5));

    /** NaN = nothing saved yet. */
    private float previousGamma = Float.NaN;

    public Fullbright() {
        super("Fullbright", "See in the dark by raising gamma.", Category.RENDER, Keyboard.KEY_NONE, false);
    }

    @Override
    protected void onEnable() {
        // If options.txt already holds a boosted value (saved while this was on), restore to the vanilla max instead.
        previousGamma = Math.min(mc.gameSettings.gammaSetting, VANILLA_MAX_GAMMA);
        mc.gameSettings.gammaSetting = gamma.getFloat();
    }

    @Subscribe
    public void onTick(TickEvent event) {
        mc.gameSettings.gammaSetting = gamma.getFloat(); // follow slider changes live
    }

    @Override
    protected void onDisable() {
        if (!Float.isNaN(previousGamma)) {
            mc.gameSettings.gammaSetting = previousGamma;
        }
    }

    @Override
    public String getSuffix() {
        return gamma.format();
    }
}
