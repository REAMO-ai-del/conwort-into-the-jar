package com.crackworldinvite;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Properties;

/** config/crackworldinvite.properties. Password yahan save NAHI hota. */
public class Settings {
    private final Properties data = new Properties();
    private final Path file = FabricLoader.getInstance().getConfigDir().resolve("crackworldinvite.properties");

    void load() {
        if (!Files.exists(file)) return;
        try (Reader r = Files.newBufferedReader(file)) {
            data.load(r);
        } catch (IOException ignored) { }
    }

    public String get(String key, String fallback) {
        return data.getProperty(key, fallback);
    }

    public void set(String key, String value) {
        data.setProperty(key, value);
        try (Writer w = Files.newBufferedWriter(file)) {
            data.store(w, "CrackWorldINvite");
        } catch (IOException ignored) { }
    }

    private String key() {
        return "friends." + get("user", "").toLowerCase(Locale.ROOT);
    }

    List<String> remembered() {
        List<String> list = new ArrayList<>();
        for (String s : get(key(), "").split(",")) if (!s.isEmpty()) list.add(s);
        return list;
    }

    boolean remembers(String name) {
        return remembered().stream().anyMatch(name::equalsIgnoreCase);
    }

    void remember(String name) {
        if (remembers(name)) return;
        List<String> list = remembered();
        list.add(name);
        set(key(), String.join(",", list));
    }

    public void forget(String name) {
        List<String> list = remembered();
        list.removeIf(name::equalsIgnoreCase);
        set(key(), String.join(",", list));
    }
}
