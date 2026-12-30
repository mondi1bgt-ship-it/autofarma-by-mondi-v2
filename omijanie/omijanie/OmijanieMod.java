package autofarma.omijanie;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

public class OmijanieMod implements ClientModInitializer {
    private boolean enabled, jumping, detour;
    private float wanted;  // kierunek sprzed objazdu

    @Override
    public void onInitializeClient() {
        KeyBinding key = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.autofarma.avoid", GLFW.GLFW_KEY_COMMA, "category.autofarma"));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            ClientPlayerEntity p = mc.player;
            if (p == null) return;
            while (key.wasPressed()) {
                enabled = !enabled;
                p.sendMessage(Text.literal("Omijanie przeszkod: " + (enabled ? "WL" : "WYL")), false);
            }
            if (!enabled || mc.currentScreen != null || !mc.options.forwardKey.isPressed()) {
                if (jumping) mc.options.jumpKey.setPressed(false);
                jumping = false;
                detour = false;
                return;
            }

            float goal = detour ? wanted : p.getYaw();
            float free = Avoid.yaw(p, goal);
            if (Math.abs(MathHelper.wrapDegrees(free - goal)) > 1f) {
                if (!detour) wanted = goal;
                detour = true;
            }
            if (detour) {
                p.setYaw(p.getYaw() + MathHelper.clamp(MathHelper.wrapDegrees(free - p.getYaw()), -20f, 20f));
                // prosta droga znow wolna i jestesmy w niej ustawieni: koniec objazdu
                if (Math.abs(MathHelper.wrapDegrees(wanted - p.getYaw())) < 2f) detour = false;
            }

            if (p.horizontalCollision) {
                mc.options.jumpKey.setPressed(true);
                jumping = true;
            } else if (jumping) {
                mc.options.jumpKey.setPressed(false);
                jumping = false;
            }
        });
    }
}
