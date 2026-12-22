package dev.octalll.proxymod.mixin;

import dev.octalll.proxymod.Proxy;
import dev.octalll.proxymod.ProxyConfig;
import io.netty.channel.Channel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Targets the two places the client opens a connection to a server:
 * joining or pinging (Connection) and pinging pre-1.7 servers (ServerStatusPinger).
 */
@Mixin(targets = {
    "net.minecraft.network.Connection$1",
    "net.minecraft.client.multiplayer.ServerStatusPinger$2"
})
abstract class OutgoingConnectionMixin {

    @Inject(method = "initChannel", at = @At("TAIL"))
    private void connectThroughProxy(Channel channel, CallbackInfo ci) {
        Proxy proxy = ProxyConfig.get().active();

        if (proxy != null) {
            channel.pipeline().addFirst("proxy", proxy.createHandler());
        }
    }
}
