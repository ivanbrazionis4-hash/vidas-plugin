package dev.deathban5;

import java.util.Date;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.BanList;
import org.bukkit.Bukkit;
import org.bukkit.ban.ProfileBanList;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.plugin.java.JavaPlugin;

public final class DeathListener implements Listener {

    private static final int MAX_DEATHS = 5;
    private static final String BAN_REASON = "Has alcanzado el límite de 5 muertes";
    private static final MiniMessage MINI = MiniMessage.miniMessage();

    private final JavaPlugin plugin;
    private final DataManager data;

    public DeathListener(JavaPlugin plugin, DataManager data) {
        this.plugin = plugin;
        this.data = data;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();

        if (player.hasPermission("deathban.bypass")) {
            return;
        }

        UUID uuid = player.getUniqueId();
        // El contador nunca pasa de 5, aunque alguien use /pardon sin resetearlo.
        int deaths = Math.min(data.getDeaths(uuid) + 1, MAX_DEATHS);
        data.setDeaths(uuid, player.getName(), deaths);

        if (deaths < MAX_DEATHS) {
            warn(player, deaths);
        } else {
            ban(player);
        }
    }

    private void warn(Player player, int deaths) {
        int lives = MAX_DEATHS - deaths;
        String remaining = lives == 1 ? "Te queda 1 vida" : "Te quedan " + lives + " vidas";

        player.sendMessage(MINI.deserialize(
                "<yellow>Has muerto (<deaths>/<max>). <red><remaining></red> antes del baneo.</yellow>",
                Placeholder.unparsed("deaths", String.valueOf(deaths)),
                Placeholder.unparsed("max", String.valueOf(MAX_DEATHS)),
                Placeholder.unparsed("remaining", remaining)));
    }

    private void ban(Player player) {
        ProfileBanList bans = Bukkit.getBanList(BanList.Type.PROFILE);
        // (Date) null = permanente. El cast evita ambigüedad entre sobrecargas.
        bans.addBan(player.getPlayerProfile(), BAN_REASON, (Date) null, "DeathBan5");

        Bukkit.broadcast(MINI.deserialize(
                "<dark_red><bold>[DeathBan]</bold></dark_red> "
                        + "<red>¡<player> ha muerto 5 veces y ha sido baneado del servidor!</red>",
                Placeholder.unparsed("player", player.getName())));

        // Se expulsa en el siguiente tick para que termine de procesarse la muerte.
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (player.isOnline()) {
                player.kick(Component.text(BAN_REASON, NamedTextColor.RED));
            }
        });
    }
}
