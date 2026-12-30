package com.example.spawnershop;

import org.black_ixx.playerpoints.PlayerPoints;
import org.black_ixx.playerpoints.PlayerPointsAPI;
import org.bukkit.plugin.java.JavaPlugin;

public class SpawnerShopPlugin extends JavaPlugin {

    private static SpawnerShopPlugin instance;
    private PlayerPointsAPI pointsAPI;
    private ItemManager itemManager;
    private ShopGUI shopGUI;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        PlayerPoints pp = (PlayerPoints) getServer().getPluginManager().getPlugin("PlayerPoints");
        if (pp == null || pp.getAPI() == null) {
            getLogger().severe("PlayerPoints не найден. Отключаюсь.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        pointsAPI = pp.getAPI();

        itemManager = new ItemManager(this);
        shopGUI = new ShopGUI(this);

        getCommand("spawnershop").setExecutor(new ShopCommand(this));
        getServer().getPluginManager().registerEvents(new ShopListener(this), this);
        getServer().getPluginManager().registerEvents(new SpawnerListener(this), this);

        getLogger().info("SpawnerShop включён.");
    }

    public static SpawnerShopPlugin getInstance() { return instance; }
    public PlayerPointsAPI getPointsAPI() { return pointsAPI; }
    public ItemManager getItemManager() { return itemManager; }
    public ShopGUI getShopGUI() { return shopGUI; }
}
