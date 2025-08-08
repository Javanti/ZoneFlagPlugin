package com.github.javanti.zoneflag.objects;

import com.github.javanti.zoneflag.ZoneFlagPlugin;
import codelomer.github.zoneflag.events.*;
import com.github.javanti.zoneflag.events.RegionEnterEvent;
import com.github.javanti.zoneflag.events.RegionEnteredEvent;
import com.github.javanti.zoneflag.events.RegionLeaveEvent;
import com.github.javanti.zoneflag.events.RegionLeftEvent;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerEvent;

import java.util.*;

public class WgPlayer {

    private final Player player;
    private final ZoneFlagPlugin wg;
    private final List<ProtectedRegion> regions;

    public WgPlayer(Player player, ZoneFlagPlugin wg) {
        this.player = player;
        this.wg = wg;
        regions = new ArrayList<>();
    }

    public boolean updateRegions(MovementWay way, Location to, Location from, PlayerEvent parent) {
        Objects.requireNonNull(way, "MovementWay 'way' can not be null.");
        Objects.requireNonNull(to, "Location 'to' can not be null.");
        Objects.requireNonNull(from, "Location 'from' can not be null.");

        final ApplicableRegionSet toRegions = wg.getSimpleWorldGuardAPI().getRegions(to);
        final ApplicableRegionSet fromRegions = wg.getSimpleWorldGuardAPI().getRegions(from);
        if(!toRegions.getRegions().isEmpty()) {
            for(ProtectedRegion region : toRegions) {
                if(!regions.contains(region)) {
                    final RegionEnterEvent enter = new RegionEnterEvent(region, player, way, parent, from, to);
                    wg.getServer().getPluginManager().callEvent(enter);
                    if(enter.isCancelled()) {
                        return true;
                    }
                    regions.add(region);
                    wg.getServer().getScheduler().runTaskLater(wg, () -> wg.getServer().getPluginManager().callEvent(new RegionEnteredEvent(region, player, way, parent, from, to)), 1);
                }

            }

            final Set<ProtectedRegion> toRemove = new HashSet<>();

            for(ProtectedRegion oldRegion : fromRegions) {
                if(!toRegions.getRegions().contains(oldRegion)) {
                    if (leaveRegionIsCanceled(way, to, from, parent, oldRegion)) return true;
                    toRemove.add(oldRegion);
                }
            }
            regions.removeAll(toRemove);

        } else {
            for(ProtectedRegion region : regions) {
                if (leaveRegionIsCanceled(way, to, from, parent, region)) return true;
            }
            regions.clear();
        }

        return false;
    }

    private boolean leaveRegionIsCanceled(MovementWay way, Location to, Location from, PlayerEvent parent, ProtectedRegion oldRegion) {
        final RegionLeaveEvent leave = new RegionLeaveEvent(oldRegion, player, way, parent, from, to);
        wg.getServer().getPluginManager().callEvent(leave);
        if(leave.isCancelled()) {
            return true;
        }
        wg.getServer().getScheduler().runTaskLater(wg, () -> wg.getServer().getPluginManager().callEvent(new RegionLeftEvent(oldRegion, player, way, parent, from, to)), 1);
        return false;
    }

    public List<ProtectedRegion> getRegions() {
        return regions;
    }

    public Player getPlayer() {
        return player;
    }

}
