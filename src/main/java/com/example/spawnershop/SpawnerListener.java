package com.example.spawnershop;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.SpawnerSpawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

public class SpawnerListener implements Listener {

    private final SpawnerShopPlugin plugin;

    public SpawnerListener(SpawnerShopPlugin plugin) { this.plugin = plugin; }

    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        ItemStack item = event.getItemInHand();
        ItemManager im = plugin.getItemManager();
        if (!"SPAWNER".equals(im.getType(item))) return;

        EntityType type = im.getMob(item);
        if (type == null) return;

        Block block = event.getBlockPlaced();

        // Применяем параметры через 1 тик, когда BlockEntityTag из предмета уже применился
        Bukkit.getScheduler().runTask(plugin, () -> {
            BlockState state = block.getState();
            if (!(state instanceof CreatureSpawner spawner)) return;

            // 1. Тип моба
            if (spawner.getSpawnedType() != type) {
                spawner.setSpawnedType(type);
            }

            // 2. Работа без игрока рядом
            spawner.setRequiredPlayerRange(0);

            // 3. Ускоренный спавн (1.5x от ванильного 200–800)
            spawner.setMinSpawnDelay(133);
            spawner.setMaxSpawnDelay(533);
            spawner.setSpawnCount(6);

            spawner.update(true, false);
        });
    }

    @EventHandler
    public void onSpawnerSpawn(SpawnerSpawnEvent event) {
        event.getEntity().getPersistentDataContainer().set(
                plugin.getItemManager().getSpawnedBySpawnerKey(),
                PersistentDataType.BYTE,
                (byte) 1
        );
    }

    @EventHandler
    public void onDeath(EntityDeathEvent event) {
        boolean spawnedBySpawner = event.getEntity().getPersistentDataContainer().has(
                plugin.getItemManager().getSpawnedBySpawnerKey(),
                PersistentDataType.BYTE
        );
        if (!spawnedBySpawner) return;

        Player killer = event.getEntity().getKiller();
        if (killer == null) return;

        int reward = plugin.getConfig().getInt("mob_kill_reward", 1000);
        plugin.getPointsAPI().give(killer.getUniqueId(), reward);
        killer.sendMessage(Component.text("+" + reward + " HowCoins за убийство моба со спавнера", NamedTextColor.GOLD));
    }

    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        if (block.getType() != Material.SPAWNER) return;

        ItemStack tool = event.getPlayer().getInventory().getItemInMainHand();
        if (!plugin.getItemManager().isPickaxe(tool)) return;

        EntityType type = EntityType.PIG;
        BlockState state = block.getState();
        if (state instanceof CreatureSpawner spawner && spawner.getSpawnedType() != null) {
            type = spawner.getSpawnedType();
        }

        event.setDropItems(false);
        block.getWorld().dropItemNaturally(block.getLocation(),
                plugin.getItemManager().createSpawnerClean(type));

        event.getPlayer().sendMessage(Component.text("Спавнер добыт!", NamedTextColor.GREEN));
    }
}
