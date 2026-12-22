package dev.deathban5;

import java.io.IOException;
import java.util.Objects;
import java.util.logging.Level;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.plugin.java.JavaPlugin;

public final class DeathBan5 extends JavaPlugin {

    @Override
    public void onEnable() {
        DataManager data = new DataManager(this);

        try {
            data.load();
        } catch (IOException | InvalidConfigurationException e) {
            // Si data.yml está dañado, no seguimos: así no se sobrescribe.
            getLogger().log(Level.SEVERE, "No se pudo leer data.yml. Se desactiva el plugin.", e);
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        getServer().getPluginManager().registerEvents(new DeathListener(this, data), this);

        PluginCommand command = Objects.requireNonNull(
                getCommand("resetmuertes"), "Falta 'resetmuertes' en plugin.yml");
        ResetDeathsCommand executor = new ResetDeathsCommand(data);
        command.setExecutor(executor);
        command.setTabCompleter(executor);
    }
}
