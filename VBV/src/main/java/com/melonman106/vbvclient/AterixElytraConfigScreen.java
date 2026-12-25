package com.melonman106.vbvclient;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Tuning screen for the client-side Elytra travel assistance. */
public final class AterixElytraConfigScreen extends Screen {
    private final Screen parent;
    private Button horizontalButton;
    private Button verticalButton;

    public AterixElytraConfigScreen(Screen parent) {
        super(Component.literal("ElytraFlight Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();
        int center = width / 2;
        int top = Math.max(42, height / 2 - 62);
        horizontalButton = Button.builder(Component.literal(horizontalLabel()),
            button -> {
                VBVMovementFeatures.cycleElytraHorizontalBoost();
                VBVConfigStore.saveAll();
                button.setMessage(Component.literal(horizontalLabel()));
            }).bounds(center - 112, top, 224, 22).build();
        verticalButton = Button.builder(Component.literal(verticalLabel()),
            button -> {
                VBVMovementFeatures.cycleElytraVerticalAssist();
                VBVConfigStore.saveAll();
                button.setMessage(Component.literal(verticalLabel()));
            }).bounds(center - 112, top + 28, 224, 22).build();
        addRenderableWidget(horizontalButton);
        addRenderableWidget(verticalButton);
        addRenderableWidget(Button.builder(Component.literal("Reset to defaults"), button -> {
            VBVMovementFeatures.setElytraHorizontalBoost(0.035D);
            VBVMovementFeatures.setElytraVerticalAssist(0.012D);
            VBVConfigStore.saveAll();
            horizontalButton.setMessage(Component.literal(horizontalLabel()));
            verticalButton.setMessage(Component.literal(verticalLabel()));
        }).bounds(center - 112, top + 62, 224, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
            .bounds(center - 112, top + 90, 224, 20).build());
    }

    private static String horizontalLabel() {
        return String.format(java.util.Locale.ROOT, "Horizontal boost: %.3f", VBVMovementFeatures.elytraHorizontalBoost());
    }

    private static String verticalLabel() {
        return String.format(java.util.Locale.ROOT, "Vertical assist: %.3f", VBVMovementFeatures.elytraVerticalAssist());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int center = width / 2;
        int top = Math.max(42, height / 2 - 62);
        graphics.fill(center - 132, top - 34, center + 132, top + 120, 0xF20C0A12);
        graphics.fill(center - 132, top - 34, center + 132, top - 31, 0xFF9B55F5);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        String title = "ELYTRAFLIGHT";
        graphics.text(font, title, center - font.width(title) / 2, top - 22, 0xFFE8D8FF, true);
        String note = "Client-side steering only; server movement checks still apply.";
        graphics.text(font, note, center - font.width(note) / 2, top + 116, 0xFFAAA0B8, false);
    }

    @Override
    public void onClose() {
        VBVConfigStore.saveAll();
        VBVNav.open(parent);
    }
}
