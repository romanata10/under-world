package com.underworld.mod.client.desktop;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;

/**
 * Takes the player for a short walk.
 *
 * <p>The keys are pressed the way the game presses them: {@code KeyMapping.set(...)} flips the
 * binding on, so vanilla movement does the walking, with sneaking, jumping and collisions all
 * behaving exactly as usual - the mod never teleports the player and never fakes a movement packet.
 * The camera is turned to follow, and the moment the event ends every key that was pressed is
 * released and the player has their own legs back.
 *
 * <p>Only the local player is touched, and only on the client, so a server sees ordinary movement.
 */
final class PlayerTakeover {
    private static final long TURN_MS = 900L;
    /** How far the camera may turn in one tick, in degrees. */
    private static final float TURN_STEP = 12.0F;

    private final long endMillis;
    private double heading;
    private long nextTurn;

    PlayerTakeover(int durationMillis) {
        this.endMillis = System.currentTimeMillis() + Math.max(800L, durationMillis);
        LocalPlayer player = Minecraft.getInstance().player;
        this.heading = player == null ? 0.0D : Math.toRadians(player.getYRot());
        this.nextTurn = System.currentTimeMillis() + TURN_MS;
    }

    /** Presses the keys for this tick. */
    void tick() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now > this.endMillis) {
            release();
            return;
        }
        if (now > this.nextTurn) {
            this.nextTurn = now + TURN_MS;
            // a new direction, sometimes a big swing, sometimes a small correction
            this.heading += (Math.random() - 0.5D)
                    * (Math.random() < 0.25D ? Math.PI * 1.6D : Math.PI * 0.7D);
        }
        // the camera follows the walk
        float targetYaw = (float) Math.toDegrees(this.heading);
        float delta = Mth.wrapDegrees(targetYaw - player.getYRot());
        player.setYRot(player.getYRot() + Mth.clamp(delta, -TURN_STEP, TURN_STEP));
        player.setYHeadRot(player.getYRot());
        player.setYBodyRot(player.getYRot());

        // and the keys go down: forward almost always, a strafe now and then, sometimes a run
        Minecraft mc = Minecraft.getInstance();
        boolean strafeLeft = Math.sin(this.heading * 3.0D) < -0.45D;
        boolean strafeRight = Math.sin(this.heading * 3.0D) > 0.45D;
        set(mc.options.keyUp, true);
        set(mc.options.keyLeft, strafeLeft);
        set(mc.options.keyRight, strafeRight);
        // running in bursts, the way a person rushes somewhere and then slows down again
        set(mc.options.keySprint, ((now / 1400L) % 3L) == 0L);
    }

    /** Gives the player back their own legs. */
    void release() {
        Minecraft mc = Minecraft.getInstance();
        for (KeyMapping mapping : new KeyMapping[]{mc.options.keyUp, mc.options.keyDown,
                mc.options.keyLeft, mc.options.keyRight, mc.options.keySprint}) {
            set(mapping, false);
        }
    }

    private static void set(KeyMapping mapping, boolean down) {
        if (mapping == null) {
            return;
        }
        try {
            KeyMapping.set(mapping.getKey(), down);
            if (down) {
                KeyMapping.click(mapping.getKey());
            }
        } catch (Throwable ignored) {
        }
    }
}
