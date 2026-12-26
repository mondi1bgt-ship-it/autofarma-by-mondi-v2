package autofarma.gui;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import org.lwjgl.glfw.GLFW;

public class GuiMod implements ClientModInitializer {
    boolean autoSprint = true;

    @Override
    public void onInitializeClient() {
        KeyBinding menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.autofarma.menu", GLFW.GLFW_KEY_RIGHT_SHIFT, "category.autofarma"));
        KeyBinding sprintKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.autofarma.sprint", GLFW.GLFW_KEY_O, "category.autofarma"));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menuKey.wasPressed()) mc.setScreen(new Menu(this));
            while (sprintKey.wasPressed()) autoSprint = !autoSprint;
            ClientPlayerEntity p = mc.player;
            if (autoSprint && p != null && mc.currentScreen == null && mc.options.forwardKey.isPressed()
                    && p.getHungerManager().getFoodLevel() > 6 && !p.isSneaking()
                    && !p.isUsingItem() && !p.horizontalCollision) {
                p.setSprinting(true);
            }
        });
    }
}
