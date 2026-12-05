package com.underworld.mod.registry;

import com.underworld.mod.UnderWorldMod;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, UnderWorldMod.MOD_ID);

    public static final RegistryObject<SoundEvent> HANDS_SCREAM = register("hands_scream");
    public static final RegistryObject<SoundEvent> HANDS_GLITCH = register("hands_glitch");
    public static final RegistryObject<SoundEvent> HANDS_BURROW = register("hands_burrow");
    public static final RegistryObject<SoundEvent> TREE_AWAKEN = register("tree_awaken");
    public static final RegistryObject<SoundEvent> TREE_STEP = register("tree_step");
    public static final RegistryObject<SoundEvent> THE_SKY_ROAR = register("the_sky_roar");
    public static final RegistryObject<SoundEvent> THE_SKY_STOMP = register("the_sky_stomp");

    public static final RegistryObject<SoundEvent> FRIEND_VANISH = register("friend_vanish");
    public static final RegistryObject<SoundEvent> FUN_WORLD_WARP = register("fun_world_warp");
    public static final RegistryObject<SoundEvent> EYES_OF_FUN_SPOT = register("eyes_of_fun_spot");
    public static final RegistryObject<SoundEvent> EYES_OF_FUN_KILL = register("eyes_of_fun_kill");
    public static final RegistryObject<SoundEvent> SMILE_ROAR = register("smile_roar");
    public static final RegistryObject<SoundEvent> SMILE_STEP = register("smile_step");
    public static final RegistryObject<SoundEvent> MAZE_PORTAL = register("maze_portal");
    public static final RegistryObject<SoundEvent> THE_TRUTH_ROAR = register("the_truth_roar");
    public static final RegistryObject<SoundEvent> THE_TRUTH_EMERGE = register("the_truth_emerge");
    public static final RegistryObject<SoundEvent> THE_TRUTH_KILL = register("the_truth_kill");
    public static final RegistryObject<SoundEvent> THE_TRUTH_AMBIENT = register("the_truth_ambient");

    public static final RegistryObject<SoundEvent> CLOCK_TICK = register("clock_tick");
    public static final RegistryObject<SoundEvent> CLOCK_CHIME = register("clock_chime");
    public static final RegistryObject<SoundEvent> ERROR_WARP = register("error_warp");
    public static final RegistryObject<SoundEvent> TIME_WARP = register("time_warp");

    public static final RegistryObject<SoundEvent> MIMIC_BURST = register("mimic_burst");
    public static final RegistryObject<SoundEvent> MIMIC_CHASE = register("mimic_chase");
    public static final RegistryObject<SoundEvent> DEMON_FISH_AMBUSH = register("demon_fish_ambush");
    public static final RegistryObject<SoundEvent> DEMON_FISH_TONGUE = register("demon_fish_tongue");
    public static final RegistryObject<SoundEvent> THE_BALL_HUM = register("the_ball_hum");
    public static final RegistryObject<SoundEvent> GEOMETRIC_NIGHTMARE = register("geometric_nightmare");

    public static final RegistryObject<SoundEvent> PYLON_STEP = register("pylon_step");
    public static final RegistryObject<SoundEvent> PYLON_HUM = register("pylon_hum");
    public static final RegistryObject<SoundEvent> PYLON_ELECTROCUTE = register("pylon_electrocute");
    public static final RegistryObject<SoundEvent> TURBINE_STEP = register("turbine_step");
    public static final RegistryObject<SoundEvent> TURBINE_WHOOSH = register("turbine_whoosh");
    public static final RegistryObject<SoundEvent> XP_STARTUP = register("xp_startup");
    public static final RegistryObject<SoundEvent> XP_ERROR = register("xp_error");
    public static final RegistryObject<SoundEvent> DOT_COM_ROAR = register("dot_com_roar");
    public static final RegistryObject<SoundEvent> HELL_EVENT = register("hell_event");

    public static final RegistryObject<SoundEvent> MUSIC_FUN_WORLD = register("music_fun_world");
    public static final RegistryObject<SoundEvent> MUSIC_MAZE = register("music_maze");
    public static final RegistryObject<SoundEvent> MUSIC_THE_ERROR = register("music_the_error");
    public static final RegistryObject<SoundEvent> MUSIC_THE_TIME = register("music_the_time");
    public static final RegistryObject<SoundEvent> MUSIC_PLAINS = register("music_plains");
    public static final RegistryObject<SoundEvent> MUSIC_WIND_OCEAN = register("music_wind_ocean");
    public static final RegistryObject<SoundEvent> MUSIC_XP = register("music_xp");
    public static final RegistryObject<SoundEvent> MUSIC_BROWSER = register("music_browser");
    public static final RegistryObject<SoundEvent> MUSIC_OVERWORLD = register("music_overworld");

    // v2.5.0 sounds
    public static final RegistryObject<SoundEvent> SKY_CITY_WARP = register("sky_city_warp");
    public static final RegistryObject<SoundEvent> OLD_CITY_WARP = register("old_city_warp");
    public static final RegistryObject<SoundEvent> UNDER_VOID_WARP = register("under_void_warp");
    public static final RegistryObject<SoundEvent> FREEDOM_WARP = register("freedom_warp");
    public static final RegistryObject<SoundEvent> SANDWORM_BURROW = register("sandworm_burrow");
    public static final RegistryObject<SoundEvent> SANDWORM_LUNGE = register("sandworm_lunge");

    public static final RegistryObject<SoundEvent> MUSIC_SKY_CITY = register("music_sky_city");
    public static final RegistryObject<SoundEvent> MUSIC_OLD_CITY = register("music_old_city");
    public static final RegistryObject<SoundEvent> MUSIC_UNDER_VOID = register("music_under_void");
    public static final RegistryObject<SoundEvent> MUSIC_FREEDOM = register("music_freedom");

    // v2.6.0 sounds
    public static final RegistryObject<SoundEvent> PIPES_WARP = register("pipes_warp");
    public static final RegistryObject<SoundEvent> PIPE_MASTER_WARN = register("pipe_master_warn");
    public static final RegistryObject<SoundEvent> PIPE_MASTER_GRAB = register("pipe_master_grab");
    public static final RegistryObject<SoundEvent> HALL_WARP = register("hall_warp");
    public static final RegistryObject<SoundEvent> BETA_AI_WARP = register("beta_ai_warp");
    public static final RegistryObject<SoundEvent> RESTART_PRESS = register("restart_press");
    public static final RegistryObject<SoundEvent> OLDER_MODEL_CODE = register("older_model_code");
    public static final RegistryObject<SoundEvent> VUI_BOOK_APPEAR = register("vui_book_appear");

    public static final RegistryObject<SoundEvent> MUSIC_PIPES_DREAMS = register("music_pipes_dreams");
    public static final RegistryObject<SoundEvent> MUSIC_THE_HALL = register("music_the_hall");
    public static final RegistryObject<SoundEvent> MUSIC_BETA_AI = register("music_beta_ai");

    // v2.7.0 sounds
    public static final RegistryObject<SoundEvent> CUBE_ANGRY = register("cube_angry");
    public static final RegistryObject<SoundEvent> CUBE_GRAB = register("cube_grab");
    public static final RegistryObject<SoundEvent> CUBE_STEP = register("cube_step");
    public static final RegistryObject<SoundEvent> LOVER_WARN = register("lover_warn");
    public static final RegistryObject<SoundEvent> LOVER_RAGE = register("lover_rage");
    public static final RegistryObject<SoundEvent> LOVER_STEP = register("lover_step");
    public static final RegistryObject<SoundEvent> VOID_WARP = register("void_warp");
    public static final RegistryObject<SoundEvent> BRICK_WORLD_WARP = register("brick_world_warp");
    public static final RegistryObject<SoundEvent> MUSIC_THE_VOID = register("music_the_void");
    public static final RegistryObject<SoundEvent> MUSIC_BRICK_WORLD = register("music_brick_world");

    // v2.8.0 sounds
    public static final RegistryObject<SoundEvent> INFECTED_WHISPER = register("infected_whisper");
    public static final RegistryObject<SoundEvent> CAVE_SPIDER_REVEAL = register("cave_spider_reveal");
    public static final RegistryObject<SoundEvent> CORAL_REEF_WARP = register("coral_reef_warp");
    public static final RegistryObject<SoundEvent> MUSIC_CORAL_REEF = register("music_coral_reef");

    // v2.9.0 sounds (Infinite Caves, Voidcraft, The Playground)
    public static final RegistryObject<SoundEvent> INFINITE_CAVES_WARP = register("infinite_caves_warp");
    public static final RegistryObject<SoundEvent> MUSIC_INFINITE_CAVES = register("music_infinite_caves");
    public static final RegistryObject<SoundEvent> VOIDCRAFT_WARP = register("voidcraft_warp");
    public static final RegistryObject<SoundEvent> VOID_PLAYER_TRANSFORM = register("void_player_transform");
    public static final RegistryObject<SoundEvent> VOID_PLAYER_CHASE = register("void_player_chase");
    public static final RegistryObject<SoundEvent> VOID_PLAYER_KICK = register("void_player_kick");
    public static final RegistryObject<SoundEvent> VOIDCRAFT_BED_WAKE = register("voidcraft_bed_wake");
    public static final RegistryObject<SoundEvent> MUSIC_VOIDCRAFT = register("music_voidcraft");
    public static final RegistryObject<SoundEvent> PLAYGROUND_WARP = register("playground_warp");
    public static final RegistryObject<SoundEvent> THE_JOY_HUM = register("the_joy_hum");
    public static final RegistryObject<SoundEvent> THE_JOY_CATCH = register("the_joy_catch");
    public static final RegistryObject<SoundEvent> JOY_LAUGH = register("joy_laugh");
    public static final RegistryObject<SoundEvent> MUSIC_PLAYGROUND = register("music_playground");

    // v2.10.0 sounds (The House & The Office?)
    public static final RegistryObject<SoundEvent> HOUSE_WARP = register("house_warp");
    public static final RegistryObject<SoundEvent> HOUSE_GATE = register("house_gate");
    public static final RegistryObject<SoundEvent> HOUSE_AMBIENT = register("house_ambient");
    public static final RegistryObject<SoundEvent> HOUSE_LEVER = register("house_lever");
    public static final RegistryObject<SoundEvent> BUILDER_WATCH = register("builder_watch");
    public static final RegistryObject<SoundEvent> BUILDER_SIPHON = register("builder_siphon");
    public static final RegistryObject<SoundEvent> BUILDER_SCREAM = register("builder_scream");
    public static final RegistryObject<SoundEvent> BUILDER_KILL = register("builder_kill");
    public static final RegistryObject<SoundEvent> OFFICE_WARP = register("office_warp");
    public static final RegistryObject<SoundEvent> OFFICE_AMBIENT = register("office_ambient");
    public static final RegistryObject<SoundEvent> WORKER_LISTEN = register("worker_listen");
    public static final RegistryObject<SoundEvent> WORKER_TAIL = register("worker_tail");
    public static final RegistryObject<SoundEvent> WORKER_STRIKE = register("worker_strike");
    public static final RegistryObject<SoundEvent> WORKER_ALERT = register("worker_alert");
    public static final RegistryObject<SoundEvent> WORKER_BEEP = register("worker_beep");
    public static final RegistryObject<SoundEvent> WORKER_HAPPY = register("worker_happy");
    public static final RegistryObject<SoundEvent> MUSIC_THE_HOUSE = register("music_the_house");
    public static final RegistryObject<SoundEvent> MUSIC_THE_OFFICE = register("music_the_office");

    // v2.14.0: flash event, blinding Eye, Sky House, moon eye and the house events
    public static final RegistryObject<SoundEvent> FLASH_RING = register("flash_ring");
    public static final RegistryObject<SoundEvent> EYE_BLIND = register("eye_blind");
    public static final RegistryObject<SoundEvent> SKY_HOUSE_AMBIENT = register("sky_house_ambient");
    public static final RegistryObject<SoundEvent> MOON_EYE_OPEN = register("moon_eye_open");
    public static final RegistryObject<SoundEvent> DOOR_SLAM = register("door_slam");
    public static final RegistryObject<SoundEvent> CHEST_SLAM = register("chest_slam");
    public static final RegistryObject<SoundEvent> STAIRS_WARP = register("stairs_warp");
    public static final RegistryObject<SoundEvent> MUSIC_SKY_HOUSE = register("music_sky_house");
    public static final RegistryObject<SoundEvent> MUSIC_HOUSE_IN_PLAINS = register("music_house_in_plains");
    public static final RegistryObject<SoundEvent> MUSIC_ENDLESS_MOUNTAINS = register("music_endless_mountains");

    // v2.18.0: the four Windows 7 sounds the user uploaded, for the desktop scare events
    public static final RegistryObject<SoundEvent> WIN7_NOTIFICATION = register("win7_notification");
    public static final RegistryObject<SoundEvent> WIN7_ERROR = register("win7_error");
    public static final RegistryObject<SoundEvent> WIN7_DING = register("win7_ding");
    public static final RegistryObject<SoundEvent> WIN7_TADA = register("win7_tada");

    // v2.18.3: one event per scare, so nothing can be missing at play time
    public static final RegistryObject<SoundEvent> SCARE_NOTEPAD = register("scare_notepad");
    public static final RegistryObject<SoundEvent> SCARE_ERRORS = register("scare_errors");
    public static final RegistryObject<SoundEvent> SCARE_GO_AWAY = register("scare_go_away");
    public static final RegistryObject<SoundEvent> SCARE_HELLO = register("scare_hello");
    /** The device-unplugged chime, for the fake "USB removed" event. */
    public static final RegistryObject<SoundEvent> SCARE_USB = register("scare_usb");
    /** The single Windows ding, reused by the window events that need one. */
    public static final RegistryObject<SoundEvent> SCARE_DING = register("scare_ding");
    /** The Windows tada, for the events that end with a flourish. */
    public static final RegistryObject<SoundEvent> SCARE_TADA = register("scare_tada");

    private ModSounds() {}

    private static RegistryObject<SoundEvent> register(String name) {
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(UnderWorldMod.id(name)));
    }
}
