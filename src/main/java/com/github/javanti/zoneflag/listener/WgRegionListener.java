package com.github.javanti.zoneflag.listener;

import com.github.javanti.zoneflag.ZoneFlagPlugin;
import com.github.javanti.zoneflag.objects.MovementWay;
import com.github.javanti.zoneflag.events.RegionLeaveEvent;
import com.github.javanti.zoneflag.events.RegionLeftEvent;
import com.github.javanti.zoneflag.objects.WgPlayer;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.*;

public class WgRegionListener implements Listener {

    private final ZoneFlagPlugin wg;

    public WgRegionListener(ZoneFlagPlugin wg) {
        this.wg = wg;
    }

    @EventHandler(
            ignoreCancelled = true,
            priority = EventPriority.HIGHEST
    )
    public void onLogin(PlayerLoginEvent e) {
        if(e.getResult() != PlayerLoginEvent.Result.ALLOWED) return;
        wg.getPlayerCache().remove(e.getPlayer().getUniqueId());
        wg.getPlayerCache().put(e.getPlayer().getUniqueId(), new WgPlayer(e.getPlayer(), wg));
    }

    @EventHandler(
            priority = EventPriority.HIGHEST
    )
    public void onJoin(PlayerJoinEvent e) {
        final WgPlayer wp = wg.getPlayer(e.getPlayer().getUniqueId());
        if(wp == null) return;

        wp.updateRegions(MovementWay.SPAWN, e.getPlayer().getLocation(), e.getPlayer().getLocation(), e);

    }

    @EventHandler(
            ignoreCancelled = true,
            priority = EventPriority.HIGHEST
    )
    public void onKick(PlayerKickEvent e) {
        final WgPlayer wp = wg.getPlayer(e.getPlayer().getUniqueId());
        if(wp == null) return;

        for (ProtectedRegion region : wp.getRegions()) {
            final RegionLeaveEvent leaveEvent = new RegionLeaveEvent(region, e.getPlayer(), MovementWay.DISCONNECT, e, e.getPlayer().getLocation(), e.getPlayer().getLocation());
            final RegionLeftEvent leftEvent = new RegionLeftEvent(region, e.getPlayer(), MovementWay.DISCONNECT, e, e.getPlayer().getLocation(), e.getPlayer().getLocation());
            wg.getServer().getPluginManager().callEvent(leaveEvent);
            wg.getServer().getPluginManager().callEvent(leftEvent);
        }
        wg.getSimpleWorldGuardAPI().isInRegion(e.getPlayer().getLocation(), "name");


        wp.getRegions().clear();
        wg.getPlayerCache().remove(e.getPlayer().getUniqueId());
    }

    @EventHandler(
            priority = EventPriority.HIGHEST
    )
    public void onQuit(PlayerQuitEvent e) {
        final WgPlayer wp = wg.getPlayer(e.getPlayer().getUniqueId());
        if(wp == null) return;

        for (ProtectedRegion region : wp.getRegions()) {
            final RegionLeaveEvent leaveEvent = new RegionLeaveEvent(region, e.getPlayer(), MovementWay.DISCONNECT, e, e.getPlayer().getLocation(), e.getPlayer().getLocation());
            final RegionLeftEvent leftEvent = new RegionLeftEvent(region, e.getPlayer(), MovementWay.DISCONNECT, e, e.getPlayer().getLocation(), e.getPlayer().getLocation());
            wg.getServer().getPluginManager().callEvent(leaveEvent);
            wg.getServer().getPluginManager().callEvent(leftEvent);

        }
        wp.getRegions().clear();
        wg.getPlayerCache().remove(e.getPlayer().getUniqueId());
    }

    @EventHandler(
            ignoreCancelled = true,
            priority = EventPriority.HIGHEST
    )
    public void onMove(PlayerMoveEvent e) {
        final WgPlayer wp = wg.getPlayer(e.getPlayer().getUniqueId());
        if(wp == null) return;

        e.setCancelled(wp.updateRegions(MovementWay.MOVE, e.getTo(), e.getFrom(), e));
    }

    @EventHandler(
            ignoreCancelled = true,
            priority = EventPriority.HIGHEST
    )
    public void onMove(PlayerTeleportEvent e) {
        final WgPlayer wp = wg.getPlayer(e.getPlayer().getUniqueId());
        if(wp == null) return;

        e.setCancelled(wp.updateRegions(MovementWay.TELEPORT, e.getTo(), e.getFrom(), e));
    }

    @EventHandler(
            priority = EventPriority.HIGHEST
    )
    public void onRespawn(PlayerRespawnEvent e) {
        final WgPlayer wp = wg.getPlayer(e.getPlayer().getUniqueId());
        if(wp == null) return;

        wp.updateRegions(MovementWay.SPAWN, e.getRespawnLocation(), e.getPlayer().getLocation(), e);
    }

}
