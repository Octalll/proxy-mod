package dev.octalll.proxymod.gui;

import dev.octalll.proxymod.Proxy;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

class ProxyRow extends RoundButton {

    static final int HEIGHT = 30;

    private static final int TEXT_COLOR = 0xFFFFFFFF;
    private static final int MUTED_COLOR = 0xC0FFFFFF;

    private final String number;
    private final String details;

    ProxyRow(int x, int y, int width, int number, Proxy proxy, Runnable action) {
        super(x, y, width, HEIGHT, Component.literal(proxy.address()), action);
        this.number = String.valueOf(number);
        this.details = proxy.hasLogin() ? proxy.type() + "  " + proxy.username() : proxy.type().toString();
    }

    @Override
    protected void drawLabel(GuiGraphicsExtractor graphics) {
        Font font = InterFont.INSTANCE;
        int textX = getX() + 22;
        int textWidth = width - 44;

        graphics.text(font, number, getX() + 8, getY() + 11, MUTED_COLOR, false);
        graphics.text(font, font.plainSubstrByWidth(getMessage().getString(), textWidth), textX, getY() + 5, TEXT_COLOR, false);
        graphics.text(font, font.plainSubstrByWidth(details, textWidth), textX, getY() + 17, MUTED_COLOR, false);
    }
}
