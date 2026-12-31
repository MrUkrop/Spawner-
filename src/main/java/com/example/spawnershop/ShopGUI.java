package com.example.spawnershop;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public class ShopGUI {

    private final SpawnerShopPlugin plugin;

    public ShopGUI(SpawnerShopPlugin plugin) { this.plugin = plugin; }

    public void openMain(Player player) {
        ShopHolder holder = new ShopHolder("MAIN");
        Inventory inv = Bukkit.createInventory(holder, 54, Component.text("Магазин спавнеров"));
        holder.setInventory(inv);

        ItemStack glass = createGlass();
        for (int i = 0; i < 54; i++) {
            inv.setItem(i, glass);
        }

        // Наборы спавнеров: 1, 8, 16
        int p1 = plugin.getConfig().getInt("spawner_1_price", 100000);
        int p8 = plugin.getConfig().getInt("spawner_8_price", 700000);
        int p16 = plugin.getConfig().getInt("spawner_16_price", 1200000);

        inv.setItem(10, plugin.getItemManager().createEmptySpawner(1, p1));
        inv.setItem(11, plugin.getItemManager().createEmptySpawner(8, p8));
        inv.setItem(12, plugin.getItemManager().createEmptySpawner(16, p16));

        // Яйца призыва
        List<String> eggMobs = plugin.getConfig().getStringList("egg_mobs");
        int eggPrice = plugin.getConfig().getInt("egg_price", 50000);

        int[] eggSlots = {
                19, 20, 21, 22, 23, 24, 25,
                28, 29, 30, 31, 32, 33, 34,
                37, 38, 39, 40, 41
        };

        int idx = 0;
        for (String mobName : eggMobs) {
            if (idx >= eggSlots.length) break;
            EntityType type;
            try {
                type = EntityType.valueOf(mobName);
            } catch (IllegalArgumentException e) {
                continue;
            }
            ItemStack egg = plugin.getItemManager().createSpawnEgg(type, eggPrice);
            inv.setItem(eggSlots[idx], egg);
            idx++;
        }

        int pickaxePrice = plugin.getConfig().getInt("pickaxe_price", 100000);
        inv.setItem(49, plugin.getItemManager().createPickaxe(pickaxePrice));

        int damagerPrice = plugin.getConfig().getInt("damager_price", 150000);
        inv.setItem(51, plugin.getItemManager().createDamagerItem(damagerPrice));

        int cl1x1Price = plugin.getConfig().getInt("chunkloader_1x1_price", 250000);
        inv.setItem(47, plugin.getItemManager().createChunkLoaderItem(false, cl1x1Price));

        int cl3x3Price = plugin.getConfig().getInt("chunkloader_3x3_price", 600000);
        inv.setItem(48, plugin.getItemManager().createChunkLoaderItem(true, cl3x3Price));

        player.openInventory(inv);
    }

    private ItemStack createGlass() {
        ItemStack glass = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta meta = glass.getItemMeta();
        meta.displayName(Component.text(" ").decoration(TextDecoration.ITALIC, false));
        glass.setItemMeta(meta);
        return glass;
    }
}
