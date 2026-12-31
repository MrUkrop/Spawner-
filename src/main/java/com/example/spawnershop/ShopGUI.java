package com.example.spawnershop;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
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

    /** Главное меню с 3 разделами по центру */
    public void openMain(Player player) {
        ShopHolder holder = new ShopHolder("MAIN");
        Inventory inv = Bukkit.createInventory(holder, 27, Component.text("Донат-магазин"));
        holder.setInventory(inv);

        fillGlass(inv);

        // 3 раздела по центру: слоты 11, 13, 15 (между ними по 1 слоту)
        inv.setItem(11, createCategory(Material.SPAWNER, "Спавнеры",
                List.of("Наборы спавнеров", "1 / 8 / 16 штук")));
        inv.setItem(13, createCategory(Material.ZOMBIE_SPAWN_EGG, "Яйца для спавнеров",
                List.of("Яйца призыва для", "установки моба в спавнер")));
        inv.setItem(15, createCategory(Material.GOLDEN_PICKAXE, "Уникальные предметы",
                List.of("Кирка спавнеров", "Блок дамагер", "Прогрузчики чанков")));

        player.openInventory(inv);
    }

    /** Раздел 1: Спавнеры (наборы 1/8/16) */
    public void openSpawners(Player player) {
        ShopHolder holder = new ShopHolder("SPAWNERS");
        Inventory inv = Bukkit.createInventory(holder, 27, Component.text("Спавнеры"));
        holder.setInventory(inv);

        fillGlass(inv);

        int p1 = plugin.getConfig().getInt("spawner_1_price", 100000);
        int p8 = plugin.getConfig().getInt("spawner_8_price", 700000);
        int p16 = plugin.getConfig().getInt("spawner_16_price", 1200000);

        inv.setItem(11, plugin.getItemManager().createEmptySpawner(1, p1));
        inv.setItem(13, plugin.getItemManager().createEmptySpawner(8, p8));
        inv.setItem(15, plugin.getItemManager().createEmptySpawner(16, p16));

        inv.setItem(22, createBackButton());

        player.openInventory(inv);
    }

    /** Раздел 2: Яйца для спавнеров */
    public void openEggs(Player player) {
        ShopHolder holder = new ShopHolder("EGGS");
        Inventory inv = Bukkit.createInventory(holder, 54, Component.text("Яйца для спавнеров"));
        holder.setInventory(inv);

        fillGlass(inv);

        List<String> eggMobs = plugin.getConfig().getStringList("egg_mobs");
        int eggPrice = plugin.getConfig().getInt("egg_price", 50000);

        int[] slots = {
                10, 11, 12, 13, 14, 15, 16,
                19, 20, 21, 22, 23, 24, 25,
                28, 29, 30, 31, 32, 33, 34
        };

        int idx = 0;
        for (String mobName : eggMobs) {
            if (idx >= slots.length) break;
            EntityType type;
            try {
                type = EntityType.valueOf(mobName);
            } catch (IllegalArgumentException e) {
                continue;
            }
            inv.setItem(slots[idx], plugin.getItemManager().createSpawnEgg(type, eggPrice));
            idx++;
        }

        inv.setItem(49, createBackButton());

        player.openInventory(inv);
    }

    /** Раздел 3: Уникальные предметы */
    public void openUnique(Player player) {
        ShopHolder holder = new ShopHolder("UNIQUE");
        Inventory inv = Bukkit.createInventory(holder, 27, Component.text("Уникальные предметы"));
        holder.setInventory(inv);

        fillGlass(inv);

        int pickaxePrice = plugin.getConfig().getInt("pickaxe_price", 100000);
        int damagerPrice = plugin.getConfig().getInt("damager_price", 150000);
        int cl1x1 = plugin.getConfig().getInt("chunkloader_1x1_price", 250000);
        int cl3x3 = plugin.getConfig().getInt("chunkloader_3x3_price", 600000);

        inv.setItem(10, plugin.getItemManager().createPickaxe(pickaxePrice));
        inv.setItem(12, plugin.getItemManager().createDamagerItem(damagerPrice));
        inv.setItem(14, plugin.getItemManager().createChunkLoaderItem(false, cl1x1));
        inv.setItem(16, plugin.getItemManager().createChunkLoaderItem(true, cl3x3));

        inv.setItem(22, createBackButton());

        player.openInventory(inv);
    }

    private void fillGlass(Inventory inv) {
        ItemStack glass = createGlass();
        for (int i = 0; i < inv.getSize(); i++) {
            if (inv.getItem(i) == null || inv.getItem(i).getType().isAir()) {
                inv.setItem(i, glass);
            }
        }
    }

    private ItemStack createCategory(Material mat, String name, List<String> lore) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();

        meta.displayName(Component.text(name, NamedTextColor.GOLD)
                .decoration(TextDecoration.ITALIC, false)
                .decoration(TextDecoration.BOLD, true));

        meta.lore(lore.stream()
                .map(s -> Component.text(s, NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false))
                .toList());

        meta.setEnchantmentGlintOverride(true);
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createBackButton() {
        ItemStack item = new ItemStack(Material.ARROW);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("← Назад", NamedTextColor.RED)
                .decoration(TextDecoration.ITALIC, false));
        item.setItemMeta(meta);
        return item;
    }

    /** Жёлтая стеклянная панель без названия */
    private ItemStack createGlass() {
        ItemStack glass = new ItemStack(Material.YELLOW_STAINED_GLASS_PANE);
        ItemMeta meta = glass.getItemMeta();
        meta.displayName(Component.empty());
        glass.setItemMeta(meta);
        return glass;
    }
}
