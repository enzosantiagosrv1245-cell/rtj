package com.enzo.roles;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class RoleManager {
    private final RolePlugin plugin;

    // uuid -> role
    private final Map<UUID, Role> assigned = new ConcurrentHashMap<>();
    // role -> uuid
    private final Map<Role, UUID> taken = new ConcurrentHashMap<>();
    // uuid -> last known name (para mostrar mesmo offline)
    private final Map<UUID, String> names = new ConcurrentHashMap<>();

    public RoleManager(RolePlugin plugin) {
        this.plugin = plugin;
        load();
    }

    @SuppressWarnings("unchecked")
    private void load() {
        FileConfiguration cfg = plugin.getConfig();
        if (!cfg.isConfigurationSection("roles")) return;
        for (String key : cfg.getConfigurationSection("roles").getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                String roleName = cfg.getString("roles." + key + ".role");
                String name = cfg.getString("roles." + key + ".name", null);
                if (roleName == null) continue;
                Role role = Role.valueOf(roleName);
                assigned.put(uuid, role);
                taken.put(role, uuid);
                if (name != null) names.put(uuid, name);
            } catch (Exception e) {
                plugin.getLogger().warning("Falha ao carregar role para " + key + ": " + e.getMessage());
            }
        }
    }

    /**
     * Assign role to an online player.
     */
    public synchronized boolean assignRole(Player player, Role role) {
        return assignRoleTo(player.getUniqueId(), player.getName(), role);
    }

    /**
     * Assign role to any UUID (useful for admin assigning offline players). Stores last known name.
     */
    public synchronized boolean assignRoleTo(UUID uuid, String lastKnownName, Role role) {
        if (isTaken(role)) return false;
        Role old = assigned.get(uuid);
        if (old != null) taken.remove(old);
        assigned.put(uuid, role);
        taken.put(role, uuid);
        if (lastKnownName != null) names.put(uuid, lastKnownName);
        plugin.getConfig().set("roles." + uuid.toString() + ".role", role.name());
        plugin.getConfig().set("roles." + uuid.toString() + ".name", lastKnownName);
        plugin.saveConfig();
        return true;
    }

    public synchronized void releaseRole(UUID player) {
        Role r = assigned.remove(player);
        if (r != null) {
            taken.remove(r);
            names.remove(player);
            plugin.getConfig().set("roles." + player.toString(), null);
            plugin.saveConfig();
        }
    }

    public synchronized void saveAll() {
        FileConfiguration cfg = plugin.getConfig();
        cfg.set("roles", null);
        for (Map.Entry<UUID, Role> e : assigned.entrySet()) {
            UUID id = e.getKey();
            cfg.set("roles." + id.toString() + ".role", e.getValue().name());
            cfg.set("roles." + id.toString() + ".name", names.get(id));
        }
        plugin.saveConfig();
    }

    public boolean isTaken(Role role) {
        return taken.containsKey(role);
    }

    public Optional<Role> getRole(UUID player) {
        return Optional.ofNullable(assigned.get(player));
    }

    public Optional<UUID> getHolder(Role role) {
        return Optional.ofNullable(taken.get(role));
    }

    public Optional<String> getHolderName(Role role) {
        UUID id = taken.get(role);
        if (id == null) return Optional.empty();
        String n = names.get(id);
        if (n != null) return Optional.of(n);
        OfflinePlayer op = Bukkit.getOfflinePlayer(id);
        if (op != null && op.getName() != null) return Optional.of(op.getName());
        return Optional.of(id.toString());
    }

    public Optional<String> getName(UUID uuid) {
        String n = names.get(uuid);
        if (n != null) return Optional.of(n);
        OfflinePlayer op = Bukkit.getOfflinePlayer(uuid);
        if (op != null && op.getName() != null) return Optional.of(op.getName());
        return Optional.empty();
    }
}
