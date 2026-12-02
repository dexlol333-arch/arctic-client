package client.util;

import client.core.event.Subscribe;
import client.core.event.events.MouseEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MovingObjectPosition;

/**
 * Remembers the last living entity the player left-clicked within vanilla reach
 * (mc.objectMouseOver), for the TargetHUD.
 */
public final class TargetTracker {

    private EntityLivingBase target;
    private long lastHitMs;

    @Subscribe
    public void onMouse(MouseEvent event) {
        if (event.getButton() != 0 || !event.isPressed()) {
            return;
        }
        MovingObjectPosition hit = Minecraft.getMinecraft().objectMouseOver;
        if (hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.ENTITY) {
            return;
        }
        if (hit.entityHit instanceof EntityLivingBase) {
            target = (EntityLivingBase) hit.entityHit;
            lastHitMs = System.currentTimeMillis();
        }
    }

    /** @return the current target, or null once it died, changed world, timed out or walked away. */
    public EntityLivingBase getTarget(long timeoutMs, double maxDistance) {
        Minecraft mc = Minecraft.getMinecraft();
        EntityLivingBase current = target;
        if (current == null || mc.thePlayer == null || mc.theWorld == null) {
            return null;
        }
        boolean expired = System.currentTimeMillis() - lastHitMs > timeoutMs;
        if (expired || current.isDead || current.getHealth() <= 0 || current.worldObj != mc.theWorld
                || mc.thePlayer.getDistanceToEntity(current) > maxDistance) {
            target = null;
            return null;
        }
        return current;
    }
}
