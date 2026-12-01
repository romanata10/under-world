package com.underworld.mod.client.dimension;

import com.underworld.mod.config.UnderWorldConfigHolder;
import com.underworld.mod.registry.ModDimensions;
import com.underworld.mod.registry.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;

public final class DimensionMusicHandler {
    @Nullable
    private static ResourceKey<Level> lastDimension = null;

    private DimensionMusicHandler() {}

    @SubscribeEvent
    public static void onClientTick(final TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) {
            lastDimension = null;
            return;
        }
        ResourceKey<Level> current = level.dimension();
        if (!current.equals(lastDimension)) {
            lastDimension = current;
            if (UnderWorldConfigHolder.isCustomMusicEnabled()) {
                mc.getMusicManager().stopPlaying();
            }
        }
    }

    @Nullable
    public static Music resolveCustomMusic(@Nullable ClientLevel level) {
        if (level == null || !UnderWorldConfigHolder.isCustomMusicEnabled()) {
            return null;
        }
        if (ModDimensions.isFunWorld(level)) {
            return createMusic(ModSounds.MUSIC_FUN_WORLD.get(), 40, 220);
        }
        if (ModDimensions.isMaze(level)) {
            return createMusic(ModSounds.MUSIC_MAZE.get(), 40, 220);
        }
        if (ModDimensions.isError(level)) {
            return createMusic(ModSounds.MUSIC_THE_ERROR.get(), 40, 220);
        }
        if (ModDimensions.isTime(level)) {
            return createMusic(ModSounds.MUSIC_THE_TIME.get(), 40, 220);
        }
        if (ModDimensions.isPlains(level)) {
            return createMusic(ModSounds.MUSIC_PLAINS.get(), 40, 220);
        }
        if (ModDimensions.isWindOcean(level)) {
            return createMusic(ModSounds.MUSIC_WIND_OCEAN.get(), 40, 220);
        }
        if (ModDimensions.isXp(level)) {
            return createMusic(ModSounds.MUSIC_XP.get(), 40, 220);
        }
        if (ModDimensions.isBrowser(level)) {
            return createMusic(ModSounds.MUSIC_BROWSER.get(), 40, 220);
        }
        if (ModDimensions.isSkyCity(level)) {
            return createMusic(ModSounds.MUSIC_SKY_CITY.get(), 40, 220);
        }
        if (ModDimensions.isOldCity(level)) {
            return createMusic(ModSounds.MUSIC_OLD_CITY.get(), 40, 220);
        }
        if (ModDimensions.isUnderVoid(level)) {
            return createMusic(ModSounds.MUSIC_UNDER_VOID.get(), 40, 220);
        }
        if (ModDimensions.isFreedom(level)) {
            return createMusic(ModSounds.MUSIC_FREEDOM.get(), 40, 220);
        }
        if (ModDimensions.isPipesDreams(level)) {
            return createMusic(ModSounds.MUSIC_PIPES_DREAMS.get(), 40, 220);
        }
        if (ModDimensions.isHall(level)) {
            return createMusic(ModSounds.MUSIC_THE_HALL.get(), 20, 120);
        }
        if (ModDimensions.isBetaAi(level)) {
            return createMusic(ModSounds.MUSIC_BETA_AI.get(), 40, 220);
        }
        if (ModDimensions.isTheVoid(level)) {
            return createMusic(ModSounds.MUSIC_THE_VOID.get(), 20, 140);
        }
        if (ModDimensions.isOtherBrickWorld(level)) {
            return createMusic(ModSounds.MUSIC_BRICK_WORLD.get(), 40, 200);
        }
        if (ModDimensions.isCoralReef(level)) {
            return createMusic(ModSounds.MUSIC_CORAL_REEF.get(), 40, 220);
        }
        if (ModDimensions.isInfiniteCaves(level)) {
            return createMusic(ModSounds.MUSIC_INFINITE_CAVES.get(), 40, 220);
        }
        if (ModDimensions.isVoidcraft(level)) {
            return createMusic(ModSounds.MUSIC_VOIDCRAFT.get(), 20, 140);
        }
        if (ModDimensions.isThePlayground(level)) {
            return createMusic(ModSounds.MUSIC_PLAYGROUND.get(), 40, 220);
        }
        if (ModDimensions.isTheHouse(level)) {
            return createMusic(ModSounds.MUSIC_THE_HOUSE.get(), 20, 140);
        }
        if (ModDimensions.isTheOffice(level)) {
            return createMusic(ModSounds.MUSIC_THE_OFFICE.get(), 40, 220);
        }
        if (level.dimension().equals(Level.OVERWORLD) && UnderWorldConfigHolder.isOverworldCustomMusicEnabled()) {
            return createMusic(ModSounds.MUSIC_OVERWORLD.get(), 120, 600);
        }
        return null;
    }

    private static Music createMusic(SoundEvent event, int minDelay, int maxDelay) {
        Holder<SoundEvent> holder = ForgeRegistries.SOUND_EVENTS.getHolder(event)
                .orElseGet(() -> Holder.direct(event));
        return new Music(holder, minDelay, maxDelay, true);
    }
}
