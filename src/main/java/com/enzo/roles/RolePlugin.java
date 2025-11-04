package com.enzo.roles;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class RolePlugin extends JavaPlugin implements Listener {
    private static RolePlugin instance;
    private RoleManager manager;
    private RoleGUI gui;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        this.manager = new RoleManager(this);
        this.gui = new RoleGUI(this, manager);
        getServer().getPluginManager().registerEvents(this, this);
        if (getCommand("roles") != null) {
            getCommand("roles").setExecutor((sender, command, label, args) -> {
                if (!(sender instanceof Player)) {
                    sender.sendMessage("Apenas jogadores podem usar esse comando.");
                    return true;
                }
                Player p = (Player) sender;
                gui.open(p);
                return true;
            });
        }
        // registrar comando administrativos
        if (getCommand("role") != null) {
            getCommand("role").setExecutor(new RoleCommand(this, manager));
        }
        getLogger().info("RoleSelector habilitado.");
    }

    @Override
    public void onDisable() {
        manager.saveAll();
        getLogger().info("RoleSelector desabilitado.");
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        // NÃO liberamos mais o role automaticamente — mantemos entre logins.
        // Caso queira liberar automaticamente altere aqui.
    }

    public static RolePlugin getInstance() { return instance; }
}
