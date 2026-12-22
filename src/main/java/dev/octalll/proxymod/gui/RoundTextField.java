package dev.octalll.proxymod.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

/** A vanilla text field with a rounded background in place of the default border. */
class RoundTextField extends EditBox {

    private static final int BACKGROUND = 0xB0181818;
    private static final int BACKGROUND_FOCUSED = 0xD0383838;

    RoundTextField(String label) {
        super(InterFont.INSTANCE, Component.literal(label));
        setMaxLength(255);
        setTextShadow(false);
    }

    @Override
    public void setValue(String value) {
        super.setValue(value);
        moveCursorToStart(false);
    }

    // The old scroll position may not fit the new width.
    @Override
    public void setSize(int width, int height) {
        super.setSize(width, height);
        moveCursorToStart(false);
    }

    @Override
    public boolean isBordered() {
        return false;
    }

    @Override
    public int getInnerWidth() {
        return width - 8;
    }

    @Override
    public void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        RoundedBox.draw(graphics, getX(), getY(), width, height, isFocused() ? BACKGROUND_FOCUSED : BACKGROUND);
        super.extractWidgetRenderState(graphics, mouseX, mouseY, partialTick);
    }
}
