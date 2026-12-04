package com.underworld.mod.registry;

import com.mojang.serialization.Codec;
import com.underworld.mod.UnderWorldMod;
import com.underworld.mod.world.dimension.BrowserChunkGenerator;
import com.underworld.mod.world.dimension.BetaAiChunkGenerator;
import com.underworld.mod.world.dimension.BrickWorldChunkGenerator;
import com.underworld.mod.world.dimension.CoralReefChunkGenerator;
import com.underworld.mod.world.dimension.ErrorChunkGenerator;
import com.underworld.mod.world.dimension.FreedomChunkGenerator;
import com.underworld.mod.world.dimension.FunWorldChunkGenerator;
import com.underworld.mod.world.dimension.HallChunkGenerator;
import com.underworld.mod.world.dimension.HouseChunkGenerator;
import com.underworld.mod.world.dimension.OfficeChunkGenerator;
import com.underworld.mod.world.dimension.EndlessMountainsChunkGenerator;
import com.underworld.mod.world.dimension.HouseInPlainsChunkGenerator;
import com.underworld.mod.world.dimension.SkyHouseChunkGenerator;
import com.underworld.mod.world.dimension.TeleporterStairsChunkGenerator;
import com.underworld.mod.world.dimension.InfiniteCavesChunkGenerator;
import com.underworld.mod.world.dimension.MazeChunkGenerator;
import com.underworld.mod.world.dimension.OldCityChunkGenerator;
import com.underworld.mod.world.dimension.PipesDreamsChunkGenerator;
import com.underworld.mod.world.dimension.PlainsChunkGenerator;
import com.underworld.mod.world.dimension.PlaygroundChunkGenerator;
import com.underworld.mod.world.dimension.SkyCityChunkGenerator;
import com.underworld.mod.world.dimension.TheVoidChunkGenerator;
import com.underworld.mod.world.dimension.TimeChunkGenerator;
import com.underworld.mod.world.dimension.UnderVoidChunkGenerator;
import com.underworld.mod.world.dimension.VoidcraftChunkGenerator;
import com.underworld.mod.world.dimension.WindOceanChunkGenerator;
import com.underworld.mod.world.dimension.XpDesktopChunkGenerator;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModChunkGenerators {
    public static final DeferredRegister<Codec<? extends ChunkGenerator>> CHUNK_GENERATORS =
            DeferredRegister.create(Registries.CHUNK_GENERATOR, UnderWorldMod.MOD_ID);

    public static final RegistryObject<Codec<FunWorldChunkGenerator>> THE_FUN_WORLD =
            CHUNK_GENERATORS.register("the_fun_world", () -> FunWorldChunkGenerator.CODEC);

    public static final RegistryObject<Codec<MazeChunkGenerator>> MAZE =
            CHUNK_GENERATORS.register("maze", () -> MazeChunkGenerator.CODEC);

    public static final RegistryObject<Codec<ErrorChunkGenerator>> THE_ERROR =
            CHUNK_GENERATORS.register("the_error", () -> ErrorChunkGenerator.CODEC);

    public static final RegistryObject<Codec<TimeChunkGenerator>> THE_TIME =
            CHUNK_GENERATORS.register("the_time", () -> TimeChunkGenerator.CODEC);

    public static final RegistryObject<Codec<PlainsChunkGenerator>> THE_PLAINS =
            CHUNK_GENERATORS.register("the_plains", () -> PlainsChunkGenerator.CODEC);

    public static final RegistryObject<Codec<WindOceanChunkGenerator>> THE_WIND_OCEAN =
            CHUNK_GENERATORS.register("the_wind_ocean", () -> WindOceanChunkGenerator.CODEC);

    public static final RegistryObject<Codec<XpDesktopChunkGenerator>> THE_XP =
            CHUNK_GENERATORS.register("the_xp", () -> XpDesktopChunkGenerator.CODEC);

    public static final RegistryObject<Codec<BrowserChunkGenerator>> THE_BROWSER =
            CHUNK_GENERATORS.register("the_browser", () -> BrowserChunkGenerator.CODEC);

    public static final RegistryObject<Codec<SkyCityChunkGenerator>> SKY_CITY =
            CHUNK_GENERATORS.register("sky_city", () -> SkyCityChunkGenerator.CODEC);

    public static final RegistryObject<Codec<OldCityChunkGenerator>> OLD_CITY =
            CHUNK_GENERATORS.register("old_city", () -> OldCityChunkGenerator.CODEC);

    public static final RegistryObject<Codec<UnderVoidChunkGenerator>> UNDER_VOID =
            CHUNK_GENERATORS.register("under_void", () -> UnderVoidChunkGenerator.CODEC);

    public static final RegistryObject<Codec<FreedomChunkGenerator>> THE_FREEDOM =
            CHUNK_GENERATORS.register("the_freedom", () -> FreedomChunkGenerator.CODEC);

    public static final RegistryObject<Codec<PipesDreamsChunkGenerator>> THE_PIPES_DREAMS =
            CHUNK_GENERATORS.register("the_pipes_dreams", () -> PipesDreamsChunkGenerator.CODEC);

    public static final RegistryObject<Codec<HallChunkGenerator>> THE_HALL =
            CHUNK_GENERATORS.register("the_hall", () -> HallChunkGenerator.CODEC);

    public static final RegistryObject<Codec<BetaAiChunkGenerator>> BETA_AI =
            CHUNK_GENERATORS.register("beta_ai", () -> BetaAiChunkGenerator.CODEC);

    public static final RegistryObject<Codec<TheVoidChunkGenerator>> THE_VOID =
            CHUNK_GENERATORS.register("the_void", () -> TheVoidChunkGenerator.CODEC);

    public static final RegistryObject<Codec<BrickWorldChunkGenerator>> THE_OTHER_BRICK_WORLD =
            CHUNK_GENERATORS.register("the_other_brick_world", () -> BrickWorldChunkGenerator.CODEC);

    public static final RegistryObject<Codec<CoralReefChunkGenerator>> THE_CORAL_REEF =
            CHUNK_GENERATORS.register("the_coral_reef", () -> CoralReefChunkGenerator.CODEC);

    public static final RegistryObject<Codec<InfiniteCavesChunkGenerator>> INFINITE_CAVES =
            CHUNK_GENERATORS.register("infinite_caves", () -> InfiniteCavesChunkGenerator.CODEC);

    public static final RegistryObject<Codec<VoidcraftChunkGenerator>> VOIDCRAFT =
            CHUNK_GENERATORS.register("voidcraft", () -> VoidcraftChunkGenerator.CODEC);

    public static final RegistryObject<Codec<PlaygroundChunkGenerator>> THE_PLAYGROUND =
            CHUNK_GENERATORS.register("the_playground", () -> PlaygroundChunkGenerator.CODEC);

    public static final RegistryObject<Codec<HouseChunkGenerator>> THE_HOUSE =
            CHUNK_GENERATORS.register("the_house", () -> HouseChunkGenerator.CODEC);

    public static final RegistryObject<Codec<OfficeChunkGenerator>> THE_OFFICE =
            CHUNK_GENERATORS.register("the_office", () -> OfficeChunkGenerator.CODEC);

    // v2.14.0
    public static final RegistryObject<Codec<HouseInPlainsChunkGenerator>> HOUSE_IN_PLAINS =
            CHUNK_GENERATORS.register("house_in_plains", () -> HouseInPlainsChunkGenerator.CODEC);

    public static final RegistryObject<Codec<SkyHouseChunkGenerator>> SKY_HOUSE =
            CHUNK_GENERATORS.register("sky_house", () -> SkyHouseChunkGenerator.CODEC);

    public static final RegistryObject<Codec<EndlessMountainsChunkGenerator>> ENDLESS_MOUNTAINS =
            CHUNK_GENERATORS.register("endless_mountains", () -> EndlessMountainsChunkGenerator.CODEC);

    public static final RegistryObject<Codec<TeleporterStairsChunkGenerator>> TELEPORTER =
            CHUNK_GENERATORS.register("teleporter", () -> TeleporterStairsChunkGenerator.CODEC);

    private ModChunkGenerators() {}
}
