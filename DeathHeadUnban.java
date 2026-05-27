package me.deathhead;

import org.bukkit.BanList;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.block.Block;
import org.bukkit.block.Skull;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.UUID;

public class DeathHeadUnban extends JavaPlugin implements Listener {

    private final HashMap<Location, UUID> headLocations = new HashMap<>();

    @Override
    public void onEnable() {
        Bukkit.getPluginManager().registerEvents(this, this);
        getLogger().info("DeathHeadUnban aktiviert!");
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {

        Player player = event.getEntity();

        Bukkit.getScheduler().runTaskLater(this, () -> {

            Location loc = player.getLocation();

            Block block = loc.getBlock();
            block.setType(Material.PLAYER_HEAD);

            if (block.getState() instanceof Skull skull) {
                skull.setOwningPlayer(player);
                skull.update();
            }

            headLocations.put(block.getLocation(), player.getUniqueId());

            Bukkit.getBanList(BanList.Type.NAME).addBan(
                    player.getName(),
                    "Du bist tot! Dein Kopf muss zerstört werden.",
                    null,
                    "DeathHeadUnban"
            );

            player.kickPlayer("§cDu bist gestorben!\n§7Dein Kopf muss zerstört werden.");

        }, 1L);
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {

        Block block = event.getBlock();

        if (block.getType() != Material.PLAYER_HEAD &&
            block.getType() != Material.PLAYER_WALL_HEAD) {
            return;
        }

        Location loc = block.getLocation();

        if (!headLocations.containsKey(loc)) {
            return;
        }

        UUID uuid = headLocations.get(loc);

        OfflinePlayer target = Bukkit.getOfflinePlayer(uuid);

        Bukkit.getBanList(BanList.Type.NAME).pardon(target.getName());

        Bukkit.broadcastMessage("§a" + target.getName() + " wurde entbannt!");

        headLocations.remove(loc);
    }
}
