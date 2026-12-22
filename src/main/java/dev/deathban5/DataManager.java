package dev.deathban5;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.logging.Level;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public final class DataManager {

    private static final String ROOT = "players";

    private final JavaPlugin plugin;
    private final File file;
    private final YamlConfiguration data = new YamlConfiguration();

    public DataManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "data.yml");
    }

    public void load() throws IOException, InvalidConfigurationException {
        if (file.exists()) {
            data.load(file);
        }
    }

    public int getDeaths(UUID uuid) {
        return data.getInt(ROOT + "." + uuid + ".deaths", 0);
    }

    public boolean setDeaths(UUID uuid, String name, int deaths) {
        data.set(ROOT + "." + uuid + ".name", name);
        data.set(ROOT + "." + uuid + ".deaths", deaths);
        return save();
    }

    /** Busca el UUID de un jugador registrado, sin distinguir mayúsculas. */
    public Optional<UUID> findByName(String name) {
        ConfigurationSection players = data.getConfigurationSection(ROOT);
        if (players == null) {
            return Optional.empty();
        }
        for (String key : players.getKeys(false)) {
            if (name.equalsIgnoreCase(players.getString(key + ".name"))) {
                return Optional.of(UUID.fromString(key));
            }
        }
        return Optional.empty();
    }

    public List<String> getNames() {
        List<String> names = new ArrayList<>();
        ConfigurationSection players = data.getConfigurationSection(ROOT);
        if (players == null) {
            return names;
        }
        for (String key : players.getKeys(false)) {
            String name = players.getString(key + ".name");
            if (name != null) {
                names.add(name);
            }
        }
        return names;
    }

    /** Escribe en un archivo temporal y luego reemplaza data.yml. */
    private boolean save() {
        try {
            File temp = new File(plugin.getDataFolder(), "data.yml.tmp");
            data.save(temp);
            Files.move(temp.toPath(), file.toPath(),
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
            return true;
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "No se pudo guardar data.yml", e);
            return false;
        }
    }
}
