package com.github.javanti.zoneflag.flag;

import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.flags.registry.FlagConflictException;

public class ZoneFlag {
    private static StateFlag registeredFlag;

    public static void register() {
        try {
            StateFlag flag = new StateFlag("zone-flag", true);
            WorldGuard.getInstance().getFlagRegistry().register(flag);
            registeredFlag = flag;
        } catch (FlagConflictException e) {
            throw new RuntimeException("other plugin create custom flag <<zone-flag>>", e);
        }
    }

    public static StateFlag getRegisteredFlag() {
        return registeredFlag;
    }
}
