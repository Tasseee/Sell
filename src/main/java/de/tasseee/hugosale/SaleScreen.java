package de.tasseee.hugosale;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public final class SaleScreen extends Screen {
    private TextFieldWidget priceField, minField, maxField;
    private ButtonWidget repeatButton;
    public SaleScreen() { super(Text.literal("Hugo Sale Macro")); }
    @Override protected void init() {
        int center = width / 2;
        priceField = new TextFieldWidget(textRenderer, center - 90, 62, 180, 20, Text.literal("Preis"));
        priceField.setText(Integer.toString(HugoSaleClient.CONFIG.price)); priceField.setMaxLength(10);
        addDrawableChild(priceField);
        minField = new TextFieldWidget(textRenderer, center - 90, 108, 85, 20, Text.literal("Min ms"));
        minField.setText(Integer.toString(HugoSaleClient.CONFIG.minDelayMs)); minField.setMaxLength(5);
        addDrawableChild(minField);
        maxField = new TextFieldWidget(textRenderer, center + 5, 108, 85, 20, Text.literal("Max ms"));
        maxField.setText(Integer.toString(HugoSaleClient.CONFIG.maxDelayMs)); maxField.setMaxLength(5);
        addDrawableChild(maxField);
        addDrawableChild(ButtonWidget.builder(Text.literal("Speichern"), b -> save())
                .dimensions(center - 90, 150, 180, 20).build());
        repeatButton = ButtonWidget.builder(repeatText(), b -> {
            HugoSaleClient.CONFIG.repeat = !HugoSaleClient.CONFIG.repeat;
            HugoSaleClient.CONFIG.save();
            b.setMessage(repeatText());
        }).dimensions(center - 90, 178, 180, 20).build();
        addDrawableChild(repeatButton);
        addDrawableChild(ButtonWidget.builder(Text.literal("Start (F7)"), b -> { save(); HugoSaleClient.start(client); })
                .dimensions(center - 90, 206, 85, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Stop (F8)"), b -> HugoSaleClient.stop(client, "Manuell gestoppt"))
                .dimensions(center + 5, 206, 85, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Schließen"), b -> close())
                .dimensions(center - 90, 234, 180, 20).build());
    }
    private Text repeatText() {
        return Text.literal("Wiederholen: " + (HugoSaleClient.CONFIG.repeat ? "AN" : "AUS"));
    }
    private void save() {
        try {
            HugoSaleClient.CONFIG.price = Integer.parseInt(priceField.getText().trim());
            HugoSaleClient.CONFIG.minDelayMs = Integer.parseInt(minField.getText().trim());
            HugoSaleClient.CONFIG.maxDelayMs = Integer.parseInt(maxField.getText().trim());
            HugoSaleClient.CONFIG.sanitize(); HugoSaleClient.CONFIG.save();
            priceField.setText(Integer.toString(HugoSaleClient.CONFIG.price));
            minField.setText(Integer.toString(HugoSaleClient.CONFIG.minDelayMs));
            maxField.setText(Integer.toString(HugoSaleClient.CONFIG.maxDelayMs));
        } catch (NumberFormatException e) {
            if (client.player != null) client.player.sendMessage(Text.literal("[Hugo Sale] Ungültige Zahl."), false);
        }
    }
    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 24, 0xFFFFFF);
        context.drawTextWithShadow(textRenderer, "Preis für /ah sell", width / 2 - 90, 49, 0xB8C7D9);
        context.drawTextWithShadow(textRenderer, "Zufallsintervall (ms)", width / 2 - 90, 95, 0xB8C7D9);
        context.drawTextWithShadow(textRenderer, "Status: " + (HugoSaleClient.isRunning() ? "Aktiv" : "Inaktiv")
                + " | Gesendet: " + HugoSaleClient.sentCount(), width / 2 - 90, 264, 0xFFFFFF);
        context.drawTextWithShadow(textRenderer, "Rechts-Shift: Menü | F7: Start | F8: Sofort-Stopp",
                width / 2 - 130, 282, 0x9AA7B5);
        super.render(context, mouseX, mouseY, delta);
    }
    @Override public boolean shouldPause() { return false; }
}
