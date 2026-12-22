package dev.octalll.proxymod.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;

public class RoundButton extends AbstractButton {

    private static final int BACKGROUND = 0xB0181818;
    private static final int BACKGROUND_HOVERED = 0xD0383838;
    private static final int BACKGROUND_SELECTED = 0xE02E8B3D;
    private static final int BACKGROUND_SELECTED_HOVERED = 0xFF37A349;

    private final Runnable action;
    private boolean selected;

    public RoundButton(int x, int y, int width, int height, Component label, Runnable action) {
        super(x, y, width, height, label);
        this.action = action;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    @Override
    public void onPress(InputWithModifiers input) {
        action.run();
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        RoundedBox.draw(graphics, getX(), getY(), width, height, backgroundColor());
        drawLabel(graphics);
    }

    protected void drawLabel(GuiGraphicsExtractor graphics) {
        int textX = getX() + (width - InterFont.INSTANCE.width(getMessage())) / 2;
        int textY = getY() + (height - 8) / 2;

        graphics.text(InterFont.INSTANCE, getMessage(), textX, textY, 0xFFFFFFFF, false);
    }

    private int backgroundColor() {
        if (selected) {
            return isHoveredOrFocused() ? BACKGROUND_SELECTED_HOVERED : BACKGROUND_SELECTED;
        }

        return isHoveredOrFocused() ? BACKGROUND_HOVERED : BACKGROUND;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
