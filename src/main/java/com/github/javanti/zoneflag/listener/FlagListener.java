package com.github.javanti.zoneflag.listener;

import com.github.javanti.zoneflag.ZoneFlagPlugin;
import codelomer.github.zoneflag.events.*;
import com.github.javanti.zoneflag.events.RegionEnterEvent;
import com.github.javanti.zoneflag.events.RegionLeaveEvent;
import com.github.javanti.zoneflag.flag.ZoneFlag;
import com.sk89q.worldguard.protection.flags.StateFlag;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;


public class FlagListener implements Listener {
    private final ZoneFlagPlugin instance = ZoneFlagPlugin.getInstance();

    @EventHandler
    public void leaveRegion(RegionLeaveEvent event){
        StateFlag zoneFlag = ZoneFlag.getRegisteredFlag();
        if (zoneFlag == null) return;

        StateFlag.State state = event.getRegion().getFlag(zoneFlag);
        if (state == StateFlag.State.ALLOW) {
            instance.startDamageTask(event.getPlayer());
            return;
        }
    }

    @EventHandler
    public void enterRegion(RegionEnterEvent event){
        StateFlag zoneFlag = ZoneFlag.getRegisteredFlag();
        if (zoneFlag == null) return;

        StateFlag.State state = event.getRegion().getFlag(zoneFlag);
        if (state == StateFlag.State.ALLOW) {
            instance.cancelDamageTask(event.getPlayer());
        }

    }


    @EventHandler
    public void onLeave(PlayerQuitEvent event){
        instance.cancelDamageTask(event.getPlayer());
    }


}
