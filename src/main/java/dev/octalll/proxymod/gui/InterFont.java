package dev.octalll.proxymod.gui;

import dev.octalll.proxymod.mixin.FontAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GlyphSource;
import net.minecraft.client.gui.font.glyphs.EffectGlyph;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/** Draws every string in Inter Display Bold, so widgets don't have to style their text. */
final class InterFont implements Font.Provider {

    private static final int MIN_SCALE = 2;
    private static final int MAX_SCALE = 4;

    static final Font INSTANCE = new Font(new InterFont());

    private final Font.Provider vanilla = ((FontAccessor) Minecraft.getInstance().font).getProvider();

    @Override
    public GlyphSource glyphs(FontDescription font) {
        // Text is only sharp when the font is rasterized at the same scale as the GUI.
        int scale = Mth.clamp(Minecraft.getInstance().getWindow().getGuiScale(), MIN_SCALE, MAX_SCALE);
        Identifier inter = Identifier.fromNamespaceAndPath("proxymod", "inter_display_bold_" + scale);

        return vanilla.glyphs(new FontDescription.Resource(inter));
    }

    @Override
    public EffectGlyph effect() {
        return vanilla.effect();
    }
}
