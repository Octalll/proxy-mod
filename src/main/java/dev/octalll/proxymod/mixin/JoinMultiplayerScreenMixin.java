package dev.octalll.proxymod.mixin;

import dev.octalll.proxymod.ProxyConfig;
import dev.octalll.proxymod.gui.ProxyScreen;
import dev.octalll.proxymod.gui.RoundButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(JoinMultiplayerScreen.class)
abstract class JoinMultiplayerScreenMixin extends Screen {

    @Unique
    private RoundButton proxyButton;

    private JoinMultiplayerScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("HEAD"))
    private void addProxyButton(CallbackInfo ci) {
        proxyButton = addRenderableWidget(new RoundButton(0, 0, 64, 20, Component.literal("Proxy"), this::openProxyScreen));
    }

    // Runs after init, after a resize, and when returning from the proxy screen.
    @Inject(method = "repositionElements", at = @At("TAIL"))
    private void updateProxyButton(CallbackInfo ci) {
        proxyButton.setPosition(width - proxyButton.getWidth() - 8, 6);
        proxyButton.setSelected(ProxyConfig.get().active() != null);
    }

    @Unique
    private void openProxyScreen() {
        minecraft.gui.setScreen(new ProxyScreen(this));
    }
}
