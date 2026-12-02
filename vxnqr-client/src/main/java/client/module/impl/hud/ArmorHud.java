package client.module.impl.hud;

import client.module.HudModule;
import client.module.setting.BooleanSetting;
import client.module.setting.ModeSetting;
import client.ui.Glass;
import client.ui.Theme;
import client.util.ColorUtil;
import client.util.RenderUtil;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** Worn armour (helmet first) and optionally the held item, with durability. */
public final class ArmorHud extends HudModule {

    private static final int SLOT = 16;

    private final ModeSetting layout = add(new ModeSetting("Layout", "Vertical", "Vertical", "Horizontal"));
    private final ModeSetting durability = add(new ModeSetting("Durability", "Remaining", "Remaining", "Percent", "Off"));
    private final BooleanSetting heldItem = add(new BooleanSetting("Held Item", true));
    private final BooleanSetting background = add(new BooleanSetting("Background", false));

    public ArmorHud() {
        super("ArmorHUD", "Armour and held item durability.", false);
    }

    @Override
    protected void render(ScaledResolution resolution, float partialTicks, boolean editor) {
        List<ItemStack> stacks = new ArrayList<>();
        if (mc.thePlayer != null) {
            ItemStack[] armor = mc.thePlayer.inventory.armorInventory;
            for (int i = armor.length - 1; i >= 0; i--) { // index 3 = helmet
                if (armor[i] != null) {
                    stacks.add(armor[i]);
                }
            }
            if (heldItem.isOn() && mc.thePlayer.getHeldItem() != null) {
                stacks.add(mc.thePlayer.getHeldItem());
            }
        }
        if (stacks.isEmpty()) {
            width = editor ? RenderUtil.width("Armor") + 8 : 0;
            height = editor ? 12 : 0;
            if (editor) {
                RenderUtil.text("Armor", getX() + 4, getY() + 2, Theme.TEXT_DIM, true);
            }
            return;
        }

        boolean horizontal = layout.is("Horizontal");
        boolean showText = !durability.is("Off");
        float textWidth = 0;
        if (showText) {
            for (ItemStack stack : stacks) {
                textWidth = Math.max(textWidth, RenderUtil.width(durabilityText(stack)));
            }
        }
        float cellWidth = horizontal ? Math.max(SLOT, textWidth) + 4 : SLOT + (showText ? textWidth + 4 : 0);
        float cellHeight = horizontal ? SLOT + (showText ? RenderUtil.fontHeight() + 1 : 0) : SLOT + 1;
        float padding = background.isOn() ? 3 : 0;
        width = (horizontal ? cellWidth * stacks.size() : cellWidth) + padding * 2;
        height = (horizontal ? cellHeight : cellHeight * stacks.size()) + padding * 2;

        if (background.isOn()) {
            Glass.panel(getX(), getY(), width, height, 4);
        }

        float x = getX() + padding;
        float y = getY() + padding;
        for (ItemStack stack : stacks) {
            int itemX = Math.round(horizontal ? x + (cellWidth - SLOT) / 2f : x);
            int itemY = Math.round(y);
            drawItem(stack, itemX, itemY);
            if (showText) {
                String text = durabilityText(stack);
                int color = durabilityColor(stack);
                if (horizontal) {
                    RenderUtil.centeredText(text, x + cellWidth / 2f, y + SLOT + 1, color, true);
                } else {
                    RenderUtil.text(text, x + SLOT + 3, y + (SLOT - RenderUtil.fontHeight()) / 2f + 1, color, true);
                }
            }
            if (horizontal) {
                x += cellWidth;
            } else {
                y += cellHeight;
            }
        }
    }

    private void drawItem(ItemStack stack, int x, int y) {
        GlStateManager.pushMatrix();
        GlStateManager.enableRescaleNormal();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        RenderHelper.enableGUIStandardItemLighting();
        mc.getRenderItem().renderItemAndEffectIntoGUI(stack, x, y);
        mc.getRenderItem().renderItemOverlays(mc.fontRendererObj, stack, x, y);
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableRescaleNormal();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
        RenderUtil.resetColor();
    }

    private String durabilityText(ItemStack stack) {
        if (!stack.isItemStackDamageable()) {
            return stack.stackSize > 1 ? Integer.toString(stack.stackSize) : "";
        }
        int max = stack.getMaxDamage();
        int remaining = max - stack.getItemDamage();
        return durability.is("Percent") ? Math.round(remaining * 100f / max) + "%" : Integer.toString(remaining);
    }

    private int durabilityColor(ItemStack stack) {
        if (!stack.isItemStackDamageable() || stack.getMaxDamage() <= 0) {
            return Theme.TEXT;
        }
        return ColorUtil.health((stack.getMaxDamage() - stack.getItemDamage()) / (double) stack.getMaxDamage());
    }

    @Override
    protected float[] defaultPosition(ScaledResolution resolution) {
        return new float[]{resolution.getScaledWidth() / 2f + 96, resolution.getScaledHeight() - 90};
    }
}
