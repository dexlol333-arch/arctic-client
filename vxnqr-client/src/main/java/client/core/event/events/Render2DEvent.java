package client.core.event.events;

import client.core.event.Event;
import net.minecraft.client.gui.ScaledResolution;

public final class Render2DEvent extends Event {

    private final float partialTicks;
    private final ScaledResolution resolution;

    public Render2DEvent(float partialTicks, ScaledResolution resolution) {
        this.partialTicks = partialTicks;
        this.resolution = resolution;
    }

    public float getPartialTicks() {
        return partialTicks;
    }

    public ScaledResolution getResolution() {
        return resolution;
    }
}
