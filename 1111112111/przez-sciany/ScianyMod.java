package autofarma.sciany;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.mob.ZombifiedPiglinEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class ScianyMod implements ClientModInitializer {
    private boolean bot;
    private int stuck;

    @Override
    public void onInitializeClient() {
        KeyBinding botKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.autofarma.wallbot", GLFW.GLFW_KEY_G, "category.autofarma"));
        KeyBinding lineKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.autofarma.walls", GLFW.GLFW_KEY_H, "category.autofarma"));
        WorldRenderEvents.AFTER_TRANSLUCENT.register(MobVision::renderTracers);

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (lineKey.wasPressed()) MobVision.enabled = !MobVision.enabled;
            while (botKey.wasPressed()) {
                bot = !bot;
                stop(mc);
                if (mc.player != null) mc.player.sendMessage(Text.literal(
                        "Bot przez sciany: " + (bot ? "WL" : "WYL")), false);
            }
            if (bot && mc.player != null && mc.world != null && mc.currentScreen == null) tick(mc);
        });
    }

    private void tick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        Entity mob = null;
        // bez sprawdzania, czy cos zaslania moba
        for (Entity e : mc.world.getEntities()) {
            if (e instanceof Monster && e.isAlive() && p.distanceTo(e) <= 48
                    && !(e instanceof EndermanEntity) && !(e instanceof ZombifiedPiglinEntity)
                    && (mob == null || p.distanceTo(e) < p.distanceTo(mob))) mob = e;
        }
        if (mob == null) {
            stop(mc);
            p.sendMessage(Text.literal("Brak mobow w poblizu"), true);
            return;
        }
        p.sendMessage(Text.literal("Cel: " + mob.getName().getString() + " " + (int) p.distanceTo(mob) + " kratek"), true);

        Vec3d d = mob.getBoundingBox().getCenter().subtract(p.getEyePos());
        float yaw = (float) Math.toDegrees(Math.atan2(d.z, d.x)) - 90f;
        float pitch = (float) -Math.toDegrees(Math.atan2(d.y, Math.sqrt(d.x * d.x + d.z * d.z)));
        if (p.distanceTo(mob) > 3.0) yaw = Avoid.yaw(p, yaw);
        float diff = MathHelper.wrapDegrees(yaw - p.getYaw());
        p.setYaw(p.getYaw() + MathHelper.clamp(diff * 0.5f, -30f, 30f));
        p.setPitch(p.getPitch() + (pitch - p.getPitch()) * 0.4f);

        boolean near = p.distanceTo(mob) <= 3.0 && p.canSee(mob);
        mc.options.forwardKey.setPressed(!near && Math.abs(diff) < 60);

        // na przeszkodzie: skok, a po chwili krok w bok
        stuck = p.horizontalCollision ? stuck + 1 : Math.max(0, stuck - 1);
        mc.options.jumpKey.setPressed(p.horizontalCollision || p.isTouchingWater());
        boolean side = stuck > 15;
        boolean left = (p.age / 60) % 2 == 0;
        mc.options.leftKey.setPressed(side && left);
        mc.options.rightKey.setPressed(side && !left);

        if (near && Math.abs(diff) < 25 && p.getAttackCooldownProgress(0.5f) >= 1.0f) {
            mc.interactionManager.attackEntity(p, mob);
            p.swingHand(Hand.MAIN_HAND);
        }
    }

    private void stop(MinecraftClient mc) {
        stuck = 0;
        mc.options.forwardKey.setPressed(false);
        mc.options.jumpKey.setPressed(false);
        mc.options.leftKey.setPressed(false);
        mc.options.rightKey.setPressed(false);
    }
}
