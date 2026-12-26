package pl.afkhunter;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

public class HunterScreen extends Screen {
    private static final int W = 360, H = 200, SIDE = 90, CARD_W = 126, CARD_H = 26;
    private static final int ACCENT = 0xFF4ADE80, BG = 0xF2101215, PANEL = 0xFF181B1F,
            CARD = 0xFF1F2329, HOVER = 0xFF2A2F37, GRAY = 0xFF8B929C, WHITE = 0xFFFFFFFF;
    private static final String[] TABS = {"Walka", "Gracz", "Wizualne", "Handel", "Powrót"};
    private static int tab = 0;
    private final HunterController bot = AfkHunterClient.CONTROLLER;

    private record Module(String name, BooleanSupplier on, Runnable click) {}

    public HunterScreen() {
        super(Text.literal("Autofarma"));
    }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - H) / 2; }

    private List<Module> modules() {
        List<Module> list = new ArrayList<>();
        if (tab == 0) {
            list.add(new Module("Bot", () -> bot.enabled, () -> {
                if (bot.enabled) bot.stop(client);
                else bot.enabled = true;
            }));
            list.add(new Module("Wszyscy wrodzy", () -> bot.allHostiles, () -> bot.allHostiles = !bot.allHostiles));
            list.add(new Module("Zombie", () -> bot.targetZombie, () -> bot.targetZombie = !bot.targetZombie));
            list.add(new Module("Szkielety", () -> bot.targetSkeleton, () -> bot.targetSkeleton = !bot.targetSkeleton));
            list.add(new Module("Pająki", () -> bot.targetSpider, () -> bot.targetSpider = !bot.targetSpider));
            list.add(new Module("Creepery", () -> bot.targetCreeper, () -> bot.targetCreeper = !bot.targetCreeper));
        } else if (tab == 1) {
            list.add(new Module("Auto jedzenie", () -> bot.autoEat, () -> bot.autoEat = !bot.autoEat));
            list.add(new Module("Zbieranie dropu", () -> bot.collectDrops, () -> bot.collectDrops = !bot.collectDrops));
            list.add(new Module("Auto sprint", () -> bot.autoSprint, () -> bot.autoSprint = !bot.autoSprint));
        } else if (tab == 2) {
            list.add(new Module("Widzenie mobów", () -> MobVision.enabled, () -> MobVision.enabled = !MobVision.enabled));
        } else if (tab == 4) {
            list.add(new Module("Ustaw punkt", bot::hasFarm, () -> bot.setFarm(client)));
            list.add(new Module("Wracaj na punkt", () -> bot.returnToPoint, () -> bot.returnToPoint = !bot.returnToPoint));
        } else {
            list.add(new Module("Handluj teraz", () -> false, () -> {
                bot.returnNow(client);
                close();
            }));
        }
        return list;
    }

    private int cardX(int i) { return left() + SIDE + 6 + (i % 2) * (CARD_W + 6); }
    private int cardY(int i) { return top() + 30 + (i / 2) * (CARD_H + 6); }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    // prostokat z lekko scietymi rogami
    private static void box(DrawContext c, int x, int y, int w, int h, int color) {
        c.fill(x + 2, y, x + w - 2, y + h, color);
        c.fill(x, y + 2, x + 2, y + h - 2, color);
        c.fill(x + w - 2, y + 2, x + w, y + h - 2, color);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c, mx, my, delta);
        int l = left(), t = top();
        box(c, l, t, W, H, BG);
        box(c, l + 4, t + 4, SIDE - 6, H - 8, PANEL);
        c.drawTextWithShadow(textRenderer, "Autofarma", l + 12, t + 12, ACCENT);

        for (int i = 0; i < TABS.length; i++) {
            int y = t + 30 + i * 20;
            if (i == tab) box(c, l + 8, y, SIDE - 14, 17, HOVER);
            else if (inside(mx, my, l + 8, y, SIDE - 14, 17)) box(c, l + 8, y, SIDE - 14, 17, CARD);
            c.drawTextWithShadow(textRenderer, TABS[i], l + 14, y + 5, i == tab ? WHITE : GRAY);
        }

        c.drawTextWithShadow(textRenderer, TABS[tab], l + SIDE + 8, t + 12, WHITE);

        List<Module> list = modules();
        for (int i = 0; i < list.size(); i++) {
            Module m = list.get(i);
            int x = cardX(i), y = cardY(i);
            boolean on = m.on().getAsBoolean();
            box(c, x, y, CARD_W, CARD_H, inside(mx, my, x, y, CARD_W, CARD_H) ? HOVER : CARD);
            c.drawTextWithShadow(textRenderer, m.name(), x + 7, y + 9, on ? WHITE : GRAY);
            box(c, x + CARD_W - 24, y + 8, 18, 10, on ? ACCENT : 0xFF3A404A);
            box(c, x + CARD_W - (on ? 14 : 22), y + 10, 6, 6, WHITE);
        }

        if (tab == 0) {
            int y = t + 134;
            box(c, l + SIDE + 6, y, 20, 18, CARD);
            box(c, l + W - 26, y, 20, 18, CARD);
            c.drawCenteredTextWithShadow(textRenderer, "-", l + SIDE + 16, y + 5, WHITE);
            c.drawCenteredTextWithShadow(textRenderer, "+", l + W - 16, y + 5, WHITE);
            c.drawCenteredTextWithShadow(textRenderer, "Zasięg: " + (int) bot.range,
                    l + SIDE + (W - SIDE) / 2, y + 5, WHITE);
        }
        if (tab == 3) {
            c.drawTextWithShadow(textRenderer, "N: NPC  J: ender chest  B: powrót", l + SIDE + 8, t + 66, GRAY);
        }

        c.drawTextWithShadow(textRenderer, bot.status + "  •  zabójstwa: " + bot.kills,
                l + SIDE + 8, t + H - 16, GRAY);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return false;
        int l = left(), t = top();
        for (int i = 0; i < TABS.length; i++) {
            if (inside(mx, my, l + 8, t + 30 + i * 20, SIDE - 14, 17)) {
                tab = i;
                return true;
            }
        }
        List<Module> list = modules();
        for (int i = 0; i < list.size(); i++) {
            if (inside(mx, my, cardX(i), cardY(i), CARD_W, CARD_H)) {
                list.get(i).click().run();
                return true;
            }
        }
        if (tab == 0 && inside(mx, my, l + SIDE + 6, t + 134, 20, 18)) {
            bot.range = Math.max(4, bot.range - 4);
            return true;
        }
        if (tab == 0 && inside(mx, my, l + W - 26, t + 134, 20, 18)) {
            bot.range = Math.min(100, bot.range + 4);
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (AfkHunterClient.openGuiKey.matchesKey(keyCode, scanCode)) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() { return false; }
}
