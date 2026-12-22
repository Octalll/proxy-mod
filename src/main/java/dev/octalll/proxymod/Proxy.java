package dev.octalll.proxymod;

import com.google.common.net.HostAndPort;
import io.netty.handler.proxy.ProxyHandler;
import io.netty.handler.proxy.Socks4ProxyHandler;
import io.netty.handler.proxy.Socks5ProxyHandler;
import java.net.InetSocketAddress;

public record Proxy(Type type, String host, int port, String username, String password) {

    public enum Type {
        SOCKS4,
        SOCKS5
    }

    /**
     * @param address the proxy server, written as "host:port"
     * @throws IllegalArgumentException if the host or port is missing or invalid
     */
    public static Proxy parse(Type type, String address, String username, String password) {
        HostAndPort hostAndPort = HostAndPort.fromString(address.trim());

        if (hostAndPort.getHost().isEmpty() || !hostAndPort.hasPort() || hostAndPort.getPort() == 0) {
            throw new IllegalArgumentException("Expected host:port but got: " + address);
        }

        return new Proxy(type, hostAndPort.getHost(), hostAndPort.getPort(), username.trim(), password);
    }

    public String address() {
        return HostAndPort.fromParts(host, port).toString();
    }

    public boolean hasLogin() {
        return !username.isEmpty();
    }

    public ProxyHandler createHandler() {
        InetSocketAddress server = new InetSocketAddress(host, port);

        return switch (type) {
            case SOCKS4 -> hasLogin() ? new Socks4ProxyHandler(server, username) : new Socks4ProxyHandler(server);
            case SOCKS5 -> hasLogin() ? new Socks5ProxyHandler(server, username, password) : new Socks5ProxyHandler(server);
        };
    }
}
