package client.core.event.events;

import client.core.event.Event;

/** Mouse button state change in-game (no screen open). 0 = left, 1 = right, 2 = middle. */
public final class MouseEvent extends Event {

    private final int button;
    private final boolean pressed;

    public MouseEvent(int button, boolean pressed) {
        this.button = button;
        this.pressed = pressed;
    }

    public int getButton() {
        return button;
    }

    public boolean isPressed() {
        return pressed;
    }
}
