package com.underworld.mod.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.underworld.mod.config.UnderWorldConfigHolder;
import com.underworld.mod.entity.ClockEntity;
import com.underworld.mod.entity.CaveGiantSpiderEntity;
import com.underworld.mod.entity.DemonFishEntity;
import com.underworld.mod.entity.EyesOfFunEntity;
import com.underworld.mod.entity.FriendEntity;
import com.underworld.mod.entity.HandsEntity;
import com.underworld.mod.entity.HumansEntity;
import com.underworld.mod.entity.LivingPylonEntity;
import com.underworld.mod.entity.LoverGamesEntity;
import com.underworld.mod.entity.SmileEntity;
import com.underworld.mod.entity.TheBallEntity;
import com.underworld.mod.entity.TheCubeEntity;
import com.underworld.mod.entity.TheDotComEntity;
import com.underworld.mod.entity.TheInfectedEntity;
import com.underworld.mod.entity.TheBuilderPro2Entity;
import com.underworld.mod.entity.TheJoyEntity;
import com.underworld.mod.entity.TheMimicEntity;
import com.underworld.mod.entity.TheSkyEntity;
import com.underworld.mod.entity.TheTruthEntity;
import com.underworld.mod.entity.TreeMimicEntity;
import com.underworld.mod.entity.VoidPlayerEntity;
import com.underworld.mod.entity.WindTurbineStalkerEntity;
import com.underworld.mod.entity.WoolSandwormEntity;
import com.underworld.mod.entity.WorkerEntity;
import com.underworld.mod.event.ScareIds;
import com.underworld.mod.network.DesktopEventPacket;
import com.underworld.mod.event.UnderWorldEventDirector;
import com.underworld.mod.network.NetworkHandler;
import com.underworld.mod.registry.ModDimensions;
import com.underworld.mod.registry.ModEntities;
import com.underworld.mod.world.UnderWorldSavedData;
import com.underworld.mod.world.structure.lore.LoreStructureSpawner;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.function.Supplier;

public final class UnderWorldCommands {
    private UnderWorldCommands() {}

    @SubscribeEvent
    public static void onRegisterCommands(final RegisterCommandsEvent event) {
        register(event.getDispatcher());
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {

        // ------------------------------------------------------------------ /scare
        // The scares need no permission level and no cheats: they are a client-side demo of what
        // the mod does, and the whole mod's command tree sits behind permission 2, so a world with
        // cheats off used to have no way at all to see them. One flat command, one id, done.
        // /scares: its own command, and the same tree inside /underworld below, so the scares are
        // both easy to type and where every other command of the mod lives. No permission level:
        // the whole /underworld tree needs cheats, and a world without them used to have no way at
        // all to see what the mod does.
        dispatcher.register(buildScaresCommand());

        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("underworld")
                .requires(src -> src.hasPermission(2))
                .then(buildScaresTree());

        // /underworld spawn <entity> [<player>]
        LiteralArgumentBuilder<CommandSourceStack> spawnCmd = Commands.literal("spawn")
                .then(buildSpawnNode("friend", ModEntities.FRIEND, true))
                .then(buildSpawnNode("hands", ModEntities.HANDS, true))
                .then(buildSpawnNode("tree", ModEntities.TREE_MIMIC, false))
                .then(buildSpawnNode("tree_mimic", ModEntities.TREE_MIMIC, false))
                .then(buildSpawnNode("the_sky", ModEntities.THE_SKY, false))
                .then(buildSpawnNode("eyes_of_fun", ModEntities.EYES_OF_FUN, false))
                .then(buildSpawnNode("smile", ModEntities.SMILE, true))
                .then(buildSpawnNode("the_truth", ModEntities.THE_TRUTH, true))
                .then(buildSpawnNode("clock", ModEntities.CLOCK, false))
                .then(buildSpawnNode("the_mimic", ModEntities.THE_MIMIC, false))
                .then(buildSpawnNode("demon_fish", ModEntities.DEMON_FISH, false))
                .then(buildSpawnNode("the_ball", ModEntities.THE_BALL, false))
                .then(buildSpawnNode("living_pylon", ModEntities.LIVING_PYLON, false))
                .then(buildSpawnNode("wind_turbine_stalker", ModEntities.WIND_TURBINE_STALKER, false))
                .then(buildSpawnNode("the_dot_com", ModEntities.THE_DOT_COM, false))
                .then(buildSpawnNode("humans", ModEntities.HUMANS, false))
                .then(buildSpawnNode("wool_sandworm", ModEntities.WOOL_SANDWORM, false))
                .then(buildSpawnNode("pipe_master_200", ModEntities.PIPE_MASTER_200, false))
                .then(buildSpawnNode("the_older_models", ModEntities.THE_OLDER_MODELS, false))
                .then(buildSpawnNode("the_cube", ModEntities.THE_CUBE, true))
                .then(buildSpawnNode("lover_games_1337", ModEntities.LOVER_GAMES, false))
                .then(buildSpawnNode("the_infected", ModEntities.THE_INFECTED, false))
                .then(buildSpawnNode("cave_giant_spider", ModEntities.CAVE_GIANT_SPIDER, true))
                .then(buildSpawnNode("void_player", ModEntities.VOID_PLAYER, true))
                .then(buildSpawnNode("the_joy", ModEntities.THE_JOY, false))
                .then(buildSpawnNode("the_builder_pro2", ModEntities.THE_BUILDER_PRO2, false))
                .then(buildSpawnNode("builder", ModEntities.THE_BUILDER_PRO2, false))
                .then(buildSpawnNode("worker", ModEntities.WORKER, false))
                .then(buildSpawnNode("the_eyes", ModEntities.THE_EYES, false))
                .then(buildSpawnNode("eyes", ModEntities.THE_EYES, false))
                .then(buildSpawnNode("sky_eye", ModEntities.SKY_EYE, false))
                .then(buildSpawnNode("star", ModEntities.STAR, false));

        // /underworld trigger <event> [<player>]
        LiteralArgumentBuilder<CommandSourceStack> triggerCmd = Commands.literal("trigger")
                .then(Commands.literal("friend_join")
                        .executes(ctx -> executeTriggerFriendJoin(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeTriggerFriendJoin(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("friend_chat")
                        .executes(ctx -> executeTriggerFriendChat(ctx.getSource())))
                .then(Commands.literal("hands_encounter")
                        .executes(ctx -> executeTriggerHands(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeTriggerHands(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("tree_encounter")
                        .executes(ctx -> executeTriggerTree(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeTriggerTree(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("the_sky_event")
                        .executes(ctx -> executeTriggerTheSky(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeTriggerTheSky(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("eyes_of_fun")
                        .executes(ctx -> executeTriggerEyesOfFun(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeTriggerEyesOfFun(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("smile")
                        .executes(ctx -> executeTriggerSmile(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeTriggerSmile(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("the_truth")
                        .executes(ctx -> executeTriggerTheTruth(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeTriggerTheTruth(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("clock")
                        .executes(ctx -> executeTriggerClock(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeTriggerClock(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("the_mimic")
                        .executes(ctx -> executeTriggerTheMimic(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeTriggerTheMimic(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("demon_fish")
                        .executes(ctx -> executeTriggerDemonFish(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeTriggerDemonFish(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("the_ball")
                        .executes(ctx -> executeTriggerTheBall(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeTriggerTheBall(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("living_pylon")
                        .executes(ctx -> executeTriggerLivingPylon(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeTriggerLivingPylon(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("wind_turbine")
                        .executes(ctx -> executeTriggerWindTurbine(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeTriggerWindTurbine(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("the_dot_com")
                        .executes(ctx -> executeTriggerDotCom(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeTriggerDotCom(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("welcome_to_the_hell")
                        .executes(ctx -> executeTriggerWelcomeToTheHell(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeTriggerWelcomeToTheHell(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("pipe_master_countdown")
                        .executes(ctx -> executeTriggerPipeMaster(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeTriggerPipeMaster(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("void_project_book")
                        .executes(ctx -> executeTriggerVoidProjectBook(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeTriggerVoidProjectBook(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("the_cube")
                        .executes(ctx -> executeTriggerTheCube(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeTriggerTheCube(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("hands_mimic")
                        .executes(ctx -> executeTriggerHandsMimic(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeTriggerHandsMimic(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("lover_games_1337")
                        .executes(ctx -> executeTriggerLoverGames(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeTriggerLoverGames(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("the_infected")
                        .executes(ctx -> executeTriggerTheInfected(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeTriggerTheInfected(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("cave_giant_spider")
                        .executes(ctx -> executeTriggerCaveGiantSpider(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeTriggerCaveGiantSpider(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("void_player")
                        .executes(ctx -> executeTriggerVoidPlayer(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeTriggerVoidPlayer(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("the_joy")
                        .executes(ctx -> executeTriggerTheJoy(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeTriggerTheJoy(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("the_builder_pro2")
                        .executes(ctx -> executeTriggerBuilder(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeTriggerBuilder(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("worker")
                        .executes(ctx -> executeTriggerWorker(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeTriggerWorker(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                // v2.14.0 events
                .then(Commands.literal("star")
                        .executes(ctx -> executeTriggerStar(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeTriggerStar(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("the_eyes")
                        .executes(ctx -> executeTriggerTheEyes(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeTriggerTheEyes(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("moon_eye")
                        .executes(ctx -> executeTriggerMoonEye(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeTriggerMoonEye(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("sky_water")
                        .executes(ctx -> executeTriggerSkyWater(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeTriggerSkyWater(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("flash")
                        .executes(ctx -> executeTriggerFlash(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeTriggerFlash(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("door_slam")
                        .executes(ctx -> executeTriggerDoorSlam(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeTriggerDoorSlam(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("chest_slam")
                        .executes(ctx -> executeTriggerChestSlam(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeTriggerChestSlam(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                // v2.18.0: the desktop scares. gdi_* are the seven screen effects, the four
                // named ones are the Windows 7 windows.
                .then(Commands.literal("gdi")
                        .then(gdiLiteral("tunnel", ScareIds.TUNNEL))
                        .then(gdiLiteral("melt", ScareIds.MELT))
                        .then(gdiLiteral("invert", ScareIds.INVERT))
                        .then(gdiLiteral("icons", ScareIds.ICONS))
                        .then(gdiLiteral("rainbow", ScareIds.RAINBOW))
                        .then(gdiLiteral("rotate", ScareIds.ROTATE))
                        .then(gdiLiteral("shatter", ScareIds.SHATTER))
                        .then(gdiLiteral("checker", ScareIds.CHECKER))
                        .then(gdiLiteral("shake", ScareIds.SHAKE))
                        .then(gdiLiteral("explode", ScareIds.EXPLODE))
                        .executes(ctx -> executeScare(ctx.getSource(),
                                ctx.getSource().getPlayerOrException(), 10))
                        // by number, so no id is ever unreachable by name
                        .then(Commands.argument("id", com.mojang.brigadier.arguments.IntegerArgumentType
                                        .integer(0, 23))
                                .executes(ctx -> executeScare(ctx.getSource(),
                                        ctx.getSource().getPlayerOrException(),
                                        com.mojang.brigadier.arguments.IntegerArgumentType
                                                .getInteger(ctx, "id")))))
                .then(desktopLiteral("notepad", DesktopEventPacket.NOTEPAD))
                .then(desktopLiteral("error_storm", DesktopEventPacket.ERROR_STORM))
                .then(desktopLiteral("go_away", DesktopEventPacket.GO_AWAY))
                .then(desktopLiteral("hello", DesktopEventPacket.HELLO))
                .then(desktopLiteral("task_manager", ScareIds.TASK_MANAGER))
                .then(desktopLiteral("minimize", ScareIds.MINIMIZE))
                .then(desktopLiteral("header", ScareIds.HEADER))
                .then(desktopLiteral("shutdown", ScareIds.SHUTDOWN))
                .then(desktopLiteral("error7", ScareIds.ERROR7))
                .then(desktopLiteral("usb", ScareIds.USB))
                .then(desktopLiteral("mouse", ScareIds.MOUSE))
                .then(desktopLiteral("control", ScareIds.CONTROL))
                .then(desktopLiteral("browser", ScareIds.BROWSER))
                .then(desktopLiteral("window_shake", ScareIds.WINDOW_SHAKE));

        // /underworld tp <overworld|fun_world|maze|the_error|the_time|the_plains|the_wind_ocean|the_xp|the_browser> [<player>]
        LiteralArgumentBuilder<CommandSourceStack> tpCmd = Commands.literal("tp")
                .then(Commands.literal("overworld")
                        .executes(ctx -> executeDimensionTp(ctx.getSource(), ctx.getSource().getPlayerOrException(), "overworld"))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeDimensionTp(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), "overworld"))))
                .then(Commands.literal("fun_world")
                        .executes(ctx -> executeDimensionTp(ctx.getSource(), ctx.getSource().getPlayerOrException(), "fun_world"))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeDimensionTp(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), "fun_world"))))
                .then(Commands.literal("maze")
                        .executes(ctx -> executeDimensionTp(ctx.getSource(), ctx.getSource().getPlayerOrException(), "maze"))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeDimensionTp(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), "maze"))))
                .then(Commands.literal("the_error")
                        .executes(ctx -> executeDimensionTp(ctx.getSource(), ctx.getSource().getPlayerOrException(), "the_error"))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeDimensionTp(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), "the_error"))))
                .then(Commands.literal("the_time")
                        .executes(ctx -> executeDimensionTp(ctx.getSource(), ctx.getSource().getPlayerOrException(), "the_time"))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeDimensionTp(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), "the_time"))))
                .then(Commands.literal("the_plains")
                        .executes(ctx -> executeDimensionTp(ctx.getSource(), ctx.getSource().getPlayerOrException(), "the_plains"))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeDimensionTp(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), "the_plains"))))
                .then(Commands.literal("the_wind_ocean")
                        .executes(ctx -> executeDimensionTp(ctx.getSource(), ctx.getSource().getPlayerOrException(), "the_wind_ocean"))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeDimensionTp(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), "the_wind_ocean"))))
                .then(Commands.literal("the_xp")
                        .executes(ctx -> executeDimensionTp(ctx.getSource(), ctx.getSource().getPlayerOrException(), "the_xp"))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeDimensionTp(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), "the_xp"))))
                .then(Commands.literal("the_browser")
                        .executes(ctx -> executeDimensionTp(ctx.getSource(), ctx.getSource().getPlayerOrException(), "the_browser"))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeDimensionTp(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), "the_browser"))))
                .then(Commands.literal("sky_city")
                        .executes(ctx -> executeDimensionTp(ctx.getSource(), ctx.getSource().getPlayerOrException(), "sky_city"))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeDimensionTp(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), "sky_city"))))
                .then(Commands.literal("old_city")
                        .executes(ctx -> executeDimensionTp(ctx.getSource(), ctx.getSource().getPlayerOrException(), "old_city"))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeDimensionTp(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), "old_city"))))
                .then(Commands.literal("under_void")
                        .executes(ctx -> executeDimensionTp(ctx.getSource(), ctx.getSource().getPlayerOrException(), "under_void"))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeDimensionTp(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), "under_void"))))
                .then(Commands.literal("the_freedom")
                        .executes(ctx -> executeDimensionTp(ctx.getSource(), ctx.getSource().getPlayerOrException(), "the_freedom"))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeDimensionTp(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), "the_freedom"))))
                .then(Commands.literal("the_pipes_dreams")
                        .executes(ctx -> executeDimensionTp(ctx.getSource(), ctx.getSource().getPlayerOrException(), "the_pipes_dreams"))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeDimensionTp(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), "the_pipes_dreams"))))
                .then(Commands.literal("the_hall")
                        .executes(ctx -> executeDimensionTp(ctx.getSource(), ctx.getSource().getPlayerOrException(), "the_hall"))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeDimensionTp(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), "the_hall"))))
                .then(Commands.literal("beta_ai_test_01_void_underinternet_404")
                        .executes(ctx -> executeDimensionTp(ctx.getSource(), ctx.getSource().getPlayerOrException(), "beta_ai_test_01_void_underinternet_404"))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeDimensionTp(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), "beta_ai_test_01_void_underinternet_404"))))
                .then(Commands.literal("the_void")
                        .executes(ctx -> executeDimensionTp(ctx.getSource(), ctx.getSource().getPlayerOrException(), "the_void"))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeDimensionTp(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), "the_void"))))
                .then(Commands.literal("the_other_brick_world")
                        .executes(ctx -> executeDimensionTp(ctx.getSource(), ctx.getSource().getPlayerOrException(), "the_other_brick_world"))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeDimensionTp(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), "the_other_brick_world"))))
                .then(Commands.literal("the_coral_reef")
                        .executes(ctx -> executeDimensionTp(ctx.getSource(), ctx.getSource().getPlayerOrException(), "the_coral_reef"))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeDimensionTp(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), "the_coral_reef"))))
                .then(Commands.literal("infinite_caves")
                        .executes(ctx -> executeDimensionTp(ctx.getSource(), ctx.getSource().getPlayerOrException(), "infinite_caves"))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeDimensionTp(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), "infinite_caves"))))
                .then(Commands.literal("voidcraft")
                        .executes(ctx -> executeDimensionTp(ctx.getSource(), ctx.getSource().getPlayerOrException(), "voidcraft"))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeDimensionTp(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), "voidcraft"))))
                .then(Commands.literal("the_playground")
                        .executes(ctx -> executeDimensionTp(ctx.getSource(), ctx.getSource().getPlayerOrException(), "the_playground"))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeDimensionTp(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), "the_playground"))))
                .then(Commands.literal("the_house")
                        .executes(ctx -> executeDimensionTp(ctx.getSource(), ctx.getSource().getPlayerOrException(), "the_house"))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeDimensionTp(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), "the_house"))))
                .then(Commands.literal("the_office")
                        .executes(ctx -> executeDimensionTp(ctx.getSource(), ctx.getSource().getPlayerOrException(), "the_office"))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeDimensionTp(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), "the_office"))))
                // v2.14.0 dimensions
                .then(Commands.literal("house_in_plains")
                        .executes(ctx -> executeDimensionTp(ctx.getSource(), ctx.getSource().getPlayerOrException(), "house_in_plains"))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeDimensionTp(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), "house_in_plains"))))
                .then(Commands.literal("sky_house")
                        .executes(ctx -> executeDimensionTp(ctx.getSource(), ctx.getSource().getPlayerOrException(), "sky_house"))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeDimensionTp(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), "sky_house"))))
                .then(Commands.literal("endless_mountains")
                        .executes(ctx -> executeDimensionTp(ctx.getSource(), ctx.getSource().getPlayerOrException(), "endless_mountains"))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeDimensionTp(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), "endless_mountains"))))
                .then(Commands.literal("teleporter")
                        .executes(ctx -> executeDimensionTp(ctx.getSource(), ctx.getSource().getPlayerOrException(), "teleporter"))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeDimensionTp(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), "teleporter"))));

        // /underworld structure <name> [<player>] (all classic + lore + v2.4.0 + v2.9.0 structures)
        LiteralArgumentBuilder<CommandSourceStack> structureCmd = Commands.literal("structure")
                .then(buildStructureNode("void_shrine"))
                .then(buildStructureNode("broken_shaft"))
                .then(buildStructureNode("cave_entrance_shaft"))
                .then(buildStructureNode("fountain"))
                .then(buildStructureNode("glitch_cluster"))
                .then(buildStructureNode("elongated_tree"))
                .then(buildStructureNode("wheat_farm"))
                .then(buildStructureNode("old_village_house"))
                .then(buildStructureNode("clock_statue"))
                .then(buildStructureNode("leaf_maze"))
                .then(buildStructureNode("power_pylon"))
                .then(buildStructureNode("cobblestone_column"))
                .then(buildStructureNode("hillside_house"))
                .then(buildStructureNode("clan_base"))
                .then(buildStructureNode("mario_pixel_art"))
                .then(buildStructureNode("server_monument"))
                .then(buildStructureNode("abandoned_treehouse"))
                .then(buildStructureNode("secret_dugout"))
                .then(buildStructureNode("old_spawn_hub"))
                .then(buildStructureNode("villager_trading_hall"))
                .then(buildStructureNode("computer_desk"));

        // /underworld lore <name> [<player>] (server-lore structures + random)
        LiteralArgumentBuilder<CommandSourceStack> loreCmd = Commands.literal("lore")
                .then(buildStructureNode("hillside_house"))
                .then(buildStructureNode("clan_base"))
                .then(buildStructureNode("mario_pixel_art"))
                .then(buildStructureNode("server_monument"))
                .then(buildStructureNode("abandoned_treehouse"))
                .then(buildStructureNode("secret_dugout"))
                .then(buildStructureNode("old_spawn_hub"))
                .then(buildStructureNode("villager_trading_hall"))
                .then(buildStructureNode("computer_desk"))
                .then(Commands.literal("random")
                        .executes(ctx -> executeRandomLoreStructure(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> executeRandomLoreStructure(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))));

        // /underworld events <enable|disable|status>
        LiteralArgumentBuilder<CommandSourceStack> eventsCmd = Commands.literal("events")
                .then(Commands.literal("enable")
                        .executes(ctx -> executeSetEvents(ctx.getSource(), true)))
                .then(Commands.literal("disable")
                        .executes(ctx -> executeSetEvents(ctx.getSource(), false)))
                .then(Commands.literal("status")
                        .executes(ctx -> executeEventsStatus(ctx.getSource())));

        // /underworld multiplayer — is this actually a server, and is its state healthy
        LiteralArgumentBuilder<CommandSourceStack> multiplayerCmd = Commands.literal("multiplayer")
                .executes(ctx -> executeMultiplayerStatus(ctx.getSource()));

        // /underworld reset friend
        LiteralArgumentBuilder<CommandSourceStack> resetCmd = Commands.literal("reset")
                .then(Commands.literal("friend")
                        .executes(ctx -> executeResetFriend(ctx.getSource())));

        root.then(spawnCmd)
                .then(triggerCmd)
                .then(tpCmd)
                .then(structureCmd)
                .then(loreCmd)
                .then(eventsCmd)
                .then(multiplayerCmd)
                .then(resetCmd);

        dispatcher.register(root);
    }

    private static <T extends Mob> LiteralArgumentBuilder<CommandSourceStack> buildSpawnNode(
            String literal, Supplier<EntityType<T>> typeSupplier, boolean allowCave) {
        return Commands.literal(literal)
                .executes(ctx -> executeSpawn(ctx.getSource(), ctx.getSource().getPlayerOrException(), typeSupplier.get(), allowCave))
                .then(Commands.argument("player", EntityArgument.player())
                        .executes(ctx -> executeSpawn(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), typeSupplier.get(), allowCave)));
    }

    private static <T extends Mob> int executeSpawn(CommandSourceStack source, ServerPlayer target,
                                                    EntityType<T> type, boolean allowCave) {
        ServerLevel level = target.serverLevel();
        int minDist = UnderWorldConfigHolder.getSpawnMinDistance();
        int maxDist = UnderWorldConfigHolder.getSpawnMaxDistance();
        BlockPos pos;
        if (type == ModEntities.DEMON_FISH.get()) {
            pos = UnderWorldEventDirector.findWaterSpawnPosAroundPlayer(level, target, 8, Math.max(12, maxDist));
            if (pos == null) {
                pos = UnderWorldEventDirector.findSpawnPosAroundPlayer(level, target, minDist, maxDist, false);
            }
        } else if (type == ModEntities.WIND_TURBINE_STALKER.get()) {
            pos = UnderWorldEventDirector.findWaterSpawnPosAroundPlayer(level, target, minDist, Math.max(24, maxDist));
            if (pos == null) {
                pos = UnderWorldEventDirector.findSpawnPosAroundPlayer(level, target, minDist, maxDist, false);
            }
        } else {
            pos = UnderWorldEventDirector.findSpawnPosAroundPlayer(level, target, minDist, maxDist, allowCave);
        }
        if (pos == null && (type == ModEntities.PIPE_MASTER_200.get() || ModDimensions.isPipesDreams(level))) {
            pos = target.blockPosition().offset(8, 1, 0);
        }
        if (pos == null) {
            source.sendFailure(Component.translatable("command.under_world.spawn.failed", target.getName()));
            return 0;
        }

        T entity = type.create(level);
        if (entity == null) {
            source.sendFailure(Component.translatable("command.under_world.spawn.failed", target.getName()));
            return 0;
        }

        double spawnY = (entity instanceof TheBallEntity) ? pos.getY() + 1.8D : pos.getY();
        entity.moveTo(pos.getX() + 0.5D, spawnY, pos.getZ() + 0.5D, level.getRandom().nextFloat() * 360.0F, 0.0F);
        entity.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.COMMAND, null, null);
        if (entity instanceof TheTruthEntity truth) {
            truth.setChasedPlayer(target);
        }
        level.addFreshEntity(entity);

        if (entity instanceof FriendEntity) {
            UnderWorldSavedData data = UnderWorldSavedData.get(source.getServer());
            data.setFriendEntityUuid(entity.getUUID());
            if (!data.isFriendInTabList()) {
                data.setFriendInTabList(true);
                NetworkHandler.syncFriendTabToAll(true, UnderWorldConfigHolder.getFriendDisplayName());
            }
        }

        final BlockPos spawnPos = pos;
        double actualDist = Math.sqrt(target.blockPosition().distSqr(spawnPos));
        source.sendSuccess(() -> Component.translatable(
                "command.under_world.spawn.success",
                entity.getDisplayName(), spawnPos.getX(), spawnPos.getY(), spawnPos.getZ(), actualDist, target.getName()
        ), true);
        return 1;
    }

    private static int executeTriggerFriendJoin(CommandSourceStack source, ServerPlayer target) {
        UnderWorldEventDirector.triggerFriendJoinEvent(source.getServer(), target.serverLevel(), target);
        source.sendSuccess(() -> Component.translatable("command.under_world.trigger.friend_join"), true);
        return 1;
    }

    private static int executeTriggerFriendChat(CommandSourceStack source) {
        String sent = UnderWorldEventDirector.triggerFriendAmbientChat(source.getServer());
        source.sendSuccess(() -> Component.translatable("command.under_world.trigger.friend_chat", sent), true);
        return 1;
    }

    private static int executeTriggerHands(CommandSourceStack source, ServerPlayer target) {
        HandsEntity entity = UnderWorldEventDirector.triggerHandsEncounter(target.serverLevel(), target);
        if (entity == null) {
            source.sendFailure(Component.translatable("command.under_world.spawn.failed", target.getName()));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("command.under_world.trigger.hands", target.getName()), true);
        return 1;
    }

    private static int executeTriggerTree(CommandSourceStack source, ServerPlayer target) {
        TreeMimicEntity entity = UnderWorldEventDirector.triggerTreeEncounter(target.serverLevel(), target);
        if (entity == null) {
            source.sendFailure(Component.translatable("command.under_world.spawn.failed", target.getName()));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("command.under_world.trigger.tree", target.getName()), true);
        return 1;
    }

    private static int executeTriggerTheSky(CommandSourceStack source, ServerPlayer target) {
        TheSkyEntity entity = UnderWorldEventDirector.triggerTheSkyEncounter(target.serverLevel(), target, 48, 72);
        if (entity == null) {
            source.sendFailure(Component.translatable("command.under_world.spawn.failed", target.getName()));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("command.under_world.trigger.the_sky", target.getName()), true);
        return 1;
    }

    private static int executeTriggerEyesOfFun(CommandSourceStack source, ServerPlayer target) {
        EyesOfFunEntity entity = UnderWorldEventDirector.triggerEyesOfFunEncounter(target.serverLevel(), target);
        if (entity == null) {
            source.sendFailure(Component.translatable("command.under_world.spawn.failed", target.getName()));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("command.under_world.trigger.eyes_of_fun", target.getName()), true);
        return 1;
    }

    private static int executeTriggerSmile(CommandSourceStack source, ServerPlayer target) {
        SmileEntity entity = UnderWorldEventDirector.triggerSmileEncounter(target.serverLevel(), target);
        if (entity == null) {
            source.sendFailure(Component.translatable("command.under_world.spawn.failed", target.getName()));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("command.under_world.trigger.smile", target.getName()), true);
        return 1;
    }

    private static int executeTriggerTheTruth(CommandSourceStack source, ServerPlayer target) {
        TheTruthEntity entity = UnderWorldEventDirector.triggerTheTruthEncounter(target.serverLevel(), target);
        if (entity == null) {
            source.sendFailure(Component.translatable("command.under_world.spawn.failed", target.getName()));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("command.under_world.trigger.the_truth", target.getName()), true);
        return 1;
    }

    private static LiteralArgumentBuilder<CommandSourceStack> buildStructureNode(String name) {
        return Commands.literal(name)
                .executes(ctx -> executeStructure(ctx.getSource(), ctx.getSource().getPlayerOrException(), name))
                .then(Commands.argument("player", EntityArgument.player())
                        .executes(ctx -> executeStructure(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), name)));
    }

    private static int executeTriggerClock(CommandSourceStack source, ServerPlayer target) {
        ClockEntity entity = UnderWorldEventDirector.triggerClockEncounter(target.serverLevel(), target, ModDimensions.isTime(target.level()));
        if (entity == null) {
            source.sendFailure(Component.translatable("command.under_world.spawn.failed", target.getName()));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("command.under_world.trigger.clock", target.getName()), true);
        return 1;
    }

    private static int executeTriggerTheMimic(CommandSourceStack source, ServerPlayer target) {
        TheMimicEntity entity = UnderWorldEventDirector.triggerTheMimicEncounter(target.serverLevel(), target);
        if (entity == null) {
            source.sendFailure(Component.translatable("command.under_world.spawn.failed", target.getName()));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("command.under_world.trigger.the_mimic", target.getName()), true);
        return 1;
    }

    private static int executeTriggerDemonFish(CommandSourceStack source, ServerPlayer target) {
        DemonFishEntity entity = UnderWorldEventDirector.triggerDemonFishEncounter(target.serverLevel(), target);
        if (entity == null) {
            source.sendFailure(Component.translatable("command.under_world.spawn.failed", target.getName()));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("command.under_world.trigger.demon_fish", target.getName()), true);
        return 1;
    }

    private static int executeTriggerTheBall(CommandSourceStack source, ServerPlayer target) {
        TheBallEntity entity = UnderWorldEventDirector.triggerTheBallEncounter(target.serverLevel(), target);
        if (entity == null) {
            source.sendFailure(Component.translatable("command.under_world.spawn.failed", target.getName()));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("command.under_world.trigger.the_ball", target.getName()), true);
        return 1;
    }

    private static int executeTriggerLivingPylon(CommandSourceStack source, ServerPlayer target) {
        LivingPylonEntity entity = UnderWorldEventDirector.triggerLivingPylonEncounter(target.serverLevel(), target);
        if (entity == null) {
            source.sendFailure(Component.translatable("command.under_world.spawn.failed", target.getName()));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("command.under_world.trigger.living_pylon", target.getName()), true);
        return 1;
    }

    private static int executeTriggerWindTurbine(CommandSourceStack source, ServerPlayer target) {
        WindTurbineStalkerEntity entity = UnderWorldEventDirector.triggerWindTurbineEncounter(target.serverLevel(), target, true);
        if (entity == null) {
            source.sendFailure(Component.translatable("command.under_world.spawn.failed", target.getName()));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("command.under_world.trigger.wind_turbine", target.getName()), true);
        return 1;
    }

    private static int executeTriggerDotCom(CommandSourceStack source, ServerPlayer target) {
        TheDotComEntity entity = UnderWorldEventDirector.triggerDotComEncounter(target.serverLevel(), target);
        if (entity == null) {
            source.sendFailure(Component.translatable("command.under_world.spawn.failed", target.getName()));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("command.under_world.trigger.the_dot_com", target.getName()), true);
        return 1;
    }

    private static int executeTriggerWelcomeToTheHell(CommandSourceStack source, ServerPlayer target) {
        UnderWorldEventDirector.triggerWelcomeToTheHellEvent(source.getServer(), target);
        source.sendSuccess(() -> Component.translatable("command.under_world.trigger.welcome_to_the_hell", target.getName()), true);
        return 1;
    }

    private static int executeTriggerPipeMaster(CommandSourceStack source, ServerPlayer target) {
        UnderWorldEventDirector.startPipeMasterCountdown(target);
        source.sendSuccess(() -> Component.translatable("command.under_world.trigger.pipe_master", target.getName()), true);
        return 1;
    }

    private static int executeTriggerVoidProjectBook(CommandSourceStack source, ServerPlayer target) {
        UnderWorldEventDirector.triggerVoidProjectBookEvent(source.getServer(), target);
        source.sendSuccess(() -> Component.translatable("command.under_world.trigger.void_project_book", target.getName()), true);
        return 1;
    }

    private static int executeTriggerTheCube(CommandSourceStack source, ServerPlayer target) {
        TheCubeEntity entity = UnderWorldEventDirector.triggerTheCubeEncounter(target.serverLevel(), target);
        if (entity == null) {
            source.sendFailure(Component.translatable("command.under_world.spawn.failed", target.getName()));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("command.under_world.trigger.the_cube", target.getName()), true);
        return 1;
    }

    private static int executeTriggerHandsMimic(CommandSourceStack source, ServerPlayer target) {
        HandsEntity entity = UnderWorldEventDirector.triggerHandsMimicEncounter(target.serverLevel(), target);
        if (entity == null) {
            source.sendFailure(Component.translatable("command.under_world.spawn.failed", target.getName()));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("command.under_world.trigger.hands_mimic", target.getName()), true);
        return 1;
    }

    private static int executeTriggerLoverGames(CommandSourceStack source, ServerPlayer target) {
        LoverGamesEntity entity = UnderWorldEventDirector.triggerLoverGamesEncounter(target.serverLevel(), target);
        if (entity == null) {
            source.sendFailure(Component.translatable("command.under_world.spawn.failed", target.getName()));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("command.under_world.trigger.lover_games", target.getName()), true);
        return 1;
    }

    private static int executeTriggerTheInfected(CommandSourceStack source, ServerPlayer target) {
        TheInfectedEntity entity = UnderWorldEventDirector.triggerTheInfectedEncounter(target.serverLevel(), target);
        if (entity == null) {
            source.sendFailure(Component.translatable("command.under_world.spawn.failed", target.getName()));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("command.under_world.trigger.the_infected", target.getName()), true);
        return 1;
    }

    private static int executeTriggerCaveGiantSpider(CommandSourceStack source, ServerPlayer target) {
        CaveGiantSpiderEntity entity = UnderWorldEventDirector.triggerCaveGiantSpiderEncounter(target.serverLevel(), target);
        if (entity == null) {
            source.sendFailure(Component.translatable("command.under_world.spawn.failed", target.getName()));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("command.under_world.trigger.cave_giant_spider", target.getName()), true);
        return 1;
    }

    private static int executeTriggerVoidPlayer(CommandSourceStack source, ServerPlayer target) {
        VoidPlayerEntity entity = UnderWorldEventDirector.triggerVoidPlayerEncounter(target.serverLevel(), target);
        if (entity == null) {
            source.sendFailure(Component.translatable("command.under_world.spawn.failed", target.getName()));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("command.under_world.trigger.void_player", target.getName()), true);
        return 1;
    }

    private static int executeTriggerBuilder(CommandSourceStack source, ServerPlayer target) {
        TheBuilderPro2Entity entity = UnderWorldEventDirector.triggerBuilderEncounter(target.serverLevel(), target);
        if (entity == null) {
            source.sendFailure(Component.translatable("command.under_world.spawn.failed", target.getName()));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("command.under_world.trigger.the_builder_pro2", target.getName()), true);
        return 1;
    }

    // ------------------------------------------------------------------ v2.14.0 triggers

    private static int executeTriggerStar(CommandSourceStack source, ServerPlayer target) {
        com.underworld.mod.entity.StarEntity star =
                com.underworld.mod.event.SkyPresenceEvents.spawnStar(target.serverLevel(), target);
        if (star == null) {
            source.sendFailure(Component.translatable("command.under_world.spawn.failed", target.getName()));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("command.under_world.trigger.star", target.getName()), true);
        return 1;
    }

    private static int executeTriggerTheEyes(CommandSourceStack source, ServerPlayer target) {
        boolean ok = com.underworld.mod.event.SkyPresenceEvents.forceTheEyes(target.serverLevel(), target);
        if (!ok) {
            source.sendFailure(Component.translatable("command.under_world.spawn.failed", target.getName()));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("command.under_world.trigger.the_eyes", target.getName()), true);
        return 1;
    }

    private static int executeTriggerMoonEye(CommandSourceStack source, ServerPlayer target) {
        com.underworld.mod.event.SkyPresenceEvents.forceMoonEye(target.serverLevel(), target);
        source.sendSuccess(() -> Component.translatable("command.under_world.trigger.moon_eye", target.getName()), true);
        return 1;
    }

    private static int executeTriggerSkyWater(CommandSourceStack source, ServerPlayer target) {
        boolean ok = com.underworld.mod.event.SkyPresenceEvents.forceSkyWater(target.serverLevel(), target);
        if (!ok) {
            source.sendFailure(Component.translatable("command.under_world.spawn.failed", target.getName()));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("command.under_world.trigger.sky_water", target.getName()), true);
        return 1;
    }

    private static int executeTriggerFlash(CommandSourceStack source, ServerPlayer target) {
        target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                com.underworld.mod.registry.ModEffects.FLASH.get(), 100, 0, false, false, true));
        target.serverLevel().playSound(null, target.blockPosition(),
                com.underworld.mod.registry.ModSounds.FLASH_RING.get(),
                net.minecraft.sounds.SoundSource.PLAYERS, 1.0F, 2.0F);
        source.sendSuccess(() -> Component.translatable("command.under_world.trigger.flash", target.getName()), true);
        return 1;
    }

    private static int executeTriggerDoorSlam(CommandSourceStack source, ServerPlayer target) {
        boolean ok = com.underworld.mod.event.HouseEventDirector.forceDoorSlam(target.serverLevel(), target);
        if (!ok) {
            source.sendFailure(Component.translatable("command.under_world.trigger.no_target", target.getName()));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("command.under_world.trigger.door_slam", target.getName()), true);
        return 1;
    }

    /** `/scares`: the whole list, or one effect, for this player or a named one. */
    private static LiteralArgumentBuilder<CommandSourceStack> buildScaresCommand() {
        LiteralArgumentBuilder<CommandSourceStack> node = Commands.literal("scares");
        copyChildren(buildScaresTree(), node);
        return node;
    }

    /**
     * The scare tree itself.
     *
     * <p>Built once per registration and copied into both `/scares` and `/underworld scares`, so the
     * two can never disagree about which effects exist.
     */
    private static LiteralArgumentBuilder<CommandSourceStack> buildScaresTree() {
        LiteralArgumentBuilder<CommandSourceStack> tree = Commands.literal("scares")
                .executes(ctx -> executeScareAll(ctx.getSource()))
                .then(Commands.literal("all").executes(ctx -> executeScareAll(ctx.getSource())))
                .then(Commands.literal("list").executes(ctx -> executeScareList(ctx.getSource())));
        // every id in the table, by name, plus the aliases people actually type
        for (int id : ScareIds.ALL) {
            tree.then(scareLiteral(ScareIds.commandName(id), id));
        }
        tree.then(scareLiteral("gdi", ScareIds.TUNNEL))
                .then(scareLiteral("inversion", ScareIds.INVERT))
                .then(scareLiteral("reverse", ScareIds.INVERT))
                .then(scareLiteral("minecraft_icons", ScareIds.ICONS))
                .then(scareLiteral("carpet", ScareIds.CHECKER))
                .then(scareLiteral("missing_texture", ScareIds.CHECKER))
                .then(scareLiteral("colors", ScareIds.RAINBOW))
                .then(scareLiteral("spin", ScareIds.ROTATE))
                .then(scareLiteral("break", ScareIds.SHATTER))
                .then(scareLiteral("errors", DesktopEventPacket.ERROR_STORM))
                .then(scareLiteral("error", DesktopEventPacket.ERROR_STORM))
                .then(scareLiteral("goaway", DesktopEventPacket.GO_AWAY))
                .then(scareLiteral("taskmanager", ScareIds.TASK_MANAGER))
                .then(scareLiteral("minimise", ScareIds.MINIMIZE))
                .then(scareLiteral("title", ScareIds.HEADER))
                .then(scareLiteral("shut_down", ScareIds.SHUTDOWN))
                .then(scareLiteral("error_7", ScareIds.ERROR7))
                .then(scareLiteral("flashdrive", ScareIds.USB))
                .then(scareLiteral("cursor", ScareIds.MOUSE))
                .then(scareLiteral("walk", ScareIds.CONTROL))
                .then(scareLiteral("youtube", ScareIds.BROWSER))
                .then(scareLiteral("window_rattle", ScareIds.WINDOW_SHAKE))
                .then(scareLiteral("rattle", ScareIds.WINDOW_SHAKE))
                .then(scareLiteral("window", ScareIds.WINDOW_SHAKE));
        return tree;
    }

    /** Copies every child and the executable of one node onto another. */
    private static void copyChildren(LiteralArgumentBuilder<CommandSourceStack> from,
                                     LiteralArgumentBuilder<CommandSourceStack> to) {
        from.getArguments().forEach(to::then);
        to.executes(from.getCommand());
    }

    /** One `/scares <name>` branch: this player, or somebody else if named. */
    private static LiteralArgumentBuilder<CommandSourceStack> scareLiteral(String name, int event) {
        return Commands.literal(name)
                .executes(ctx -> executeScare(ctx.getSource(), ctx.getSource().getPlayerOrException(),
                        event))
                .then(Commands.argument("player", EntityArgument.player())
                        .executes(ctx -> executeScare(ctx.getSource(),
                                EntityArgument.getPlayer(ctx, "player"), event)));
    }

    /**
     * Fires one scare at one player.
     *
     * <p>In single player the player issuing the command is sitting in this very JVM, so the event
     * is started on the client directly: no packet, no round trip, and it works even when the
     * client and server halves of the mod have somehow drifted apart. Anywhere else the packet is
     * the only way, and that is what the director sends.
     */
    private static int executeScare(CommandSourceStack source, ServerPlayer player, int event) {
        // Is the target sitting in this very JVM? Only the client can answer that, so the question
        // is asked through DistExecutor and the client-only class never loads on a server.
        Boolean self = net.minecraftforge.fml.DistExecutor.unsafeCallWhenOn(
                net.minecraftforge.api.distmarker.Dist.CLIENT,
                () -> () -> ClientScare.isSelf(player));
        if (Boolean.TRUE.equals(self)) {
            // no round trip needed, and it works even if the packet path is broken
            net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(
                    net.minecraftforge.api.distmarker.Dist.CLIENT,
                    () -> () -> ClientScare.fire(event));
        } else {
            com.underworld.mod.event.DesktopScareDirector.fire(player, event);
        }
        source.sendSuccess(() -> Component.literal("scare: " + ScareIds.name(event)), false);
        return 1;
    }

    /** `/scare` with no argument: every effect once, spaced out, so nothing overlaps. */
    private static int executeScareAll(CommandSourceStack source) {
        int[] all = ScareIds.ALL;
        for (int i = 0; i < all.length; i++) {
            final int id = all[i];
            final long delay = i * 1200L;
            net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(
                    net.minecraftforge.api.distmarker.Dist.CLIENT,
                    () -> () -> java.util.concurrent.CompletableFuture
                            .delayedExecutor(delay, java.util.concurrent.TimeUnit.MILLISECONDS)
                            .execute(() -> ClientScare.fire(id)));
        }
        source.sendSuccess(() -> Component.literal(
                "running all " + all.length + " scares, one every 1.2 s"), false);
        return all.length;
    }

    /**
     * The client-only half of {@code /scare}, kept in its own interface so this class can be
     * loaded on a dedicated server: the body is only ever instantiated inside
     * {@code DistExecutor.unsafeRunWhenOn(CLIENT, ...)}.
     */
    private interface ClientScare {
        /** True when this player is the one playing on this very client. */
        static boolean isSelf(ServerPlayer player) {
            var local = net.minecraft.client.Minecraft.getInstance().player;
            return local != null && local.getUUID().equals(player.getUUID());
        }

        static void fire(int event) {
            com.underworld.mod.client.desktop.DesktopEventClient.fireLocal(event);
        }
    }

    private static int executeScareList(CommandSourceStack source) {
        source.sendSuccess(() -> Component.literal(
                "GDI screen effects (" + ScareIds.GDI.length + "):"), false);
        for (int id : ScareIds.GDI) {
            source.sendSuccess(() -> Component.literal("  /scares " + ScareIds.commandName(id)
                    + "  -  " + ScareIds.name(id)), false);
        }
        source.sendSuccess(() -> Component.literal(
                "desktop events (" + ScareIds.DESKTOP.length + "):"), false);
        for (int id : ScareIds.DESKTOP) {
            source.sendSuccess(() -> Component.literal("  /scares " + ScareIds.commandName(id)
                    + "  -  " + ScareIds.name(id)), false);
        }
        return ScareIds.ALL.length;
    }

    /** One `/underworld trigger gdi <name>` branch, with and without an explicit player. */
    private static LiteralArgumentBuilder<CommandSourceStack> gdiLiteral(String name, int event) {
        return Commands.literal(name)
                .executes(ctx -> executeScare(ctx.getSource(),
                        ctx.getSource().getPlayerOrException(), event))
                .then(Commands.argument("player", EntityArgument.player())
                        .executes(ctx -> executeScare(ctx.getSource(),
                                EntityArgument.getPlayer(ctx, "player"), event)));
    }

    /** One `/underworld trigger <name>` branch for a window scare. */
    private static LiteralArgumentBuilder<CommandSourceStack> desktopLiteral(String name, int event) {
        return Commands.literal(name)
                .executes(ctx -> executeScare(ctx.getSource(),
                        ctx.getSource().getPlayerOrException(), event))
                .then(Commands.argument("player", EntityArgument.player())
                        .executes(ctx -> executeScare(ctx.getSource(),
                                EntityArgument.getPlayer(ctx, "player"), event)));
    }

    private static int executeTriggerChestSlam(CommandSourceStack source, ServerPlayer target) {
        boolean ok = com.underworld.mod.event.HouseEventDirector.forceChestSlam(target.serverLevel(), target);
        if (!ok) {
            source.sendFailure(Component.translatable("command.under_world.trigger.no_target", target.getName()));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("command.under_world.trigger.chest_slam", target.getName()), true);
        return 1;
    }

    private static int executeTriggerWorker(CommandSourceStack source, ServerPlayer target) {
        WorkerEntity entity = UnderWorldEventDirector.triggerWorkerEncounter(target.serverLevel(), target);
        if (entity == null) {
            source.sendFailure(Component.translatable("command.under_world.spawn.failed", target.getName()));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("command.under_world.trigger.worker", target.getName()), true);
        return 1;
    }

    private static int executeTriggerTheJoy(CommandSourceStack source, ServerPlayer target) {
        TheJoyEntity entity = UnderWorldEventDirector.triggerTheJoyEncounter(target.serverLevel(), target);
        if (entity == null) {
            source.sendFailure(Component.translatable("command.under_world.spawn.failed", target.getName()));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("command.under_world.trigger.the_joy", target.getName()), true);
        return 1;
    }

    private static int executeRandomLoreStructure(CommandSourceStack source, ServerPlayer target) {
        String id = LoreStructureSpawner.LORE_STRUCTURE_IDS[
                target.serverLevel().getRandom().nextInt(LoreStructureSpawner.LORE_STRUCTURE_IDS.length)
        ];
        return executeStructure(source, target, id);
    }

    private static int executeDimensionTp(CommandSourceStack source, ServerPlayer target, String dim) {
        boolean ok = switch (dim) {
            case "fun_world" -> ModDimensions.sendToFunWorld(target);
            case "maze" -> ModDimensions.sendToMaze(target);
            case "the_error" -> ModDimensions.sendToError(target);
            case "the_time" -> ModDimensions.sendToTime(target);
            case "the_plains" -> ModDimensions.sendToPlains(target);
            case "the_wind_ocean" -> ModDimensions.sendToWindOcean(target);
            case "the_xp" -> ModDimensions.sendToXp(target);
            case "the_browser" -> ModDimensions.sendToBrowser(target);
            case "sky_city" -> ModDimensions.sendToSkyCity(target);
            case "old_city" -> ModDimensions.sendToOldCity(target);
            case "under_void" -> ModDimensions.sendToUnderVoid(target);
            case "the_freedom" -> ModDimensions.sendToFreedom(target);
            case "the_pipes_dreams" -> ModDimensions.sendToPipesDreams(target);
            case "the_hall" -> ModDimensions.sendToHall(target, false);
            case "beta_ai_test_01_void_underinternet_404" -> ModDimensions.sendToBetaAi(target);
            case "the_void" -> ModDimensions.sendToTheVoid(target);
            case "the_other_brick_world" -> ModDimensions.sendToOtherBrickWorld(target);
            case "the_coral_reef" -> ModDimensions.sendToCoralReef(target);
            case "infinite_caves" -> ModDimensions.sendToInfiniteCaves(target);
            case "voidcraft" -> ModDimensions.sendToVoidcraft(target);
            case "the_playground" -> ModDimensions.sendToPlayground(target);
            case "the_house" -> ModDimensions.sendToTheHouse(target);
            case "the_office" -> ModDimensions.sendToTheOffice(target);
            case "house_in_plains" -> ModDimensions.sendToHouseInPlains(target);
            case "sky_house" -> ModDimensions.sendToSkyHouse(target);
            case "endless_mountains" -> ModDimensions.sendToEndlessMountains(target);
            case "teleporter" -> ModDimensions.sendToTeleporter(target);
            default -> ModDimensions.returnToOverworld(target);
        };
        if (!ok) {
            source.sendFailure(Component.translatable("command.under_world.spawn.failed", target.getName()));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("command.under_world.dimension.sent", target.getName(), dim), true);
        return 1;
    }

    private static int executeStructure(CommandSourceStack source, ServerPlayer target, String type) {
        ServerLevel level = target.serverLevel();
        boolean underground = "broken_shaft".equals(type) || "cave_entrance_shaft".equals(type);
        int minDist = UnderWorldConfigHolder.getSpawnMinDistance();
        int maxDist = UnderWorldConfigHolder.getSpawnMaxDistance();
        BlockPos pos = UnderWorldEventDirector.findSpawnPosAroundPlayer(level, target, minDist, maxDist, underground);
        if (pos == null) {
            pos = target.blockPosition().offset(18, underground ? -12 : 0, 0);
        }
        if (!LoreStructureSpawner.placeById(level, type, pos)) {
            source.sendFailure(Component.translatable("command.under_world.spawn.failed", target.getName()));
            return 0;
        }
        BlockPos finalPos = pos;
        source.sendSuccess(() -> Component.translatable(
                "command.under_world.structure.success", "under_world:" + type, finalPos.getX(), finalPos.getY(), finalPos.getZ()
        ), true);
        return 1;
    }

    private static int executeSetEvents(CommandSourceStack source, boolean enable) {
        UnderWorldSavedData data = UnderWorldSavedData.get(source.getServer());
        data.setEventsPaused(!enable);
        source.sendSuccess(() -> Component.translatable(
                enable ? "command.under_world.events.enabled" : "command.under_world.events.disabled"
        ), true);
        return 1;
    }

    private static int executeEventsStatus(CommandSourceStack source) {
        UnderWorldSavedData data = UnderWorldSavedData.get(source.getServer());
        boolean enabled = UnderWorldConfigHolder.isModEnabled() && !data.areEventsPaused();
        ServerLevel funWorld = source.getServer().getLevel(ModDimensions.THE_FUN_WORLD);
        int funCount = funWorld != null ? funWorld.players().size() : 0;
        source.sendSuccess(() -> Component.translatable(
                "command.under_world.events.status",
                enabled,
                data.hasFriendJoined(),
                data.isFriendInTabList(),
                funCount
        ), false);
        return 1;
    }

    /**
     * Reports what the mod thinks it is running on.
     *
     * <p>Everything horror-related here is server-authoritative (dimensions, warps, spawned
     * entities, HUD sync), so a dedicated server or a LAN world works without any client-side
     * setup beyond installing the mod. This command exists so that "is co-op supposed to work
     * here" is answerable in game instead of by reading logs.
     */
    private static int executeMultiplayerStatus(CommandSourceStack source) {
        MinecraftServer server = source.getServer();
        final int online = server.getPlayerList().getPlayerCount();
        boolean dedicated = server instanceof net.minecraft.server.dedicated.DedicatedServer;
        boolean published = server.isPublished();
        int levelCount = 0;
        for (ServerLevel ignored : server.getAllLevels()) {
            levelCount++;
        }
        final int levels = levelCount;
        int owned = 0;
        int wild = 0;
        for (ServerLevel level : server.getAllLevels()) {
            for (WorkerEntity worker : level.getEntities(ModEntities.WORKER.get(), Entity::isAlive)) {
                if (worker.getOwnerUUID() != null) {
                    owned++;
                } else {
                    wild++;
                }
            }
        }
        final int workersOwned = owned;
        final int workersWild = wild;
        final String mode = dedicated ? "dedicated server" : (published ? "lan / open to friends" : "singleplayer");
        source.sendSuccess(() -> Component.translatable("command.under_world.multiplayer.status",
                mode, online, levels, workersOwned, workersWild), false);
        source.sendSuccess(() -> Component.translatable("command.under_world.multiplayer.hint"), false);
        return 1;
    }

    private static int executeResetFriend(CommandSourceStack source) {
        UnderWorldSavedData data = UnderWorldSavedData.get(source.getServer());
        data.setFriendHasJoined(false);
        data.setFriendInTabList(false);
        data.setFriendEntityUuid(null);
        NetworkHandler.syncFriendTabToAll(false, UnderWorldConfigHolder.getFriendDisplayName());
        source.sendSuccess(() -> Component.translatable("command.under_world.reset.friend"), true);
        return 1;
    }
}
