package com.underworld.mod.util;

import com.underworld.mod.entity.WorkerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Everything that can be heard in The Office?.
 *
 * <p>worker is blind, so sound is the only channel he has. Noise is expressed the same way
 * for every source: a position and a strength in 0..1. Strength is what survives the
 * distance instead of a raw radius, so sprinting across a room carries much further than
 * a footstep, and a block being broken carries like a shout.
 *
 * <p>Sneaking is the one thing that is silently dropped here rather than in the caller:
 * a crouched player never reports footstep noise, and the heartbeat scan in
 * {@link WorkerEntity} ignores crouched players entirely, so shifting is a real hiding
 * mechanic and not just a smaller radius.
 */
public final class NoiseEvents {
    /** Every worker within this many blocks of a noise gets to hear it. */
    public static final double EARSHOT = 40.0D;

    private NoiseEvents() {
    }

    // strengths of the individual things a player does
    public static final double WALK = 0.30D;
    public static final double SPRINT = 0.85D;
    public static final double SWIM = 0.38D;
    public static final double LAND = 0.80D;
    public static final double BREAK_BLOCK = 0.95D;
    public static final double PLACE_BLOCK = 0.70D;
    public static final double ATTACK = 0.75D;
    public static final double ITEM_USE = 0.55D;
    public static final double DOOR = 0.60D;

    /**
     * Tells every worker in earshot that something happened at {@code pos}.
     *
     * @param level    server level the noise happened in
     * @param pos      where it happened
     * @param strength 0..1, multiplied by the distance falloff before it is heard
     */
    public static void report(ServerLevel level, Vec3 pos, double strength) {
        if (strength <= 0.0D) {
            return;
        }
        List<WorkerEntity> workers = level.getEntitiesOfClass(WorkerEntity.class,
                AABB.ofSize(pos, EARSHOT * 2.0D, EARSHOT * 2.0D, EARSHOT * 2.0D));
        for (WorkerEntity worker : workers) {
            if (!worker.isAlive()) {
                continue;
            }
            double dist = worker.position().distanceTo(pos);
            if (dist > EARSHOT) {
                continue;
            }
            double falloff = 1.0D - dist / EARSHOT;
            worker.hearNoise(pos, strength * falloff);
        }
    }

    /** Footstep-ish noise for a mob that is walking on the floor. */
    public static double stepStrength(Mob mob) {
        if (mob.isCrouching()) {
            return 0.0D;
        }
        if (mob.isSprinting()) {
            return SPRINT;
        }
        return mob.isSwimming() ? SWIM : WALK;
    }

    /** A block being placed or broken is loud, but silent blocks still make some noise. */
    public static double blockStrength(BlockState state) {
        float hardness = state.getDestroySpeed(null, null);
        if (hardness <= 0.0F) {
            return PLACE_BLOCK * 0.6D;
        }
        return PLACE_BLOCK;
    }
}
