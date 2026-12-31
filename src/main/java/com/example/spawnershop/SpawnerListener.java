package com.example.spawnershop;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.SpawnerSpawnEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

public class SpawnerListener implements Listener {

    private final SpawnerShopPlugin plugin;

    public SpawnerListener(SpawnerShopPlugin plugin) { this.plugin = plugin; }

    /** Установка пустого спавнера из магазина */
    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        ItemStack item = event.getItemInHand();
        ItemManager im = plugin.getItemManager();
        if (!"SPAWNER_EMPTY".equals(im.getType(item))) return;

        Block block = event.getBlockPlaced();

        Bukkit.getScheduler().runTask(plugin, () -> {
            BlockState state = block.getState();
            if (!(state instanceof CreatureSpawner spawner)) return;

            spawner.setRequiredPlayerRange(0);
            spawner.setMinSpawnDelay(133);
            spawner.setMaxSpawnDelay(533);
            spawner.setSpawnCount(6);
            spawner.setDelay(0);

            spawner.update(true, true);
        });
    }

    /** ПКМ яйцом призыва по спавнеру — задаём моба */
    @EventHandler
    public void onEggUse(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        Block block = event.getClickedBlock();
        if (block == null || block.getType() != Material.SPAWNER) return;

        ItemStack item = event.getItem();
        ItemManager im = plugin.getItemManager();
        if (!"SPAWN_EGG".equals(im.getType(item))) return;

        EntityType type = im.getMob(item);
        if (type == null) return;

        event.setCancelled(true);

        BlockState state = block.getState();
        if (state instanceof CreatureSpawner spawner) {
            spawner.setSpawnedType(type);
            spawner.setRequiredPlayerRange(0);
            spawner.setMinSpawnDelay(133);
            spawner.setMaxSpawnDelay(533);
            spawner.setSpawnCount(6);
            spawner.setDelay(0);
            spawner.update(true, true);
        }

        Player player = event.getPlayer();
        if (player.getGameMode() != GameMode.CREATIVE) {
            item.setAmount(item.getAmount() - 1);
        }

        player.sendMessage(Component.text("Тип спавнера изменён: ", NamedTextColor.GREEN)
                .append(Component.translatable(type.translationKey()).color(NamedTextColor.YELLOW)));
    }

    /** Помечаем мобов со спавнера */
    @EventHandler
    public void onSpawnerSpawn(SpawnerSpawnEvent event) {
        event.getEntity().getPersistentDataContainer().set(
                plugin.getItemManager().getSpawnedBySpawnerKey(),
                PersistentDataType.BYTE,
                (byte) 1
        );
    }

    /** Награда за убийство моба со спавнера */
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

    /** Добыча спавнера кастомной киркой */
    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        if (block.getType() != Material.SPAWNER) return;

        ItemStack tool = event.getPlayer().getInventory().getItemInMainHand();
        if (!plugin.getItemManager().isPickaxe(tool)) return;

        EntityType type = null;
        BlockState state = block.getState();
        if (state instanceof CreatureSpawner spawner) {
            type = spawner.getSpawnedType();
        }

        event.setDropItems(false);
        block.getWorld().dropItemNaturally(block.getLocation(),
                plugin.getItemManager().createEmptySpawnerClean(1));

        if (type != null) {
            block.getWorld().dropItemNaturally(block.getLocation(),
                    plugin.getItemManager().createSpawnEggClean(type));
        }

        event.getPlayer().sendMessage(Component.text("Спавнер добыт!", NamedTextColor.GREEN));
    }
}
