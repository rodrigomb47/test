package com.factionclash.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Server-side gameplay configuration. Every numeric value here is a PROPOSED default: the original project's
 * numbers were not available, so they are exposed for tuning and documented in BALANCE.md.
 */
public final class FCConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.IntValue MAP_RADIUS;
    public static final ModConfigSpec.IntValue HUMAN_FACTIONS;
    public static final ModConfigSpec.IntValue MONSTER_LAIRS;
    public static final ModConfigSpec.IntValue STARTER_ARROWS;
    public static final ModConfigSpec.IntValue RECRUIT_FOOD_VALUE;
    public static final ModConfigSpec.IntValue RECRUIT_INTERVAL_TICKS;
    public static final ModConfigSpec.IntValue SCOUT_RANGE;
    public static final ModConfigSpec.IntValue SCOUT_OVERDUE_TICKS;
    public static final ModConfigSpec.BooleanValue FAR_DEATHS_UNKNOWN;
    public static final ModConfigSpec.IntValue HOME_AREA_RADIUS;
    public static final ModConfigSpec.IntValue WITNESS_RANGE;
    public static final ModConfigSpec.IntValue MISSING_GRACE_TICKS;
    public static final ModConfigSpec.IntValue PRESUMED_DEAD_TICKS;
    public static final ModConfigSpec.IntValue REPORT_STALE_TICKS;
    public static final ModConfigSpec.DoubleValue RANGED_SHARE;
    public static final ModConfigSpec.IntValue HOME_DEFENDERS;
    public static final ModConfigSpec.IntValue RAID_PARTY_SIZE;
    public static final ModConfigSpec.IntValue RAID_INTERVAL_TICKS;
    public static final ModConfigSpec.IntValue LAIR_BASE_CAP;
    public static final ModConfigSpec.IntValue LAIR_MAX_CAP;
    public static final ModConfigSpec.IntValue LAIR_RAID_INTERVAL_TICKS;
    public static final ModConfigSpec.BooleanValue LAIR_ENERGY;
    public static final ModConfigSpec.IntValue LAIR_DETECT_BASE;
    public static final ModConfigSpec.IntValue LAIR_DETECT_MAX;
    public static final ModConfigSpec.BooleanValue KEEP_FACTION_AREAS_LOADED;
    public static final ModConfigSpec.BooleanValue AUTO_START;
    public static final ModConfigSpec.IntValue UNSTUCK_HORIZONTAL;
    public static final ModConfigSpec.IntValue UNSTUCK_VERTICAL;
    public static final ModConfigSpec.BooleanValue HUNGER;
    public static final ModConfigSpec.BooleanValue TOOL_WEAR;
    public static final ModConfigSpec.DoubleValue WORK_EXHAUSTION_PER_DAY;
    public static final ModConfigSpec.BooleanValue ACHIEVEMENTS;
    public static final ModConfigSpec.BooleanValue ANNOUNCE_ACHIEVEMENTS;
    public static final ModConfigSpec.BooleanValue GRANT_ACHIEVEMENTS_TO_PLAYERS;
    public static final ModConfigSpec.IntValue MINE_SITE_RADIUS;
    public static final ModConfigSpec.IntValue MAX_OPEN_MINES;
    public static final ModConfigSpec.IntValue FOREST_RADIUS;
    public static final ModConfigSpec.IntValue GROVE_SIZE;
    public static final ModConfigSpec.IntValue FISHING_RADIUS;
    public static final ModConfigSpec.BooleanValue FISHING_TREASURE;
    public static final ModConfigSpec.BooleanValue REMOTE_WORK_IN_DAYLIGHT_ONLY;
    public static final ModConfigSpec.IntValue HERO_REVIVE_SECONDS;
    public static final ModConfigSpec.IntValue HERO_MIN_REVIVE_SECONDS;
    public static final ModConfigSpec.ConfigValue<String> HERO_DIALOGUE;
    public static final ModConfigSpec.IntValue HERO_DIALOGUE_RADIUS;
    public static final ModConfigSpec.IntValue HERO_DIALOGUE_COOLDOWN_SECONDS;
    public static final ModConfigSpec.BooleanValue HERO_DEFAULT_LINES;
    public static final ModConfigSpec.BooleanValue HERO_SPEECH_BUBBLES;
    public static final ModConfigSpec.BooleanValue HERO_SHOW_ENERGY;
    public static final ModConfigSpec.BooleanValue HERO_KILL_FEED;
    public static final ModConfigSpec.BooleanValue HERO_EDGE_PLAY;
    public static final ModConfigSpec.BooleanValue HERO_EXPLOSIVE_BLOCKS;
    public static final ModConfigSpec.BooleanValue WAR_WATER_LANDING;
    public static final ModConfigSpec.IntValue QUIVER_ARROWS;
    public static final ModConfigSpec.IntValue RAID_QUIVER_ARROWS;
    public static final ModConfigSpec.IntValue ARROW_RESERVE;
    public static final ModConfigSpec.IntValue ARROW_TARGET;
    public static final ModConfigSpec.IntValue HERO_POWER_SCALE;
    public static final ModConfigSpec.IntValue HERO_MAX_HIT;
    public static final ModConfigSpec.IntValue HERO_MAX_DOT_PER_SECOND;
    public static final ModConfigSpec.BooleanValue HERO_SUMMONS;
    public static final ModConfigSpec.IntValue HERO_XP_RATE;
    public static final ModConfigSpec.IntValue BOSS_HEALTH_SCALE;
    public static final ModConfigSpec.BooleanValue BOSS_TELEGRAPH_DECALS;
    public static final ModConfigSpec.BooleanValue BOSS_BARS;
    public static final ModConfigSpec.BooleanValue HERO_ESCAPE;
    public static final ModConfigSpec.IntValue HERO_ESCAPE_AWAY_SECONDS;
    public static final ModConfigSpec.IntValue HERO_ESCAPE_COOLDOWN_SECONDS;
    public static final ModConfigSpec.DoubleValue HERO_SOUND_VOLUME;
    public static final ModConfigSpec.BooleanValue HERO_VOICE_BLIPS;
    public static final ModConfigSpec.BooleanValue HERO_TELEGRAPH_CUES;
    public static final ModConfigSpec.IntValue HERO_POWER_PERCENT;
    public static final ModConfigSpec.BooleanValue MOBILITY_ENABLED;
    public static final ModConfigSpec.BooleanValue MOBILITY_FLIGHT;
    public static final ModConfigSpec.IntValue MOBILITY_POWER_AT_ONE;
    public static final ModConfigSpec.IntValue MOBILITY_FULL_POWER_LEVEL;
    public static final ModConfigSpec.IntValue MOBILITY_TRAVEL_ALTITUDE;
    public static final ModConfigSpec.IntValue MOBILITY_BOSS_AIR_SECONDS;
    public static final ModConfigSpec.IntValue MOBILITY_STAMINA_PERCENT;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.comment("Campaign layout (PROPOSED defaults)").push("campaign");
        MAP_RADIUS = b.comment("Half-width in blocks of the square campaign map centred on world spawn.")
                .defineInRange("mapRadius", 320, 160, 4096);
        HUMAN_FACTIONS = b.comment("Number of human factions (Ember Legion, Grove Covenant, Tide Alliance, Stoneguard).")
                .defineInRange("humanFactions", 4, 2, 4);
        MONSTER_LAIRS = b.comment("Number of The Hollow monster lairs.")
                .defineInRange("monsterLairs", 2, 0, 4);
        STARTER_ARROWS = b.comment("Arrows put in each starting settlement's storehouse (8 stacks by default; docs/design/arrows.md 4.3).",
                        "An older save's standing settlements get them once; what does not fit is delivered as room is made.")
                .defineInRange("starterArrows", com.factionclash.logic.combat.ArrowRules.DEFAULT_STARTER_ARROWS, 0,
                        com.factionclash.logic.combat.ArrowRules.MAX_STARTER_ARROWS);
        AUTO_START = b.comment("Start a campaign automatically when a world without one loads.")
                .define("autoStart", false);
        KEEP_FACTION_AREAS_LOADED = b.comment("Keep bases, workplaces and travelling NPCs' chunks ticking so factions progress away from players.")
                .define("keepFactionAreasLoaded", true);
        FAR_DEATHS_UNKNOWN = b.comment("A faction knows only what its people saw (docs/design/missing_npcs.md): a death far from home and seen by",
                        "none of its members is not known at once; a member not back by its trip's expected return is missing, then",
                        "presumed dead and replaced. false: every death is known at once (the old behaviour).")
                .define("farDeathsUnknown", true);
        HOME_AREA_RADIUS = b.comment("Blocks (horizontally, along either axis) from a settlement's centre within which its faction knows of a",
                        "death at once and sees its members come and go.")
                .defineInRange("homeAreaRadius", 64, 16, 256);
        WITNESS_RANGE = b.comment("Blocks within which a member of the faction, with a clear line of sight, sees a death.")
                .defineInRange("witnessRange", 32, 4, 128);
        MISSING_GRACE_TICKS = b.comment("Ticks past its trip's expected return after which a member away is missing.")
                .defineInRange("missingGraceTicks", 2400, 0, 72000);
        PRESUMED_DEAD_TICKS = b.comment("Ticks a member stays missing before it is presumed dead and replaced (it rejoins if it comes back).")
                .defineInRange("presumedDeadTicks", 12000, 1200, 240000);
        b.pop();

        b.comment("NPC movement (PROPOSED defaults)").push("movement");
        UNSTUCK_HORIZONTAL = b.comment("How far across (blocks) the stuck-recovery teleport may move an NPC to a safe spot nearer its goal.")
                .defineInRange("unstuckHorizontal", 4, 1, 8);
        UNSTUCK_VERTICAL = b.comment("How far up or down (blocks) the stuck-recovery teleport may move an NPC.")
                .defineInRange("unstuckVertical", 2, 1, 4);
        b.pop();
        b.comment("Survival: NPCs get hungry and their gear wears out like a player's").push("survival");
        HUNGER = b.comment("NPCs have a food bar like a player's (food, saturation, exhaustion): they eat from what they carry,",
                        "regenerate only when fed and starve when empty (down to 10 health on Easy, 1 on Normal, death on Hard).")
                .define("hunger", true);
        TOOL_WEAR = b.comment("Tools, weapons, bows and armour lose durability as a player's do and break when used up.",
                        "The blacksmith repairs good gear at the anvil and crafts replacements.")
                .define("toolWear", true);
        WORK_EXHAUSTION_PER_DAY = b.comment("Exhaustion a working NPC builds up per in-game day on top of what its actions cost the vanilla way",
                        "(walking costs a player nothing). 4 exhaustion = 1 food or saturation point. PROPOSED: 30 (~1.5 bread a day).")
                .defineInRange("workExhaustionPerDay", 30.0, 0.0, 400.0);
        b.pop();
        b.comment("Faction achievements: the vanilla advancements, made by a faction").push("achievements");
        ACHIEVEMENTS = b.comment("Factions make the vanilla advancements through what their NPCs do the way a player would,",
                        "and through their players' own advancements.")
                .define("enabled", true);
        ANNOUNCE_ACHIEVEMENTS = b.comment("Announce a faction's advancements in chat, like a player's (only those vanilla announces).")
                .define("announce", true);
        GRANT_ACHIEVEMENTS_TO_PLAYERS = b.comment("Also give the faction's advancements to its players as real advancements",
                        "(on joining, logging in, and whenever the faction makes a new one).")
                .define("grantToFactionPlayers", false);
        b.pop();

        b.comment("Workers: where miners, woodcutters and fishermen work (PROPOSED defaults)").push("workplaces");
        MINE_SITE_RADIUS = b.comment("Farthest distance (blocks, along either axis) from the base centre at which a miner opens a mine.",
                        "The nearest is fixed at the walls' half-size + 8 (32 blocks).")
                .defineInRange("mineSiteRadius", 64, 40, 128);
        MAX_OPEN_MINES = b.comment("Mines a base may be working at once (unfinished and not resting). Each has a miner of its own;",
                        "while every site is taken, a spare miner helps in one, on another of its levels.")
                .defineInRange("maxOpenMines", 3, 1, 8);
        FOREST_RADIUS = b.comment("Woodcutters fell natural trees within this many blocks of the base centre.",
                        "When there are none, they walk 72 blocks out from the centre to look for more. At least 41, so a new base's starter trees are in it.")
                .defineInRange("forestRadius", 64, com.factionclash.logic.ForestRules.MIN_FOREST_RADIUS, 128);
        GROVE_SIZE = b.comment("Saplings the woodcutter keeps growing in the base's always-ticking work area, so treeless land still",
                        "gives wood (twice as many while the base is short of wood). 0 = only replant felled trees.")
                .defineInRange("groveSize", com.factionclash.logic.ForestRules.DEFAULT_GROVE_SIZE, 0,
                        com.factionclash.logic.ForestRules.MAX_GROVE_SIZE);
        FISHING_RADIUS = b.comment("Fishing water is searched for within this many blocks of the base centre.",
                        "Water a fisherman finds while foraging may be up to 40 blocks further.")
                .defineInRange("fishingRadius", 64, 32, 128);
        FISHING_TREASURE = b.comment("In open water (5x5, 2 deep, open sky, as for a player) the vanilla treasure catches can be fished.")
                .define("fishingTreasure", true);
        REMOTE_WORK_IN_DAYLIGHT_ONLY = b.comment("Between dusk and dawn (day time 13000-23000), woodcutters and fishermen do not work more than",
                        "16 blocks outside the walls, where the guards cannot protect them.")
                .define("remoteWorkInDaylightOnly", true);
        b.pop();

        b.comment("Recruitment (PROPOSED defaults)").push("recruitment");
        RECRUIT_FOOD_VALUE = b.comment("Hunger points of food consumed per recruit (bread=5, cooked beef=8, ...).")
                .defineInRange("foodValue", 20, 0, 400);
        RECRUIT_INTERVAL_TICKS = b.comment("Minimum ticks between recruitments at one base.")
                .defineInRange("intervalTicks", 1200, 100, 72000);
        RANGED_SHARE = b.comment("Desired share of soldiers that are archers.")
                .defineInRange("rangedShare", 0.4, 0.0, 1.0);
        b.pop();

        b.comment("Scouting and war (PROPOSED defaults)").push("war");
        SCOUT_RANGE = b.comment("Maximum distance from home a scout explores.")
                .defineInRange("scoutRange", 160, 32, 2048);
        SCOUT_OVERDUE_TICKS = b.comment("A scout's expedition: it turns home at half of this, and its faction expects it back within it (then",
                        "campaign.missingGraceTicks); a lone scout reported missing gets a follow-up scout.")
                .defineInRange("scoutOverdueTicks", 24000, 1200, 240000);
        REPORT_STALE_TICKS = b.comment("Enemy sightings older than this are shown as stale.")
                .defineInRange("reportStaleTicks", 24000, 1200, 480000);
        HOME_DEFENDERS = b.comment("Soldiers a faction always keeps at home.")
                .defineInRange("homeDefenders", 3, 0, 20);
        RAID_PARTY_SIZE = b.comment("Smallest raid party. A faction sends every soldier beyond a third of its garrison (keeping at",
                        "least homeDefenders at home), so with 12 soldiers it raids with 8.")
                .defineInRange("raidPartySize", 3, 1, 20);
        RAID_INTERVAL_TICKS = b.comment("Minimum ticks between raids launched by one faction.")
                .defineInRange("raidIntervalTicks", 36000, 1200, 480000);
        LAIR_BASE_CAP = b.comment("Monsters a Hollow lair keeps with no working nest; each working nest adds 4, up to lairMaxCap",
                        "(lairEnergy true). With lairEnergy false: the monsters a lair keeps at the start.")
                .defineInRange("lairBaseCap", 5, 0, 40);
        LAIR_MAX_CAP = b.comment("The most monsters a Hollow lair keeps, with its nests (lairEnergy true: 5, 9, then 12 with two",
                        "nests). With lairEnergy false: what its cap grows to, +1 a day.")
                .defineInRange("lairMaxCap", 12, 0, 80);
        LAIR_RAID_INTERVAL_TICKS = b.comment("Minimum ticks between Hollow raids from one lair.")
                .defineInRange("lairRaidIntervalTicks", 30000, 1200, 480000);
        LAIR_ENERGY = b.comment("Hollow lairs gather energy (1 every 400 ticks by day, 3 at night, 10 for a person's death on a lair's",
                        "ground or a kill its monster carries home) and pay it for new monsters (a zombie 12, a skeleton 16) and for",
                        "the blocks of their buildings (2 each): a watch spire on the hall's roof (how far the lair senses",
                        "settlements grows with its column, lairDetectBase to lairDetectMax) and nests (a working nest raises the",
                        "cap by 4 and new monsters come out of it). A lair keeps its whole ground (28 blocks round its centre)",
                        "force-loaded. docs/design/lair_energy.md. false: the lairs of before, for comparison runs (a lost monster is",
                        "replaced for free, the cap grows +1 a day, settlements sensed within 300 blocks, nothing gathered or grown,",
                        "only the hall's box force-loaded).")
                .define("lairEnergy", true);
        LAIR_DETECT_BASE = b.comment("How far a Hollow lair senses settlements with no watch spire, in blocks, horizontally from its centre",
                        "(lairEnergy true; lair_energy.md 3.4). Each standing bone block of its spire's column adds 5, up to",
                        "lairDetectMax. With lairEnergy false lairs sense settlements within 300 blocks, as before.")
                .defineInRange("lairDetectBase", com.factionclash.logic.campaign.LairRules.DEFAULT_DETECT_BASE, 32, 512);
        LAIR_DETECT_MAX = b.comment("The most a lair's watch spire lets it sense, in blocks (lairEnergy true; lair_energy.md 3.4: a full",
                        "column of 32 reaches 96 + 160 = 256). A lair whose nearest settlement is farther never raids: raise it with",
                        "the map on far-apart starts.")
                .defineInRange("lairDetectMax", com.factionclash.logic.campaign.LairRules.DEFAULT_DETECT_MAX, 32, 1024);
        HERO_POWER_PERCENT = b.comment("How much a hero weighs in the war councils' odds, in percent of its war power (PROPOSED: 100;",
                        "a level-10 epic leader is worth about five iron soldiers). 0 counts a hero as one soldier by heads, as before.")
                .defineInRange("heroPowerPercent", 100, 0, 200);
        WAR_WATER_LANDING = b.comment("An NPC or hero carrying a water bucket that falls more than 5 blocks pours it on the floor 2-3 blocks",
                        "above it, lands in the water unhurt and picks the water up again, as a player does (not over lava, the void",
                        "or in the Nether). false: it falls like anyone without a bucket.")
                .define("waterLanding", true);
        QUIVER_ARROWS = b.comment("Arrows an archer or crossbowman carries in its backpack at home, topped up at the storehouse (about",
                        "100 s of continuous fire; docs/design/arrows.md 3.1). An Infinity bow keeps 1 plain arrow instead.")
                .defineInRange("quiverArrows", com.factionclash.logic.combat.ArrowRules.DEFAULT_QUIVER_ARROWS,
                        com.factionclash.logic.combat.ArrowRules.MIN_QUIVER_ARROWS, com.factionclash.logic.combat.ArrowRules.MAX_QUIVER_ARROWS);
        RAID_QUIVER_ARROWS = b.comment("Arrows a ranged raider takes at the storehouse before it marches (a full stack: it cannot restock",
                        "away from home; arrows.md 3.1).")
                .defineInRange("raidQuiverArrows", com.factionclash.logic.combat.ArrowRules.DEFAULT_RAID_QUIVER_ARROWS,
                        com.factionclash.logic.combat.ArrowRules.MIN_RAID_QUIVER_ARROWS, com.factionclash.logic.combat.ArrowRules.MAX_RAID_QUIVER_ARROWS);
        ARROW_RESERVE = b.comment("Arrows raiders leave in the storehouse for the archers at home: a raider never takes the stock below",
                        "this (arrows.md 3.2).")
                .defineInRange("arrowReserve", com.factionclash.logic.combat.ArrowRules.DEFAULT_ARROW_RESERVE, 0,
                        com.factionclash.logic.combat.ArrowRules.MAX_ARROW_RESERVE);
        ARROW_TARGET = b.comment("The base's arrows (its storehouse and the quivers of its members at home) the blacksmith keeps up by",
                        "fletching (arrows.md 5.1). Used as max(this, ranged places x quiverArrows + 1), so it can never stall the",
                        "ranged hire: 256 with quivers of 48, 321 with 64.")
                .defineInRange("arrowTarget", com.factionclash.logic.combat.ArrowRules.DEFAULT_ARROW_TARGET, 0,
                        com.factionclash.logic.combat.ArrowRules.MAX_ARROW_TARGET);
        b.pop();

        b.comment("Heroes (in development: only the test model ships yet; an operator gives one with /fc admin hero give)").push("heroes");
        HERO_REVIVE_SECONDS = b.comment("A hero that falls returns at its home base this many seconds later (PROPOSED: 600, ten minutes).",
                        "A hero's own revival ability and the revival_rite talent can change that, never under minReviveSeconds.")
                .defineInRange("reviveSeconds", 600, 30, 3600);
        HERO_MIN_REVIVE_SECONDS = b.comment("No ability brings a fallen hero back sooner than this (PROPOSED: 30), so it never rises in the fight",
                        "that killed it.")
                .defineInRange("minReviveSeconds", 30, 30, 3600);
        HERO_DIALOGUE = b.comment("Who hears heroes' lines: local (players within dialogueRadius; faction news to the faction), faction",
                        "(only the hero's own faction) or off.")
                .define("dialogue", "local", v -> v instanceof String t && (t.equals("local") || t.equals("faction") || t.equals("off")));
        HERO_DIALOGUE_RADIUS = b.comment("Blocks within which players hear a hero's local lines.")
                .defineInRange("dialogueRadius", 32, 8, 128);
        HERO_DIALOGUE_COOLDOWN_SECONDS = b.comment("At most one line per hero this often (summoned, fallen, revived, ultimate, intro, enrage, escape, last stand, phase changes and greetings ignore it).")
                .defineInRange("dialogueCooldownSeconds", 20, 5, 300);
        HERO_DEFAULT_LINES = b.comment("Short generic lines for the events a hero's own file has no line for.")
                .define("defaultLines", true);
        HERO_SPEECH_BUBBLES = b.comment("Show a hero's line above its head for 3 seconds as well as in chat.")
                .define("speechBubbles", true);
        HERO_SHOW_ENERGY = b.comment("Show a fighting hero's energy on its name tag: [Fighting 80%].")
                .define("showEnergy", true);
        HERO_KILL_FEED = b.comment("The hero kill feed: every death of a hero, whatever killed it (a hero, a player, an NPC, a monster or",
                        "terrain), is told in chat to all players, worded like vanilla's death messages with the factions' names, while",
                        "the game rule showDeathMessages is on. Nothing else is told: a hero killing an NPC, a monster, an animal or a",
                        "player gives no line (a player's death is vanilla's own message). No faction's AI reads the feed.")
                .define("killFeed", true);
        HERO_EDGE_PLAY = b.comment("Heroes aim their pushes at lava, fire, the void and cliffs (HEROES_V2 6.17): a push move that would carry its",
                        "target to such an edge is picked up to twice as often, a hero with one ready walks round to its target's far",
                        "side first (at most 3 s; that walk is the tell), and a grab throws toward the nearest deadly edge. The same",
                        "against a player or an NPC. false stops the aiming; every push still lands at full strength wherever it sends.")
                .define("edgePlay", true);
        HERO_EXPLOSIVE_BLOCKS = b.comment("A hero's explosive moves break blocks as a vanilla explosion of their power does (HEROES_V2 6.18):",
                        "blast resistance decides, obsidian and bedrock never break, TNT in reach is lit. The game rule mobGriefing",
                        "false also keeps every block whole. false keeps every block whole too; the moves still land their effects.",
                        "Blocks are blocks: a player's house and a faction's hall break alike.")
                .define("explosiveBlocks", true);
        HERO_POWER_SCALE = b.comment("Multiplies every amount of every hero's moves (damage, damage over time, heals, shields), in percent",
                        "(PROPOSED: 100). The same against every target, player or NPC.")
                .defineInRange("powerScale", 100, 25, 200);
        HERO_MAX_HIT = b.comment("One hit of a hero's move deals at most this much damage, whoever it lands on (PROPOSED: 40).")
                .defineInRange("maxHit", 40, 10, 100);
        HERO_MAX_DOT_PER_SECOND = b.comment("One hero's damage over time on one target deals at most this much per second (PROPOSED: 6).")
                .defineInRange("maxDotPerSecond", 6, 1, 20);
        HERO_SUMMONS = b.comment("Heroes may summon wolves and golems that fight for their side for a while (at most 3 a hero, 12 a faction).")
                .define("summons", true);
        HERO_XP_RATE = b.comment("Multiplies the experience heroes earn from fights, raids, defences and days alive, in percent (PROPOSED: 100).")
                .defineInRange("xpRate", 100, 0, 500);
        HERO_ESCAPE = b.comment("A hero of the escaping kind breaks off a fight it is losing and runs (HEROES_V2 6.13). false: every hero",
                        "fights to the death.")
                .define("escape", true);
        HERO_ESCAPE_AWAY_SECONDS = b.comment("How long an escaped hero stays away from those it fled, in seconds (PROPOSED: 300).")
                .defineInRange("escapeAwaySeconds", 300, 60, 1200);
        HERO_ESCAPE_COOLDOWN_SECONDS = b.comment("At most one escape per hero in this many seconds (PROPOSED: 600); caught again inside",
                        "that time, it fights to the death.")
                .defineInRange("escapeCooldownSeconds", 600, 120, 1800);
        HERO_SOUND_VOLUME = b.comment("Multiplies the volume of every hero sound and cue (SOUND.md; 0 silences them). At most 1: a louder",
                        "play would only be clamped by the game and carry farther.")
                .defineInRange("soundVolume", 1.0, 0.0, 1.0);
        HERO_VOICE_BLIPS = b.comment("Heroes speak their lines in voice blips (each hero's own voice, or a note block for a hero without one).")
                .define("voiceBlips", true);
        HERO_TELEGRAPH_CUES = b.comment("Play the shared wind-up cue of a hero's move class (light, heavy, area, ultimate, unblockable), timed",
                        "to end on the hit. false leaves only the hero's own wind-up sounds (presentation only).")
                .define("telegraphCues", true);
        b.comment("Heroes' superhuman movement (MOBILITY_AND_WORK 1-2 and 8.5): higher jumps, air jumps, wall kicks, climbing, gliding",
                "and flight with stamina, every feature from level 1 and the numbers growing to full at fullPowerLevel. Heroes only:",
                "workers and soldiers move as before. The same in every fight, against a player or an NPC.").push("mobility");
        MOBILITY_ENABLED = b.comment("false: heroes move exactly like workers (no jump, step or fall bonus, no climbing, gliding or flight).")
                .define("enabled", true);
        MOBILITY_FLIGHT = b.comment("false: flyers glide (from heights) instead of flying.")
                .define("flight", true);
        MOBILITY_POWER_AT_ONE = b.comment("A hero's mobility numbers (jump height, gaps, climb height, stamina, speeds) at level 1, in percent",
                        "of its ceiling (PROPOSED: 60). 100 gives the full ceiling from the start.")
                .defineInRange("levelPowerAtOne", 60, 30, 100);
        MOBILITY_FULL_POWER_LEVEL = b.comment("The hero level at which its mobility numbers reach 100% of its ceiling (PROPOSED: 20).")
                .defineInRange("fullPowerLevel", 20, 10, 30);
        MOBILITY_TRAVEL_ALTITUDE = b.comment("Out of a fight (and escaping) a flyer stays at most this many blocks above the ground under it",
                        "(PROPOSED: 24).")
                .defineInRange("travelAltitude", 24, 8, 48);
        MOBILITY_BOSS_AIR_SECONDS = b.comment("In any fight, against anyone, a flyer stays in the air at most this many seconds per take-off",
                        "(PROPOSED: 8), and at least 6 s on the ground between (4 in phase 3).")
                .defineInRange("bossAirSeconds", 8, 4, 10);
        MOBILITY_STAMINA_PERCENT = b.comment("Scales every flyer's flight stamina, in percent (PROPOSED: 100).")
                .defineInRange("staminaPercent", 100, 50, 200);
        b.pop();
        b.pop();

        b.comment("Heroes as bosses: one mode against anyone, player or NPC (HEROES_V2 6)").push("boss");
        BOSS_HEALTH_SCALE = b.comment("Multiplies every hero's boss health, in percent (PROPOSED: 100). A hero's health is its v1 health x its",
                        "health_scale (rarity: common 250, rare 300, epic 350, legendary 400) x its role factor, whoever and however many it fights.")
                .defineInRange("healthScale", 100, 25, 300);
        BOSS_TELEGRAPH_DECALS = b.comment("Draw a growing ground mark under a hero's heavy, area and ultimate moves for the players within 32",
                        "blocks (presentation only: a move's timing, reach and damage never depend on it).")
                .define("telegraphDecals", true);
        BOSS_BARS = b.comment("Show a fighting hero's boss bar, and its intro title once a day, to the players within 32 blocks",
                        "(presentation only: nothing in a fight depends on it).")
                .define("bossBars", true);
        b.pop();
        SPEC = b.build();
    }

    private FCConfig() {
    }
}
