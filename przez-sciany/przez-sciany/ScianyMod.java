package autofarma.sciany;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class ScianyMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyBinding key = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.autofarma.walls", GLFW.GLFW_KEY_H, "category.autofarma"));
        WorldRenderEvents.AFTER_TRANSLUCENT.register(MobVision::renderTracers);
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (key.wasPressed()) {
                MobVision.enabled = !MobVision.enabled;
                if (mc.player != null) mc.player.sendMessage(Text.literal(
                        "Widzenie przez sciany: " + (MobVision.enabled ? "WL" : "WYL")), false);
            }
        });
    }
}
