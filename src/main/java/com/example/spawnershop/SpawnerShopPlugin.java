package com.example.spawnershop;

import net.milkbowl.vault.economy.Economy;
import org.black_ixx.playerpoints.PlayerPoints;
import org.black_ixx.playerpoints.PlayerPointsAPI;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public class SpawnerShopPlugin extends JavaPlugin {

    private static SpawnerShopPlugin instance;
    private Economy economy;
    private PlayerPointsAPI pointsAPI;
    private ItemManager itemManager;
    private ShopGUI shopGUI;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        if (!setupEconomy()) {
            getLogger().severe("Vault или экономика не найдены. Отключаюсь.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        PlayerPoints pp = (PlayerPoints) getServer().getPluginManager().getPlugin("PlayerPoints");
        if (pp == null || pp.getAPI() == null) {
            getLogger().severe("PlayerPoints не найден. Отключаюсь.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        pointsAPI = pp.getAPI();

        itemManager = new ItemManager(this);
        shopGUI = new ShopGUI(this);

        getCommand("shop").setExecutor(new ShopCommand(this));
        getServer().getPluginManager().registerEvents(new ShopListener(this), this);
        getServer().getPluginManager().registerEvents(new SpawnerListener(this), this);

        getLogger().info("Донат-магазин включён.");
    }

    private boolean setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) return false;
        RegisteredServiceProvider<Economy> rsp =
                getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) return false;
        economy = rsp.getProvider();
        return economy != null;
    }

    public static SpawnerShopPlugin getInstance() { return instance; }
    public Economy getEconomy() { return economy; }
    public PlayerPointsAPI getPointsAPI() { return pointsAPI; }
    public ItemManager getItemManager() { return itemManager; }
    public ShopGUI getShopGUI() { return shopGUI; }
}
