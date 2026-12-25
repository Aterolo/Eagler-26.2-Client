package com.melonman106.vbvclient;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

/** Automatically records a waypoint when the local player dies. */
public final class VBVDeathTracker {
    private static boolean wasDead;
    private static String lastWorld = "";
    private static int deathSequence;

    private VBVDeathTracker() {}

    public static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.player == null || minecraft.level == null) {
            wasDead = false;
            return;
        }

        String world = VBVWorldMap.worldKey(minecraft);
        if (!world.equals(lastWorld)) {
            lastWorld = world;
            wasDead = false;
        }

        boolean dead = minecraft.player.getHealth() <= 0.0F;
        if (dead && !wasDead) {
            BlockPos pos = minecraft.player.blockPosition();
            int number = ++deathSequence;
            String id = "death-" + number + "-" + pos.getX() + "-" + pos.getZ();
            VBVWorldMap.addWaypoint(world, new VBVWaypoint(
                id, "Death " + number, pos.getX(), pos.getY(), pos.getZ()
            ));
        }
        wasDead = dead;
    }
}
