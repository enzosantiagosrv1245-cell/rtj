package com.enzo.roles;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;

public class RoleGUI implements Listener {
    private final RolePlugin plugin;
    private final RoleManager manager;
    public static final String TITLE = ChatColor.DARK_GREEN + "Escolher Role";

    public RoleGUI(RolePlugin plugin, RoleManager manager) {
        this.plugin = plugin;
        this.manager = manager;
    }

    public void open(Player p) {
        Inventory inv = Bukkit.createInventory(null, 27, TITLE);
        int slot = 0;
        for (Role r : Role.values()) {
            ItemStack item = new ItemStack(materialFor(r));
            ItemMeta meta = item.getItemMeta();
            meta.setDisplayName(ChatColor.AQUA + r.getDisplay());
            List<String> lore = new ArrayList<>();
            if (manager.isTaken(r)) {
                String name = manager.getHolderName(r).orElse("Ocupado");
                lore.add(ChatColor.RED + "Ocupado por: " + ChatColor.WHITE + name);
            } else {
                lore.add(ChatColor.GREEN + "Disponível");
                lore.add(ChatColor.GRAY + "Clique para escolher");
            }
            meta.setLore(lore);
            item.setItemMeta(meta);
            inv.setItem(slot++, item);
            if (slot >= inv.getSize()) break;
        }
        p.openInventory(inv);
        // registrar listener (pode ser redundante se já registrado)
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    private Material materialFor(Role r) {
        switch (r) {
            case ANGEL: return Material.FEATHER;
            case DEMON: return Material.BLAZE_ROD;
            case JUDGE: return Material.GOLD_BLOCK;
            case NINJA: return Material.IRON_SWORD;
            case NECROMANCER: return Material.BONE;
            case CIVIL: return Material.PAPER;
            case WIZARD: return Material.BOOK;
            case ARCHER: return Material.BOW;
            case HEALER: return Material.POTION;
            case TANK: return Material.SHIELD;
            case ASSASSIN: return Material.DIAMOND_SWORD;
            case MAGE: return Material.ENCHANTED_BOOK;
            case ENGINEER: return Material.CAULDRON;
            case RANGER: return Material.CROSSBOW;
            case BARD: return Material.MUSIC_DISC_PIGSTEP;
            case KING: return Material.DIAMOND_BLOCK;
            case THIEF: return Material.SPYGLASS;
            case PALADIN: return Material.IRON_HELMET;
            case WARLOCK: return Material.WITHER_SKELETON_SKULL;
            case PRIEST: return Material.BEACON;
            default: return Material.PAPER;
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent e) {
        HumanEntity he = e.getWhoClicked();
        if (!(he instanceof Player)) return;
        if (e.getView().getTitle() == null) return;
        if (!e.getView().getTitle().equals(TITLE)) return;
        e.setCancelled(true);
        Player p = (Player) he;
        ItemStack clicked = e.getCurrentItem();
        if (clicked == null || !clicked.hasItemMeta()) return;
        String display = clicked.getItemMeta().getDisplayName();
        Optional<Role> chosen = Arrays.stream(Role.values()).filter(r -> (ChatColor.AQUA + r.getDisplay()).equals(display)).findFirst();
        if (chosen.isEmpty()) {
            p.closeInventory();
            return;
        }
        Role role = chosen.get();
        if (manager.isTaken(role)) {
            p.sendMessage(ChatColor.RED + "Esse role já foi escolhido por outra pessoa.");
            p.closeInventory();
            return;
        }
        boolean ok = manager.assignRole(p, role);
        if (ok) {
            p.sendMessage(ChatColor.GREEN + "Você escolheu: " + ChatColor.GOLD + role.getDisplay());
        } else {
            p.sendMessage(ChatColor.RED + "Não foi possível escolher esse role.");
        }
        p.closeInventory();
    }
}
