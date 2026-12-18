package com.example.playerheaddrop;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class PlayerHeadDrop extends JavaPlugin implements Listener {

    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacyAmpersand();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("PlayerHeadDrop 활성화됨");
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        FileConfiguration cfg = getConfig();
        Player victim = event.getEntity();
        Player killer = victim.getKiller();

        if (cfg.getBoolean("only-player-kill", false) && killer == null) {
            return;
        }

        if (cfg.getBoolean("respect-keep-inventory", false) && event.getKeepInventory()) {
            return;
        }

        double chance = cfg.getDouble("drop-chance", 100.0);
        if (ThreadLocalRandom.current().nextDouble() * 100.0 >= chance) {
            return;
        }

        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        meta.setOwningPlayer(victim);

        String killerName = killer != null ? killer.getName() : "없음";
        meta.displayName(format(cfg.getString("head-name", "&e%player%&f의 머리"),
                victim.getName(), killerName));

        List<Component> lore = new ArrayList<>();
        for (String line : cfg.getStringList("head-lore")) {
            lore.add(format(line, victim.getName(), killerName));
        }
        if (!lore.isEmpty()) {
            meta.lore(lore);
        }

        head.setItemMeta(meta);
        event.getDrops().add(head);
    }

    private Component format(String text, String player, String killer) {
        return LEGACY.deserialize(text.replace("%player%", player).replace("%killer%", killer))
                .decoration(TextDecoration.ITALIC, false);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            reloadConfig();
            sender.sendMessage(Component.text("PlayerHeadDrop 설정을 다시 불러왔습니다.", NamedTextColor.GREEN));
            return true;
        }
        sender.sendMessage(Component.text("사용법: /" + label + " reload", NamedTextColor.YELLOW));
        return true;
    }
}
