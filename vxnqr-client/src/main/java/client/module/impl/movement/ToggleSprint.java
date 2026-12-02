package client.module.impl.movement;

import client.core.event.Subscribe;
import client.core.event.events.TickEvent;
import client.module.Category;
import client.module.Module;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/**
 * Holds the vanilla sprint key for you. Vanilla still decides whether you can sprint
 * (forward input, hunger, sneaking, using an item, blindness), exactly as if you held Ctrl.
 */
public final class ToggleSprint extends Module {

    public ToggleSprint() {
        super("ToggleSprint", "Keeps the sprint key held. Same rules as holding it yourself.", Category.MOVEMENT,
                Keyboard.KEY_NONE, true);
    }

    @Subscribe
    public void onTick(TickEvent event) {
        if (mc.thePlayer == null) {
            return;
        }
        KeyBinding sprint = mc.gameSettings.keyBindSprint;
        if (sprint.getKeyCode() != Keyboard.KEY_NONE && !sprint.isKeyDown()) {
            KeyBinding.setKeyBindState(sprint.getKeyCode(), true);
        }
    }

    @Override
    protected void onDisable() {
        KeyBinding sprint = mc.gameSettings.keyBindSprint;
        int code = sprint.getKeyCode();
        if (code != Keyboard.KEY_NONE) {
            KeyBinding.setKeyBindState(code, isPhysicallyDown(code));
        }
    }

    /** Key codes below 0 are mouse buttons (button - 100), as in vanilla. */
    private static boolean isPhysicallyDown(int code) {
        if (code < 0) {
            int button = code + 100;
            return button >= 0 && button < Mouse.getButtonCount() && Mouse.isButtonDown(button);
        }
        return code < Keyboard.KEYBOARD_SIZE && Keyboard.isKeyDown(code);
    }
}
