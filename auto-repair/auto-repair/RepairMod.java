package autofarma.repair;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class RepairMod implements ClientModInitializer {
    private boolean enabled = true;
    private int ticks, cooldown;

    @Override
    public void onInitializeClient() {
        KeyBinding key = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.autofarma.repair", GLFW.GLFW_KEY_U, "category.autofarma"));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.player == null) return;
            while (key.wasPressed()) {
                enabled = !enabled;
                mc.player.sendMessage(Text.literal("Auto repair: " + (enabled ? "WL" : "WYL")), false);
            }
            if (cooldown > 0) cooldown--;
            if (!enabled || cooldown > 0 || ++ticks % 20 != 0) return;

            // caly ekwipunek razem ze zbroja i druga reka
            for (int i = 0; i < mc.player.getInventory().size(); i++) {
                ItemStack s = mc.player.getInventory().getStack(i);
                if (s.isDamageable() && s.getMaxDamage() - s.getDamage() < s.getMaxDamage() * 0.2) {
                    mc.player.networkHandler.sendChatCommand("repairall");
                    cooldown = 20 * 60;  // najwyzej raz na minute
                    return;
                }
            }
        });
    }
}
