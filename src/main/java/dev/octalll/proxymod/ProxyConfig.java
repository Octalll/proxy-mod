package dev.octalll.proxymod;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

public class ProxyConfig {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("proxymod.json");

    private static final ProxyConfig INSTANCE = load();

    private List<Proxy> stored = new ArrayList<>();

    // Read from the network threads whenever a connection opens.
    private volatile @Nullable Proxy active;

    public static ProxyConfig get() {
        return INSTANCE;
    }

    public List<Proxy> stored() {
        return stored;
    }

    public @Nullable Proxy active() {
        return active;
    }

    public void use(Proxy proxy) {
        if (!stored.contains(proxy)) {
            stored.add(proxy);
        }

        active = proxy;
        save();
    }

    public void disable() {
        active = null;
        save();
    }

    public void remove(Proxy proxy) {
        stored.remove(proxy);

        if (proxy.equals(active)) {
            active = null;
        }

        save();
    }

    private static ProxyConfig load() {
        if (Files.notExists(FILE)) {
            return new ProxyConfig();
        }

        try {
            return GSON.fromJson(Files.readString(FILE), ProxyConfig.class);
        } catch (IOException | JsonParseException e) {
            throw new IllegalStateException("Could not read " + FILE + ", fix or delete it", e);
        }
    }

    private void save() {
        try {
            Files.writeString(FILE, GSON.toJson(this));
        } catch (IOException e) {
            LOGGER.error("Could not save {}", FILE, e);
        }
    }
}
