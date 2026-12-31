package com.example.spawnershop;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;

public class ItemManager {

    private final SpawnerShopPlugin plugin;
    private final NamespacedKey mobKey;
    private final NamespacedKey typeKey;
    private final NamespacedKey spawnedBySpawnerKey;
    private final NamespacedKey chunkLoaderKey;

    public static final String CHUNKLOADER_NAMESPACE = "chunkloader";
    public static final String CHUNKLOADER_KEY = "loader_type";
    public static final String CHUNKLOADER_VALUE_1X1 = "LOADER_1X1";
    public static final String CHUNKLOADER_VALUE_3X3 = "LOADER_3X3";

    public ItemManager(SpawnerShopPlugin plugin) {
        this.plugin = plugin;
        this.mobKey = new NamespacedKey(plugin, "mob_type");
        this.typeKey = new NamespacedKey(plugin, "item_type");
        this.spawnedBySpawnerKey = new NamespacedKey(plugin, "spawned_by_spawner");
        this.chunkLoaderKey = new NamespacedKey(CHUNKLOADER_NAMESPACE, CHUNKLOADER_KEY);
    }

    public NamespacedKey getMobKey() { return mobKey; }
    public NamespacedKey getTypeKey() { return typeKey; }
    public NamespacedKey getSpawnedBySpawnerKey() { return spawnedBySpawnerKey; }
    public NamespacedKey getChunkLoaderKey() { return chunkLoaderKey; }

    private Component mobName(EntityType type) {
        return Component.translatable(type.translationKey());
    }

    /** Предмет для магазина — с ценой. */
    public ItemStack createSpawner(EntityType type, int price) {
        ItemStack item = buildSpawner(type);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;

        List<Component> lore = meta.lore();
        if (lore != null) {
            lore.add(Component.empty());
            lore.add(Component.text("Цена: " + price + " HowCoins", NamedTextColor.YELLOW)
                    .decoration(TextDecoration.ITALIC, false));
            lore.add(Component.text("▶ Кликните чтобы купить", NamedTextColor.GREEN)
                    .decoration(TextDecoration.ITALIC, false));
            meta.lore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    /** Предмет для инвентаря — без цены. */
    public ItemStack createSpawnerClean(EntityType type) {
        return buildSpawner(type);
    }

    private ItemStack buildSpawner(EntityType type) {
        ItemStack item = new ItemStack(Material.SPAWNER);

        try {
            String entityId = type.getKey().getKey();
            String nbt = "{BlockEntityTag:{SpawnData:{entity:{id:\"minecraft:" + entityId + "\"}}}}";
            item = Bukkit.getUnsafe().modifyItemStack(item, nbt);
        } catch (Exception e) {
            plugin.getLogger().warning("Не удалось записать BlockEntityTag для " + type.name() + ": " + e.getMessage());
        }

        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;

        meta.displayName(Component.text("Спавнер: ", NamedTextColor.GOLD)
                .append(mobName(type).color(NamedTextColor.YELLOW))
                .decoration(TextDecoration.ITALIC, false));

        meta.lore(List.of(
                Component.text("Моб: ", NamedTextColor.GRAY)
                        .append(mobName(type).color(NamedTextColor.WHITE))
                        .decoration(TextDecoration.ITALIC, false)
        ));

        meta.getPersistentDataContainer().set(mobKey, PersistentDataType.STRING, type.name());
        meta.getPersistentDataContainer().set(typeKey, PersistentDataType.STRING, "SPAWNER");
        item.setItemMeta(meta);
        return item;
    }

    public ItemStack createPickaxe(int price) {
        ItemStack item = new ItemStack(Material.GOLDEN_PICKAXE);
        ItemMeta meta = item.getItemMeta();

        meta.displayName(Component.text("Кирка спавнеров", NamedTextColor.LIGHT_PURPLE)
                .decoration(TextDecoration.ITALIC, false)
                .decoration(TextDecoration.BOLD, true));

        meta.lore(List.of(
                Component.text("Позволяет добыть 1 спавнер", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("с сохранением моба внутри", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false),
                Component.empty(),
                Component.text("Цена: " + price + " HowCoins", NamedTextColor.YELLOW)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("▶ Кликните чтобы купить", NamedTextColor.GREEN)
                        .decoration(TextDecoration.ITALIC, false)
        ));

        short maxDurability = Material.GOLDEN_PICKAXE.getMaxDurability();
        if (meta instanceof Damageable damageable) {
            damageable.setDamage(maxDurability - 1);
        }

        meta.getPersistentDataContainer().set(typeKey, PersistentDataType.STRING, "PICKAXE");

        item.setItemMeta(meta);
        return item;
    }

    public ItemStack createPickaxeClean() {
        ItemStack item = new ItemStack(Material.GOLDEN_PICKAXE);
        ItemMeta meta = item.getItemMeta();

        meta.displayName(Component.text("Кирка спавнеров", NamedTextColor.LIGHT_PURPLE)
                .decoration(TextDecoration.ITALIC, false)
                .decoration(TextDecoration.BOLD, true));

        meta.lore(List.of(
                Component.text("Позволяет добыть 1 спавнер", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("с сохранением моба внутри", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false)
        ));

        short maxDurability = Material.GOLDEN_PICKAXE.getMaxDurability();
        if (meta instanceof Damageable damageable) {
            damageable.setDamage(maxDurability - 1);
        }

        meta.getPersistentDataContainer().set(typeKey, PersistentDataType.STRING, "PICKAXE");

        item.setItemMeta(meta);
        return item;
    }

    public ItemStack createDamagerItem(int price) {
        ItemStack item = new ItemStack(Material.BARREL);
        ItemMeta meta = item.getItemMeta();

        meta.displayName(Component.text("Блок дамагер", NamedTextColor.DARK_PURPLE)
                .decoration(TextDecoration.ITALIC, false)
                .decoration(TextDecoration.BOLD, true));

        meta.lore(List.of(
                Component.text("Автоматически атакует мобов", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("Собирает монеты и опыт", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false),
                Component.empty(),
                Component.text("Цена: " + price + " HowCoins", NamedTextColor.YELLOW)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("▶ Кликните чтобы купить", NamedTextColor.GREEN)
                        .decoration(TextDecoration.ITALIC, false)
        ));

        meta.setEnchantmentGlintOverride(true);
        meta.getPersistentDataContainer().set(typeKey, PersistentDataType.STRING, "DAMAGER");
        item.setItemMeta(meta);
        return item;
    }

    public ItemStack createDamagerClean() {
        ItemStack item = new ItemStack(Material.BARREL);
        ItemMeta meta = item.getItemMeta();

        meta.displayName(Component.text("Блок дамагер", NamedTextColor.DARK_PURPLE)
                .decoration(TextDecoration.ITALIC, false)
                .decoration(TextDecoration.BOLD, true));

        meta.lore(List.of(
                Component.text("Наносит урон радиусом 2 блока", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false)
        ));

        meta.setEnchantmentGlintOverride(true);
        meta.getPersistentDataContainer().set(typeKey, PersistentDataType.STRING, "DAMAGER");
        item.setItemMeta(meta);
        return item;
    }

    /** Предмет для магазина — с ценой. */
    public ItemStack createChunkLoaderItem(boolean is3x3, int price) {
        ItemStack item = buildChunkLoader(is3x3);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;

        List<Component> lore = meta.lore();
        if (lore != null) {
            lore.add(Component.empty());
            lore.add(Component.text("Цена: " + price + " HowCoins", NamedTextColor.YELLOW)
                    .decoration(TextDecoration.ITALIC, false));
            lore.add(Component.text("▶ Кликните чтобы купить", NamedTextColor.GREEN)
                    .decoration(TextDecoration.ITALIC, false));
            meta.lore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    /** Предмет для инвентаря — без цены. */
    public ItemStack createChunkLoaderClean(boolean is3x3) {
        return buildChunkLoader(is3x3);
    }

    private ItemStack buildChunkLoader(boolean is3x3) {
        ItemStack item = new ItemStack(Material.LODESTONE);
        ItemMeta meta = item.getItemMeta();

        String name = is3x3 ? "Прогрузчик чанков 3×3" : "Прогрузчик чанков 1×1";
        meta.displayName(Component.text(name, NamedTextColor.AQUA)
                .decoration(TextDecoration.ITALIC, false)
                .decoration(TextDecoration.BOLD, true));

        meta.lore(List.of(
                Component.text(is3x3 ? "Держит 9 чанков загруженными" : "Держит 1 чанк загруженным",
                        NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false),
                Component.text("Спавнеры, фермы и редстоун работают", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false)
        ));

        meta.setEnchantmentGlintOverride(true);
        meta.getPersistentDataContainer().set(typeKey, PersistentDataType.STRING, "CHUNKLOADER");
        meta.getPersistentDataContainer().set(chunkLoaderKey, PersistentDataType.STRING,
                is3x3 ? CHUNKLOADER_VALUE_3X3 : CHUNKLOADER_VALUE_1X1);

        item.setItemMeta(meta);
        return item;
    }

    public boolean isPickaxe(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        String t = item.getItemMeta().getPersistentDataContainer().get(typeKey, PersistentDataType.STRING);
        return "PICKAXE".equals(t);
    }

    public String getType(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer().get(typeKey, PersistentDataType.STRING);
    }

    public EntityType getMob(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        String s = item.getItemMeta().getPersistentDataContainer().get(mobKey, PersistentDataType.STRING);
        if (s == null) return null;
        try {
            return EntityType.valueOf(s);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
