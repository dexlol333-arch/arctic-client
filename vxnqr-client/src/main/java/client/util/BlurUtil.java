package client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.util.ResourceLocation;

import java.lang.reflect.Method;

/**
 * Background blur for the ClickGUI using vanilla's own post shader (shaders/post/blur.json).
 * EntityRenderer#loadShader is private in 1.8.9, so it is reached by reflection; the SRG name is
 * the fallback for a reobfuscated build. If anything is missing the GUI simply has no blur.
 */
public final class BlurUtil {

    private static final ResourceLocation BLUR_SHADER = new ResourceLocation("shaders/post/blur.json");
    private static final String[] LOAD_SHADER_NAMES = {"loadShader", "func_175069_a"};

    private static Method loadShader;
    private static boolean lookedUp;
    private static boolean active;

    private BlurUtil() {
    }

    public static void enable() {
        Minecraft mc = Minecraft.getMinecraft();
        // Never replace a shader the game is already using (spectating a creeper, etc.).
        if (active || !OpenGlHelper.shadersSupported || mc.entityRenderer.isShaderActive()) {
            return;
        }
        Method method = lookup();
        if (method == null) {
            return;
        }
        try {
            method.invoke(mc.entityRenderer, BLUR_SHADER);
            active = mc.entityRenderer.isShaderActive();
        } catch (ReflectiveOperationException e) {
            System.err.println("[Blur] loadShader failed: " + e);
        }
    }

    public static void disable() {
        Minecraft mc = Minecraft.getMinecraft();
        if (active && mc.entityRenderer.isShaderActive()) {
            mc.entityRenderer.stopUseShader();
        }
        active = false;
    }

    private static Method lookup() {
        if (lookedUp) {
            return loadShader;
        }
        lookedUp = true;
        for (String name : LOAD_SHADER_NAMES) {
            try {
                Method method = EntityRenderer.class.getDeclaredMethod(name, ResourceLocation.class);
                method.setAccessible(true);
                loadShader = method;
                break;
            } catch (NoSuchMethodException ignored) {
                // try next name
            }
        }
        if (loadShader == null) {
            System.err.println("[Blur] EntityRenderer#loadShader not found; blur disabled");
        }
        return loadShader;
    }
}
