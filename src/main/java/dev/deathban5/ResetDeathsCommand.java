package dev.deathban5;

import com.destroystokyo.paper.profile.PlayerProfile;
import java.util.List;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.BanList;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.ban.ProfileBanList;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;

public final class ResetDeathsCommand implements TabExecutor {

    private final DataManager data;

    public ResetDeathsCommand(DataManager data) {
        this.data = data;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length != 1) {
            return false; // Muestra el "usage" de plugin.yml
        }

        String name = args[0];
        UUID uuid = findUuid(name);
        if (uuid == null) {
            sender.sendMessage(Component.text(
                    "No se encontró al jugador " + name + ".", NamedTextColor.RED));
            return true;
        }

        if (!data.setDeaths(uuid, name, 0)) {
            sender.sendMessage(Component.text(
                    "No se pudo guardar data.yml. Revisa la consola.", NamedTextColor.RED));
            return true;
        }

        ProfileBanList bans = Bukkit.getBanList(BanList.Type.PROFILE);
        PlayerProfile profile = Bukkit.createProfile(uuid, name);
        boolean wasBanned = bans.isBanned(profile);
        if (wasBanned) {
            bans.pardon(profile);
        }

        sender.sendMessage(Component.text(
                "Muertes de " + name + " reiniciadas a 0."
                        + (wasBanned ? " Baneo eliminado." : ""),
                NamedTextColor.GREEN));
        return true;
    }

    private UUID findUuid(String name) {
        Player online = Bukkit.getPlayerExact(name);
        if (online != null) {
            return online.getUniqueId();
        }
        return data.findByName(name).orElseGet(() -> {
            // Solo consulta la caché local: no bloquea el servidor con peticiones web.
            OfflinePlayer cached = Bukkit.getOfflinePlayerIfCached(name);
            return cached != null ? cached.getUniqueId() : null;
        });
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1) {
            return List.of();
        }
        return data.getNames().stream()
                .filter(name -> StringUtil.startsWithIgnoreCase(name, args[0]))
                .toList();
    }
}
