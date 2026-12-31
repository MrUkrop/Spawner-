package com.example.spawnershop;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

public class ShopListener implements Listener {

    private final SpawnerShopPlugin plugin;

    public ShopListener(SpawnerShopPlugin plugin) { this.plugin = plugin; }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof ShopHolder holder)) return;
        if (event.getClickedInventory() == null) return;
        if (!event.getClickedInventory().equals(event.getInventory())) return;

        // Все клики в меню заблокированы
        event.setCancelled(true);

        if (event.getCurrentItem() == null || event.getCurrentItem().getType().isAir()) return;
        if (!(event.getWhoClicked() instanceof Player player)) return;

        ItemStack clicked = event.getCurrentItem();
        String menu = holder.getMenuType();

        // Главное меню — навигация по 3 разделам
        if ("MAIN".equals(menu)) {
            int slot = event.getSlot();
            if (slot == 11) plugin.getShopGUI().openSpawners(player);
            else if (slot == 13) plugin.getShopGUI().openEggs(player);
            else if (slot == 15) plugin.getShopGUI().openUnique(player);
            return;
        }

        // Кнопка "Назад"
        if (clicked.getType() == Material.ARROW) {
            plugin.getShopGUI().openMain(player);
            return;
        }

        // Жёлтое стекло — не кликабельно
        if (clicked.getType() == Material.YELLOW_STAINED_GLASS_PANE) {
            return;
        }

        ItemManager im = plugin.getItemManager();

        // Кирка
        if (im.isPickaxe(clicked)) {
            int price = plugin.getConfig().getInt("pickaxe_price", 100000);
            if (tryBuy(player, price)) {
                give(player, im.createPickaxeClean());
            }
            return;
        }

        // Дамагер
        if ("DAMAGER".equals(im.getType(clicked))) {
            int price = plugin.getConfig().getInt("damager_price", 150000);
            if (tryBuy(player, price)) {
                give(player, im.createDamagerClean());
            }
            return;
        }

        // Прогрузчик
        if ("CHUNKLOADER".equals(im.getType(clicked))) {
            String loaderType = clicked.getItemMeta().getPersistentDataContainer()
                    .get(im.getChunkLoaderKey(), PersistentDataType.STRING);
            boolean is3x3 = ItemManager.CHUNKLOADER_VALUE_3X3.equals(loaderType);
            int price = plugin.getConfig().getInt(is3x3 ? "chunkloader_3x3_price" : "chunkloader_1x1_price",
                    is3x3 ? 600000 : 250000);
            if (tryBuy(player, price)) {
                give(player, im.createChunkLoaderClean(is3x3));
            }
            return;
        }

        // Пустой спавнер (набор 1/8/16)
        if ("SPAWNER_EMPTY".equals(im.getType(clicked))) {
            int amount = clicked.getAmount();
            String configKey = switch (amount) {
                case 16 -> "spawner_16_price";
                case 8 -> "spawner_8_price";
                default -> "spawner_1_price";
            };
            int price = plugin.getConfig().getInt(configKey, 100000);
            if (tryBuy(player, price)) {
                give(player, im.createEmptySpawnerClean(amount));
            }
            return;
        }

        // Яйцо призыва
        if ("SPAWN_EGG".equals(im.getType(clicked))) {
            EntityType type = im.getMob(clicked);
            if (type == null) return;
            int price = plugin.getConfig().getInt("egg_price", 50000);
            if (tryBuy(player, price)) {
                give(player, im.createSpawnEggClean(type));
            }
            return;
        }
    }

    private boolean tryBuy(Player player, int price) {
        var api = plugin.getPointsAPI();
        int balance = api.look(player.getUniqueId());
        if (balance < price) {
            player.sendMessage(Component.text("Недостаточно HowCoins! Нужно: " + price, NamedTextColor.RED));
            return false;
        }
        boolean ok = api.take(player.getUniqueId(), price);
        if (!ok) {
            player.sendMessage(Component.text("Ошибка списания!", NamedTextColor.RED));
            return false;
        }
        player.sendMessage(Component.text("Покупка успешна (-" + price + " HowCoins)", NamedTextColor.GREEN));
        return true;
    }

    private void give(Player player, ItemStack item) {
        if (player.getInventory().firstEmpty() == -1) {
            player.getWorld().dropItemNaturally(player.getLocation(), item);
        } else {
            player.getInventory().addItem(item);
        }
    }
}
