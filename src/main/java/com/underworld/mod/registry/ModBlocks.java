package com.underworld.mod.registry;

import com.underworld.mod.UnderWorldMod;
import com.underworld.mod.block.FunFlowerBlock;
import com.underworld.mod.block.FunPlantBlock;
import com.underworld.mod.block.MazePortalBlock;
import com.underworld.mod.block.MazeTeleporterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, UnderWorldMod.MOD_ID);

    public static final RegistryObject<Block> FUN_GRASS_BLOCK = BLOCKS.register("fun_grass_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GREEN)
                    .strength(0.6F)
                    .sound(SoundType.GRASS)));

    public static final RegistryObject<Block> FUN_DIRT = BLOCKS.register("fun_dirt",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DIRT)
                    .strength(0.5F)
                    .sound(SoundType.GRAVEL)));

    public static final RegistryObject<Block> FUN_GRASS_TUFT = BLOCKS.register("fun_grass_tuft",
            () -> new FunPlantBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .noCollission()
                    .instabreak()
                    .sound(SoundType.GRASS)
                    .offsetType(BlockBehaviour.OffsetType.XZ)));

    public static final RegistryObject<Block> FUN_MUSHROOM_BLUE = BLOCKS.register("fun_mushroom_blue",
            () -> new FunPlantBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .noCollission()
                    .instabreak()
                    .sound(SoundType.FUNGUS)));

    public static final RegistryObject<Block> FUN_MUSHROOM_RED = BLOCKS.register("fun_mushroom_red",
            () -> new FunPlantBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .noCollission()
                    .instabreak()
                    .sound(SoundType.FUNGUS)));

    public static final RegistryObject<Block> FUN_YELLOW_FLOWER = BLOCKS.register("fun_yellow_flower",
            () -> new FunFlowerBlock(FunFlowerBlock.FlowerVariant.YELLOW_DAISY, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_YELLOW)
                    .noCollission()
                    .instabreak()
                    .noOcclusion()
                    .sound(SoundType.GRASS)));

    public static final RegistryObject<Block> FUN_BLUE_FLOWER = BLOCKS.register("fun_blue_flower",
            () -> new FunFlowerBlock(FunFlowerBlock.FlowerVariant.BLUE_DAISY, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .noCollission()
                    .instabreak()
                    .noOcclusion()
                    .sound(SoundType.GRASS)));

    public static final RegistryObject<Block> FUN_FLAT_RED_FLOWER = BLOCKS.register("fun_flat_red_flower",
            () -> new FunFlowerBlock(FunFlowerBlock.FlowerVariant.FLAT_RED, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .noCollission()
                    .instabreak()
                    .noOcclusion()
                    .sound(SoundType.GRASS)));

    public static final RegistryObject<Block> FUN_FLAT_BLUE_FLOWER = BLOCKS.register("fun_flat_blue_flower",
            () -> new FunFlowerBlock(FunFlowerBlock.FlowerVariant.FLAT_BLUE, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .noCollission()
                    .instabreak()
                    .noOcclusion()
                    .sound(SoundType.GRASS)));

    public static final RegistryObject<Block> FUN_FLAT_WHITE_FLOWER = BLOCKS.register("fun_flat_white_flower",
            () -> new FunFlowerBlock(FunFlowerBlock.FlowerVariant.FLAT_WHITE, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SNOW)
                    .noCollission()
                    .instabreak()
                    .noOcclusion()
                    .sound(SoundType.GRASS)));

    public static final RegistryObject<Block> MAZE_BRICK = BLOCKS.register("maze_brick",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> MAZE_FLOOR = BLOCKS.register("maze_floor",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .sound(SoundType.WOOD)));

    public static final RegistryObject<Block> MAZE_CEILING = BLOCKS.register("maze_ceiling",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> MAZE_PORTAL = BLOCKS.register("maze_portal",
            () -> new MazePortalBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .noCollission()
                    .noOcclusion()
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .lightLevel(s -> 9)
                    .sound(SoundType.GLASS)));

    public static final RegistryObject<Block> MAZE_TELEPORTER = BLOCKS.register("maze_teleporter",
            () -> new MazeTeleporterBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .lightLevel(s -> 12)
                    .sound(SoundType.AMETHYST)));

    // v2.2.0 blocks: The Error, The Time, and Glitch Block
    public static final RegistryObject<Block> ERROR_GROUND = BLOCKS.register("error_ground",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_MAGENTA)
                    .strength(0.8F)
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> ERROR_SOIL = BLOCKS.register("error_soil",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(0.7F)
                    .sound(SoundType.GRAVEL)));

    public static final RegistryObject<Block> GLITCH_BLOCK = BLOCKS.register("glitch_block",
            () -> new com.underworld.mod.block.GlitchBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_MAGENTA)
                    .strength(1.5F, 6.0F)
                    .noOcclusion()
                    .lightLevel(s -> 6)
                    .sound(SoundType.AMETHYST)));

    public static final RegistryObject<Block> CLOCK_FACE_BLOCK = BLOCKS.register("clock_face_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(1.6F, 6.0F)
                    .sound(SoundType.WOOD)));

    public static final RegistryObject<Block> CLOCK_RIM_BLOCK = BLOCKS.register("clock_rim_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_BLACK)
                    .strength(2.4F, 8.0F)
                    .sound(SoundType.METAL)));

    public static final RegistryObject<Block> TIME_PORTAL = BLOCKS.register("time_portal",
            () -> new com.underworld.mod.block.TimePortalBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .noCollission()
                    .noOcclusion()
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .lightLevel(s -> 13)
                    .sound(SoundType.GLASS)));

    // v2.4.0 blocks: The Plains, The Wind Ocean, The XP, The Browser & Computer
    public static final RegistryObject<Block> PLAINS_GRASS_BLOCK = BLOCKS.register("plains_grass_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GRASS)
                    .strength(0.6F)
                    .sound(SoundType.GRASS)));

    public static final RegistryObject<Block> PLAINS_PATH_BLOCK = BLOCKS.register("plains_path_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(0.8F)
                    .sound(SoundType.GRAVEL)));

    public static final RegistryObject<Block> PLAINS_PORTAL_GRASS = BLOCKS.register("plains_portal_grass",
            () -> new com.underworld.mod.block.PlainsPortalBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GREEN)
                    .strength(1.0F)
                    .lightLevel(s -> 7)
                    .sound(SoundType.GRASS)));

    public static final RegistryObject<Block> PYLON_STEEL = BLOCKS.register("pylon_steel",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BROWN)
                    .strength(3.0F, 8.0F)
                    .sound(SoundType.METAL)));

    public static final RegistryObject<Block> WIND_TURBINE_PORTAL = BLOCKS.register("wind_turbine_portal",
            () -> new com.underworld.mod.block.WindTurbinePortalBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .noCollission()
                    .noOcclusion()
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .lightLevel(s -> 12)
                    .sound(SoundType.GLASS)));

    public static final RegistryObject<Block> TURBINE_PILLAR = BLOCKS.register("turbine_pillar",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SNOW)
                    .strength(2.5F, 8.0F)
                    .sound(SoundType.METAL)));

    public static final RegistryObject<Block> TURBINE_BLADE = BLOCKS.register("turbine_blade",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SNOW)
                    .strength(1.8F, 6.0F)
                    .sound(SoundType.METAL)));

    public static final RegistryObject<Block> OIL_RIG_STEEL = BLOCKS.register("oil_rig_steel",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.5F, 10.0F)
                    .sound(SoundType.METAL)));

    public static final RegistryObject<Block> OIL_RIG_PORTAL = BLOCKS.register("oil_rig_portal",
            () -> new com.underworld.mod.block.OilRigPortalBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .noCollission()
                    .noOcclusion()
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .lightLevel(s -> 14)
                    .sound(SoundType.GLASS)));

    public static final RegistryObject<Block> XP_GRASS_BLOCK = BLOCKS.register("xp_grass_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GREEN)
                    .strength(0.6F)
                    .sound(SoundType.GRASS)));

    public static final RegistryObject<Block> XP_ICON_BLOCK = BLOCKS.register("xp_icon_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .strength(0.8F)
                    .lightLevel(s -> 5)
                    .sound(SoundType.GLASS)));

    public static final RegistryObject<Block> XP_ICON_FALLEN = BLOCKS.register("xp_icon_fallen",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(1.0F)
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> CHROME_PORTAL = BLOCKS.register("chrome_portal",
            () -> new com.underworld.mod.block.ChromePortalBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_YELLOW)
                    .noCollission()
                    .noOcclusion()
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .lightLevel(s -> 14)
                    .sound(SoundType.GLASS)));

    public static final RegistryObject<Block> BROWSER_TILE = BLOCKS.register("browser_tile",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.QUARTZ)
                    .strength(1.2F)
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> BROWSER_BAR_BLOCK = BLOCKS.register("browser_bar_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .strength(1.6F)
                    .sound(SoundType.METAL)));

    public static final RegistryObject<Block> SITE_YOUTUBE_BLOCK = BLOCKS.register("site_youtube_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(1.2F)
                    .lightLevel(s -> 4)
                    .sound(SoundType.GLASS)));

    public static final RegistryObject<Block> SITE_ROBLOX_BLOCK = BLOCKS.register("site_roblox_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .strength(1.2F)
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> SITE_STEAM_BLOCK = BLOCKS.register("site_steam_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .strength(1.4F)
                    .sound(SoundType.METAL)));

    public static final RegistryObject<Block> SITE_REDDIT_BLOCK = BLOCKS.register("site_reddit_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(1.2F)
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> SITE_GLITCH_BLOCK = BLOCKS.register("site_glitch_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(1.8F)
                    .lightLevel(s -> 4)
                    .sound(SoundType.AMETHYST)));

    public static final RegistryObject<Block> DOWNLOAD_BUTTON_BLOCK = BLOCKS.register("download_button_block",
            () -> new com.underworld.mod.block.DownloadButtonBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GREEN)
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .lightLevel(s -> 15)
                    .sound(SoundType.AMETHYST)));

    public static final RegistryObject<Block> BROWSER_EXIT_PORTAL = BLOCKS.register("browser_exit_portal",
            () -> new com.underworld.mod.block.BrowserExitPortalBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .noCollission()
                    .noOcclusion()
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .lightLevel(s -> 15)
                    .sound(SoundType.GLASS)));

    public static final RegistryObject<Block> COMPUTER = BLOCKS.register("computer",
            () -> new com.underworld.mod.block.ComputerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(1.8F, 6.0F)
                    .lightLevel(s -> 6)
                    .sound(SoundType.METAL)));

    // v2.5.0 blocks: Sky City, Old City, Under Void, The Freedom
    public static final RegistryObject<Block> SKY_CLOUD_PORTAL = BLOCKS.register("sky_cloud_portal",
            () -> new com.underworld.mod.block.SkyCloudPortalBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SNOW)
                    .noCollission()
                    .noOcclusion()
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .lightLevel(s -> 11)
                    .sound(SoundType.WOOL)));

    public static final RegistryObject<Block> OLD_CITY_FUN_PORTAL = BLOCKS.register("old_city_fun_portal",
            () -> new com.underworld.mod.block.OldCityFunPortalBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_MAGENTA)
                    .noCollission()
                    .noOcclusion()
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .lightLevel(s -> 12)
                    .sound(SoundType.WOOL)));

    public static final RegistryObject<Block> VOID_FLOOR = BLOCKS.register("void_floor",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> VOID_CEILING_WHITE = BLOCKS.register("void_ceiling_white",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SNOW)
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .lightLevel(s -> 6)
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> VOID_CEILING_DARK = BLOCKS.register("void_ceiling_dark",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> VOID_PILLAR = BLOCKS.register("void_pillar",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> VOID_CROSS_BLOCK = BLOCKS.register("void_cross_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SNOW)
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .lightLevel(s -> 14)
                    .sound(SoundType.AMETHYST)));

    public static final RegistryObject<Block> FREEDOM_PORTAL = BLOCKS.register("freedom_portal",
            () -> new com.underworld.mod.block.FreedomPortalBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .noCollission()
                    .noOcclusion()
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .lightLevel(s -> 12)
                    .sound(SoundType.GLASS)));

    // v2.6.0 blocks: The Pipes Dreams, Maze False Ceiling, BETA AI Restart Button
    public static final RegistryObject<Block> PIPE_RED = BLOCKS.register("pipe_red",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(2.5F, 8.0F)
                    .lightLevel(s -> 4)
                    .sound(SoundType.METAL)));

    public static final RegistryObject<Block> PIPE_GREEN = BLOCKS.register("pipe_green",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GREEN)
                    .strength(2.5F, 8.0F)
                    .lightLevel(s -> 4)
                    .sound(SoundType.METAL)));

    public static final RegistryObject<Block> PIPE_YELLOW = BLOCKS.register("pipe_yellow",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_YELLOW)
                    .strength(2.5F, 8.0F)
                    .lightLevel(s -> 4)
                    .sound(SoundType.METAL)));

    public static final RegistryObject<Block> PIPE_WHITE = BLOCKS.register("pipe_white",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SNOW)
                    .strength(2.5F, 8.0F)
                    .lightLevel(s -> 5)
                    .sound(SoundType.METAL)));

    public static final RegistryObject<Block> PIPE_BLUE = BLOCKS.register("pipe_blue",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .strength(2.5F, 8.0F)
                    .lightLevel(s -> 4)
                    .sound(SoundType.METAL)));

    public static final RegistryObject<Block> MAZE_FALSE_CEILING = BLOCKS.register("maze_false_ceiling",
            () -> new com.underworld.mod.block.MazeFalseCeilingBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .noCollission()
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> PIPES_PORTAL = BLOCKS.register("pipes_portal",
            () -> new com.underworld.mod.block.PipesPortalBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_MAGENTA)
                    .noCollission()
                    .noOcclusion()
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .lightLevel(s -> 13)
                    .sound(SoundType.GLASS)));

    public static final RegistryObject<Block> THE_RESTART_BUTTON = BLOCKS.register("the_restart_button",
            () -> new com.underworld.mod.block.RestartButtonBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GREEN)
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .lightLevel(s -> 15)
                    .sound(SoundType.AMETHYST)));

    // v2.7.0 blocks ("the void" & "the other brick world")
    public static final RegistryObject<Block> THE_VOID_EXIT_PORTAL = BLOCKS.register("the_void_exit_portal",
            () -> new com.underworld.mod.block.TheVoidExitPortalBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SNOW)
                    .noCollission()
                    .noOcclusion()
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .lightLevel(s -> 14)
                    .sound(SoundType.GLASS)));

    public static final RegistryObject<Block> BRICK_WORLD_EXIT_PORTAL = BLOCKS.register("brick_world_exit_portal",
            () -> new com.underworld.mod.block.BrickWorldExitPortalBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .noCollission()
                    .noOcclusion()
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .lightLevel(s -> 12)
                    .sound(SoundType.GLASS)));

    public static final RegistryObject<Block> BRICK_STUD_GRASS = BLOCKS.register("brick_stud_grass",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GREEN)
                    .strength(2.0F, 6.0F)
                    .sound(SoundType.WOOD)));

    public static final RegistryObject<Block> BRICK_STUD_PATH = BLOCKS.register("brick_stud_path",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .strength(2.2F, 6.0F)
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> BRICK_HOUSE_WALL = BLOCKS.register("brick_house_wall",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(2.4F, 6.0F)
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> BRICK_HOUSE_ROOF = BLOCKS.register("brick_house_roof",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(2.2F, 6.0F)
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> BRICK_STUD_YELLOW = BLOCKS.register("brick_stud_yellow",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_YELLOW)
                    .strength(1.8F, 5.0F)
                    .sound(SoundType.WOOD)));

    public static final RegistryObject<Block> BRICK_STUD_RED = BLOCKS.register("brick_stud_red",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(1.8F, 5.0F)
                    .sound(SoundType.WOOD)));

    public static final RegistryObject<Block> BRICK_STUD_BLUE = BLOCKS.register("brick_stud_blue",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .strength(1.8F, 5.0F)
                    .sound(SoundType.WOOD)));

    public static final RegistryObject<Block> BRICK_STUD_WHITE = BLOCKS.register("brick_stud_white",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SNOW)
                    .strength(1.8F, 5.0F)
                    .sound(SoundType.WOOD)));

    public static final RegistryObject<Block> BRICK_STUD_BLACK = BLOCKS.register("brick_stud_black",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(1.8F, 5.0F)
                    .sound(SoundType.WOOD)));

    // v2.8.0 Coral Reef blocks, plants & portal
    public static final RegistryObject<Block> CORAL_LIMESTONE = BLOCKS.register("coral_limestone",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(1.5F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> GLOW_CORAL_BLOCK = BLOCKS.register("glow_coral_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(1.2F, 4.0F)
                    .lightLevel(s -> 13)
                    .sound(SoundType.CORAL_BLOCK)));

    public static final RegistryObject<Block> CRIMSON_CORAL_BLOCK = BLOCKS.register("crimson_coral_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.CRIMSON_NYLIUM)
                    .strength(1.2F, 4.0F)
                    .lightLevel(s -> 6)
                    .sound(SoundType.CORAL_BLOCK)));

    public static final RegistryObject<Block> ABYSS_CORAL_BLOCK = BLOCKS.register("abyss_coral_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(1.4F, 5.0F)
                    .lightLevel(s -> 8)
                    .sound(SoundType.CORAL_BLOCK)));

    public static final RegistryObject<Block> CORAL_TUBE_PLANT = BLOCKS.register("coral_tube_plant",
            () -> new com.underworld.mod.block.CoralReefPlantBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .noCollission()
                    .noOcclusion()
                    .instabreak()
                    .lightLevel(s -> 10)
                    .sound(SoundType.WET_GRASS)));

    public static final RegistryObject<Block> REEF_ANEMONE = BLOCKS.register("reef_anemone",
            () -> new com.underworld.mod.block.CoralReefPlantBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_MAGENTA)
                    .noCollission()
                    .noOcclusion()
                    .instabreak()
                    .lightLevel(s -> 12)
                    .sound(SoundType.WET_GRASS)));

    public static final RegistryObject<Block> ABYSSAL_KELP_PLANT = BLOCKS.register("abyssal_kelp_plant",
            () -> new com.underworld.mod.block.CoralReefPlantBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .noCollission()
                    .noOcclusion()
                    .instabreak()
                    .lightLevel(s -> 9)
                    .sound(SoundType.WET_GRASS)));

    public static final RegistryObject<Block> CORAL_REEF_PORTAL = BLOCKS.register("coral_reef_portal",
            () -> new com.underworld.mod.block.CoralReefPortalBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .noCollission()
                    .noOcclusion()
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .lightLevel(s -> 15)
                    .sound(SoundType.GLASS)));

    // v2.9.0 blocks: Infinite Caves, Voidcraft ("its not ..."), The Playground & Plastic Balls fluid
    public static final RegistryObject<Block> INFINITE_CAVES_PORTAL = BLOCKS.register("infinite_caves_portal",
            () -> new com.underworld.mod.block.InfiniteCavesPortalBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .noCollission()
                    .noOcclusion()
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .lightLevel(s -> 11)
                    .sound(SoundType.GLASS)));

    public static final RegistryObject<Block> CAVES_OLD_CITY_PORTAL = BLOCKS.register("caves_old_city_portal",
            () -> new com.underworld.mod.block.CavesOldCityPortalBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .noCollission()
                    .noOcclusion()
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .lightLevel(s -> 12)
                    .sound(SoundType.WOOL)));

    public static final RegistryObject<Block> PLAYGROUND_PORTAL = BLOCKS.register("playground_portal",
            () -> new com.underworld.mod.block.PlaygroundPortalBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_YELLOW)
                    .noCollission()
                    .noOcclusion()
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .lightLevel(s -> 14)
                    .sound(SoundType.GLASS)));

    public static final RegistryObject<Block> PLAYGROUND_EXIT_PORTAL = BLOCKS.register("playground_exit_portal",
            () -> new com.underworld.mod.block.PlaygroundExitPortalBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .noCollission()
                    .noOcclusion()
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .lightLevel(s -> 15)
                    .sound(SoundType.GLASS)));

    public static final RegistryObject<Block> ITS_NOT_GRASS = BLOCKS.register("its_not_grass",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GREEN)
                    .strength(0.8F)
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> ITS_NOT_DIRT = BLOCKS.register("its_not_dirt",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DIRT)
                    .strength(0.8F)
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> ITS_NOT_STONE = BLOCKS.register("its_not_stone",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(1.2F, 4.0F)
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> ITS_NOT_COBBLESTONE = BLOCKS.register("its_not_cobblestone",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(1.4F, 4.0F)
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> ITS_NOT_SANDSTONE = BLOCKS.register("its_not_sandstone",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(1.0F)
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> ITS_NOT_PLANKS = BLOCKS.register("its_not_planks",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(1.1F)
                    .sound(SoundType.WOOD)));

    public static final RegistryObject<Block> ITS_NOT_LEAVES = BLOCKS.register("its_not_leaves",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .strength(0.5F)
                    .sound(SoundType.GRASS)));

    public static final RegistryObject<Block> ITS_NOT_WOOL = BLOCKS.register("its_not_wool",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SNOW)
                    .strength(0.8F)
                    .sound(SoundType.WOOL)));

    public static final RegistryObject<Block> ITS_NOT_LIME_CONCRETE = BLOCKS.register("its_not_lime_concrete",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GREEN)
                    .strength(1.2F)
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> ITS_NOT_GLOWSTONE = BLOCKS.register("its_not_glowstone",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_YELLOW)
                    .strength(1.0F)
                    .sound(SoundType.GLASS)));

    public static final RegistryObject<Block> ITS_NOT_GLASS = BLOCKS.register("its_not_glass",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(0.6F)
                    .noOcclusion()
                    .sound(SoundType.GLASS)));

    public static final RegistryObject<Block> VOIDCRAFT_RED_BED = BLOCKS.register("voidcraft_red_bed",
            () -> new com.underworld.mod.block.VoidcraftRedBedBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .noOcclusion()
                    .sound(SoundType.WOOL)));

    public static final RegistryObject<Block> PLAYGROUND_TILE_RED = BLOCKS.register("playground_tile_red",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(1.2F)
                    .sound(SoundType.WOOL)));

    public static final RegistryObject<Block> PLAYGROUND_TILE_BLUE = BLOCKS.register("playground_tile_blue",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .strength(1.2F)
                    .sound(SoundType.WOOL)));

    public static final RegistryObject<Block> PLAYGROUND_TILE_YELLOW = BLOCKS.register("playground_tile_yellow",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_YELLOW)
                    .strength(1.2F)
                    .sound(SoundType.WOOL)));

    public static final RegistryObject<Block> PLAYGROUND_TILE_GREEN = BLOCKS.register("playground_tile_green",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GREEN)
                    .strength(1.2F)
                    .sound(SoundType.WOOL)));

    public static final RegistryObject<Block> PLAYGROUND_TURF = BLOCKS.register("playground_turf",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GREEN)
                    .strength(0.9F)
                    .sound(SoundType.GRASS)));

    public static final RegistryObject<Block> PLAYGROUND_WATER_TILE = BLOCKS.register("playground_water_tile",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .strength(1.2F)
                    .sound(SoundType.GLASS)));

    public static final RegistryObject<Block> PLAYGROUND_CLOUD_CEILING = BLOCKS.register("playground_cloud_ceiling",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .strength(1.6F)
                    .lightLevel(s -> 11)
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> PLAYGROUND_CEILING_LIGHT = BLOCKS.register("playground_ceiling_light",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_YELLOW)
                    .strength(1.4F)
                    .lightLevel(s -> 15)
                    .sound(SoundType.GLASS)));

    public static final RegistryObject<Block> PLAYGROUND_POOL_TILE = BLOCKS.register("playground_pool_tile",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(1.8F)
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> PLAYGROUND_WALL_MURAL = BLOCKS.register("playground_wall_mural",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .strength(1.6F)
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> PLAYGROUND_PLASTIC_RED = BLOCKS.register("playground_plastic_red",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(1.2F)
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> PLAYGROUND_PLASTIC_BLUE = BLOCKS.register("playground_plastic_blue",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .strength(1.2F)
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> PLAYGROUND_PLASTIC_YELLOW = BLOCKS.register("playground_plastic_yellow",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_YELLOW)
                    .strength(1.2F)
                    .sound(SoundType.STONE)));

    public static final RegistryObject<LiquidBlock> PLASTIC_BALLS_BLOCK = BLOCKS.register("plastic_balls",
            () -> new LiquidBlock(ModFluids.PLASTIC_BALLS_SOURCE,
                    BlockBehaviour.Properties.copy(Blocks.WATER)
                            .mapColor(MapColor.COLOR_MAGENTA)
                            .noCollission()
                            .strength(100.0F)
                            .noLootTable()));

    // v2.10.0 blocks: The House, The Office? & their portals
    public static final RegistryObject<Block> HOUSE_PORTAL = BLOCKS.register("house_portal",
            () -> new com.underworld.mod.block.HousePortalBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .noCollission()
                    .noOcclusion()
                    .isViewBlocking((state, level, pos) -> false)
                    .isSuffocating((state, level, pos) -> false)
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .lightLevel(s -> 8)
                    .sound(SoundType.WOOD)));

    public static final RegistryObject<Block> HOUSE_LAMP = BLOCKS.register("house_lamp",
            () -> new com.underworld.mod.block.HouseLampBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_YELLOW)
                    .noOcclusion()
                    .strength(0.6F)
                    .lightLevel(s -> s.getValue(com.underworld.mod.block.HouseLampBlock.LIT) ? 15 : 0)
                    .sound(SoundType.GLASS)));

    public static final RegistryObject<Block> HOUSE_GATE = BLOCKS.register("house_gate",
            () -> new com.underworld.mod.block.HouseGateBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .noOcclusion()
                    .isViewBlocking((state, level, pos) -> false)
                    .isSuffocating((state, level, pos) -> false)
                    .lightLevel(s -> s.getValue(com.underworld.mod.block.HouseGateBlock.UNLOCKED) ? 10 : 0)
                    .sound(SoundType.METAL)));

    public static final RegistryObject<Block> HOUSE_SEALED_WALL = BLOCKS.register("house_sealed_wall",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> HOUSE_PUZZLE_BLOCK = BLOCKS.register("house_puzzle_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> OFFICE_FLOOR_TILE = BLOCKS.register("office_floor_tile",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .strength(1.4F, 6.0F)
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> OFFICE_GLASS_WALL = BLOCKS.register("office_glass_wall",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(0.5F)
                    .noOcclusion()
                    .isViewBlocking((state, level, pos) -> false)
                    .isSuffocating((state, level, pos) -> false)
                    .sound(SoundType.GLASS)));

    public static final RegistryObject<Block> OFFICE_PARTITION = BLOCKS.register("office_partition",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SNOW)
                    .noOcclusion()
                    .strength(1.2F, 6.0F)
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> HOUSE_WALLPAPER = BLOCKS.register("house_wallpaper",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BROWN)
                    .strength(0.8F)
                    .sound(SoundType.WOOD)));

    public static final RegistryObject<Block> HOUSE_CARPET_TILE = BLOCKS.register("house_carpet_tile",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(0.5F)
                    .sound(SoundType.WOOL)));

    public static final RegistryObject<Block> HOUSE_POND_TILE = BLOCKS.register("house_pond_tile",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(1.2F, 6.0F)
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> HOUSE_DOORFRAME = BLOCKS.register("house_doorframe",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(1.0F)
                    .sound(SoundType.WOOD)));

    public static final RegistryObject<Block> OFFICE_CEILING_TILE = BLOCKS.register("office_ceiling_tile",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SNOW)
                    .strength(0.6F)
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> OFFICE_DESK = BLOCKS.register("office_desk",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(1.0F)
                    .sound(SoundType.WOOD)));

    public static final RegistryObject<Block> OFFICE_MONITOR = BLOCKS.register("office_monitor",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .strength(0.6F)
                    .lightLevel(s -> 6)
                    .sound(SoundType.GLASS)));

    public static final RegistryObject<Block> OFFICE_PORTAL = BLOCKS.register("office_portal",
            () -> new com.underworld.mod.block.OfficePortalBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .noCollission()
                    .noOcclusion()
                    .isViewBlocking((state, level, pos) -> false)
                    .isSuffocating((state, level, pos) -> false)
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .lightLevel(s -> 13)
                    .sound(SoundType.GLASS)));

    // v2.14.0: the sky spring and the portals of the three new dimensions
    // (the star is an entity now - see ModEntities.STAR - not a block)
    public static final RegistryObject<Block> SKY_SPRING = BLOCKS.register("sky_spring",
            () -> new com.underworld.mod.block.SkySpringBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WATER)
                    .noCollission()
                    .noOcclusion()
                    .isViewBlocking((state, level, pos) -> false)
                    .isSuffocating((state, level, pos) -> false)
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .sound(SoundType.POINTED_DRIPSTONE)));

    public static final RegistryObject<Block> HOUSE_IN_PLAINS_PORTAL = BLOCKS.register("house_in_plains_portal",
            () -> new com.underworld.mod.block.HouseInPlainsPortalBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .noCollission()
                    .noOcclusion()
                    .isViewBlocking((state, level, pos) -> false)
                    .isSuffocating((state, level, pos) -> false)
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .lightLevel(s -> 9)
                    .sound(SoundType.WOOD)));

    public static final RegistryObject<Block> MOUNTAIN_SKY_GATE = BLOCKS.register("mountain_sky_gate",
            () -> new com.underworld.mod.block.MountainSkyGateBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SNOW)
                    .noCollission()
                    .noOcclusion()
                    .isViewBlocking((state, level, pos) -> false)
                    .isSuffocating((state, level, pos) -> false)
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .lightLevel(s -> 12)
                    .sound(SoundType.SNOW)));

    public static final RegistryObject<Block> SKY_HOUSE_PORTAL = BLOCKS.register("sky_house_portal",
            () -> new com.underworld.mod.block.SkyHousePortalBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .noCollission()
                    .noOcclusion()
                    .isViewBlocking((state, level, pos) -> false)
                    .isSuffocating((state, level, pos) -> false)
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .lightLevel(s -> 11)
                    .sound(SoundType.GLASS)));

    public static final RegistryObject<Block> ENDLESS_MOUNTAINS_PORTAL = BLOCKS.register("endless_mountains_portal",
            () -> new com.underworld.mod.block.EndlessMountainsPortalBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .noCollission()
                    .noOcclusion()
                    .isViewBlocking((state, level, pos) -> false)
                    .isSuffocating((state, level, pos) -> false)
                    .strength(-1.0F, 3600000.0F)
                    .noLootTable()
                    .lightLevel(s -> 8)
                    .sound(SoundType.STONE)));

    // Sky House surfaces: beige walls, blue carpet
    public static final RegistryObject<Block> SKY_HOUSE_WALL = BLOCKS.register("sky_house_wall",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(2.0F)
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> SKY_HOUSE_CARPET = BLOCKS.register("sky_house_carpet",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .strength(1.2F)
                    .sound(SoundType.WOOL)));

    // v2.15.0: the field of "house in plains", rebuilt from the reference photo
    public static final RegistryObject<Block> FIELD_GRASS = BLOCKS.register("field_grass",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GRASS)
                    .strength(0.6F)
                    .sound(SoundType.GRASS)));

    public static final RegistryObject<Block> FIELD_FURROW = BLOCKS.register("field_furrow",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GRASS)
                    .strength(0.6F)
                    .sound(SoundType.GRASS)));

    public static final RegistryObject<Block> FIELD_DIRT = BLOCKS.register("field_dirt",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DIRT)
                    .strength(0.6F)
                    .sound(SoundType.GRAVEL)));

    public static final RegistryObject<Block> FIELD_TRACK = BLOCKS.register("field_track",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DIRT)
                    .strength(0.7F)
                    .sound(SoundType.GRAVEL)));

    // Sky House, rebuilt from the reference corridor: cream walls, blue carpet, tiled ceiling
    public static final RegistryObject<Block> SKY_HOUSE_CEILING = BLOCKS.register("sky_house_ceiling",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SNOW)
                    .strength(1.4F)
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> SKY_HOUSE_WINDOW = BLOCKS.register("sky_house_window",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .strength(0.4F)
                    .lightLevel(s -> 10)
                    .sound(SoundType.GLASS)));

    // Teleporter: the red slab staircase floating in the clouds, with its checkerboard landings
    public static final RegistryObject<Block> TELEPORTER_STEP = BLOCKS.register("teleporter_step",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.NETHER)
                    .strength(1.6F)
                    .sound(SoundType.WOOD)));

    public static final RegistryObject<Block> TELEPORTER_STEP_SIDE = BLOCKS.register("teleporter_step_side",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.NETHER)
                    .strength(1.6F)
                    .sound(SoundType.WOOD)));

    public static final RegistryObject<Block> TELEPORTER_CHECKER_WHITE = BLOCKS.register("teleporter_checker_white",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SNOW)
                    .strength(1.2F)
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> TELEPORTER_CHECKER_BLACK = BLOCKS.register("teleporter_checker_black",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(1.2F)
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> SKY_HOUSE_FRAME = BLOCKS.register("sky_house_frame",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SNOW)
                    .strength(1.0F)
                    .sound(SoundType.WOOD)));

    // v2.17.0: the brick wing of the Sky House, from reference image-4
    public static final RegistryObject<Block> SKY_HOUSE_BRICK = BLOCKS.register("sky_house_brick",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.NETHER)
                    .strength(2.0F)
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> SKY_HOUSE_CARPET_GOLD = BLOCKS.register("sky_house_carpet_gold",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_ORANGE)
                    .strength(1.2F)
                    .sound(SoundType.WOOL)));

    public static final RegistryObject<Block> SKY_HOUSE_LIGHT = BLOCKS.register("sky_house_light",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SNOW)
                    .strength(0.8F)
                    .lightLevel(s -> 15)
                    .sound(SoundType.GLASS)));

    public static final RegistryObject<Block> MOUNTAIN_GRASS_BLOCK = BLOCKS.register("mountain_grass_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(1.5F)
                    .sound(SoundType.GRASS)));

    private ModBlocks() {}
}
