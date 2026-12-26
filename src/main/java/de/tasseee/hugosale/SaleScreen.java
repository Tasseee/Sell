package de.tasseee.hugosale;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public final class SaleScreen extends Screen {
    private TextFieldWidget priceField, minField, maxField;

    public SaleScreen() {
        super(Text.literal("Hugo Sale Macro"));
    }

    @Override
    protected void init() {
        int center = width / 2;
        int left = center - 112;
        priceField = new TextFieldWidget(textRenderer, left, 91, 224, 22, Text.literal("Preis"));
        priceField.setText(Integer.toString(HugoSaleClient.CONFIG.price));
        priceField.setMaxLength(10);
        addDrawableChild(priceField);

        minField = new TextFieldWidget(textRenderer, left, 151, 105, 22, Text.literal("Min ms"));
        minField.setText(Integer.toString(HugoSaleClient.CONFIG.minDelayMs));
        minField.setMaxLength(5);
        addDrawableChild(minField);

        maxField = new TextFieldWidget(textRenderer, left + 119, 151, 105, 22, Text.literal("Max ms"));
        maxField.setText(Integer.toString(HugoSaleClient.CONFIG.maxDelayMs));
        maxField.setMaxLength(5);
        addDrawableChild(maxField);

        addDrawableChild(ButtonWidget.builder(Text.literal("Änderungen speichern"), b -> save())
                .dimensions(left, 190, 224, 22).build());

        addDrawableChild(ButtonWidget.builder(repeatText(), b -> {
            HugoSaleClient.CONFIG.repeat = !HugoSaleClient.CONFIG.repeat;
            HugoSaleClient.CONFIG.save();
            b.setMessage(repeatText());
        }).dimensions(left, 220, 224, 22).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("START  ·  F7"), b -> {
            save();
            HugoSaleClient.start(client);
        }).dimensions(left, 258, 105, 22).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("STOP  ·  F8"), b ->
                HugoSaleClient.stop(client, "Manuell gestoppt"))
                .dimensions(left + 119, 258, 105, 22).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Schließen"), b -> close())
                .dimensions(left, 288, 224, 20).build());
    }

    private Text repeatText() {
        return Text.literal("Wiederholen  ·  " + (HugoSaleClient.CONFIG.repeat ? "AN" : "AUS"));
    }

    private void save() {
        try {
            HugoSaleClient.CONFIG.price = Integer.parseInt(priceField.getText().trim());
            HugoSaleClient.CONFIG.minDelayMs = Integer.parseInt(minField.getText().trim());
            HugoSaleClient.CONFIG.maxDelayMs = Integer.parseInt(maxField.getText().trim());
            HugoSaleClient.CONFIG.sanitize();
            HugoSaleClient.CONFIG.save();
            priceField.setText(Integer.toString(HugoSaleClient.CONFIG.price));
            minField.setText(Integer.toString(HugoSaleClient.CONFIG.minDelayMs));
            maxField.setText(Integer.toString(HugoSaleClient.CONFIG.maxDelayMs));
        } catch (NumberFormatException e) {
            if (client != null && client.player != null) {
                client.player.sendMessage(Text.literal("[Hugo Sale] Ungültige Zahl."), false);
            }
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Ruhiger, dunkler Hintergrund mit klar abgegrenzter Oberfläche.
        context.fill(0, 0, width, height, 0xD9080D16);
        int panelLeft = width / 2 - 142;
        int panelTop = 13;
        int panelRight = width / 2 + 142;
        int panelBottom = Math.min(height - 10, 326);
        context.fill(panelLeft, panelTop, panelRight, panelBottom, 0xFF111B2A);
        context.fill(panelLeft, panelTop, panelRight, panelTop + 3, 0xFF42D6C5);
        context.fill(panelLeft + 1, panelTop + 43, panelRight - 1, panelTop + 44, 0xFF26384B);

        context.drawCenteredTextWithShadow(textRenderer, Text.literal("HUGO SALE"), width / 2, 27, 0xFFF4F7FF);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("MACRO  /  CONTROL PANEL"), width / 2, 43, 0xFF8FA6BC);

        boolean running = HugoSaleClient.isRunning();
        int statusColor = running ? 0xFF38D6A3 : 0xFF8292A5;
        context.fill(panelLeft + 18, 57, panelLeft + 26, 65, statusColor);
        context.drawTextWithShadow(textRenderer,
                Text.literal(running ? "AKTIV" : "BEREIT"), panelLeft + 33, 56, statusColor);
        context.drawTextWithShadow(textRenderer,
                Text.literal("Gesendet: " + HugoSaleClient.sentCount()), panelRight - 100, 56, 0xFFDCE6F2);

        context.drawTextWithShadow(textRenderer, "VERKAUFSPREIS", panelLeft + 30, 78, 0xFFA9BBD0);
        context.drawTextWithShadow(textRenderer, "ZUFALLSINTERVALL  ·  MILLISEKUNDEN",
                panelLeft + 30, 137, 0xFFA9BBD0);
        context.drawTextWithShadow(textRenderer, "MIN", panelLeft + 1, 140, 0xFF6F849B);
        context.drawTextWithShadow(textRenderer, "MAX", panelLeft + 120, 140, 0xFF6F849B);

        context.fill(panelLeft + 18, 318, panelRight - 18, 319, 0xFF26384B);
        context.drawCenteredTextWithShadow(textRenderer,
                "Rechts-Shift: Menü     F7: Start     F8: Sofort-Stopp",
                width / 2, 331, 0xFF9AABBD);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
