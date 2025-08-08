package com.github.javanti.zoneflag;

import com.github.javanti.zoneflag.api.SimpleWorldGuardAPI;
import com.github.javanti.zoneflag.objects.MovementWay;
import com.github.javanti.zoneflag.flag.ZoneFlag;
import com.github.javanti.zoneflag.listener.FlagListener;
import com.github.javanti.zoneflag.listener.WgRegionListener;
import com.github.javanti.zoneflag.objects.WgPlayer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class ZoneFlagPlugin extends JavaPlugin {
    private final Map<UUID,BukkitTask> tasks = new HashMap<>();
    private static ZoneFlagPlugin instance;
    private HashMap<UUID, WgPlayer> playerCache;
    private SimpleWorldGuardAPI simpleWorldGuardAPI;

    @Override
    public void onLoad(){
        instance = this;
        playerCache = new HashMap<>();
        simpleWorldGuardAPI = new SimpleWorldGuardAPI();
        ZoneFlag.register();
    }

    @Override
    public void onEnable(){
        saveDefaultConfig();
        playerCache.clear();
        Bukkit.getPluginManager().registerEvents(new FlagListener(),this);
        Bukkit.getPluginManager().registerEvents(new WgRegionListener(this),this);
        getServer().getOnlinePlayers().forEach(player -> playerCache.put(player.getUniqueId(), new WgPlayer(player, instance)));

    }

    @Override
    public void onDisable(){
        Bukkit.getScheduler().cancelTasks(this);
    }

    public void startDamageTask(Player player){
        if(player == null) return;
        if(taskActive(player.getUniqueId())){
            return;
        }
        tasks.put(player.getUniqueId(), Bukkit.getScheduler().runTaskTimer(instance, () -> {
            player.damage(getDamageAmount());
            if(!player.hasPotionEffect(PotionEffectType.BLINDNESS)){
                player.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, Integer.MAX_VALUE, 1));
            }
        },0,getIntervalSeconds()* 20L));
    }

    private boolean taskActive(UUID uniqueId) {
        BukkitTask task = tasks.get(uniqueId);
        return task != null && !task.isCancelled();
    }

    public void cancelDamageTask(Player player){
        BukkitTask task = tasks.remove(player.getUniqueId());
        if(task == null || task.isCancelled()) return;
        task.cancel();
        player.removePotionEffect(PotionEffectType.BLINDNESS);

    }

    private int getIntervalSeconds(){
        return getConfig().getInt("task.interval",1);
    }

    private double getDamageAmount(){
        return getConfig().getDouble("damage.amount",0.1);
    }


    public boolean updateRegions(WgPlayer player, MovementWay way, Location to, Location from, PlayerEvent parent) {
        Objects.requireNonNull(player, "WgPlayer 'player' can not be null.");
        return player.updateRegions(way, to, from, parent);
    }

    public SimpleWorldGuardAPI getSimpleWorldGuardAPI() {
        return simpleWorldGuardAPI;
    }

    public WgPlayer getPlayer(UUID uuid) {
        return playerCache.get(uuid);
    }

    public HashMap<UUID, WgPlayer> getPlayerCache() {
        return playerCache;
    }

    public static ZoneFlagPlugin getInstance() {
        return instance;
    }
}
