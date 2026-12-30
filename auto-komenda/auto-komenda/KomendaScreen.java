package autofarma.komenda;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

class KomendaScreen extends Screen {
    KomendaScreen() {
        super(Text.literal("Auto komenda"));
    }

    @Override
    protected void init() {
        int x = width / 2 - 100, y = height / 2 - 60;

        TextFieldWidget command = new TextFieldWidget(textRenderer, x, y + 12, 200, 20, Text.literal("Komenda"));
        command.setMaxLength(200);
        command.setText(KomendaMod.command);
        command.setChangedListener(t -> KomendaMod.command = t);
        addDrawableChild(command);

        TextFieldWidget seconds = new TextFieldWidget(textRenderer, x, y + 48, 200, 20, Text.literal("Sekundy"));
        seconds.setMaxLength(6);
        seconds.setText(String.valueOf(KomendaMod.seconds));
        seconds.setChangedListener(t -> {
            // tylko liczby, minimum 5 sekund zeby nie spamowac
            if (t.matches("\\d+")) KomendaMod.seconds = Math.max(5, Integer.parseInt(t));
        });
        addDrawableChild(seconds);

        addDrawableChild(ButtonWidget.builder(label(), b -> {
            KomendaMod.enabled = !KomendaMod.enabled;
            KomendaMod.ticks = 0;
            b.setMessage(label());
        }).dimensions(x, y + 80, 200, 20).build());
    }

    private Text label() {
        return Text.literal(KomendaMod.enabled ? "STOP" : "START");
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        int x = width / 2 - 100, y = height / 2 - 60;
        c.drawTextWithShadow(textRenderer, "Komenda", x, y, 0xFFFFFF);
        c.drawTextWithShadow(textRenderer, "Co ile sekund (min. 5)", x, y + 36, 0xFFFFFF);
    }

    @Override
    public boolean shouldPause() { return false; }
}
