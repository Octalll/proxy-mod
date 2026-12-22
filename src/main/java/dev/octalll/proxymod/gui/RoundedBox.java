package dev.octalll.proxymod.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

final class RoundedBox {

    private static final Identifier SPRITE = Identifier.fromNamespaceAndPath("proxymod", "rounded");

    private RoundedBox() {
    }

    static void draw(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int color) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SPRITE, x, y, width, height, color);
    }
}
