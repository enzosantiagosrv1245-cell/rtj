package com.enzo.roles;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

public class RoleCommand implements CommandExecutor {
    private final RolePlugin plugin;
    private final RoleManager manager;

    public RoleCommand(RolePlugin plugin, RoleManager manager) {
        this.plugin = plugin;
        this.manager = manager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(ChatColor.YELLOW + "Uso: /role give|remove|list|info ...");
            return true;
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "give":
                return handleGive(sender, args);
            case "remove":
            case "take":
                return handleRemove(sender, args);
            case "list":
                return handleList(sender);
            case "info":
                return handleInfo(sender, args);
            default:
                sender.sendMessage(ChatColor.RED + "Subcomando desconhecido.");
                return true;
        }
    }

    private boolean handleGive(CommandSender sender, String[] args) {
        if (!sender.hasPermission("roles.admin")) {
            sender.sendMessage(ChatColor.RED + "Sem permissão.");
            return true;
        }
        if (args.length < 3) {
            sender.sendMessage(ChatColor.YELLOW + "Uso: /role give <player> <role>");
            return true;
        }
        String playerName = args[1];
        String roleName = args[2].toUpperCase(Locale.ROOT);
        Role role;
        try { role = Role.valueOf(roleName); } catch (Exception e) {
            sender.sendMessage(ChatColor.RED + "Role inválido. Use: " + Arrays.toString(Role.values()));
            return true;
        }
        OfflinePlayer op = Bukkit.getOfflinePlayer(playerName);
        UUID uuid = op.getUniqueId();
        String nameToStore = (op.getName() != null) ? op.getName() : playerName;
        boolean ok = manager.assignRoleTo(uuid, nameToStore, role);
        if (ok) {
            sender.sendMessage(ChatColor.GREEN + "Role " + role.getDisplay() + " dado a " + nameToStore);
            if (op.isOnline()) {
                ((Player)op.getPlayer()).sendMessage(ChatColor.GOLD + "Você recebeu o role: " + role.getDisplay());
            }
        } else {
            sender.sendMessage(ChatColor.RED + "Esse role já está ocupado.");
        }
        return true;
    }

    private boolean handleRemove(CommandSender sender, String[] args) {
        if (!sender.hasPermission("roles.admin")) {
            sender.sendMessage(ChatColor.RED + "Sem permissão.");
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage(ChatColor.YELLOW + "Uso: /role remove <player|role>");
            return true;
        }
        String target = args[1];
        // try role first
        try {
            Role r = Role.valueOf(target.toUpperCase(Locale.ROOT));
            Optional<UUID> holder = manager.getHolder(r);
            if (holder.isPresent()) {
                manager.releaseRole(holder.get());
                sender.sendMessage(ChatColor.GREEN + "Role " + r.getDisplay() + " removido de quem o tinha.");
            } else {
                sender.sendMessage(ChatColor.YELLOW + "Ninguém tem esse role atualmente.");
            }
            return true;
        } catch (Exception ignored) {}

        // else treat as player name
        OfflinePlayer op = Bukkit.getOfflinePlayer(target);
        UUID uuid = op.getUniqueId();
        Optional<Role> rr = manager.getRole(uuid);
        if (rr.isPresent()) {
            manager.releaseRole(uuid);
            sender.sendMessage(ChatColor.GREEN + "Role de " + target + " removido.");
        } else {
            sender.sendMessage(ChatColor.YELLOW + "Jogador não tem role atribuído.");
        }
        return true;
    }

    private boolean handleList(CommandSender sender) {
        sender.sendMessage(ChatColor.AQUA + "Lista de Roles:");
        for (Role r : Role.values()) {
            String line = "- " + r.getDisplay();
            Optional<UUID> holder = manager.getHolder(r);
            if (holder.isPresent()) {
                String name = manager.getName(holder.get()).orElse(holder.get().toString());
                line += ChatColor.GRAY + " (ocupado por: " + ChatColor.WHITE + name + ChatColor.GRAY + ")";
            } else {
                line += ChatColor.GREEN + " (disponível)";
            }
            sender.sendMessage(line);
        }
        return true;
    }

    private boolean handleInfo(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(ChatColor.YELLOW + "Uso: /role info <role>");
            return true;
        }
        try {
            Role r = Role.valueOf(args[1].toUpperCase(Locale.ROOT));
            Optional<UUID> holder = manager.getHolder(r);
            if (holder.isPresent()) {
                String name = manager.getName(holder.get()).orElse(holder.get().toString());
                sender.sendMessage(ChatColor.GREEN + "Role " + r.getDisplay() + " ocupado por: " + name);
            } else {
                sender.sendMessage(ChatColor.YELLOW + "Role disponível.");
            }
        } catch (Exception e) {
            sender.sendMessage(ChatColor.RED + "Role inválido.");
        }
        return true;
    }
}
