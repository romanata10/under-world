# Under World (`under_world`) — v2.19.1

A Minecraft **1.20.1 Forge** psychological & analog Dreamcore horror mod inspired by *The Broken Script*, built with **GeckoLib 4**, **Fzzy Config**, **Configured**, and full multiplayer server/client synchronization.

## What's New in v2.19.1

- **Notepad shows up again.** The two scare pictures shared one "already tried to load" flag, so whichever was asked for second - the Notepad - was never even looked for, and the event played its sound over an empty screen. The flags are separate now, there are two fallback assets behind each, and if no asset can be read at all a Notepad window is drawn from scratch rather than nothing.
- **`header` renames your real window**, it does not paint a bar: the title of the Minecraft window (and so its taskbar entry) becomes one of three phrases, picked at random and never the same twice in a row - `beta_test_ai_0458`, `hello`, `come with me` - and the original title is restored at the end.
- **`minimize` really minimises the game**, it does not cover the screen with a picture. The window goes to the taskbar and comes back and takes focus four seconds later, with a backup timer so a paused game loop can never leave you stuck. Fullscreen is left alone.
- **New: `window_shake`** - the actual Minecraft window is grabbed and rattled around the desktop for four seconds, then put back exactly where it was.

## What's New in v2.19.0

Ten GDI effects and thirteen desktop events, all of them reachable from `/scares`, from `/underworld scares`, and from the two wiki tabs with PLAY.

- **Icons is now what it says.** Textures from the game and from this mod simply appear on the monitor: one at a time, random places, random sizes, each keeping its own proportions, each staying long enough to be read. Not a rain, not a wall.
- **Notepad** uses a version of the photograph with the white border cropped away and is sized like a window (60% of the screen, never taller than 70%) instead of being blown up to the frame.
- **Three new screen effects:** `checker` (the magenta-and-black missing texture), `shake` (the picture rattles in its bezel) and `explode` (the screen is thrown outwards in burning chunks).
- **Nine new desktop events:**
  - `task_manager` - a Windows 7 Task Manager eaten by black growth and vines, with Minecraft glowing red and "DO NOT CLOSE - IT IS RUNNING YOU" in the list;
  - `minimize` - your window collapses onto the taskbar like a real window;
  - `header` - words type themselves into a title bar: `beta_test_ai_0458`, `hello`, `come with me`;
  - `shutdown` - a fake shutdown drawn in your own Windows' style (Windows 10 or 11, detected from the OS);
  - `error7` - the Windows 7 error sound and an error box that says `are you scared? <your Windows account name>`;
  - `usb` - only the device-unplugged chime, nothing drawn;
  - `mouse` - the cursor is taken for three seconds and walked around;
  - `control` - your own player walks without you for six seconds;
  - `browser` - your browser opens https://youtu.be/VPPLEI9EzKs.
- **Rates:** a GDI effect every 30-45 minutes of play, a desktop event every 45 minutes to 1.5 hours. Two separate clocks per player.
- **Commands:** `/scares` (all of them, one after another), `/scares list`, `/scares <name>`, and the same tree as `/underworld scares`. Nothing needs permissions or cheats.

## What's New in v2.18.5

- **Every effect is now drawn on the game screen as well**, always. Previously the in-game canvas only appeared when the whole AWT window failed; now it is the guaranteed layer - if the monitor window is up it hides this one, and if it is not, you still get the tunnel, the melt, the shatter, the Notepad. No machine, no session, no setting can make a scare do nothing.
- **`/scare` - a new command that needs no permissions and no cheats.** `/scare` runs all eleven, `/scare list` prints them, `/scare tunnel|melt|invert|icons|rainbow|rotate|shatter|notepad|error_storm|go_away|hello` runs one. Aliases exist for the obvious guesses (`/scare gdi`, `/scare errors`, `/scare break`, ...). `/underworld trigger gdi <name>` also accepts a number now, `0`-`16`, so no effect is unreachable by name.
- **The effects were redone, not retuned.** Melt was rebuilding the picture from horizontal strips with source rectangles computed against a differently sized capture - on many resolutions that produced blank frames, which is exactly what "the effects do not work" looked like. It is now a column-by-column drip that cannot miss. Invert paints into a canvas-sized buffer first and can no longer throw mid-frame. Every renderer paints the desktop frame *before* it starts, so no failure can leave the screen empty.
- **The wiki PLAY button actually exists.** It was created inside the tab-switch callback, so it only appeared if the wiki was opened while a scare tab was already selected; it is created with the other widgets now and shown or hidden with the tab. The wiki also stays open when you press it, so the result line ("Running now [monitor]" / "[in game]") is visible.
- **The hello chat works locally too**, through the same path the server uses, so it fills the chat even with cheats off.

## What's New in v2.18.4

- **PLAY was unreachable** on the two scare tabs: the button was created only while the wiki was opening, so switching to a scare tab left it missing. It now exists from the start and is simply shown/hidden with the tab.
- **The result line was invisible**: pressing PLAY closed the wiki, so the message explaining a refusal was never on screen. The wiki now stays open — the event paints over everything anyway — and the line stays for fifteen seconds.
- **The events can no longer do nothing.** If the machine refuses a monitor window at all (headless JVM, remote session, no compositor), the identical painter is rendered into a texture and stretched over the game screen instead. Same effect, same screenshots, same timing, smaller canvas, and the status line says which of the two is happening.

## What's New in v2.18.3

### The scares are wiki tabs now
The separate panel screen is gone. In the wiki there are two new tabs:

- **GDI effects** — tunnel, melt, invert colours, Minecraft icons, multicoloured, rotate, shatter;
- **Window scares** — Notepad, error storm, GO AWAY, hello.

Every entry is a full page explaining exactly what the effect does, and on these two tabs there is a **PLAY** button next to the entry list: select an entry, press PLAY, and the event fires on the whole monitor right there. No command, no permission, no server — the wiki is already reachable from the pause menu and the title screen.

If a press paints nothing, the line under the tabs says why (no display, capture refused, scares switched off in the config).

### Fixed in the events themselves
- The four scare sounds are now their own sound events (`scare_notepad`, `scare_errors`, `scare_go_away`, `scare_hello`), each pointing at exactly one OGG, so nothing can go missing at play time. Inversion and the melt no longer depend on the capture being a particular size, the icon rain falls back to drawn icons if the classpath has none, and sounds also play when the wiki is open from the main menu.
- A refused screen capture no longer disables the events: the effects fall back to a drawn backdrop, and `capture=` shows which one you are getting.
- Every AWT object is created, shown and disposed on the AWT event thread.

## What's New in v2.18.2

### The scare panel — everything on one screen, one click each
The events were only reachable through `/underworld trigger ...`, and that command needs permission level 2: in a fresh single player world with cheats off it does not exist, so it looked like nothing had been implemented at all. Now there is a panel.

- **F9** opens it from anywhere in the game (rebindable in Controls, category *Under World*);
- **`/scares`** opens it too — an ordinary *client* command, so it works with no cheats, on a server that does not have the mod, and in the main menu;
- a **Scares** button sits on the pause menu and on the title screen.

The panel lists the **seven GDI effects** on the left and the **four window events** on the right, plus **Random one**, **Stop** and **Test the desktop**. Every button fires the event on this client only: no packet, no server, no permission.

Under the buttons is one line of diagnostics — `headless=`, how many screens and how big, `usable=`, and the reason the last attempt failed. **Test the desktop** re-probes the machine and prints the same line. If a scare does nothing, that line is the answer.

### Also fixed
- The client config gate returned `false` before the config was loaded, so an early event was silently swallowed; the default is now *on*.
- The desktop probe now runs once in the background when a world loads, so the first scare does not stutter while AWT initialises.
- A scare that cannot paint says so in the chat instead of doing nothing.

## What's New in v2.18.1

The 2.18.0 desktop scares redone the way they were asked for: **everything on the whole monitor, nothing inside the Minecraft window**, and the two window pictures **inserted as they are** instead of being redrawn.

### The desktop, not a rectangle in the game
A layered `JWindow` is stretched over **every monitor at once** (the union of all screen devices), undecorated, absent from the taskbar, and created with `setFocusableWindowState(false)` + `setAutoRequestFocus(false)`, so Minecraft keeps the keyboard and the mouse for the entire event.

`java.awt.headless` is **bypassed before AWT is ever touched**: if the flag is set the mod clears it while `GraphicsEnvironment` is still unloaded, then proves the display is real with a `Robot` capture. There is no in-game twin any more — if there is no usable display the scare is dropped (and logged) instead of being painted inside the game window.

### The seven GDI effects are applied to a photograph of your screen
`Robot.createScreenCapture` grabs the monitor at the moment the effect starts — the game, the taskbar, every other window — and the effect is applied to **that image**. The tunnel really is your screen folding, the shatter really is your screen breaking.

```
/underworld trigger gdi tunnel    the whole screen folds back into itself and spirals in
/underworld trigger gdi melt      it is cut into 90 strips that slide and stretch down
/underworld trigger gdi invert    every pixel replaced by its negative, then burned + scanlined
/underworld trigger gdi icons     Minecraft items and block textures rain over the desktop
/underworld trigger gdi rainbow   hue-cycled bands and three enormous discs of pure colour
/underworld trigger gdi rotate    the picture spins two full turns, corners filled
/underworld trigger gdi shatter   it breaks into 54 shards that fly outwards over black
```
Five seconds each.

### Four events that leave the game
The Windows 7 screenshots are **used as the pictures** — no redrawing, no pixel art, the exact images:

- **`/underworld trigger notepad`** — the Notepad screenshot up on the monitor, typing `hello <player> this server is not for you please leave from this server` into its page one letter every 70 ms, with `windows-7-notification-sound.mp3`.
- **`/underworld trigger error_storm`** — the `explorer.exe` / "System call failed." screenshot stamped over the desktop, a new one every 300 ms up to 34, with `erro-win-7_3OFHeWK.mp3`; after nine seconds every box disappears in one frame.
- **`/underworld trigger go_away`** — the desktop drained to dark red with the saturation pulled out, GO AWAY multiplying over itself, `windows-7-ding.mp3` repeating for four seconds, then everything clears until the next event.
- **`/underworld trigger hello`** — a small "hello" in the corner with `tada-windows-7.mp3`, then four seconds of fake joins in chat (`qwrtb12 joined the game`) and finally `im see you`. Chat lines only: the tab list is never touched and no player object is created.

Each takes an optional player argument: `/underworld trigger gdi tunnel <player>`.

The director fires at most one scare per player every six minutes, three GDI effects to one window scare. Everything is in the wiki under **Desktop scares** (`cmd.v218`).

## What's New in v2.17.0

The four dimensions of 2.16.0 are rebuilt against the reference pictures again, and the pet bug is fixed.

### Sky House — the brick wing (image-4) and the roof stairs (image-57)
The reference set contains two different corridors, and both are in the mod now, alternating every 64 blocks along the main corridor:

- **brick wing**: dark crimson glazed brick walls, mustard-brown worn carpet, a white pressed-tin ceiling with a rosette in every tile, and a bricked-up doorway standing at the end of every stretch — exactly the corridor of image-4;
- **painted wing**: the cream walls, blue blotchy carpet, fluorescent ceiling panels and framed cloud pictures of image-56;

and in both wings, every 96 blocks, a staircase now climbs the middle of the corridor to a hole torn in the ceiling, so the roof exit of image-57 actually exists. The other exit is unchanged: step off the carpet into open air and you land back in Sky City.

### Endless Mountains — forests and the things that live in them (image-15)
The mountains had no trees and no mobs at all. Now:

- small copses of spruce and oak grow on the hillsides, one per 132-block cell in one cell out of three, never across the track — the dark clumps on the far slopes of the photograph;
- hands, cave giant spiders, tree mimics and the sky spawn there now. They appear at least thirty blocks out, at most five at a time, and the sky only now and then, so the place stays as empty as the picture;
- the surface, the winding chalk track, the pylons and the catenary wires are unchanged.

### House in Plains — furnished
Furniture and nothing else: a bed, a table with two chairs, a chest, two shelves, a crafting bench, a rug and three lamps. The portal behind the house still returns you to Old City.

### Teleporter — a portal on every floor
One framed panel per landing now, so each of the four floors of the staircase has its own way out: the brick world, the Sky House, House in Plains and the Endless Mountains. Falling still puts you in your own bed.

### Fixed: tamed workers duplicated
Two code paths crossed the same pet on the same tick — the worker's own tick and the pet collector in the event director — and both called `changeDimension`, so whichever lost the race left a copy behind in the Overworld or the Nether. A pet that has just crossed is now locked for three seconds and both paths respect it, and the "rebuild a lost pet" marker has a real cooldown instead of being permanent.

### Also
- the **star** fires when you walk up to it instead of needing a jump through its hitbox, and is properly rare over Sky City;
- the **sky eye** sometimes drops the **Eye** (two rolls in three drop nothing);
- new blocks **sky_house_brick** and **sky_house_carpet_gold**, hand-drawn, in the creative tab and the wiki;
- wiki pages for 2.17.0 blocks and changes, version bumped to 2.17.0.

## What's New in v2.16.0

Everything added in 2.15.0 was drawn from the uploaded reference pictures as **real pixel art** this time - nothing is a cropped or rescaled photograph.

- **Textures redrawn by hand**: every texture of the four reference dimensions, the eye, the sky eye, the Eye item and the star is now drawn pixel by pixel with flat Minecraft-style clumps - mown field green with its plough seams, blue blotchy carpet, cream plaster, suspended ceiling tiles, lit diffuser panels, white-framed sky pictures, dark red slab treads and checkerboard landings, olive hillside grass. Run `.work/gen_art_tex.py` to regenerate all of them.
- **`the eyes` re-rendered**: four stacked layers (dark socket, dulled rim for curvature, the eye, an emissive sclera pass) with a real blink squash and a slow drift - the pupil follows you because the whole eye tracks the camera.
- **`sky eye` re-rendered**: the same drawing cut to a circle, with its own glow pass and a small wandering circle through the Sky House rooms.
- **`star` re-rendered**: a soft halo, eight spinning rays and a hard four-point core instead of a white disc.
- **House in Plains rebuilt**: flat field with furrows running **away** from you (they used to run across), a single low crest, one chalk track, one white house with a stepped red gable roof, closed gable ends and a proper level footing.
- **Sky House rebuilt as an apartment**: seven-wide main corridor, cross corridors every 56 blocks, ceiling light panels, framed sky windows, birch doors that open onto nothing, and every 96 blocks a stretch where the ceiling is missing and you look up into real cloud.
- **Teleporter rebuilt as a switchback**: four narrow flights of dark red treads that double back, four 7x7 checkerboard landings, two framed portals floating beside the climb.
- **Endless Mountains rebuilt**: long soft ridges (no peaks, no cliffs), a track that winds up the valley floor, a 38-block lattice pylon every 96 blocks with sagging catenary wires between them, daisies and ferns in the grass.
- **Per-dimension sky domes**: each of the four now has its own hand-painted gradient taken from its reference photograph, instead of the vanilla sun-and-moon sky.
- **New blocks**: `sky_house_frame` (white painted frame of the sky pictures) and `sky_house_light` (lit ceiling diffuser panel), both in the creative tab and named in the wiki.

## What's New in v2.4.0

- **Custom CRT Horror Main Menu** (`UnderWorldTitleScreen`): Replaces the vanilla title screen with a moody dusk horizon featuring animated powerline pylons, towering offshore wind turbines, glowing eye silhouettes, flickering CRT scanlines, crisp `UNDER WORLD` bitmap logo, and chilling splashes.
- **Dimension Progression Loop 1 (`power_pylon` -> `The Plains` -> `The Wind Ocean`)**:
  - Discover high-voltage lattice **`power_pylon`** towers in the Overworld with glowing **`plains_portal_grass`** at their base.
  - Enter **`The Plains`** (`under_world:the_plains`): endless green fields bisected by a weathered powerline road following the normal day/night cycle. At night, **`Living Pylon`** (`under_world:living_pylon`) comes alive—dripping black eye-threads and zapping prey with torn high-voltage cables.
  - Find a hilltop **`wind_turbine_portal`** to warp into **`The Wind Ocean`** (`under_world:the_wind_ocean`): misty grey endless waters studded with spinning offshore turbines (spawns a boat for traversal), stalked by **`Wind Turbine Stalker`** (`under_world:wind_turbine_stalker`), until you locate the towering **`Oil Rig`** and dive through its **`oil_rig_portal`** back home.
- **Dimension Progression Loop 2 (`computer_desk` / `Computer` -> `The XP` -> `The Browser`)**:
  - Discover **`computer_desk`** lore rooms in the Overworld (or retrieve a working **`Computer`** from the Browser) and right-click the **`Computer`** (`under_world:computer`) to boot into **`The XP`** (`under_world:the_xp`) — iconic Windows XP Bliss green hills, blue sky, and giant 3D desktop shortcut blocks that crash into fallen black squares on approach (`xp_error.ogg`), except **Chrome**.
  - Enter the glowing **`Chrome Shortcut Portal`** (`under_world:chrome_portal`) to launch **`The Browser`** (`under_world:the_browser`): an endless white webpage grid featuring a Chrome address-bar HUD and towering site monoliths (`YouTube`, `Roblox`, `Steam`, `Reddit`) leading to the corrupted dark sector **`the MinECRaT fREe downladn`** at `(+136, -120)`.
  - Clicking or stepping onto the green **`DOWNLOAD NOW`** button triggers **`The ___.com`** (`under_world:the_dot_com`) — run **LEFT** through the freshly opened exit passage and enter **`Browser Escape Portal`** to escape home with the haunted **`Computer`** item!
- **Rare `"welcome to the hell"` Night Event & Advancement**: Unlocks hidden advancement `under_world:welcome_to_the_hell` accompanied by a phantom strike, crimson distortion, and `<...> welcome to the hell.` broadcast.
- **Demon Fish Dry-Land Refinement**: Improved aquatic pathfinding keeps `Demon Fish` in deep water and shorelines without crawling onto dry land, vanishing automatically if stranded dry.

## Requirements

- **Minecraft**: `1.20.1`
- **Forge**: `47.1.47+` (`47.4.0` target)
- **GeckoLib**: `4.8.4+` (`geckolib-forge-1.20.1`)
- **Fzzy Config**: `0.7.5+1.20.1+forge` (plus **Kotlin for Forge** `4.11.0+`)
- **Configured** *(optional client GUI integration)*: `2.2.3+`

## Entities (v1 – v2.3)

- **`friend`** (`under_world:friend`):
  - Appears once per world on Day 1 evening (`dayTime >= 12500`), broadcasts a yellow server join message with a vanilla cave sound, spawns in the world, and stays permanently listed in the multiplayer player tab list.
  - **v2 Stalker AI**: physically stalks players from afar, cracks open nearby wooden doors, leaves cryptic signs (`"hello?"`, `"the flowers watch at night"`, `"red bricks"`), builds rare Void Shrines behind players, and when spotted up close either vanishes in dark smoke or pulls victims into **The Fun World**.
  - Emits ambient chat messages and replies to English/Russian chat triggers (`hello`/`hi`/`привет`, `who are you?`/`кто ты?`, `friend`/`друг`, `void`, `hands`, `tree`, `the sky`, `fun world`, `maze`, `smile`).
  - Insulting `friend` in English or Russian replies `"why.."` and triggers a punishment (lightning strike, explosion, or high-altitude falling anvil).
- **`hands`** (`under_world:hands`):
  - Wire/scribble multi-eyed humanoid cave encounter: extends clawed arms, chases the target for 1 minute while breaking surrounding blocks, disconnects killed players (configurable), or burrows underground.
- **`tree?`** (`under_world:tree_mimic`):
  - Disguised oak tree ambush entity: awakens glowing eyes and dark tentacles on approach, requires an axe to deal lethal blows.
- **`the sky`** (`under_world:the_sky`):
  - Colossal ~100-block-tall distant silhouette apparition that roars, watches, and either stomps or vanishes when approached.
- **`eyes of fun`** (`under_world:eyes_of_fun`) *(v2)*:
  - Tall dual-blossomed flower-stalk horror haunting **The Fun World** at night (one staring red/orange eye blossom, one withered white/pink toothy blossom, and hanging dark tendrils).
  - **Look-Rule**: freezes dead still whenever directly observed in unobstructed line of sight, and sprints lethally toward the player the moment they look away.
- **`smile`** (`under_world:smile`) *(v2)*:
  - Tall four-legged pitch-black arachnid stalker with a floating glowing pale-yellow smiling mask haunting **The Maze** corridors.
  - Unleashes a distorted digital roar on sight and relentlessly sprints through brick hallways with rapid spindly footsteps.
- **`the truth`** (`under_world:the_truth`) *(v2.1)*:
  - Super-mega-rare **50-block tall × 30-block wide** pitch-black stick/root colossus with a cracked triangular staring-eye mask and hanging claw tendrils.
  - Erupts out of the ground ahead of the player with an earth-shaking roar and chases relentlessly for 30 seconds while shattering any blocks in its path.
  - Triggers a full horror HUD takeover (4-corner watching face, scrolling crimson warning banner, and 30s survival countdown). If it catches you before the timer ends, it kills and disconnects you — and upon rejoining, a 100-block cobblestone pillar spawns beneath you.
- **`clock`** (`under_world:clock`) *(v2.2)*:
  - Tall lanky monochrome silhouette with a circular gray-rimmed white analog clock head, black-veined narrow white torso, branching crooked legs, and extra-long clawed arms.
  - In the Overworld: either stalks and vanishes on eye contact, or chases the player and warps them into **The Time**.
  - Inside **The Time**: aggressive hunter variant that **freezes completely in silence and sprints only while the clock ticking sound plays**.
- **`the_mimic`** (`under_world:the_mimic`) *(v2.3)*:
  - Appears disguised as Steve with unsettling head-twitching glitches.
  - Upon approaching, bursts into black pixel blocks & ink smoke to reveal a pitch-black 4-tentacled multi-eyed horror (`under_world:the_mimic`) and chases for 30 seconds accompanied by screen shaking.
  - If it catches a player, it **steals that player's skin and nametag**, reverts to wandering disguise looking for other players in multiplayer (or vanishes into black pixels after 30s without catching anyone).
- **`Demon Fish`** (`under_world:demon_fish`) *(v2.3)*:
  - Pitch-black aquatic horror with white crescent eyes, jagged pale fangs, and dorsal spines that spawns when players swim or travel by boat.
  - Can lash out with its tongue to **grab and shatter boats**, smashes dug underwater blocks to flood hiding holes, and vanishes if you escape onto dry land or survive 1 minute.
- **`The Ball`** (`under_world:the_ball`) *(v2.3)*:
  - Floating pitch-black void sphere hovering in the Overworld that smoothly shrinks, expands, and stretches wide.
  - Touching it makes it vanish and inflicts **Geometric Nightmare** (`under_world:geometric_nightmare` — effect-only, no potion items), warping FOV, tilting the camera, and flooding the screen with geometric shapes.
- **`Living Pylon`** (`under_world:living_pylon`) *(v2.4)*:
  - Tall galvanized powerline tower stalking **The Plains** at night on hinged steel legs, oozing black tendrils and glowing red/white eyes while electrocuting targets.
- **`Wind Turbine Stalker`** (`under_world:wind_turbine_stalker`) *(v2.4)*:
  - Stands camouflaged among offshore wind turbines in **The Wind Ocean** until approached, then lifts out of the waves on giant legs with spinning blades to pursue and drown swimmers/boaters.
- **`The ___.com`** (`under_world:the_dot_com`) *(v2.4)*:
  - Corrupted malware horror with twisted jagged limbs and distorted red/magenta pixels released inside **The Browser** when pressing **`DOWNLOAD NOW`**.

## Mechanics, Dimensions & Soundtracks (v2.0 – v2.2)

- **Custom Dimension Music** *(v2.2)*: Custom streaming `.ogg` soundtracks for **The Fun World**, **The Maze**, **The Error**, **The Time**, and ambient **Overworld** tracks (`under_world:music_*`).
- **Anti-Spawn-Kill** *(v2.1)*: When a player dies to any `under_world` entity, that entity (and nearby aggro `under_world` entities) vanish cleanly so they cannot spawn-kill the player upon respawning.
- **The Fun World** (`under_world:the_fun_world`):
  - Accessible by stepping into a **Void Shrine** ritual core in the Overworld or being warped by `friend` at close range.
  - **Accelerated Clock** *(v2.1)*: Day and night cycle **4× faster** (configurable) inside The Fun World independently of the Overworld.
  - Dreamcore Windows-98 plains of saturated lime grass, glossy daisies, flat blossoms, blue/red spotted mushrooms, and a cobalt-to-white sky under a **Giant Yellow Sun with One Big Eye**.
  - When night falls, the sky turns pitch black, every flower opens a glowing watching eye that tracks the player, and **`Eyes of Fun`** begins hunting.
  - Look for **Maze Red-Brick Ruins** on the plains containing a glowing **`Maze Rift Portal`** (`under_world:maze_portal`) to enter **The Maze**.
- **The Maze** (`under_world:maze`):
  - Classic Windows 95/98 3D Maze screensaver labyrinth of red clay bricks, warm tan parquet floors, speckled grey ceiling tiles, dense dark corridor fog, and **`Smile`** hunting inside.
  - Navigate the connected brick corridors to locate a glowing **`Maze Escape Terminal`** (`under_world:maze_teleporter`) and return safely to the Overworld.
- **The Error** (`under_world:the_error`) *(v2.2)*:
  - **20% chance** upon sleeping in an Overworld bed to wake inside a broken magenta-and-black missing-texture world beneath a normal bright blue cloudy sky.
  - Features missing void chunks, chunks lifted high into the sky, floating water pockets in midair, stretched glitch trees, and flashing glitch blocks.
  - Completely **safe** (damage protected); automatically returns you to the Overworld after **1 minute 30 seconds** (`1800` ticks).
- **The Time** (`under_world:the_time`) *(v2.2 / v2.3)*:
  - Endless bright cloudy sky filled above and below with grids of horizontal floating analog clock discs.
  - Entered when caught by `clock` in the Overworld; haunted by the ticking aggressive `clock` hunter.
  - Fall damage is negated in **The Time**, and falling below `Y < -12` wraps you safely back above a disc with extended Slow Falling.
  - Escape only by finding a rare **Portal Clock Disc** containing `under_world:time_portal`.

## Structures & Dynamic Survival Lore Events (v2.0 – v2.3)

All classic structures AND all 8 new **Server-Lore Structures** spawn dynamically during active survival gameplay as world events around players (configurable interval), and can also be placed with `/underworld lore` or `/underworld structure`:

### Classic & Oddity Structures *(worldgen + dynamic survival events)*
- `void_shrine`, `broken_shaft`, `fountain`, `glitch_cluster`, `elongated_tree`, `wheat_farm`, `old_village_house`, `clock_statue`, `leaf_maze`

### Server-Lore Structures *(v2.3, with EN/RU signs & `WrittenBookItem` logs)*
- `hillside_house` — Hillside recessed glass-facade house with grass roof overhang, stone staircase, glowstone floor inlays, stacked chests, and Kira_99's log
- `clan_base` — Terraced modern-alpha oak & grass clan compound with pool, glass upper rooms, corner torches, and a **hidden secret basement** hiding ServerAdmin's confession lectern
- `mario_pixel_art` — Colossal unfinished 16-row Super Mario wool pixel art with leftover ladder scaffolding & Dima_2015's notes
- `server_monument` — Mossy stone-brick memorial statue with one corrupted glitch eye & Server Archive #1
- `abandoned_treehouse` — High oak-canopy lookout cabin with rope ladder & Misha_Play's diary
- `secret_dugout` — Concealed grass-mound bunker with redstone torch lighting & Alex_2014's survival entry
- `old_spawn_hub` — Classic multiplayer spawn pavilion with central glowstone fountain, rules/staff signboards & lockdown notice
- `villager_trading_hall` — Enclosed 3-stall market hall housing real Librarians/Armorers/Farmers & Trader_Vova's final log

## Commands (`/underworld`, op level 2)

- `/underworld spawn <friend|hands|tree|tree_mimic|the_sky|eyes_of_fun|smile|the_truth|clock|the_mimic|demon_fish|the_ball|living_pylon|wind_turbine_stalker|the_dot_com> [<player>]`
- `/underworld trigger <friend_join|friend_chat|hands_encounter|tree_encounter|the_sky_event|eyes_of_fun|smile|the_truth|clock|the_mimic|demon_fish|the_ball|living_pylon|wind_turbine|the_dot_com|welcome_to_the_hell> [<player>]`
- `/underworld lore <hillside_house|clan_base|mario_pixel_art|server_monument|abandoned_treehouse|secret_dugout|old_spawn_hub|villager_trading_hall|computer_desk|random> [<player>]`
- `/underworld structure <all classic + lore + power_pylon structure IDs> [<player>]`
- `/underworld tp <overworld|fun_world|maze|the_error|the_time|the_plains|the_wind_ocean|the_xp|the_browser> [<player>]`
- `/underworld events <enable|disable|status>`
- `/underworld reset friend`

## Configuration

Settings are exposed in both **Fzzy Config** (`config/under_world/settings.toml`, synced in multiplayer) and **Configured** (`config/under_world-common.toml` / `config/under_world-client.toml`), kept synchronized at runtime.

## Building

```bash
./gradlew build
```
