package com.underworld.mod.client;

import com.underworld.mod.UnderWorldMod;
import com.underworld.mod.client.dimension.BetaAiDimensionEffects;
import com.underworld.mod.client.dimension.BrickWorldDimensionEffects;
import com.underworld.mod.client.dimension.BrowserDimensionEffects;
import com.underworld.mod.client.dimension.ClientHorrorEffectsHandler;
import com.underworld.mod.client.dimension.CoralReefDimensionEffects;
import com.underworld.mod.client.dimension.DimensionAtmosphereHandler;
import com.underworld.mod.client.dimension.DimensionMusicHandler;
import com.underworld.mod.client.dimension.ErrorDimensionEffects;
import com.underworld.mod.client.dimension.FreedomDimensionEffects;
import com.underworld.mod.client.dimension.FunWorldDimensionEffects;
import com.underworld.mod.client.dimension.HallDimensionEffects;
import com.underworld.mod.client.dimension.HouseDimensionEffects;
import com.underworld.mod.client.dimension.HouseInPlainsDimensionEffects;
import com.underworld.mod.client.dimension.SkyHouseDimensionEffects;
import com.underworld.mod.client.dimension.EndlessMountainsDimensionEffects;
import com.underworld.mod.client.dimension.TeleporterDimensionEffects;
import com.underworld.mod.client.dimension.OfficeDimensionEffects;
import com.underworld.mod.client.dimension.InfiniteCavesDimensionEffects;
import com.underworld.mod.client.dimension.MazeDimensionEffects;
import com.underworld.mod.client.dimension.OldCityDimensionEffects;
import com.underworld.mod.client.dimension.PipesDreamsDimensionEffects;
import com.underworld.mod.client.dimension.PlainsDimensionEffects;
import com.underworld.mod.client.dimension.PlaygroundDimensionEffects;
import com.underworld.mod.client.dimension.SkyCityDimensionEffects;
import com.underworld.mod.client.dimension.TheVoidDimensionEffects;
import com.underworld.mod.client.dimension.TimeDimensionEffects;
import com.underworld.mod.client.dimension.UnderVoidDimensionEffects;
import com.underworld.mod.client.dimension.VoidcraftDimensionEffects;
import com.underworld.mod.client.dimension.WindOceanDimensionEffects;
import com.underworld.mod.client.dimension.XpDimensionEffects;
import com.underworld.mod.client.gui.ClientMenuHandler;
import com.underworld.mod.client.hud.BetaAiHudOverlay;
import com.underworld.mod.client.hud.DisguiseSenseClientHandler;
import com.underworld.mod.client.hud.GeometricNightmareOverlay;
import com.underworld.mod.client.hud.FlashOverlay;
import com.underworld.mod.client.hud.JoyOverlay;
import com.underworld.mod.client.hud.TheCubeCensorOverlay;
import com.underworld.mod.client.hud.TheTruthHudOverlay;
import com.underworld.mod.client.renderer.CaveGiantSpiderRenderer;
import com.underworld.mod.client.renderer.ClockRenderer;
import com.underworld.mod.client.renderer.DemonFishRenderer;
import com.underworld.mod.client.renderer.EyesOfFunRenderer;
import com.underworld.mod.client.renderer.FriendRenderer;
import com.underworld.mod.client.renderer.FunFlowerBlockRenderer;
import com.underworld.mod.client.renderer.GlitchBlockRenderer;
import com.underworld.mod.client.renderer.HandsRenderer;
import com.underworld.mod.client.renderer.HumansRenderer;
import com.underworld.mod.client.renderer.LivingPylonRenderer;
import com.underworld.mod.client.renderer.LoverGamesRenderer;
import com.underworld.mod.client.renderer.OlderModelRenderer;
import com.underworld.mod.client.renderer.PipeMasterRenderer;
import com.underworld.mod.client.renderer.SkyEyeRenderer;
import com.underworld.mod.client.renderer.SmileRenderer;
import com.underworld.mod.client.renderer.TheEyesRenderer;
import com.underworld.mod.client.renderer.TheBallRenderer;
import com.underworld.mod.client.renderer.TheCubeRenderer;
import com.underworld.mod.client.renderer.TheDotComRenderer;
import com.underworld.mod.client.renderer.TheInfectedRenderer;
import com.underworld.mod.client.renderer.TheBuilderPro2Renderer;
import com.underworld.mod.client.renderer.TheJoyRenderer;
import com.underworld.mod.client.renderer.TheMimicRenderer;
import com.underworld.mod.client.renderer.TheSkyRenderer;
import com.underworld.mod.client.renderer.TheTruthRenderer;
import com.underworld.mod.client.renderer.TreeMimicRenderer;
import com.underworld.mod.client.renderer.VoidPlayerRenderer;
import com.underworld.mod.client.renderer.WindTurbineStalkerRenderer;
import com.underworld.mod.client.renderer.WoolSandwormRenderer;
import com.underworld.mod.client.renderer.WorkerRenderer;
import com.underworld.mod.registry.ModBlockEntities;
import com.underworld.mod.registry.ModEntities;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;

public final class ClientSetup {
    private ClientSetup() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(ClientSetup::onRegisterRenderers);
        modEventBus.addListener(ClientSetup::onRegisterDimensionEffects);
        modEventBus.addListener(ClientSetup::onRegisterGuiOverlays);
        MinecraftForge.EVENT_BUS.register(DimensionAtmosphereHandler.class);
        MinecraftForge.EVENT_BUS.register(DimensionMusicHandler.class);
        MinecraftForge.EVENT_BUS.register(ClientConnectionHandler.class);
        MinecraftForge.EVENT_BUS.register(ClientHorrorEffectsHandler.class);
        MinecraftForge.EVENT_BUS.register(ClientMenuHandler.class);
        MinecraftForge.EVENT_BUS.register(BedrockMiningClientHandler.class);
        MinecraftForge.EVENT_BUS.register(TheCubeCensorOverlay.class);
        MinecraftForge.EVENT_BUS.register(DisguiseSenseClientHandler.class);
        // v2.18.0: the desktop scares need a client tick of their own, to time the window and
        // the in-game twin of every effect
        MinecraftForge.EVENT_BUS.register(com.underworld.mod.client.desktop.DesktopEventTick.class);
    }

    private static void onRegisterRenderers(final EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.FRIEND.get(), FriendRenderer::new);
        event.registerEntityRenderer(ModEntities.HANDS.get(), HandsRenderer::new);
        event.registerEntityRenderer(ModEntities.TREE_MIMIC.get(), TreeMimicRenderer::new);
        event.registerEntityRenderer(ModEntities.THE_SKY.get(), TheSkyRenderer::new);
        event.registerEntityRenderer(ModEntities.EYES_OF_FUN.get(), EyesOfFunRenderer::new);
        event.registerEntityRenderer(ModEntities.SMILE.get(), SmileRenderer::new);
        event.registerEntityRenderer(ModEntities.THE_TRUTH.get(), TheTruthRenderer::new);
        event.registerEntityRenderer(ModEntities.CLOCK.get(), ClockRenderer::new);
        event.registerEntityRenderer(ModEntities.THE_MIMIC.get(), TheMimicRenderer::new);
        event.registerEntityRenderer(ModEntities.DEMON_FISH.get(), DemonFishRenderer::new);
        event.registerEntityRenderer(ModEntities.THE_BALL.get(), TheBallRenderer::new);
        event.registerEntityRenderer(ModEntities.LIVING_PYLON.get(), LivingPylonRenderer::new);
        event.registerEntityRenderer(ModEntities.WIND_TURBINE_STALKER.get(), WindTurbineStalkerRenderer::new);
        event.registerEntityRenderer(ModEntities.THE_DOT_COM.get(), TheDotComRenderer::new);
        event.registerEntityRenderer(ModEntities.HUMANS.get(), HumansRenderer::new);
        event.registerEntityRenderer(ModEntities.WOOL_SANDWORM.get(), WoolSandwormRenderer::new);
        event.registerEntityRenderer(ModEntities.PIPE_MASTER_200.get(), PipeMasterRenderer::new);
        event.registerEntityRenderer(ModEntities.THE_OLDER_MODELS.get(), OlderModelRenderer::new);
        event.registerEntityRenderer(ModEntities.THE_CUBE.get(), TheCubeRenderer::new);
        event.registerEntityRenderer(ModEntities.LOVER_GAMES.get(), LoverGamesRenderer::new);
        event.registerEntityRenderer(ModEntities.THE_INFECTED.get(), TheInfectedRenderer::new);
        event.registerEntityRenderer(ModEntities.CAVE_GIANT_SPIDER.get(), CaveGiantSpiderRenderer::new);
        event.registerEntityRenderer(ModEntities.VOID_PLAYER.get(), VoidPlayerRenderer::new);
        event.registerEntityRenderer(ModEntities.THE_JOY.get(), TheJoyRenderer::new);
        event.registerEntityRenderer(ModEntities.THE_BUILDER_PRO2.get(), TheBuilderPro2Renderer::new);
        event.registerEntityRenderer(ModEntities.WORKER.get(), WorkerRenderer::new);
        event.registerEntityRenderer(ModEntities.THE_EYES.get(), TheEyesRenderer::new);
        event.registerEntityRenderer(ModEntities.SKY_EYE.get(), SkyEyeRenderer::new);
        event.registerEntityRenderer(ModEntities.STAR.get(), com.underworld.mod.client.renderer.StarRenderer::new);

        event.registerBlockEntityRenderer(ModBlockEntities.FUN_FLOWER.get(), context -> new FunFlowerBlockRenderer());
        event.registerBlockEntityRenderer(ModBlockEntities.GLITCH_BLOCK.get(), GlitchBlockRenderer::new);
    }

    private static void onRegisterDimensionEffects(final RegisterDimensionSpecialEffectsEvent event) {
        event.register(UnderWorldMod.id("the_fun_world"), new FunWorldDimensionEffects());
        event.register(UnderWorldMod.id("maze"), new MazeDimensionEffects());
        event.register(UnderWorldMod.id("the_error"), new ErrorDimensionEffects());
        event.register(UnderWorldMod.id("the_time"), new TimeDimensionEffects());
        event.register(UnderWorldMod.id("the_plains"), new PlainsDimensionEffects());
        event.register(UnderWorldMod.id("the_wind_ocean"), new WindOceanDimensionEffects());
        event.register(UnderWorldMod.id("the_xp"), new XpDimensionEffects());
        event.register(UnderWorldMod.id("the_browser"), new BrowserDimensionEffects());
        event.register(UnderWorldMod.id("sky_city"), new SkyCityDimensionEffects());
        event.register(UnderWorldMod.id("old_city"), new OldCityDimensionEffects());
        event.register(UnderWorldMod.id("under_void"), new UnderVoidDimensionEffects());
        event.register(UnderWorldMod.id("the_freedom"), new FreedomDimensionEffects());
        event.register(UnderWorldMod.id("the_pipes_dreams"), new PipesDreamsDimensionEffects());
        event.register(UnderWorldMod.id("the_hall"), new HallDimensionEffects());
        event.register(UnderWorldMod.id("beta_ai_test_01_void_underinternet_404"), new BetaAiDimensionEffects());
        event.register(UnderWorldMod.id("the_void"), new TheVoidDimensionEffects());
        event.register(UnderWorldMod.id("the_other_brick_world"), new BrickWorldDimensionEffects());
        event.register(UnderWorldMod.id("the_coral_reef"), new CoralReefDimensionEffects());
        event.register(UnderWorldMod.id("infinite_caves"), new InfiniteCavesDimensionEffects());
        event.register(UnderWorldMod.id("voidcraft"), new VoidcraftDimensionEffects());
        event.register(UnderWorldMod.id("the_playground"), new PlaygroundDimensionEffects());
        event.register(UnderWorldMod.id("the_house"), new HouseDimensionEffects());
        event.register(UnderWorldMod.id("the_office"), new OfficeDimensionEffects());
        event.register(UnderWorldMod.id("house_in_plains"), new HouseInPlainsDimensionEffects());
        event.register(UnderWorldMod.id("sky_house"), new SkyHouseDimensionEffects());
        event.register(UnderWorldMod.id("endless_mountains"), new EndlessMountainsDimensionEffects());
        event.register(UnderWorldMod.id("teleporter"), new TeleporterDimensionEffects());
    }

    private static void onRegisterGuiOverlays(final RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("the_truth_overlay", TheTruthHudOverlay::render);
        event.registerAboveAll("geometric_nightmare_overlay", GeometricNightmareOverlay::render);
        event.registerAboveAll("joy_overlay", JoyOverlay::render);
        event.registerAboveAll("beta_ai_overlay", new BetaAiHudOverlay());
        event.registerAboveAll("the_cube_censor", TheCubeCensorOverlay::render);
        event.registerAboveAll("disguise_sense_overlay", DisguiseSenseClientHandler::renderHud);
        event.registerAboveAll("flash_overlay", FlashOverlay::render);
        // the desktop scares paint over literally everything when they cannot use the monitor
        event.registerAboveAll("desktop_scare_overlay",
                com.underworld.mod.client.desktop.GdiEffects::renderOverlay);
        event.registerAboveAll("desktop_window_overlay",
                com.underworld.mod.client.desktop.DesktopWindowsOverlay::render);
    }
}
