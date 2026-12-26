package cc.synkdev.deathlogger;

import cc.synkdev.deathlogger.object.Death;
import cc.synkdev.deathlogger.object.RefundOption;
import cc.synkdev.deathlogger.object.options.DeathHunger;
import cc.synkdev.deathlogger.object.options.DeathInv;
import cc.synkdev.deathlogger.object.options.DeathLocation;
import cc.synkdev.deathlogger.object.options.DeathXp;
import cc.synkdev.nexuscore.bukkit.manager.Lang;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class Util {
    private Util() {
        /* This utility class should not be instantiated */
    }

    private static final DeathLogger core = DeathLogger.getInstance();
    public static Map<UUID, List<Death>> getPlayersDeaths() {
        Map<UUID, List<Death>> map = new HashMap<>();
        for (Death d : core.getDeaths()) {
            List<Death> list = map.getOrDefault(d.getPlayer(), new ArrayList<>());
            list.add(d);
            map.put(d.getPlayer(), list);
        }
        return map;
    }

    public static void log(String s) {
        Bukkit.getConsoleSender().sendMessage(s);
    }

    public static String formatUnixSeconds(long unixSeconds) {
        return Instant.ofEpochSecond(unixSeconds/1000)
                .atZone(ZoneId.systemDefault())
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    public static void debug(String s) {
        if (core.getConfig().getBoolean("debug")) log(core.prefix()+ ChatColor.DARK_GRAY+"[DEBUG]"+ChatColor.GOLD+s);
    }

    public static String translate(String key, String... params) {
        return Lang.translate(key, core, params);
    }

    public static Death getDeath(int id) {
        return core.getDeaths().stream().filter(death -> death.getId() == id).findAny().orElse(null);
    }

    public static void sendMessage(Player p, String msg, String... placeholders) {
        if (p == null) return;
        p.sendMessage(core.prefix()+translate(msg, placeholders));
    }

    public static Death getLastDeath(Player pl) {
        List<Death> list = getPlayersDeaths().get(pl.getUniqueId());
        if (list == null || list.isEmpty()) return null;
        return list.getLast();
    }

    public static String formatDuration(long millis) {
        long totalSeconds = millis / 1000;

        if (totalSeconds == 0) {
            return "0s";
        }

        boolean negative = totalSeconds < 0;
        if (negative) {
            totalSeconds = -totalSeconds;
        }

        LinkedHashMap<String, Long> timeUnits = new LinkedHashMap<>();
        timeUnits.put("d", 86400L);
        timeUnits.put("h", 3600L);
        timeUnits.put("m", 60L);
        timeUnits.put("s", 1L);

        StringBuilder sb = new StringBuilder();
        if (negative) {
            sb.append("-");
        }

        for (Map.Entry<String, Long> entry : timeUnits.entrySet()) {
            long unitSeconds = entry.getValue();
            long count = totalSeconds / unitSeconds;
            if (count > 0) {
                sb.append(count).append(entry.getKey()).append(" ");
                totalSeconds %= unitSeconds;
            }
        }

        return sb.toString().trim();
    }

    public static String getName(UUID player) {
        return Bukkit.getOfflinePlayer(player).getName();
    }

    public static RefundOption getOption(String name) {
        List<RefundOption> options = List.of(new DeathInv(), new DeathXp(), new DeathHunger(), new DeathLocation());
        for (RefundOption option : options) {
            if (option.getName().equals(name)) {
                return option;
            }
        }
        return null;
    }
    public static String serializeItemstack(ItemStack item) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            BukkitObjectOutputStream bukkitOut = new BukkitObjectOutputStream(out);
            bukkitOut.writeObject(item);
            bukkitOut.close();
            return Base64.getEncoder().encodeToString(out.toByteArray());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    public static ItemStack deserializeItemstack(String s) {
        try {
            ByteArrayInputStream in = new ByteArrayInputStream(Base64.getDecoder().decode(s));
            BukkitObjectInputStream bukkitIn = new BukkitObjectInputStream(in);
            ItemStack ret = (ItemStack) bukkitIn.readObject();
            bukkitIn.close();
            return ret;
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    public static String getLocString(Location loc) {
        return Util.translate("world-" + loc.getWorld().getName()) + ": " + loc.getBlockX() + ", " + loc.getBlockY() + ", " + loc.getBlockZ();
    }
}
