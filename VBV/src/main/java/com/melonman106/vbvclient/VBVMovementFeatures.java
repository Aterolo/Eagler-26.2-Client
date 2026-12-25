package com.melonman106.vbvclient;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/**
 * Client-side movement helpers. Server movement validation still applies;
 * these features do not alter packets or bypass server-side checks.
 */
public final class VBVMovementFeatures {
    public static boolean autoSprint;
    public static boolean speed;
    public static boolean noFall;
    public static boolean elytraFly;

    // Elytra flight assistance is deliberately an acceleration/steering helper,
    // not a server-side flight bypass. Values are persisted by VBVConfigStore.
    private static double elytraHorizontalBoost = 0.035D;
    private static double elytraVerticalAssist = 0.012D;

    private VBVMovementFeatures() {}

    public static void tick(Minecraft client) {
        if (client == null || client.player == null) return;
        var player = client.player;

        if (autoSprint) {
            boolean canSprint = !player.isCrouching()
                && player.getFoodData().getFoodLevel() > 6
                && player.input.hasForwardImpulse();
            player.setSprinting(canSprint);
        }

        // A small forward acceleration, applied only while grounded and moving.
        if (speed && player.onGround() && !player.isCrouching()
                && player.input.hasForwardImpulse()) {
            float yaw = player.getYRot() * ((float) Math.PI / 180.0F);
            Vec3 velocity = player.getDeltaMovement();
            player.setDeltaMovement(velocity.x - Math.sin(yaw) * 0.018D,
                velocity.y, velocity.z + Math.cos(yaw) * 0.018D);
        }

        // Local fall-distance suppression only. The server remains authoritative.
        if (noFall && player.getDeltaMovement().y < 0.0D) {
            player.fallDistance = 0.0F;
        }

        // Elytra travel assistance while the player is already gliding.
        // Horizontal steering follows the look vector; vertical assistance is
        // independently adjustable and remains subject to server validation.
        if (elytraFly && player.isFallFlying()) {
            Vec3 look = player.getLookAngle();
            Vec3 velocity = player.getDeltaMovement();
            double horizontalLength = Math.sqrt(look.x * look.x + look.z * look.z);
            double addX = 0.0D;
            double addZ = 0.0D;
            if (horizontalLength > 0.0001D && player.input.hasForwardImpulse()) {
                addX = (look.x / horizontalLength) * elytraHorizontalBoost;
                addZ = (look.z / horizontalLength) * elytraHorizontalBoost;
            }
            double addY = look.y * elytraVerticalAssist;
            player.setDeltaMovement(velocity.x + addX, velocity.y + addY, velocity.z + addZ);
        }
    }

    public static double elytraHorizontalBoost() { return elytraHorizontalBoost; }
    public static double elytraVerticalAssist() { return elytraVerticalAssist; }

    public static void setElytraHorizontalBoost(double value) {
        elytraHorizontalBoost = Math.max(0.0D, Math.min(0.12D, value));
    }

    public static void setElytraVerticalAssist(double value) {
        elytraVerticalAssist = Math.max(0.0D, Math.min(0.08D, value));
    }

    public static void cycleElytraHorizontalBoost() {
        double[] values = {0.02D, 0.035D, 0.05D, 0.075D, 0.10D};
        int next = 0;
        for (int i = 0; i < values.length; i++) {
            if (Math.abs(elytraHorizontalBoost - values[i]) < 0.0001D) {
                next = (i + 1) % values.length;
                break;
            }
        }
        setElytraHorizontalBoost(values[next]);
    }

    public static void cycleElytraVerticalAssist() {
        double[] values = {0.0D, 0.01D, 0.02D, 0.035D, 0.05D};
        int next = 0;
        for (int i = 0; i < values.length; i++) {
            if (Math.abs(elytraVerticalAssist - values[i]) < 0.0001D) {
                next = (i + 1) % values.length;
                break;
            }
        }
        setElytraVerticalAssist(values[next]);
    }
}
