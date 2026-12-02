package client.core.event.events;

import client.core.event.Event;

/** Key pressed in-game (no screen open). LWJGL 2 key code. */
public final class KeyEvent extends Event {

    private final int key;

    public KeyEvent(int key) {
        this.key = key;
    }

    public int getKey() {
        return key;
    }
}
