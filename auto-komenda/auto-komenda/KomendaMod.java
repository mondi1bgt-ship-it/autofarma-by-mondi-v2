package autofarma.komenda;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class KomendaMod implements ClientModInitializer {
    static String command = "/spawn";
    static int seconds = 60;
    static boolean enabled = false;
    static int ticks = 0;

    @Override
    public void onInitializeClient() {
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.autofarma.cmd_menu", GLFW.GLFW_KEY_I, "category.autofarma"));
        KeyBinding toggle = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.autofarma.cmd_toggle", GLFW.GLFW_KEY_Y, "category.autofarma"));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.player == null) {
                enabled = false;  // wylacz po wyjsciu z serwera
                return;
            }
            while (menu.wasPressed()) mc.setScreen(new KomendaScreen());
            while (toggle.wasPressed()) {
                enabled = !enabled;
                ticks = 0;
                mc.player.sendMessage(Text.literal("Auto komenda: " + (enabled
                        ? "WL (" + command + " co " + seconds + " s)" : "WYL")), false);
            }
            if (!enabled || ++ticks < seconds * 20) return;
            ticks = 0;
            String text = command.trim();
            if (text.startsWith("/")) text = text.substring(1);
            if (!text.isEmpty()) mc.player.networkHandler.sendChatCommand(text);
        });
    }
}
