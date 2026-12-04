package com.underworld.mod.registry;

import com.underworld.mod.UnderWorldMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, UnderWorldMod.MOD_ID);

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, UnderWorldMod.MOD_ID);

    // Spawn eggs
    public static final RegistryObject<Item> FRIEND_SPAWN_EGG = ITEMS.register("friend_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.FRIEND, 0x101015, 0x8F4B9E, new Item.Properties()));

    public static final RegistryObject<Item> HANDS_SPAWN_EGG = ITEMS.register("hands_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.HANDS, 0x09090D, 0xE89C8A, new Item.Properties()));

    public static final RegistryObject<Item> TREE_MIMIC_SPAWN_EGG = ITEMS.register("tree_mimic_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.TREE_MIMIC, 0x4A3622, 0xECEFF5, new Item.Properties()));

    public static final RegistryObject<Item> THE_SKY_SPAWN_EGG = ITEMS.register("the_sky_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.THE_SKY, 0x050507, 0x262634, new Item.Properties()));

    public static final RegistryObject<Item> EYES_OF_FUN_SPAWN_EGG = ITEMS.register("eyes_of_fun_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.EYES_OF_FUN, 0x8EFF00, 0xFF3B00, new Item.Properties()));

    public static final RegistryObject<Item> SMILE_SPAWN_EGG = ITEMS.register("smile_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.SMILE, 0x07070A, 0xFFF058, new Item.Properties()));

    public static final RegistryObject<Item> THE_TRUTH_SPAWN_EGG = ITEMS.register("the_truth_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.THE_TRUTH, 0x050507, 0xE6E6EE, new Item.Properties()));

    public static final RegistryObject<Item> CLOCK_SPAWN_EGG = ITEMS.register("clock_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.CLOCK, 0x0D0D10, 0xECECF2, new Item.Properties()));

    public static final RegistryObject<Item> THE_MIMIC_SPAWN_EGG = ITEMS.register("the_mimic_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.THE_MIMIC, 0x050507, 0xFFAABB, new Item.Properties()));

    public static final RegistryObject<Item> DEMON_FISH_SPAWN_EGG = ITEMS.register("demon_fish_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.DEMON_FISH, 0x07090F, 0xE88FA6, new Item.Properties()));

    public static final RegistryObject<Item> THE_BALL_SPAWN_EGG = ITEMS.register("the_ball_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.THE_BALL, 0x020203, 0x20202A, new Item.Properties()));

    public static final RegistryObject<Item> LIVING_PYLON_SPAWN_EGG = ITEMS.register("living_pylon_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.LIVING_PYLON, 0x5C2E26, 0xFF3E26, new Item.Properties()));

    public static final RegistryObject<Item> WIND_TURBINE_STALKER_SPAWN_EGG = ITEMS.register("wind_turbine_stalker_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.WIND_TURBINE_STALKER, 0xE6EAEF, 0xD61C2B, new Item.Properties()));

    public static final RegistryObject<Item> THE_DOT_COM_SPAWN_EGG = ITEMS.register("the_dot_com_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.THE_DOT_COM, 0x3CE04A, 0xDE121C, new Item.Properties()));

    public static final RegistryObject<Item> HUMANS_SPAWN_EGG = ITEMS.register("humans_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.HUMANS, 0x3C6CC4, 0xC89668, new Item.Properties()));

    public static final RegistryObject<Item> WOOL_SANDWORM_SPAWN_EGG = ITEMS.register("wool_sandworm_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.WOOL_SANDWORM, 0xD8D4CE, 0xB82020, new Item.Properties()));

    public static final RegistryObject<Item> PIPE_MASTER_200_SPAWN_EGG = ITEMS.register("pipe_master_200_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.PIPE_MASTER_200, 0x208844, 0xD81E2C, new Item.Properties()));

    public static final RegistryObject<Item> THE_OLDER_MODELS_SPAWN_EGG = ITEMS.register("the_older_models_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.THE_OLDER_MODELS, 0xF5F5F7, 0x16161C, new Item.Properties()));

    public static final RegistryObject<Item> THE_CUBE_SPAWN_EGG = ITEMS.register("the_cube_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.THE_CUBE, 0x050507, 0xE6ECEF, new Item.Properties()));

    public static final RegistryObject<Item> LOVER_GAMES_SPAWN_EGG = ITEMS.register("lover_games_1337_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.LOVER_GAMES, 0xE8C838, 0x161620, new Item.Properties()));

    public static final RegistryObject<Item> THE_INFECTED_SPAWN_EGG = ITEMS.register("the_infected_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.THE_INFECTED, 0xEBECEF, 0x1E8F2E, new Item.Properties()));

    public static final RegistryObject<Item> CAVE_GIANT_SPIDER_SPAWN_EGG = ITEMS.register("cave_giant_spider_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.CAVE_GIANT_SPIDER, 0x0B0B10, 0xDC4878, new Item.Properties()));

    public static final RegistryObject<Item> VOID_PLAYER_SPAWN_EGG = ITEMS.register("void_player_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.VOID_PLAYER, 0x000000, 0x3888D8, new Item.Properties()));

    public static final RegistryObject<Item> THE_JOY_SPAWN_EGG = ITEMS.register("the_joy_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.THE_JOY, 0x103212, 0xFF3860, new Item.Properties()));

    public static final RegistryObject<Item> DISTORTED_SPIDER_EYE = ITEMS.register("distorted_spider_eye",
            () -> new com.underworld.mod.item.DistortedSpiderEyeItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> DISTORTED_ENDER_PEARL = ITEMS.register("distorted_ender_pearl",
            () -> new com.underworld.mod.item.DistortedPearlItem(new Item.Properties().stacksTo(1)
                    .rarity(net.minecraft.world.item.Rarity.EPIC)));

    public static final RegistryObject<Item> EYE = ITEMS.register("eye",
            () -> new com.underworld.mod.item.EyeItem(new Item.Properties().stacksTo(16).rarity(
                    net.minecraft.world.item.Rarity.UNCOMMON)));

    public static final RegistryObject<Item> PLASTIC_BALLS_BUCKET = ITEMS.register("plastic_balls_bucket",
            () -> new BucketItem(ModFluids.PLASTIC_BALLS_SOURCE,
                    new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));

    // Fun World & Maze block items
    public static final RegistryObject<Item> FUN_GRASS_BLOCK = blockItem("fun_grass_block", ModBlocks.FUN_GRASS_BLOCK);
    public static final RegistryObject<Item> FUN_DIRT = blockItem("fun_dirt", ModBlocks.FUN_DIRT);
    public static final RegistryObject<Item> FUN_GRASS_TUFT = blockItem("fun_grass_tuft", ModBlocks.FUN_GRASS_TUFT);
    public static final RegistryObject<Item> FUN_MUSHROOM_BLUE = blockItem("fun_mushroom_blue", ModBlocks.FUN_MUSHROOM_BLUE);
    public static final RegistryObject<Item> FUN_MUSHROOM_RED = blockItem("fun_mushroom_red", ModBlocks.FUN_MUSHROOM_RED);
    public static final RegistryObject<Item> FUN_YELLOW_FLOWER = blockItem("fun_yellow_flower", ModBlocks.FUN_YELLOW_FLOWER);
    public static final RegistryObject<Item> FUN_BLUE_FLOWER = blockItem("fun_blue_flower", ModBlocks.FUN_BLUE_FLOWER);
    public static final RegistryObject<Item> FUN_FLAT_RED_FLOWER = blockItem("fun_flat_red_flower", ModBlocks.FUN_FLAT_RED_FLOWER);
    public static final RegistryObject<Item> FUN_FLAT_BLUE_FLOWER = blockItem("fun_flat_blue_flower", ModBlocks.FUN_FLAT_BLUE_FLOWER);
    public static final RegistryObject<Item> FUN_FLAT_WHITE_FLOWER = blockItem("fun_flat_white_flower", ModBlocks.FUN_FLAT_WHITE_FLOWER);
    public static final RegistryObject<Item> MAZE_BRICK = blockItem("maze_brick", ModBlocks.MAZE_BRICK);
    public static final RegistryObject<Item> MAZE_FLOOR = blockItem("maze_floor", ModBlocks.MAZE_FLOOR);
    public static final RegistryObject<Item> MAZE_CEILING = blockItem("maze_ceiling", ModBlocks.MAZE_CEILING);
    public static final RegistryObject<Item> MAZE_PORTAL = blockItem("maze_portal", ModBlocks.MAZE_PORTAL);
    public static final RegistryObject<Item> MAZE_TELEPORTER = blockItem("maze_teleporter", ModBlocks.MAZE_TELEPORTER);

    // The Error, The Time & Glitch block items
    public static final RegistryObject<Item> ERROR_GROUND = blockItem("error_ground", ModBlocks.ERROR_GROUND);
    public static final RegistryObject<Item> ERROR_SOIL = blockItem("error_soil", ModBlocks.ERROR_SOIL);
    public static final RegistryObject<Item> GLITCH_BLOCK = blockItem("glitch_block", ModBlocks.GLITCH_BLOCK);
    public static final RegistryObject<Item> CLOCK_FACE_BLOCK = blockItem("clock_face_block", ModBlocks.CLOCK_FACE_BLOCK);
    public static final RegistryObject<Item> CLOCK_RIM_BLOCK = blockItem("clock_rim_block", ModBlocks.CLOCK_RIM_BLOCK);
    public static final RegistryObject<Item> TIME_PORTAL = blockItem("time_portal", ModBlocks.TIME_PORTAL);

    // v2.14.0 block items
    public static final RegistryObject<Item> FIELD_GRASS = blockItem("field_grass", ModBlocks.FIELD_GRASS);
    public static final RegistryObject<Item> FIELD_FURROW = blockItem("field_furrow", ModBlocks.FIELD_FURROW);
    public static final RegistryObject<Item> FIELD_DIRT = blockItem("field_dirt", ModBlocks.FIELD_DIRT);
    public static final RegistryObject<Item> FIELD_TRACK = blockItem("field_track", ModBlocks.FIELD_TRACK);
    public static final RegistryObject<Item> SKY_HOUSE_CEILING = blockItem("sky_house_ceiling", ModBlocks.SKY_HOUSE_CEILING);
    public static final RegistryObject<Item> SKY_HOUSE_WINDOW = blockItem("sky_house_window", ModBlocks.SKY_HOUSE_WINDOW);
    public static final RegistryObject<Item> TELEPORTER_STEP = blockItem("teleporter_step", ModBlocks.TELEPORTER_STEP);
    public static final RegistryObject<Item> TELEPORTER_STEP_SIDE =
            blockItem("teleporter_step_side", ModBlocks.TELEPORTER_STEP_SIDE);
    public static final RegistryObject<Item> TELEPORTER_CHECKER_WHITE =
            blockItem("teleporter_checker_white", ModBlocks.TELEPORTER_CHECKER_WHITE);
    public static final RegistryObject<Item> TELEPORTER_CHECKER_BLACK =
            blockItem("teleporter_checker_black", ModBlocks.TELEPORTER_CHECKER_BLACK);
    public static final RegistryObject<Item> SKY_SPRING = blockItem("sky_spring", ModBlocks.SKY_SPRING);
    public static final RegistryObject<Item> HOUSE_IN_PLAINS_PORTAL =
            blockItem("house_in_plains_portal", ModBlocks.HOUSE_IN_PLAINS_PORTAL);
    public static final RegistryObject<Item> SKY_HOUSE_PORTAL =
            blockItem("sky_house_portal", ModBlocks.SKY_HOUSE_PORTAL);
    public static final RegistryObject<Item> ENDLESS_MOUNTAINS_PORTAL =
            blockItem("endless_mountains_portal", ModBlocks.ENDLESS_MOUNTAINS_PORTAL);
    public static final RegistryObject<Item> MOUNTAIN_SKY_GATE =
            blockItem("mountain_sky_gate", ModBlocks.MOUNTAIN_SKY_GATE);
    public static final RegistryObject<Item> SKY_HOUSE_WALL = blockItem("sky_house_wall", ModBlocks.SKY_HOUSE_WALL);
    public static final RegistryObject<Item> SKY_HOUSE_CARPET =
            blockItem("sky_house_carpet", ModBlocks.SKY_HOUSE_CARPET);
    public static final RegistryObject<Item> MOUNTAIN_GRASS_BLOCK =
            blockItem("mountain_grass_block", ModBlocks.MOUNTAIN_GRASS_BLOCK);
    public static final RegistryObject<Item> SKY_HOUSE_FRAME =
            blockItem("sky_house_frame", ModBlocks.SKY_HOUSE_FRAME);
    public static final RegistryObject<Item> SKY_HOUSE_LIGHT =
            blockItem("sky_house_light", ModBlocks.SKY_HOUSE_LIGHT);
    public static final RegistryObject<Item> SKY_HOUSE_BRICK =
            blockItem("sky_house_brick", ModBlocks.SKY_HOUSE_BRICK);
    public static final RegistryObject<Item> SKY_HOUSE_CARPET_GOLD =
            blockItem("sky_house_carpet_gold", ModBlocks.SKY_HOUSE_CARPET_GOLD);

    // v2.4.0 block items & Computer reward
    public static final RegistryObject<Item> PLAINS_GRASS_BLOCK = blockItem("plains_grass_block", ModBlocks.PLAINS_GRASS_BLOCK);
    public static final RegistryObject<Item> PLAINS_PATH_BLOCK = blockItem("plains_path_block", ModBlocks.PLAINS_PATH_BLOCK);
    public static final RegistryObject<Item> PLAINS_PORTAL_GRASS = blockItem("plains_portal_grass", ModBlocks.PLAINS_PORTAL_GRASS);
    public static final RegistryObject<Item> PYLON_STEEL = blockItem("pylon_steel", ModBlocks.PYLON_STEEL);
    public static final RegistryObject<Item> WIND_TURBINE_PORTAL = blockItem("wind_turbine_portal", ModBlocks.WIND_TURBINE_PORTAL);
    public static final RegistryObject<Item> TURBINE_PILLAR = blockItem("turbine_pillar", ModBlocks.TURBINE_PILLAR);
    public static final RegistryObject<Item> TURBINE_BLADE = blockItem("turbine_blade", ModBlocks.TURBINE_BLADE);
    public static final RegistryObject<Item> OIL_RIG_STEEL = blockItem("oil_rig_steel", ModBlocks.OIL_RIG_STEEL);
    public static final RegistryObject<Item> OIL_RIG_PORTAL = blockItem("oil_rig_portal", ModBlocks.OIL_RIG_PORTAL);
    public static final RegistryObject<Item> XP_GRASS_BLOCK = blockItem("xp_grass_block", ModBlocks.XP_GRASS_BLOCK);
    public static final RegistryObject<Item> XP_ICON_BLOCK = blockItem("xp_icon_block", ModBlocks.XP_ICON_BLOCK);
    public static final RegistryObject<Item> XP_ICON_FALLEN = blockItem("xp_icon_fallen", ModBlocks.XP_ICON_FALLEN);
    public static final RegistryObject<Item> CHROME_PORTAL = blockItem("chrome_portal", ModBlocks.CHROME_PORTAL);
    public static final RegistryObject<Item> BROWSER_TILE = blockItem("browser_tile", ModBlocks.BROWSER_TILE);
    public static final RegistryObject<Item> BROWSER_BAR_BLOCK = blockItem("browser_bar_block", ModBlocks.BROWSER_BAR_BLOCK);
    public static final RegistryObject<Item> SITE_YOUTUBE_BLOCK = blockItem("site_youtube_block", ModBlocks.SITE_YOUTUBE_BLOCK);
    public static final RegistryObject<Item> SITE_ROBLOX_BLOCK = blockItem("site_roblox_block", ModBlocks.SITE_ROBLOX_BLOCK);
    public static final RegistryObject<Item> SITE_STEAM_BLOCK = blockItem("site_steam_block", ModBlocks.SITE_STEAM_BLOCK);
    public static final RegistryObject<Item> SITE_REDDIT_BLOCK = blockItem("site_reddit_block", ModBlocks.SITE_REDDIT_BLOCK);
    public static final RegistryObject<Item> SITE_GLITCH_BLOCK = blockItem("site_glitch_block", ModBlocks.SITE_GLITCH_BLOCK);
    public static final RegistryObject<Item> DOWNLOAD_BUTTON_BLOCK = blockItem("download_button_block", ModBlocks.DOWNLOAD_BUTTON_BLOCK);
    public static final RegistryObject<Item> BROWSER_EXIT_PORTAL = blockItem("browser_exit_portal", ModBlocks.BROWSER_EXIT_PORTAL);
    public static final RegistryObject<Item> COMPUTER = ITEMS.register("computer",
            () -> new BlockItem(ModBlocks.COMPUTER.get(), new Item.Properties().stacksTo(16)));

    // v2.5.0 block items
    public static final RegistryObject<Item> SKY_CLOUD_PORTAL = blockItem("sky_cloud_portal", ModBlocks.SKY_CLOUD_PORTAL);
    public static final RegistryObject<Item> OLD_CITY_FUN_PORTAL = blockItem("old_city_fun_portal", ModBlocks.OLD_CITY_FUN_PORTAL);
    public static final RegistryObject<Item> VOID_FLOOR = blockItem("void_floor", ModBlocks.VOID_FLOOR);
    public static final RegistryObject<Item> VOID_CEILING_WHITE = blockItem("void_ceiling_white", ModBlocks.VOID_CEILING_WHITE);
    public static final RegistryObject<Item> VOID_CEILING_DARK = blockItem("void_ceiling_dark", ModBlocks.VOID_CEILING_DARK);
    public static final RegistryObject<Item> VOID_PILLAR = blockItem("void_pillar", ModBlocks.VOID_PILLAR);
    public static final RegistryObject<Item> VOID_CROSS_BLOCK = blockItem("void_cross_block", ModBlocks.VOID_CROSS_BLOCK);
    public static final RegistryObject<Item> FREEDOM_PORTAL = blockItem("freedom_portal", ModBlocks.FREEDOM_PORTAL);

    // v2.6.0 block items
    public static final RegistryObject<Item> PIPE_RED = blockItem("pipe_red", ModBlocks.PIPE_RED);
    public static final RegistryObject<Item> PIPE_GREEN = blockItem("pipe_green", ModBlocks.PIPE_GREEN);
    public static final RegistryObject<Item> PIPE_YELLOW = blockItem("pipe_yellow", ModBlocks.PIPE_YELLOW);
    public static final RegistryObject<Item> PIPE_WHITE = blockItem("pipe_white", ModBlocks.PIPE_WHITE);
    public static final RegistryObject<Item> PIPE_BLUE = blockItem("pipe_blue", ModBlocks.PIPE_BLUE);
    public static final RegistryObject<Item> MAZE_FALSE_CEILING = blockItem("maze_false_ceiling", ModBlocks.MAZE_FALSE_CEILING);
    public static final RegistryObject<Item> PIPES_PORTAL = blockItem("pipes_portal", ModBlocks.PIPES_PORTAL);
    public static final RegistryObject<Item> THE_RESTART_BUTTON = blockItem("the_restart_button", ModBlocks.THE_RESTART_BUTTON);

    // v2.7.0 block items
    public static final RegistryObject<Item> THE_VOID_EXIT_PORTAL = blockItem("the_void_exit_portal", ModBlocks.THE_VOID_EXIT_PORTAL);
    public static final RegistryObject<Item> BRICK_WORLD_EXIT_PORTAL = blockItem("brick_world_exit_portal", ModBlocks.BRICK_WORLD_EXIT_PORTAL);
    public static final RegistryObject<Item> BRICK_STUD_GRASS = blockItem("brick_stud_grass", ModBlocks.BRICK_STUD_GRASS);
    public static final RegistryObject<Item> BRICK_STUD_PATH = blockItem("brick_stud_path", ModBlocks.BRICK_STUD_PATH);
    public static final RegistryObject<Item> BRICK_HOUSE_WALL = blockItem("brick_house_wall", ModBlocks.BRICK_HOUSE_WALL);
    public static final RegistryObject<Item> BRICK_HOUSE_ROOF = blockItem("brick_house_roof", ModBlocks.BRICK_HOUSE_ROOF);
    public static final RegistryObject<Item> BRICK_STUD_YELLOW = blockItem("brick_stud_yellow", ModBlocks.BRICK_STUD_YELLOW);
    public static final RegistryObject<Item> BRICK_STUD_RED = blockItem("brick_stud_red", ModBlocks.BRICK_STUD_RED);
    public static final RegistryObject<Item> BRICK_STUD_BLUE = blockItem("brick_stud_blue", ModBlocks.BRICK_STUD_BLUE);
    public static final RegistryObject<Item> BRICK_STUD_WHITE = blockItem("brick_stud_white", ModBlocks.BRICK_STUD_WHITE);
    public static final RegistryObject<Item> BRICK_STUD_BLACK = blockItem("brick_stud_black", ModBlocks.BRICK_STUD_BLACK);

    // v2.8.0 Coral Reef block items
    public static final RegistryObject<Item> CORAL_LIMESTONE = blockItem("coral_limestone", ModBlocks.CORAL_LIMESTONE);
    public static final RegistryObject<Item> GLOW_CORAL_BLOCK = blockItem("glow_coral_block", ModBlocks.GLOW_CORAL_BLOCK);
    public static final RegistryObject<Item> CRIMSON_CORAL_BLOCK = blockItem("crimson_coral_block", ModBlocks.CRIMSON_CORAL_BLOCK);
    public static final RegistryObject<Item> ABYSS_CORAL_BLOCK = blockItem("abyss_coral_block", ModBlocks.ABYSS_CORAL_BLOCK);
    public static final RegistryObject<Item> CORAL_TUBE_PLANT = blockItem("coral_tube_plant", ModBlocks.CORAL_TUBE_PLANT);
    public static final RegistryObject<Item> REEF_ANEMONE = blockItem("reef_anemone", ModBlocks.REEF_ANEMONE);
    public static final RegistryObject<Item> ABYSSAL_KELP_PLANT = blockItem("abyssal_kelp_plant", ModBlocks.ABYSSAL_KELP_PLANT);
    public static final RegistryObject<Item> CORAL_REEF_PORTAL = blockItem("coral_reef_portal", ModBlocks.CORAL_REEF_PORTAL);

    // v2.9.0 block items
    public static final RegistryObject<Item> INFINITE_CAVES_PORTAL = blockItem("infinite_caves_portal", ModBlocks.INFINITE_CAVES_PORTAL);
    public static final RegistryObject<Item> CAVES_OLD_CITY_PORTAL = blockItem("caves_old_city_portal", ModBlocks.CAVES_OLD_CITY_PORTAL);
    public static final RegistryObject<Item> PLAYGROUND_PORTAL = blockItem("playground_portal", ModBlocks.PLAYGROUND_PORTAL);
    public static final RegistryObject<Item> PLAYGROUND_EXIT_PORTAL = blockItem("playground_exit_portal", ModBlocks.PLAYGROUND_EXIT_PORTAL);

    public static final RegistryObject<Item> ITS_NOT_GRASS = blockItem("its_not_grass", ModBlocks.ITS_NOT_GRASS);
    public static final RegistryObject<Item> ITS_NOT_DIRT = blockItem("its_not_dirt", ModBlocks.ITS_NOT_DIRT);
    public static final RegistryObject<Item> ITS_NOT_STONE = blockItem("its_not_stone", ModBlocks.ITS_NOT_STONE);
    public static final RegistryObject<Item> ITS_NOT_COBBLESTONE = blockItem("its_not_cobblestone", ModBlocks.ITS_NOT_COBBLESTONE);
    public static final RegistryObject<Item> ITS_NOT_SANDSTONE = blockItem("its_not_sandstone", ModBlocks.ITS_NOT_SANDSTONE);
    public static final RegistryObject<Item> ITS_NOT_PLANKS = blockItem("its_not_planks", ModBlocks.ITS_NOT_PLANKS);
    public static final RegistryObject<Item> ITS_NOT_LEAVES = blockItem("its_not_leaves", ModBlocks.ITS_NOT_LEAVES);
    public static final RegistryObject<Item> ITS_NOT_WOOL = blockItem("its_not_wool", ModBlocks.ITS_NOT_WOOL);
    public static final RegistryObject<Item> ITS_NOT_LIME_CONCRETE = blockItem("its_not_lime_concrete", ModBlocks.ITS_NOT_LIME_CONCRETE);
    public static final RegistryObject<Item> ITS_NOT_GLOWSTONE = blockItem("its_not_glowstone", ModBlocks.ITS_NOT_GLOWSTONE);
    public static final RegistryObject<Item> ITS_NOT_GLASS = blockItem("its_not_glass", ModBlocks.ITS_NOT_GLASS);
    public static final RegistryObject<Item> VOIDCRAFT_RED_BED = blockItem("voidcraft_red_bed", ModBlocks.VOIDCRAFT_RED_BED);

    public static final RegistryObject<Item> PLAYGROUND_TILE_RED = blockItem("playground_tile_red", ModBlocks.PLAYGROUND_TILE_RED);
    public static final RegistryObject<Item> PLAYGROUND_TILE_BLUE = blockItem("playground_tile_blue", ModBlocks.PLAYGROUND_TILE_BLUE);
    public static final RegistryObject<Item> PLAYGROUND_TILE_YELLOW = blockItem("playground_tile_yellow", ModBlocks.PLAYGROUND_TILE_YELLOW);
    public static final RegistryObject<Item> PLAYGROUND_TILE_GREEN = blockItem("playground_tile_green", ModBlocks.PLAYGROUND_TILE_GREEN);
    public static final RegistryObject<Item> PLAYGROUND_TURF = blockItem("playground_turf", ModBlocks.PLAYGROUND_TURF);
    public static final RegistryObject<Item> PLAYGROUND_WATER_TILE = blockItem("playground_water_tile", ModBlocks.PLAYGROUND_WATER_TILE);
    public static final RegistryObject<Item> PLAYGROUND_CLOUD_CEILING = blockItem("playground_cloud_ceiling", ModBlocks.PLAYGROUND_CLOUD_CEILING);
    public static final RegistryObject<Item> PLAYGROUND_CEILING_LIGHT = blockItem("playground_ceiling_light", ModBlocks.PLAYGROUND_CEILING_LIGHT);
    public static final RegistryObject<Item> PLAYGROUND_POOL_TILE = blockItem("playground_pool_tile", ModBlocks.PLAYGROUND_POOL_TILE);
    public static final RegistryObject<Item> PLAYGROUND_WALL_MURAL = blockItem("playground_wall_mural", ModBlocks.PLAYGROUND_WALL_MURAL);
    public static final RegistryObject<Item> PLAYGROUND_PLASTIC_RED = blockItem("playground_plastic_red", ModBlocks.PLAYGROUND_PLASTIC_RED);
    public static final RegistryObject<Item> PLAYGROUND_PLASTIC_BLUE = blockItem("playground_plastic_blue", ModBlocks.PLAYGROUND_PLASTIC_BLUE);
    public static final RegistryObject<Item> PLAYGROUND_PLASTIC_YELLOW = blockItem("playground_plastic_yellow", ModBlocks.PLAYGROUND_PLASTIC_YELLOW);

    // v2.10.0 block items (The House & The Office?)
    public static final RegistryObject<Item> HOUSE_PORTAL = blockItem("house_portal", ModBlocks.HOUSE_PORTAL);
    public static final RegistryObject<Item> HOUSE_LAMP = blockItem("house_lamp", ModBlocks.HOUSE_LAMP);
    public static final RegistryObject<Item> HOUSE_GATE = blockItem("house_gate", ModBlocks.HOUSE_GATE);
    public static final RegistryObject<Item> HOUSE_SEALED_WALL = blockItem("house_sealed_wall", ModBlocks.HOUSE_SEALED_WALL);
    public static final RegistryObject<Item> HOUSE_PUZZLE_BLOCK = blockItem("house_puzzle_block", ModBlocks.HOUSE_PUZZLE_BLOCK);
    public static final RegistryObject<Item> OFFICE_FLOOR_TILE = blockItem("office_floor_tile", ModBlocks.OFFICE_FLOOR_TILE);
    public static final RegistryObject<Item> OFFICE_GLASS_WALL = blockItem("office_glass_wall", ModBlocks.OFFICE_GLASS_WALL);
    public static final RegistryObject<Item> OFFICE_PARTITION = blockItem("office_partition", ModBlocks.OFFICE_PARTITION);
    public static final RegistryObject<Item> OFFICE_PORTAL = blockItem("office_portal", ModBlocks.OFFICE_PORTAL);

    public static final RegistryObject<Item> HOUSE_WALLPAPER = blockItem("house_wallpaper", ModBlocks.HOUSE_WALLPAPER);
    public static final RegistryObject<Item> HOUSE_CARPET_TILE = blockItem("house_carpet_tile", ModBlocks.HOUSE_CARPET_TILE);
    public static final RegistryObject<Item> HOUSE_POND_TILE = blockItem("house_pond_tile", ModBlocks.HOUSE_POND_TILE);
    public static final RegistryObject<Item> HOUSE_DOORFRAME = blockItem("house_doorframe", ModBlocks.HOUSE_DOORFRAME);
    public static final RegistryObject<Item> OFFICE_CEILING_TILE = blockItem("office_ceiling_tile", ModBlocks.OFFICE_CEILING_TILE);
    public static final RegistryObject<Item> OFFICE_DESK = blockItem("office_desk", ModBlocks.OFFICE_DESK);
    public static final RegistryObject<Item> OFFICE_MONITOR = blockItem("office_monitor", ModBlocks.OFFICE_MONITOR);

    public static final RegistryObject<Item> THE_BUILDER_PRO2_SPAWN_EGG = ITEMS.register("the_builder_pro2_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.THE_BUILDER_PRO2, 0x1A1A1E, 0xE63946, new Item.Properties()));

    public static final RegistryObject<Item> WORKER_SPAWN_EGG = ITEMS.register("worker_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.WORKER, 0x0C0C10, 0xD8DCE2, new Item.Properties()));

    public static final RegistryObject<Item> THE_EYES_SPAWN_EGG = ITEMS.register("the_eyes_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.THE_EYES, 0x1A0E14, 0xE8C6D2, new Item.Properties()));

    public static final RegistryObject<Item> SKY_EYE_SPAWN_EGG = ITEMS.register("sky_eye_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.SKY_EYE, 0xBFD9F2, 0x2A2530, new Item.Properties()));

    /** v2.15.0: the star is an entity, so it gets a spawn egg like any other. */
    public static final RegistryObject<Item> STAR_SPAWN_EGG = ITEMS.register("star_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.STAR, 0xFFFDF0, 0xFFD84A, new Item.Properties()));

    public static final RegistryObject<CreativeModeTab> UNDER_WORLD_TAB = CREATIVE_TABS.register("under_world",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.under_world"))
                    .icon(() -> new ItemStack(EYES_OF_FUN_SPAWN_EGG.get()))
                    .displayItems((params, output) -> {
                        output.accept(FRIEND_SPAWN_EGG.get());
                        output.accept(HANDS_SPAWN_EGG.get());
                        output.accept(TREE_MIMIC_SPAWN_EGG.get());
                        output.accept(THE_SKY_SPAWN_EGG.get());
                        output.accept(EYES_OF_FUN_SPAWN_EGG.get());
                        output.accept(SMILE_SPAWN_EGG.get());
                        output.accept(THE_TRUTH_SPAWN_EGG.get());
                        output.accept(CLOCK_SPAWN_EGG.get());
                        output.accept(THE_MIMIC_SPAWN_EGG.get());
                        output.accept(DEMON_FISH_SPAWN_EGG.get());
                        output.accept(THE_BALL_SPAWN_EGG.get());
                        output.accept(LIVING_PYLON_SPAWN_EGG.get());
                        output.accept(WIND_TURBINE_STALKER_SPAWN_EGG.get());
                        output.accept(THE_DOT_COM_SPAWN_EGG.get());
                        output.accept(HUMANS_SPAWN_EGG.get());
                        output.accept(WOOL_SANDWORM_SPAWN_EGG.get());
                        output.accept(PIPE_MASTER_200_SPAWN_EGG.get());
                        output.accept(THE_OLDER_MODELS_SPAWN_EGG.get());
                        output.accept(THE_CUBE_SPAWN_EGG.get());
                        output.accept(LOVER_GAMES_SPAWN_EGG.get());
                        output.accept(THE_INFECTED_SPAWN_EGG.get());
                        output.accept(CAVE_GIANT_SPIDER_SPAWN_EGG.get());
                        output.accept(VOID_PLAYER_SPAWN_EGG.get());
                        output.accept(THE_JOY_SPAWN_EGG.get());
                        output.accept(THE_BUILDER_PRO2_SPAWN_EGG.get());
                        output.accept(WORKER_SPAWN_EGG.get());
                        output.accept(THE_EYES_SPAWN_EGG.get());
                        output.accept(SKY_EYE_SPAWN_EGG.get());
                        output.accept(STAR_SPAWN_EGG.get());
                        output.accept(DISTORTED_SPIDER_EYE.get());
                        output.accept(EYE.get());
                        output.accept(DISTORTED_ENDER_PEARL.get());
                        // v2.14.0 blocks, right next to the items that belong to them
                        output.accept(SKY_SPRING.get());
                        output.accept(HOUSE_IN_PLAINS_PORTAL.get());
                        output.accept(SKY_HOUSE_PORTAL.get());
                        output.accept(ENDLESS_MOUNTAINS_PORTAL.get());
                        output.accept(MOUNTAIN_SKY_GATE.get());
                        output.accept(SKY_HOUSE_WALL.get());
                        output.accept(SKY_HOUSE_CARPET.get());
                        output.accept(MOUNTAIN_GRASS_BLOCK.get());
                        output.accept(FIELD_GRASS.get());
                        output.accept(FIELD_FURROW.get());
                        output.accept(FIELD_DIRT.get());
                        output.accept(FIELD_TRACK.get());
                        output.accept(SKY_HOUSE_CEILING.get());
                        output.accept(SKY_HOUSE_WINDOW.get());
                        output.accept(SKY_HOUSE_FRAME.get());
                        output.accept(SKY_HOUSE_LIGHT.get());
                        output.accept(SKY_HOUSE_BRICK.get());
                        output.accept(SKY_HOUSE_CARPET_GOLD.get());
                        output.accept(TELEPORTER_STEP.get());
                        output.accept(TELEPORTER_STEP_SIDE.get());
                        output.accept(TELEPORTER_CHECKER_WHITE.get());
                        output.accept(TELEPORTER_CHECKER_BLACK.get());
                        output.accept(PLASTIC_BALLS_BUCKET.get());

                        output.accept(INFINITE_CAVES_PORTAL.get());
                        output.accept(CAVES_OLD_CITY_PORTAL.get());
                        output.accept(PLAYGROUND_PORTAL.get());
                        output.accept(PLAYGROUND_EXIT_PORTAL.get());

                        output.accept(ITS_NOT_GRASS.get());
                        output.accept(ITS_NOT_DIRT.get());
                        output.accept(ITS_NOT_STONE.get());
                        output.accept(ITS_NOT_COBBLESTONE.get());
                        output.accept(ITS_NOT_SANDSTONE.get());
                        output.accept(ITS_NOT_PLANKS.get());
                        output.accept(ITS_NOT_LEAVES.get());
                        output.accept(ITS_NOT_WOOL.get());
                        output.accept(ITS_NOT_LIME_CONCRETE.get());
                        output.accept(ITS_NOT_GLOWSTONE.get());
                        output.accept(ITS_NOT_GLASS.get());
                        output.accept(VOIDCRAFT_RED_BED.get());

                        output.accept(PLAYGROUND_TILE_RED.get());
                        output.accept(PLAYGROUND_TILE_BLUE.get());
                        output.accept(PLAYGROUND_TILE_YELLOW.get());
                        output.accept(PLAYGROUND_TILE_GREEN.get());
                        output.accept(PLAYGROUND_TURF.get());
                        output.accept(PLAYGROUND_WATER_TILE.get());
                        output.accept(PLAYGROUND_CLOUD_CEILING.get());
                        output.accept(PLAYGROUND_CEILING_LIGHT.get());
                        output.accept(PLAYGROUND_POOL_TILE.get());
                        output.accept(PLAYGROUND_WALL_MURAL.get());
                        output.accept(PLAYGROUND_PLASTIC_RED.get());
                        output.accept(PLAYGROUND_PLASTIC_BLUE.get());
                        output.accept(PLAYGROUND_PLASTIC_YELLOW.get());

                        output.accept(HOUSE_PORTAL.get());
                        output.accept(HOUSE_LAMP.get());
                        output.accept(HOUSE_GATE.get());
                        output.accept(HOUSE_SEALED_WALL.get());
                        output.accept(HOUSE_PUZZLE_BLOCK.get());
                        output.accept(OFFICE_PORTAL.get());
                        output.accept(OFFICE_FLOOR_TILE.get());
                        output.accept(OFFICE_GLASS_WALL.get());
                        output.accept(OFFICE_PARTITION.get());
                        output.accept(HOUSE_WALLPAPER.get());
                        output.accept(HOUSE_CARPET_TILE.get());
                        output.accept(HOUSE_POND_TILE.get());
                        output.accept(HOUSE_DOORFRAME.get());
                        output.accept(OFFICE_CEILING_TILE.get());
                        output.accept(OFFICE_DESK.get());
                        output.accept(OFFICE_MONITOR.get());

                        output.accept(CORAL_LIMESTONE.get());
                        output.accept(GLOW_CORAL_BLOCK.get());
                        output.accept(CRIMSON_CORAL_BLOCK.get());
                        output.accept(ABYSS_CORAL_BLOCK.get());
                        output.accept(CORAL_TUBE_PLANT.get());
                        output.accept(REEF_ANEMONE.get());
                        output.accept(ABYSSAL_KELP_PLANT.get());
                        output.accept(CORAL_REEF_PORTAL.get());

                        output.accept(THE_VOID_EXIT_PORTAL.get());
                        output.accept(BRICK_WORLD_EXIT_PORTAL.get());
                        output.accept(BRICK_STUD_GRASS.get());
                        output.accept(BRICK_STUD_PATH.get());
                        output.accept(BRICK_HOUSE_WALL.get());
                        output.accept(BRICK_HOUSE_ROOF.get());
                        output.accept(BRICK_STUD_YELLOW.get());
                        output.accept(BRICK_STUD_RED.get());
                        output.accept(BRICK_STUD_BLUE.get());
                        output.accept(BRICK_STUD_WHITE.get());
                        output.accept(BRICK_STUD_BLACK.get());

                        output.accept(PIPE_RED.get());
                        output.accept(PIPE_GREEN.get());
                        output.accept(PIPE_YELLOW.get());
                        output.accept(PIPE_WHITE.get());
                        output.accept(PIPE_BLUE.get());
                        output.accept(MAZE_FALSE_CEILING.get());
                        output.accept(PIPES_PORTAL.get());
                        output.accept(THE_RESTART_BUTTON.get());

                        output.accept(SKY_CLOUD_PORTAL.get());
                        output.accept(OLD_CITY_FUN_PORTAL.get());
                        output.accept(VOID_FLOOR.get());
                        output.accept(VOID_CEILING_WHITE.get());
                        output.accept(VOID_CEILING_DARK.get());
                        output.accept(VOID_PILLAR.get());
                        output.accept(VOID_CROSS_BLOCK.get());
                        output.accept(FREEDOM_PORTAL.get());

                        output.accept(COMPUTER.get());
                        output.accept(PLAINS_GRASS_BLOCK.get());
                        output.accept(PLAINS_PATH_BLOCK.get());
                        output.accept(PLAINS_PORTAL_GRASS.get());
                        output.accept(PYLON_STEEL.get());
                        output.accept(WIND_TURBINE_PORTAL.get());
                        output.accept(TURBINE_PILLAR.get());
                        output.accept(TURBINE_BLADE.get());
                        output.accept(OIL_RIG_STEEL.get());
                        output.accept(OIL_RIG_PORTAL.get());
                        output.accept(XP_GRASS_BLOCK.get());
                        output.accept(XP_ICON_BLOCK.get());
                        output.accept(XP_ICON_FALLEN.get());
                        output.accept(CHROME_PORTAL.get());
                        output.accept(BROWSER_TILE.get());
                        output.accept(BROWSER_BAR_BLOCK.get());
                        output.accept(SITE_YOUTUBE_BLOCK.get());
                        output.accept(SITE_ROBLOX_BLOCK.get());
                        output.accept(SITE_STEAM_BLOCK.get());
                        output.accept(SITE_REDDIT_BLOCK.get());
                        output.accept(SITE_GLITCH_BLOCK.get());
                        output.accept(DOWNLOAD_BUTTON_BLOCK.get());
                        output.accept(BROWSER_EXIT_PORTAL.get());

                        output.accept(FUN_GRASS_BLOCK.get());
                        output.accept(FUN_DIRT.get());
                        output.accept(FUN_GRASS_TUFT.get());
                        output.accept(FUN_YELLOW_FLOWER.get());
                        output.accept(FUN_BLUE_FLOWER.get());
                        output.accept(FUN_FLAT_RED_FLOWER.get());
                        output.accept(FUN_FLAT_BLUE_FLOWER.get());
                        output.accept(FUN_FLAT_WHITE_FLOWER.get());
                        output.accept(FUN_MUSHROOM_BLUE.get());
                        output.accept(FUN_MUSHROOM_RED.get());

                        output.accept(MAZE_BRICK.get());
                        output.accept(MAZE_FLOOR.get());
                        output.accept(MAZE_CEILING.get());
                        output.accept(MAZE_PORTAL.get());
                        output.accept(MAZE_TELEPORTER.get());

                        output.accept(ERROR_GROUND.get());
                        output.accept(ERROR_SOIL.get());
                        output.accept(GLITCH_BLOCK.get());
                        output.accept(CLOCK_FACE_BLOCK.get());
                        output.accept(CLOCK_RIM_BLOCK.get());
                        output.accept(TIME_PORTAL.get());
                    })
                    .build());

    private ModItems() {}

    private static RegistryObject<Item> blockItem(String name, RegistryObject<Block> block) {
        return ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    public static void addCreativeTabItems(final BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(CreativeModeTabs.SPAWN_EGGS)) {
            event.accept(FRIEND_SPAWN_EGG.get());
            event.accept(HANDS_SPAWN_EGG.get());
            event.accept(TREE_MIMIC_SPAWN_EGG.get());
            event.accept(THE_SKY_SPAWN_EGG.get());
            event.accept(EYES_OF_FUN_SPAWN_EGG.get());
            event.accept(SMILE_SPAWN_EGG.get());
            event.accept(THE_TRUTH_SPAWN_EGG.get());
            event.accept(CLOCK_SPAWN_EGG.get());
            event.accept(THE_MIMIC_SPAWN_EGG.get());
            event.accept(DEMON_FISH_SPAWN_EGG.get());
            event.accept(THE_BALL_SPAWN_EGG.get());
            event.accept(LIVING_PYLON_SPAWN_EGG.get());
            event.accept(WIND_TURBINE_STALKER_SPAWN_EGG.get());
            event.accept(THE_DOT_COM_SPAWN_EGG.get());
            event.accept(HUMANS_SPAWN_EGG.get());
            event.accept(WOOL_SANDWORM_SPAWN_EGG.get());
            event.accept(PIPE_MASTER_200_SPAWN_EGG.get());
            event.accept(THE_OLDER_MODELS_SPAWN_EGG.get());
            event.accept(THE_CUBE_SPAWN_EGG.get());
            event.accept(LOVER_GAMES_SPAWN_EGG.get());
            event.accept(THE_INFECTED_SPAWN_EGG.get());
            event.accept(CAVE_GIANT_SPIDER_SPAWN_EGG.get());
            event.accept(VOID_PLAYER_SPAWN_EGG.get());
            event.accept(THE_JOY_SPAWN_EGG.get());
            event.accept(THE_BUILDER_PRO2_SPAWN_EGG.get());
            event.accept(WORKER_SPAWN_EGG.get());
            event.accept(THE_EYES_SPAWN_EGG.get());
            event.accept(SKY_EYE_SPAWN_EGG.get());
            event.accept(STAR_SPAWN_EGG.get());
        }
    }
}
