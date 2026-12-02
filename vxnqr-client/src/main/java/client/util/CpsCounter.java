package client.util;

import client.core.event.Subscribe;
import client.core.event.events.MouseEvent;

import java.util.ArrayDeque;
import java.util.Deque;

/** Counts physical mouse presses over the last second. Main thread only. */
public final class CpsCounter {

    private static final long WINDOW_MS = 1000L;

    private final Deque<Long> left = new ArrayDeque<>();
    private final Deque<Long> right = new ArrayDeque<>();

    @Subscribe
    public void onMouse(MouseEvent event) {
        if (!event.isPressed()) {
            return;
        }
        if (event.getButton() == 0) {
            left.addLast(System.currentTimeMillis());
        } else if (event.getButton() == 1) {
            right.addLast(System.currentTimeMillis());
        }
    }

    public int getLeft() {
        return count(left);
    }

    public int getRight() {
        return count(right);
    }

    private static int count(Deque<Long> clicks) {
        long cutoff = System.currentTimeMillis() - WINDOW_MS;
        while (!clicks.isEmpty() && clicks.peekFirst() < cutoff) {
            clicks.pollFirst();
        }
        return clicks.size();
    }
}
