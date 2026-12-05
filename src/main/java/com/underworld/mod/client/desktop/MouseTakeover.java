package com.underworld.mod.client.desktop;

import java.awt.Point;
import java.awt.Robot;

/**
 * Grabs the cursor for a few seconds and moves it.
 *
 * <p>Nothing is clicked and no button state is changed: only {@code mouseMove} is ever called, so
 * whatever the player is doing keeps working. The cursor wanders in small, organic steps - a slow
 * drag in one direction, a pause, a correction - rather than a straight line, which is what makes
 * it read as a hand rather than as a script.
 *
 * <p>It always lets go: {@link #release()} puts the cursor back exactly where it was found, and
 * that also runs when the event is stopped early or the game closes.
 */
final class MouseTakeover {
    private static final long STEP_MS = 40L;

    private final Robot robot;
    private final long endMillis;
    private final Point start;
    private long lastStep;
    private double angle;
    private int ticksSinceTurn;

    MouseTakeover(int durationMillis) {
        DesktopSurface.bypassHeadless();
        this.robot = DesktopSurface.available() ? DesktopSurface.newRobot() : null;
        this.start = locationOrNull();
        this.endMillis = System.currentTimeMillis() + Math.max(600L, durationMillis);
        this.angle = Math.random() * Math.PI * 2.0D;
    }

    private static Point locationOrNull() {
        try {
            java.awt.PointerInfo info = java.awt.MouseInfo.getPointerInfo();
            return info == null ? null : info.getLocation();
        } catch (Throwable t) {
            return null;
        }
    }

    /** Moves the cursor one small step. Called once a client tick. */
    void tick() {
        if (this.robot == null || System.currentTimeMillis() > this.endMillis) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - this.lastStep < STEP_MS) {
            return;
        }
        this.lastStep = now;
        try {
            Point now2 = locationOrNull();
            if (now2 == null) {
                now2 = this.start;
            }
            if (now2 == null) {
                return;
            }
            // a slow wander: the heading drifts, and every so often it changes its mind
            this.angle += (Math.random() - 0.5D) * 0.35D;
            if (++this.ticksSinceTurn > 22) {
                this.ticksSinceTurn = 0;
                this.angle = Math.random() * Math.PI * 2.0D;
            }
            int dx = (int) Math.round(Math.cos(this.angle) * 7.0D);
            int dy = (int) Math.round(Math.sin(this.angle) * 7.0D);
            this.robot.mouseMove(now2.x + dx, now2.y + dy);
            this.robot.waitForIdle();
        } catch (Throwable ignored) {
        }
    }

    /** Puts the cursor back where it was and lets the mouse go. */
    void release() {
        if (this.robot == null || this.start == null) {
            return;
        }
        try {
            this.robot.mouseMove(this.start.x, this.start.y);
        } catch (Throwable ignored) {
        }
    }
}
