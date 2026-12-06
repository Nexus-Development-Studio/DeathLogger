package cc.synkdev.deathlogger.gui;

import cc.synkdev.deathlogger.DeathLogger;
import cc.synkdev.deathlogger.Util;
import cc.synkdev.deathlogger.object.Death;
import cc.synkdev.kyori.adventure.text.Component;
import cc.synkdev.nexuscore.bukkit.manager.Lang;
import cc.synkdev.triumph.builder.item.ItemBuilder;
import cc.synkdev.triumph.guis.Gui;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;

public class PlayerGui {
    private final DeathLogger core = DeathLogger.getInstance();
    public Gui gui(UUID uuid, int page, boolean close) {
        List<Death> list = Util.getPlayersDeaths().get(uuid);
        if (list != null) list = list.reversed();
        OfflinePlayer oP = Bukkit.getOfflinePlayer(uuid);
        Gui gui = Gui.gui()
                .disableAllInteractions()
                .title(Component.text(Lang.translate("playersDeath", core, oP.getName())))
                .rows(6)
                .create();

        if (close) {
            gui.setItem(6, 5, ItemBuilder.from(Material.BARRIER).name(Component.text(Lang.translate("close", core))).asGuiItem(event -> event.getWhoClicked().closeInventory()));
        } else {
            gui.setItem(6, 5, ItemBuilder.from(Material.BARRIER).name(Component.text(Lang.translate("back", core))).asGuiItem(event -> new PlayersGui().gui(1).open(event.getWhoClicked())));
        }

        gui.getFiller().fillBottom(ItemBuilder.from(Material.GRAY_STAINED_GLASS_PANE).name(Component.text(" ")).asGuiItem());
        if (list == null) {
            gui.setItem(3, 5, ItemBuilder.from(Material.BARRIER).name(Component.text(ChatColor.RED+Lang.translate("noRecentDeath", core))).asGuiItem());
            return gui;
        }
        int totalPages = (list.size() + 45 - 1) / 45;
        if (page < totalPages) {
            gui.setItem(6, 6, ItemBuilder.from(Material.ARROW).name(Component.text(Lang.translate("nextPage", core))).asGuiItem(event -> gui(uuid, page+1, close).open(event.getWhoClicked())));
        }
        if (page > 1) {
            gui.setItem(6, 4, ItemBuilder.from(Material.ARROW).name(Component.text(Lang.translate("prevPage", core))).asGuiItem(event -> gui(uuid, page-1, close).open(event.getWhoClicked())));
        }

        for (int i = (page-1)*45; i < page*45; i++) {
            if (list.size() <= i) break;
            Death d = list.get(i);
            gui.addItem(ItemBuilder.from(Material.SKELETON_SKULL)
                    .name(Component.text(Lang.translate("playerSpecDeath", core, oP.getName(), d.getId() + "")))
                    .lore(Component.empty(), Component.text(ChatColor.DARK_GRAY + "  » " + d.getMsg()), Component.empty(), Component.text(Util.translate("clickOpen")))
                    .asGuiItem(event -> new DeathGui().gui(d, false, (Player) event.getWhoClicked()).open(event.getWhoClicked())));

        }

        return gui;
    }
}
