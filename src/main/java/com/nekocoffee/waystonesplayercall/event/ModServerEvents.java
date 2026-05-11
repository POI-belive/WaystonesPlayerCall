package com.nekocoffee.waystonesplayercall.event;

import com.nekocoffee.waystonesplayercall.core.PlayerTeleportRequestManager;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

public class ModServerEvents {
    public static void onServerTick(ServerTickEvent.Post event) {
        PlayerTeleportRequestManager.tick(event.getServer());
    }
}
