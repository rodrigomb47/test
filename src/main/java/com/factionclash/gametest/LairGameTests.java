package com.factionclash.gametest;

import com.factionclash.FactionClash;
import com.factionclash.campaign.BaseBuilder;
import com.factionclash.campaign.BaseState;
import com.factionclash.campaign.FactionDirector;
import com.factionclash.campaign.LairBuilding;
import com.factionclash.campaign.LairEnergy;
import com.factionclash.campaign.LairGrowth;
import com.factionclash.campaign.LairRuntime;
import com.factionclash.config.FCConfig;
import com.factionclash.faction.FactionType;
import com.factionclash.logic.campaign.LairPlans;
import com.factionclash.logic.campaign.LairRules;
import com.factionclash.logic.campaign.LairView;
import com.factionclash.npc.FactionNpc;
import com.factionclash.npc.NpcRole;
import com.factionclash.registry.ModEntities;
import com.factionclash.structure.LairBuildings;
import com.factionclash.util.ChunkLoading;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * The Hollow's energy in the game ({@code docs/design/lair_energy.md} 7.2, task T2): GameTests 1, 7, 11, 13 (its energy
 * part, and its buildings' part from task T3) and 14 (with T3's "no growth"); the growth tests are in
 * {@link LairGrowthGameTests}. Each test builds a real lair hall on the platform ({@link GameTestBases#registerLair})
 * and calls the lair's step itself ({@link LairRuntime#step}): the director runs it only in a started campaign. The
 * steps get the period's
 * {@code t} and the time of day, so no test changes the world's time; test 7 drives the real cadence over 800 ticks.
 * Monsters are held still (no AI) and nothing marches: a "far" case moves the lair record's centre 60 blocks away, and a
 * raid is checked at its launch and ended in the same tick.
 */
@GameTestHolder(FactionClash.MODID)
@PrefixGameTestTemplate(false)
public final class LairGameTests {
    /** The hall's centre (relative): its floor on the platform's floor, its roof at relative y 6. */
    static final BlockPos CENTRE = new BlockPos(12, 2, 12);
    /** The hall's spawn point (relative): {@code LairLayout}'s (3, 0, 3) from the centre. */
    static final BlockPos SPAWN = new BlockPos(15, 2, 15);
    /** A time of day by day and one at night. */
    static final long DAY = 1000, NIGHT = 14000;
    /** An enemy of the Hollow, and another faction for an NPC's own shot. */
    static final FactionType ENEMY = FactionType.EMBER_LEGION, OTHER = FactionType.GROVE_COVENANT;

    private LairGameTests() {
    }

    /**
     * How far west of the lair's centre the town of {@link #step} stands: within the sense of a lair with no spire
     * ({@code war.lairDetectBase}, 96), and on a test's own ground (at most 16 from the centre on an axis) farther than the
     * settlement clearance (72 with the defaults) from every cell a nest can have, so it changes no nest site there. On
     * the real ground (inner edge 12, radius 28: cells up to 25 out) it covers the outer cells of the west quadrants: the
     * one test there (15) expects its site in the north-east, which the town never touches.
     */
    static final int TOWN_WEST = 95;

    /**
     * The lair's step at {@code tick} and time of day {@code dayTime} in a campaign holding only the lair, {@code keep}
     * and, with {@code town}, a record-only settlement (a centre and a heart, no blocks) {@link #TOWN_WEST} blocks west of
     * the lair's centre as it is now. Another test's base may still be registered (platforms stand about 29 blocks apart,
     * within any lair's sense, and the nest site rules read every base), so for this one call every other record is set
     * aside, then put back in the same order before anything else runs. A lair that senses the town buys to its cap and
     * then broods (as it did in task T4) and grows its spire on at the cap (rule 7, task T6); one with nothing to sense
     * grows its spire first (rule 4, task T5) once it has its garrison of 4. With {@code war.lairEnergy} off no town is
     * added.
     */
    static void step(GameTestBases.Handle t, long tick, long dayTime, boolean town, BaseState... keep) {
        ServerLevel level = t.helper.getLevel();
        BaseState lair = t.base;
        java.util.Map<Integer, BaseState> all = new java.util.LinkedHashMap<>(t.data.bases);
        Set<BaseState> kept = new HashSet<>(List.of(keep));
        kept.add(lair);
        t.data.bases.values().removeIf(b -> !kept.contains(b));
        try {
            if (town && LairEnergy.enabled()) { // with the key off the lair of before senses 300 blocks: no town needed
                int clearance = com.factionclash.campaign.LairSites.clearance();
                int inner = LairGrowth.quadrantMin(lair), radius = LairGrowth.groundRadius(lair);
                // the farthest a nest cell lies from the centre on an axis (none when the ground holds no cell)
                int nestReach = inner > radius ? 0 : (int) Math.floor(Math.sqrt((double) radius * radius - (double) inner * inner));
                if (LairRuntime.senseRange(level, lair) < TOWN_WEST || (lair.testGround != null && TOWN_WEST - nestReach <= clearance)) {
                    throw new net.minecraft.gametest.framework.GameTestAssertException("precondition: the test town "
                            + TOWN_WEST + " west is not sensed (range " + LairRuntime.senseRange(level, lair)
                            + ") or lies within a nest's settlement clearance (" + clearance + ")");
                }
                BaseState w = new BaseState();
                w.id = GameTestBases.testId();
                w.faction = ENEMY;
                w.kind = BaseState.Kind.SETTLEMENT;
                w.center = lair.center.offset(-TOWN_WEST, 0, 0);
                w.points.put(BaseState.HEART, w.center);
                w.name = "Lair test town";
                t.data.bases.put(w.id, w);
            }
            LairRuntime.step(level, t.data, lair, tick, dayTime);
        } finally {
            t.data.bases.clear();
            t.data.bases.putAll(all);
        }
    }

    /** {@link #step} with the town, keeping nothing else. */
    static void step(GameTestBases.Handle t, long tick, long dayTime) {
        step(t, tick, dayTime, true);
    }

    /** The first period at or after {@code from} that is a pulse (and a spawn tick): one period in four. */
    static long pulseTick(long from) {
        return (Math.floorDiv(from, LairRules.PULSE) + 1) * LairRules.PULSE;
    }

    /** A period at or after {@code from} that is no pulse. */
    static long quietTick(long from) {
        return pulseTick(from) + LairRules.PERIOD;
    }

    /**
     * A monster of the lair at relative (x, 2, z): held still, persistent, in a leather helmet that never drops (no burning
     * by day), with the lair's mark, on the lair's list.
     */
    static Mob monster(GameTestBases.Handle t, EntityType<? extends Mob> type, int x, int z) {
        Mob m = t.helper.spawn(type, new BlockPos(x, 2, z));
        m.getPersistentData().putInt(BaseBuilder.LAIR_TAG, t.base.id);
        m.setNoAi(true);
        m.setPersistenceRequired();
        m.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET));
        m.setDropChance(EquipmentSlot.HEAD, 0.0F);
        t.base.lairMobs.add(m.getUUID());
        return m;
    }

    /**
     * A monster as {@link #monster}, whose UUID puts it at {@code place} (1 to 15) in the order the lair's roll call reads
     * its monsters ({@code BaseState.lairMobs} is a hash set of UUIDs: a UUID whose halves differ only by {@code place}
     * in their low bits hashes to {@code place}, its bucket in a set of up to 16), so that a test knows that order;
     * {@code seed}, the halves' common bits, is the test's own random number.
     */
    static Mob monsterAt(GameTestBases.Handle t, EntityType<? extends Mob> type, int x, int z, long seed, int place) {
        ServerLevel level = t.helper.getLevel();
        Mob m = type.create(level);
        if (m == null) {
            throw new net.minecraft.gametest.framework.GameTestAssertException("could not create a " + type);
        }
        m.setUUID(new UUID(seed, seed ^ place));
        BlockPos at = t.helper.absolutePos(new BlockPos(x, 2, z));
        m.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0F, 0F);
        m.setPersistenceRequired();
        level.addFreshEntity(m);
        m.getPersistentData().putInt(BaseBuilder.LAIR_TAG, t.base.id);
        m.setNoAi(true);
        m.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET));
        m.setDropChance(EquipmentSlot.HEAD, 0.0F);
        t.base.lairMobs.add(m.getUUID());
        return m;
    }

    /** A soldier of {@code faction} at relative (x, 2, z), on no base (the test discards it). */
    static FactionNpc person(GameTestBases.Handle t, FactionType faction, int x, int z) {
        FactionNpc n = t.track(t.helper.spawn(ModEntities.FACTION_NPC.get(), new BlockPos(x, 2, z)));
        n.faction(faction);
        n.role(NpcRole.SWORDSMAN);
        n.setNoAi(true);
        return n;
    }

    /** Kills {@code e} with a blow from {@code source}. */
    static void killBy(LivingEntity e, DamageSource source) {
        e.invulnerableTime = 0;
        e.hurt(source, Float.MAX_VALUE);
    }

    /** A generic kill (an operator's {@code /kill}, a faction's fall). */
    static void genericKill(LivingEntity e) {
        e.invulnerableTime = 0;
        e.hurt(e.damageSources().genericKill(), Float.MAX_VALUE);
    }

    /** A shot of {@code shooter}'s: the arrow is its own (owner), as a skeleton's or a re-shot one is. */
    static DamageSource shot(LivingEntity shooter) {
        Arrow arrow = new Arrow(shooter.level(), shooter, new ItemStack(Items.ARROW), null);
        return shooter.damageSources().arrow(arrow, shooter);
    }

    /**
     * Holds every monster of the lair that is not in {@code known} still, and moves it off the spawn point to the next of
     * {@code places} (relative), so the spawn cell is free again for the next purchase. Returns the new monsters.
     */
    static List<Mob> settleNew(GameTestBases.Handle t, Set<UUID> known, java.util.Deque<BlockPos> places) {
        List<Mob> fresh = new ArrayList<>();
        for (UUID u : List.copyOf(t.base.lairMobs)) {
            if (known.add(u) && t.helper.getLevel().getEntity(u) instanceof Mob m) {
                m.setNoAi(true);
                BlockPos at = t.helper.absolutePos(places.size() > 1 ? places.pop() : places.peek());
                m.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0F, 0F);
                fresh.add(m);
            }
        }
        return fresh;
    }

    // ------------------------------------------------------------------ GameTest 1

    /**
     * lair_energy.md 7.2 test 1: the pulse gives 1 by day and 3 at night, every 400 ticks (the lair's step on one period in
     * four, nothing on the others); 10 pulses by day give 10, 10 at night 30; the night is 13000 to 22999 of every day; the
     * energy stops at 300.
     */
    @GameTest(template = "platform", timeoutTicks = 40, batch = "lair_gather")
    public static void lairGathersByDayAndNight(GameTestHelper h) {
        GameTestBases.Handle t = GameTestBases.registerLair(h, CENTRE, 40);
        try {
            ServerLevel level = h.getLevel();
            BaseState lair = t.base;
            t.assertTrue(lair.lairEnergy == 0 && LairEnergy.enabled(), "precondition: a new lair has " + lair.lairEnergy
                    + " energy, or war.lairEnergy is off");
            // through the lair's step: a pulse at night, a period that is no pulse, a pulse by day (no monster is bought:
            // a zombie costs 12)
            long p = pulseTick(level.getGameTime());
            step(t, p, NIGHT);
            t.assertTrue(lair.lairEnergy == 3, "a pulse at night gave " + lair.lairEnergy + ", not 3");
            step(t, p + LairRules.PERIOD, NIGHT);
            t.assertTrue(lair.lairEnergy == 3, "a period that is no pulse gave energy: " + lair.lairEnergy);
            step(t, p + LairRules.PULSE, DAY);
            t.assertTrue(lair.lairEnergy == 4, "a pulse by day gave " + (lair.lairEnergy - 3) + ", not 1");
            t.assertTrue(lair.lairMobs.isEmpty(), "a lair with 4 energy bought a monster");
            // ten pulses by day, ten at night
            lair.lairEnergy = 0;
            for (int i = 0; i < 10; i++) {
                LairEnergy.pulse(t.data, lair, DAY);
            }
            t.assertTrue(lair.lairEnergy == 10, "10 pulses by day gave " + lair.lairEnergy + ", not 10");
            for (int i = 0; i < 10; i++) {
                LairEnergy.pulse(t.data, lair, NIGHT);
            }
            t.assertTrue(lair.lairEnergy == 40, "10 pulses at night gave " + (lair.lairEnergy - 10) + ", not 30");
            // the night's edges, and a night some days later
            lair.lairEnergy = 0;
            int[] gains = {LairEnergy.pulse(t.data, lair, 12999), LairEnergy.pulse(t.data, lair, 13000),
                    LairEnergy.pulse(t.data, lair, 22999), LairEnergy.pulse(t.data, lair, 23000),
                    LairEnergy.pulse(t.data, lair, 5 * 24000L + NIGHT), LairEnergy.pulse(t.data, lair, 5 * 24000L + DAY)};
            t.assertTrue(java.util.Arrays.equals(gains, new int[]{1, 3, 3, 1, 3, 1}),
                    "the pulses at 12999, 13000, 22999, 23000 and a later day's night and day gave " + java.util.Arrays.toString(gains));
            // the cap
            lair.lairEnergy = LairRules.ENERGY_MAX - 5;
            LairEnergy.pulse(t.data, lair, NIGHT);
            LairEnergy.pulse(t.data, lair, NIGHT);
            int last = LairEnergy.pulse(t.data, lair, NIGHT);
            t.assertTrue(lair.lairEnergy == LairRules.ENERGY_MAX && last == 0, "the energy went past its cap: " + lair.lairEnergy);
            t.succeed();
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    // ------------------------------------------------------------------ GameTest 7

    /**
     * lair_energy.md 7.2 test 7: monsters are bought within the cap. A lair with 2 zombies and a skeleton (cap 5) and 5
     * energy buys nothing. With 17, enough for the skeleton it wants (16), it buys nothing, and pays nothing, while its
     * spawn cell holds a block (or one above it), water, or someone standing there, nor in peaceful difficulty; and it grows
     * nothing either (task T6: sensing a settlement, its spire grows only with the reserve kept, 18). Then over 800 ticks of
     * the real cadence (the step every 100 ticks on the lair's phase, a purchase on one period in four) it buys a skeleton
     * (rule 2, its garrison) and then a zombie (rule 5; the 7 : 5 mix), each paid at its cost, and stops at 5; at its cap
     * it grows its spire on the roof (rule 7), 2 a block. The cap by nests (task T4): a day on, the cap is still 5 (it no longer
     * grows by days). A nest begun on the platform's north-west quadrant grows instead of a purchase while a block stands
     * on the hall's spawn point (the spawn cannot act, so the lair broods); grown to 48 blocks it raises the cap to 9, and
     * the next spawn tick buys a monster out of the nest's spawn cell.
     */
    @GameTest(template = "platform", timeoutTicks = 1000, batch = "lair_buy")
    public static void monstersAreBoughtWithinTheCap(GameTestHelper h) {
        GameTestBases.Handle t = GameTestBases.registerLair(h, CENTRE, 1000);
        try {
            ServerLevel level = h.getLevel();
            MinecraftServer server = level.getServer();
            BaseState lair = t.base;
            t.assertTrue(lair.lairCap == 5 && lair.point(BaseState.SPAWN).equals(h.absolutePos(SPAWN)),
                    "precondition: the test lair's cap is " + lair.lairCap + " (war.lairBaseCap changed?) or its spawn point moved");
            monster(t, EntityType.ZOMBIE, 10, 10);
            monster(t, EntityType.ZOMBIE, 14, 10);
            monster(t, EntityType.SKELETON, 10, 14);
            Set<UUID> known = new HashSet<>(lair.lairMobs);
            java.util.Deque<BlockPos> places = new java.util.ArrayDeque<>(List.of(new BlockPos(11, 2, 16), new BlockPos(13, 2, 16),
                    new BlockPos(16, 2, 10)));
            long p = pulseTick(level.getGameTime());
            // too poor: 5 pays for nothing (the pulse gives 1)
            lair.lairEnergy = 5;
            step(t, p, DAY);
            t.assertTrue(lair.lairMobs.size() == 3 && lair.lairEnergy == 6, "a lair with 5 energy: " + lair.lairMobs.size()
                    + " monsters and " + lair.lairEnergy + " energy");
            // a blocked spawn cell: nothing is bought, nothing is paid, and with 17 (a skeleton's 16 and the pulse's 1) the
            // spire waits for the reserve
            int poor = LairRules.SKELETON_COST, expected = poor + LairRules.GAIN_DAY;
            BlockPos[] cells = {SPAWN, SPAWN.above()};
            for (BlockPos cell : cells) {
                h.setBlock(cell, Blocks.COBBLESTONE);
                p += LairRules.PULSE;
                lair.lairEnergy = poor;
                step(t, p, DAY);
                h.setBlock(cell, Blocks.AIR);
                t.assertTrue(lair.lairMobs.size() == 3 && lair.lairEnergy == expected && lair.lairBuildings.isEmpty(), "with a block at "
                        + cell.toShortString() + " the lair has " + lair.lairMobs.size() + " monsters, " + lair.lairEnergy + " energy ("
                        + expected + " expected) and " + lair.lairBuildings.size() + " buildings, decision " + lair.lairDecision);
            }
            h.setBlock(SPAWN, Blocks.WATER);
            p += LairRules.PULSE;
            lair.lairEnergy = poor;
            step(t, p, DAY);
            h.setBlock(SPAWN, Blocks.AIR);
            t.assertTrue(lair.lairMobs.size() == 3 && lair.lairEnergy == expected, "with water on the spawn point the lair has "
                    + lair.lairMobs.size() + " monsters and " + lair.lairEnergy + " energy");
            Zombie stander = t.track(h.spawn(EntityType.ZOMBIE, SPAWN));
            stander.setNoAi(true);
            p += LairRules.PULSE;
            lair.lairEnergy = poor;
            step(t, p, DAY);
            stander.discard();
            t.assertTrue(lair.lairMobs.size() == 3 && lair.lairEnergy == expected, "with a zombie standing on the spawn point the lair has "
                    + lair.lairMobs.size() + " monsters and " + lair.lairEnergy + " energy");
            // peaceful: vanilla would discard the monster at once, so none is bought
            Difficulty was = level.getDifficulty();
            t.assertTrue(was != Difficulty.PEACEFUL, "precondition: the test server is peaceful");
            server.setDifficulty(Difficulty.PEACEFUL, true);
            try {
                p += LairRules.PULSE;
                lair.lairEnergy = poor;
                step(t, p, DAY);
            } finally {
                server.setDifficulty(was, true);
            }
            t.assertTrue(lair.lairMobs.size() == 3 && lair.lairEnergy == expected && lair.lairBuildings.isEmpty()
                            && lair.lairDecision.action() == com.factionclash.logic.campaign.LairPolicy.Action.WAIT,
                    "in peaceful difficulty the lair has " + lair.lairMobs.size() + " monsters and " + lair.lairEnergy
                            + " energy, decision " + lair.lairDecision);
            // the real cadence over 800 ticks: 8 steps, 2 of them pulses and spawn ticks
            lair.lairEnergy = 100;
            long start = h.getTick() + 1;
            int[] steps = {0}, pulses = {0};
            List<LairRules.Kind> bought = new ArrayList<>();
            List<Mob> boughtMobs = new ArrayList<>();
            h.onEachTick(t.guard(() -> {
                if (h.getTick() < start || h.getTick() >= start + 800) {
                    return;
                }
                long now = level.getGameTime();
                if (!LairRuntime.due(lair, now)) {
                    return;
                }
                steps[0]++;
                if (LairRules.onPulse(now)) {
                    pulses[0]++;
                }
                step(t, now, DAY);
                for (Mob m : settleNew(t, known, places)) {
                    bought.add(LairRuntime.kindOf(m));
                    boughtMobs.add(m);
                }
            }));
            h.runAtTickTime(start + 802, t.guard(() -> {
                t.assertTrue(steps[0] == 8 && pulses[0] == 2, "800 ticks held " + steps[0] + " steps and " + pulses[0] + " pulses");
                t.assertTrue(bought.equals(List.of(LairRules.Kind.SKELETON, LairRules.Kind.ZOMBIE)),
                        "with 2 zombies and a skeleton the lair bought " + bought + ", not a skeleton and then a zombie");
                int paid = LairRules.SKELETON_COST + LairRules.ZOMBIE_COST;
                int grown = LairRules.BLOCK_COST * spireBlocks(t);
                t.assertTrue(lair.lairMobs.size() == 5 && lair.lairEnergy == 100 + pulses[0] * LairRules.GAIN_DAY - paid - grown,
                        "after 800 ticks: " + lair.lairMobs.size() + " monsters and " + lair.lairEnergy + " energy ("
                                + (100 + pulses[0] - paid - grown) + " expected, " + grown + " of it for the spire)");
                // full: the next spawn tick buys nothing, and the spire grows a block (rule 7)
                long q = pulseTick(level.getGameTime());
                step(t, q, DAY);
                grown = LairRules.BLOCK_COST * spireBlocks(t);
                t.assertTrue(lair.lairMobs.size() == 5 && lair.lairEnergy == 100 + 3 - paid - grown && lair.lairDecision.rule() == 7,
                        "a full lair: " + lair.lairMobs.size() + " monsters and " + lair.lairEnergy + " energy ("
                                + (100 + 3 - paid - grown) + " expected), decision " + lair.lairDecision);
                // no cap by days (task T4): a day after its last growth the cap is still 5
                long quiet = q + LairRules.PERIOD;
                lair.lastLairGrowth = quiet - 24000;
                step(t, quiet, DAY);
                t.assertTrue(lair.lairCap == 5 && lair.lairMobs.size() == 5,
                        "a day on, the cap is " + lair.lairCap + " and the lair has " + lair.lairMobs.size() + " monsters");
                // the cap by nests: a nest on the platform's north-west quadrant (inner edge 8, ground 17)
                lair.testGround = new int[] {8, 17};
                LairBuilding nest = LairBuildings.nest(level, lair, LairRules.Quadrant.NW, lair.center.offset(-12, 0, -12));
                t.assertTrue(LairGrowth.begin(t.data, lair, nest), "the nest was not begun");
                // one monster dies on the ground (4 left, under the cap); with a block on the hall's spawn point the spawn
                // cannot act, and the lair grows its nest instead
                genericKill(boughtMobs.get(1));
                h.setBlock(SPAWN, Blocks.COBBLESTONE);
                int before = lair.lairEnergy;
                long p2 = q + LairRules.PULSE;
                step(t, p2, DAY);
                h.setBlock(SPAWN, Blocks.AIR);
                t.assertTrue(lair.lairMobs.size() == 4 && settleNew(t, known, places).isEmpty()
                                && LairGrowth.survey(level, t.data, lair, nest).standing() == 1
                                && lair.lairEnergy == before + LairRules.GAIN_DAY - LairRules.BLOCK_COST,
                        "with the spawn point blocked: " + lair.lairMobs.size() + " monsters, the nest "
                                + LairGrowth.survey(level, t.data, lair, nest).standing() + " blocks, energy " + lair.lairEnergy);
                // grown to 48 the nest works: the cap is 9, and the next spawn tick buys a monster out of it
                lair.lairEnergy = 200;
                while (LairGrowth.survey(level, t.data, lair, nest).standing() < 48) {
                    t.assertTrue(LairGrowth.step(level, t.data, lair, nest) == LairGrowth.Result.GREW, "the nest stopped growing");
                }
                step(t, p2 + LairRules.PERIOD, DAY);
                t.assertTrue(lair.lairCap == 9 && lair.lairMobs.size() == 4, "with a working nest the cap is " + lair.lairCap);
                int[] cell = LairPlans.spawnCell();
                BlockPos inside = nest.origin.offset(cell[0], cell[1], cell[2]);
                int energy = lair.lairEnergy;
                step(t, p2 + LairRules.PULSE, DAY);
                List<Mob> out = new ArrayList<>();
                for (UUID u : List.copyOf(lair.lairMobs)) {
                    if (!known.contains(u) && level.getEntity(u) instanceof Mob m) {
                        out.add(m);
                    }
                }
                t.assertTrue(lair.lairMobs.size() == 5 && out.size() == 1 && out.get(0).blockPosition().equals(inside)
                                && lair.lairEnergy == energy + LairRules.GAIN_DAY - LairRules.cost(LairRuntime.kindOf(out.get(0))),
                        "under the cap of 9: " + lair.lairMobs.size() + " monsters, the new one at "
                                + (out.isEmpty() ? "-" : out.get(0).blockPosition().toShortString()) + " (the nest's spawn cell "
                                + inside.toShortString() + "), energy " + lair.lairEnergy);
                t.succeed();
            }));
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    /**
     * The blocks of the lair's spire standing now, 0 with no spire: what its growth has cost, {@link LairRules#BLOCK_COST}
     * each (a test hall's roof is whole, so the spire has no roots).
     */
    static int spireBlocks(GameTestBases.Handle t) {
        LairBuilding spire = LairGrowth.building(t.base, LairView.SPIRE);
        return spire == null ? 0 : LairGrowth.survey(t.helper.getLevel(), t.data, t.base, spire).standing();
    }

    // ------------------------------------------------------------------ GameTest 11

    /**
     * lair_energy.md 7.2 test 11: a person's death on the lair's ground (10 blocks from the centre) gives 10 at once,
     * whoever killed them, once; a player's death counts as an NPC's. A generic kill gives nothing. A lair monster that
     * kills a person with the lair's centre 60 blocks away carries 10, given only when the centre is back within 28 of it;
     * a carrier that dies first gives nothing. A skeleton's arrow is its shooter's kill (carried); a shooter that is dying
     * carries nothing; an NPC's own shot is nobody's of the lair.
     */
    @GameTest(template = "platform", timeoutTicks = 60, batch = "lair_kill")
    public static void aDeathOnTheGroundFeedsTheLairAndAKillIsCarriedHome(GameTestHelper h) {
        GameTestBases.Handle t = GameTestBases.registerLair(h, CENTRE, 60);
        try {
            ServerLevel level = h.getLevel();
            BaseState lair = t.base;
            BlockPos home = lair.center, away = home.offset(60, 0, 0);
            long q = quietTick(level.getGameTime());
            // a death on the ground, killed by a wild zombie
            Zombie wild = t.track(h.spawn(EntityType.ZOMBIE, new BlockPos(4, 2, 20)));
            wild.setNoAi(true);
            FactionNpc a = person(t, ENEMY, 22, 12);
            killBy(a, level.damageSources().mobAttack(wild));
            t.assertTrue(!a.isAlive(), "precondition: the soldier did not die");
            t.assertTrue(lair.lairEnergy == LairRules.KILL_ENERGY, "a death 10 blocks from the centre gave " + lair.lairEnergy);
            step(t, q, DAY);
            t.assertTrue(lair.lairEnergy == LairRules.KILL_ENERGY, "the death on the ground was given again: " + lair.lairEnergy);
            // a player's death on the ground is a person's (the hook as FCEvents.onDeath calls it; equal treatment)
            ServerPlayer player = HeroAbilityGameTests.player(t, 20, 18, ENEMY, 20);
            t.assertTrue(LairEnergy.onDeath(level, player, level.damageSources().mobAttack(wild)) == lair
                    && lair.lairEnergy == 2 * LairRules.KILL_ENERGY, "a player's death on the ground gave " + (lair.lairEnergy - 10));
            // a generic kill on the ground gives nothing
            FactionNpc b = person(t, ENEMY, 22, 14);
            genericKill(b);
            t.assertTrue(!b.isAlive() && lair.lairEnergy == 2 * LairRules.KILL_ENERGY, "a generic kill on the ground gave energy: "
                    + lair.lairEnergy);
            int energy = lair.lairEnergy;
            // a kill made away is carried home
            Mob z = monster(t, EntityType.ZOMBIE, 10, 10);
            lair.center = away;
            FactionNpc c = person(t, ENEMY, 20, 4);
            killBy(c, level.damageSources().mobAttack(z));
            t.assertTrue(!c.isAlive() && LairEnergy.carried(z) == LairRules.KILL_ENERGY && lair.lairEnergy == energy,
                    "a kill away: the monster carries " + LairEnergy.carried(z) + " and the lair has " + lair.lairEnergy);
            step(t, q + LairRules.PULSE, DAY);
            t.assertTrue(lair.lairEnergy == energy && LairEnergy.carried(z) == LairRules.KILL_ENERGY,
                    "the kill was given while the carrier was away: the lair has " + lair.lairEnergy + ", the monster carries "
                            + LairEnergy.carried(z));
            lair.center = home;
            step(t, q + 2L * LairRules.PULSE, DAY);
            t.assertTrue(lair.lairEnergy == energy + LairRules.KILL_ENERGY && LairEnergy.carried(z) == 0,
                    "the carrier came home: the lair has " + lair.lairEnergy + ", the monster carries " + LairEnergy.carried(z));
            step(t, q + 3L * LairRules.PULSE, DAY);
            t.assertTrue(lair.lairEnergy == energy + LairRules.KILL_ENERGY, "the carried kill was given twice: " + lair.lairEnergy);
            energy = lair.lairEnergy;
            // a carrier that dies away gives nothing
            lair.center = away;
            Mob z2 = monster(t, EntityType.ZOMBIE, 14, 10);
            FactionNpc d = person(t, ENEMY, 20, 6);
            killBy(d, level.damageSources().mobAttack(z2));
            t.assertTrue(LairEnergy.carried(z2) == LairRules.KILL_ENERGY, "the second carrier carries " + LairEnergy.carried(z2));
            genericKill(z2);
            lair.center = home;
            step(t, q + 4L * LairRules.PULSE, DAY);
            t.assertTrue(!z2.isAlive() && lair.lairEnergy == energy, "a carrier that died away gave its kill: " + lair.lairEnergy);
            // arrows: a skeleton's shot is its kill; a dying shooter carries nothing; an NPC's shot is nobody's of the lair
            lair.center = away;
            Skeleton s = (Skeleton) monster(t, EntityType.SKELETON, 10, 14);
            FactionNpc e = person(t, ENEMY, 20, 8);
            killBy(e, shot(s));
            t.assertTrue(!e.isAlive() && LairEnergy.carried(s) == LairRules.KILL_ENERGY, "a skeleton's arrow kill: it carries "
                    + LairEnergy.carried(s));
            Skeleton dying = (Skeleton) monster(t, EntityType.SKELETON, 14, 14);
            genericKill(dying);
            FactionNpc f = person(t, ENEMY, 20, 10);
            killBy(f, shot(dying));
            t.assertTrue(!f.isAlive() && LairEnergy.carried(dying) == 0, "a dying skeleton's arrow kill is carried: "
                    + LairEnergy.carried(dying));
            FactionNpc archer = person(t, OTHER, 4, 4);
            FactionNpc g = person(t, ENEMY, 20, 12);
            killBy(g, shot(archer));
            t.assertTrue(!g.isAlive() && LairEnergy.carried(archer) == 0 && lair.lairEnergy == energy,
                    "an NPC's shot fed the lair: it has " + lair.lairEnergy);
            lair.center = home;
            step(t, q + 5L * LairRules.PULSE, DAY);
            t.assertTrue(lair.lairEnergy == energy + LairRules.KILL_ENERGY && LairEnergy.carried(s) == 0,
                    "the skeleton came home: the lair has " + lair.lairEnergy);
            t.succeed();
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    // ------------------------------------------------------------------ GameTest 13 (its energy part)

    /**
     * lair_energy.md 7.2 test 13, its T2, T3 and T4 parts: a save and load keeps the energy, when the lair was last
     * threatened, its monsters, its buildings (the spire with a root in a roof hole, a finished nest with roots: each the
     * same building, {@code complete} kept, each plan the same record and the same planned cells) and its barren quadrants
     * with the time each is left alone until; a building's record lost from a save is made again from the building at load.
     * A lair saved before the energy (no such keys) loads with 0 energy, never threatened, no buildings (a {@code hollow_}
     * record left with no building is dropped) and no barren quadrant, and keeps its monsters and cap. What a monster
     * carries home is in its own data and saved with it.
     */
    @GameTest(template = "platform", timeoutTicks = 20, batch = "lair_save")
    public static void lairEnergySavesAndOldSavesLoad(GameTestHelper h) {
        GameTestBases.Handle t = GameTestBases.registerLair(h, CENTRE, 20);
        try {
            ServerLevel level = h.getLevel();
            BaseState lair = t.base;
            Mob z = monster(t, EntityType.ZOMBIE, 10, 10);
            Mob s = monster(t, EntityType.SKELETON, 14, 10);
            lair.lairEnergy = 137;
            lair.lastThreatAt = 4242L;
            lair.lairCap = 7;
            // its buildings (task T3): the spire with a root in a roof hole under its plinth, and a finished nest with roots
            // (the platform's quadrants: inner edge 8, ground 17)
            lair.testGround = new int[] {8, 17};
            level.setBlock(lair.center.offset(1, LairPlans.ROOF_Y, 0), Blocks.AIR.defaultBlockState(), 3);
            LairBuilding spire = LairBuildings.spire(level, lair);
            int[] roots = new int[LairRules.NEST_SIZE * LairRules.NEST_SIZE];
            roots[0] = 2;
            roots[12] = 1;
            LairBuilding nest = LairBuilding.nest(LairRules.Quadrant.NW, lair.center.offset(-12, 0, -12),
                    LairRules.mouth(LairRules.Quadrant.NW, new LairRules.Origin(-12, -12)), roots);
            t.assertTrue(spire.roots[2 * 3 + 1] == 1 && java.util.Arrays.stream(spire.roots).sum() == 1
                            && LairGrowth.begin(t.data, lair, spire) && LairGrowth.begin(t.data, lair, nest),
                    "the buildings were not begun: spire roots " + java.util.Arrays.toString(spire.roots));
            nest.complete = true;
            // barren quadrants (task T4): until when each is left alone
            lair.barrenQuadrants.put(LairRules.Quadrant.NE, 123456L);
            lair.barrenQuadrants.put(LairRules.Quadrant.SW, 98765L);
            t.assertTrue(lair.planIndex().size() == LairPlans.SPIRE_BLOCKS + 1 + LairPlans.NEST_BLOCKS + 3,
                    "the lair's plan has " + lair.planIndex().size() + " cells");
            CompoundTag saved = lair.save(level.registryAccess());
            BaseState back = BaseState.load(saved, level.registryAccess());
            t.assertTrue(back.lairEnergy == 137 && back.lastThreatAt == 4242L && back.lairCap == 7
                            && back.lairMobs.equals(lair.lairMobs) && back.kind == BaseState.Kind.LAIR,
                    "a save and load: energy " + back.lairEnergy + ", threatened at " + back.lastThreatAt + ", cap " + back.lairCap
                            + ", monsters " + back.lairMobs.size());
            t.assertTrue(back.lairBuildings.size() == 2 && back.lairBuildings.get(0).same(spire) && back.lairBuildings.get(1).same(nest)
                            && back.lairBuildings.get(1).complete && !back.lairBuildings.get(0).complete && back.testGround == null,
                    "the buildings after a save and load: " + back.lairBuildings);
            t.assertTrue(back.structures.size() == 2 && LairBuildings.matches(record(back, LairView.SPIRE), spire)
                            && LairBuildings.matches(record(back, nest.name()), nest) && back.planIndex().equals(lair.planIndex()),
                    "the plans after a save and load: " + back.structures.size() + " records, " + back.planIndex().size() + " cells");
            t.assertTrue(back.barrenQuadrants.equals(lair.barrenQuadrants) && back.nestSite == null,
                    "the barren quadrants after a save and load: " + back.barrenQuadrants);
            // a building's record lost from the save is made again from the building
            List<com.factionclash.campaign.StructureRecord> records = new ArrayList<>(lair.structures);
            lair.structures.removeIf(r -> LairView.SPIRE.equals(r.name));
            lair.invalidatePlanIndex();
            BaseState mended = BaseState.load(lair.save(level.registryAccess()), level.registryAccess());
            lair.structures.clear();
            lair.structures.addAll(records);
            lair.invalidatePlanIndex();
            t.assertTrue(LairBuildings.matches(record(mended, LairView.SPIRE), spire) && mended.planIndex().equals(lair.planIndex()),
                    "a lost spire record was not made again at load");
            CompoundTag old = saved.copy();
            old.remove("lairEnergy");
            old.remove("lastThreatAt");
            old.remove("lairBuildings");
            old.remove("barrenQuadrants");
            BaseState before = BaseState.load(old, level.registryAccess());
            t.assertTrue(before.lairEnergy == 0 && before.lastThreatAt == 0 && before.lairCap == 7
                            && before.lairMobs.equals(lair.lairMobs) && before.lairMobs.contains(z.getUUID()) && before.lairMobs.contains(s.getUUID()),
                    "an old save: energy " + before.lairEnergy + ", threatened at " + before.lastThreatAt + ", cap " + before.lairCap
                            + ", monsters " + before.lairMobs.size());
            t.assertTrue(before.lairBuildings.isEmpty() && before.structures.stream().noneMatch(LairBuildings::lairRecord)
                            && before.planIndex().isEmpty() && before.barrenQuadrants.isEmpty(),
                    "an old save: " + before.lairBuildings.size() + " buildings, " + before.structures.size() + " records, barren "
                            + before.barrenQuadrants);
            // what a monster carries is saved with it
            z.getPersistentData().putInt(LairEnergy.CARRIED_TAG, 20);
            CompoundTag mob = new CompoundTag();
            z.save(mob);
            Entity loaded = EntityType.loadEntityRecursive(mob, level, x -> x);
            t.assertTrue(loaded != null && LairEnergy.carried(loaded) == 20 && loaded.getPersistentData().getInt(BaseBuilder.LAIR_TAG) == lair.id,
                    "a monster's carried kill was not saved with it");
            t.succeed();
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    // ------------------------------------------------------------------ GameTest 14

    /**
     * lair_energy.md 7.2 test 14 (written in T2; T4, T5 and T6 extend it): with {@code war.lairEnergy} false the lair is
     * the one of before. A missing monster is replaced for free on a spawn tick, nothing is gathered (no pulse, no kill
     * energy, nothing carried or given home), the cap grows by one a day, the raid senses a settlement within 300
     * blocks and none beyond (checked at the launch, then ended), and nothing grows (task T3: a begun spire stays bare
     * and costs nothing). Task T4: no nest site is searched for and no nest begun though its quadrants have room, and
     * its step forces only its hall's box (the ground's ring released). Task T5: the sense stays the 300 of before,
     * measured in 3D (a settlement 290 blocks off but 80 above, 300.8 away, is not sensed), and no spire changes it: with
     * a spire's column of 11 grown while the key was on for a moment (151 under the energy rules) the lair still raids the
     * settlement at 290 ({@code skyAccess}: the column stands above the template). Task T6: nothing threatens it (an enemy
     * soldier hurting one of its monsters on its ground, and killing another there, leave {@code lastThreatAt} at 0), it
     * makes no choice, and its raid party is the first max(2, half) of its monsters in the roll call's order: of 2 zombies
     * and 2 skeletons, the roll call reading the zombies first, both zombies go (the energy rules would send a zombie and a
     * skeleton).
     */
    @GameTest(template = "platform", timeoutTicks = 40, batch = "lair_off", skyAccess = true)
    public static void lairEnergyOffIsTodaysLair(GameTestHelper h) {
        boolean was = FCConfig.LAIR_ENERGY.get();
        GameTestBases.Handle t = GameTestBases.registerLair(h, CENTRE, 40);
        t.onCleanup(() -> FCConfig.LAIR_ENERGY.set(was));
        FCConfig.LAIR_ENERGY.set(false);
        try {
            ServerLevel level = h.getLevel();
            BaseState lair = t.base;
            BlockPos home = lair.center, away = home.offset(60, 0, 0);
            Mob z = monster(t, EntityType.ZOMBIE, 10, 10);
            monster(t, EntityType.ZOMBIE, 14, 10);
            monster(t, EntityType.SKELETON, 10, 14);
            Set<UUID> known = new HashSet<>(lair.lairMobs);
            lair.lairEnergy = 50;
            lair.testGround = new int[] {8, 17}; // the platform's quadrants: room for a nest, which the lair of before never grows
            // a free monster on the spawn tick, at night: no pulse, nothing paid
            long p = pulseTick(level.getGameTime());
            LairRuntime.step(level, t.data, lair, p, NIGHT);
            List<Mob> fresh = settleNew(t, known, new java.util.ArrayDeque<>(List.of(new BlockPos(13, 2, 16))));
            t.assertTrue(lair.lairMobs.size() == 4 && fresh.size() == 1 && lair.lairEnergy == 50,
                    "with war.lairEnergy false: " + lair.lairMobs.size() + " monsters and " + lair.lairEnergy + " energy after a spawn tick");
            // only the hall's box forced (task T4), the ground's ring released; no site searched, no nest
            t.assertTrue(ChunkLoading.forcedChunks(lair).equals(ChunkLoading.boxChunks(lair)) && Boolean.FALSE.equals(lair.forcedGround),
                    "with war.lairEnergy false the lair forces " + ChunkLoading.forcedChunks(lair).size() + " chunks ("
                            + ChunkLoading.boxChunks(lair).size() + ", its box)");
            // no kill energy, nothing carried, nothing given home
            FactionNpc a = person(t, ENEMY, 22, 12);
            killBy(a, level.damageSources().mobAttack(z));
            t.assertTrue(!a.isAlive() && lair.lairEnergy == 50 && LairEnergy.carried(z) == 0,
                    "with war.lairEnergy false a death on the ground gave " + (lair.lairEnergy - 50));
            lair.center = away;
            FactionNpc b = person(t, ENEMY, 20, 4);
            killBy(b, level.damageSources().mobAttack(z));
            lair.center = home;
            t.assertTrue(!b.isAlive() && LairEnergy.carried(z) == 0, "with war.lairEnergy false a kill away is carried");
            z.getPersistentData().putInt(LairEnergy.CARRIED_TAG, LairRules.KILL_ENERGY); // (carried from before the switch)
            long q = quietTick(level.getGameTime());
            LairRuntime.step(level, t.data, lair, q, NIGHT);
            t.assertTrue(lair.lairEnergy == 50, "with war.lairEnergy false a carried kill was given home: " + lair.lairEnergy);
            // the cap by days
            lair.lastLairGrowth = q + LairRules.PULSE - 24000;
            LairRuntime.step(level, t.data, lair, q + LairRules.PULSE, DAY);
            t.assertTrue(lair.lairCap == 6 && lair.lairMobs.size() == 4, "with war.lairEnergy false, a day on: cap " + lair.lairCap
                    + ", " + lair.lairMobs.size() + " monsters");
            // the 300-block sense: a settlement at 290 is raided, one at 310 is not
            BaseState town = new BaseState();
            town.faction = ENEMY;
            town.kind = BaseState.Kind.SETTLEMENT;
            town.center = home.offset(290, 0, 0);
            town.points.put(BaseState.HEART, town.center);
            town.name = "Lair test settlement";
            t.data.addBase(town);
            t.onCleanup(() -> t.data.bases.remove(town.id));
            long r = q + 2L * LairRules.PULSE;
            lair.lastLairRaid = r - FCConfig.LAIR_RAID_INTERVAL_TICKS.get();
            stepAlone(t, town, r);
            List<Mob> raiders = new ArrayList<>();
            for (UUID u : lair.lairMobs) {
                if (level.getEntity(u) instanceof Mob m && m.getPersistentData().getInt("factionclash_raid") == town.id + 1) {
                    raiders.add(m);
                }
            }
            t.assertTrue(lair.lairRaidTarget == town.id && raiders.size() == 2, "a settlement 290 blocks off: raid target "
                    + lair.lairRaidTarget + " (" + town.id + " expected) with " + raiders.size() + " raiders");
            LairRuntime.endRaid(t.data, lair, raiders);
            t.assertTrue(lair.lairRaidTarget == -1 && raiders.stream().noneMatch(m -> m.getPersistentData().contains("factionclash_raid")),
                    "the raid did not end");
            town.center = home.offset(310, 0, 0);
            town.points.put(BaseState.HEART, town.center);
            long r2 = r + LairRules.PULSE + LairRules.PERIOD;
            lair.lastLairRaid = r2 - FCConfig.LAIR_RAID_INTERVAL_TICKS.get();
            stepAlone(t, town, r2);
            t.assertTrue(lair.lairRaidTarget == -1, "a settlement 310 blocks off was sensed: raid target " + lair.lairRaidTarget);
            // in 3D, as before (task T5): 290 blocks off but 80 above is 300.8 away
            town.center = home.offset(290, 80, 0);
            town.points.put(BaseState.HEART, town.center);
            long r3 = r2 + LairRules.PULSE + LairRules.PERIOD;
            lair.lastLairRaid = r3 - FCConfig.LAIR_RAID_INTERVAL_TICKS.get();
            stepAlone(t, town, r3);
            t.assertTrue(lair.lairRaidTarget == -1 && LairRuntime.senseRange(level, lair) == LairRuntime.OLD_SENSE,
                    "with war.lairEnergy false a settlement 290 blocks off and 80 above was sensed (raid target " + lair.lairRaidTarget
                            + "), or the sense reads " + LairRuntime.senseRange(level, lair));
            // no growth (task T3): a spire begun with the key off grows nothing and costs nothing
            LairBuilding spire = LairBuildings.spire(level, lair);
            int energy = lair.lairEnergy;
            t.assertTrue(LairGrowth.begin(t.data, lair, spire), "the spire was not begun");
            LairGrowth.Result grew = LairGrowth.step(level, t.data, lair, spire);
            t.assertTrue(grew == LairGrowth.Result.OFF && level.getBlockState(lair.center.offset(0, LairPlans.PLINTH_Y, 0)).isAir()
                    && lair.lairEnergy == energy, "with war.lairEnergy false the spire grew: " + grew + ", energy " + lair.lairEnergy);
            t.assertTrue(lair.lairBuildings.size() == 1 && lair.nestSite == null && lair.barrenQuadrants.isEmpty() && lair.lairDecision == null,
                    "with war.lairEnergy false the lair looked for a nest's site or chose: " + lair.lairBuildings.size() + " buildings, site "
                            + lair.nestSite + ", barren " + lair.barrenQuadrants + ", decision " + lair.lairDecision);
            // a spire with a column of 11, grown while the key was on for a moment (task T5): with the key off again the
            // sense is still 300, and the settlement at 290 is raided
            LairSpireGameTests.clearSky(level, home);
            FCConfig.LAIR_ENERGY.set(true);
            lair.lairEnergy = 100;
            for (int i = 0; i < 24; i++) {
                LairGrowth.step(level, t.data, lair, spire);
            }
            int column = LairGrowth.survey(level, t.data, lair, spire).column();
            int onRange = LairRuntime.senseRange(level, lair);
            FCConfig.LAIR_ENERGY.set(false);
            town.center = home.offset(290, 0, 0);
            town.points.put(BaseState.HEART, town.center);
            long r4 = r3 + LairRules.PULSE + LairRules.PERIOD;
            lair.lastLairRaid = r4 - FCConfig.LAIR_RAID_INTERVAL_TICKS.get();
            stepAlone(t, town, r4);
            List<Mob> again = new ArrayList<>();
            for (UUID u : lair.lairMobs) {
                if (level.getEntity(u) instanceof Mob m && m.getPersistentData().getInt("factionclash_raid") == town.id + 1) {
                    again.add(m);
                }
            }
            t.assertTrue(column == 11 && onRange == 151 && LairRuntime.senseRange(level, lair) == LairRuntime.OLD_SENSE
                            && lair.lairRaidTarget == town.id && again.size() == 2,
                    "with war.lairEnergy false and a spire's column of " + column + " (" + onRange + " with the key on): sense "
                            + LairRuntime.senseRange(level, lair) + ", raid target " + lair.lairRaidTarget + " with " + again.size() + " raiders");
            LairRuntime.endRaid(t.data, lair, again);
            // task T6: no threat, from a fight on the ground or a monster's death there
            FactionNpc foe = person(t, ENEMY, 20, 12);
            z.invulnerableTime = 0;
            z.hurt(level.damageSources().mobAttack(foe), 1.0F);
            t.assertTrue(z.getLastHurtByMob() == foe, "precondition: the soldier's blow is not the monster's last hurt");
            long tq = r4 + LairRules.PERIOD;
            stepAlone(t, town, tq);
            Mob victim = null;
            for (UUID u : lair.lairMobs) {
                if (level.getEntity(u) instanceof Mob m && m != z) {
                    victim = m;
                }
            }
            t.assertTrue(victim != null && FactionDirector.atLair(lair, victim.blockPosition()), "precondition: no other monster on the ground");
            killBy(victim, level.damageSources().mobAttack(foe));
            t.assertTrue(lair.lastThreatAt == 0 && !victim.isAlive() && lair.lairDecision == null,
                    "with war.lairEnergy false a fight or a death on the ground threatened the lair (" + lair.lastThreatAt
                            + ") or it chose: " + lair.lairDecision);
            // the raid party of before: the first two in the roll call's order, two zombies
            for (UUID u : List.copyOf(lair.lairMobs)) {
                if (level.getEntity(u) instanceof Mob m) {
                    m.discard();
                }
            }
            lair.lairMobs.clear();
            long seed = java.util.concurrent.ThreadLocalRandom.current().nextLong();
            int[][] at = {{10, 10}, {14, 10}, {10, 14}, {14, 14}};
            for (int i = 0; i < at.length; i++) {
                monsterAt(t, i < 2 ? EntityType.ZOMBIE : EntityType.SKELETON, at[i][0], at[i][1], seed, i + 1);
            }
            List<UUID> rollCall = List.copyOf(lair.lairMobs);
            List<LairRules.Kind> order = new ArrayList<>();
            for (UUID u : rollCall) {
                order.add(level.getEntity(u) instanceof Mob m ? LairRuntime.kindOf(m) : null);
            }
            t.assertTrue(order.equals(List.of(LairRules.Kind.ZOMBIE, LairRules.Kind.ZOMBIE, LairRules.Kind.SKELETON, LairRules.Kind.SKELETON)),
                    "precondition: the roll call reads the monsters as " + order);
            long r5 = tq + LairRules.PERIOD;
            lair.lastLairRaid = r5 - FCConfig.LAIR_RAID_INTERVAL_TICKS.get();
            stepAlone(t, town, r5);
            Set<UUID> party = new HashSet<>();
            List<Mob> raidersOff = new ArrayList<>();
            for (UUID u : lair.lairMobs) {
                if (level.getEntity(u) instanceof Mob m && m.getPersistentData().getInt("factionclash_raid") == town.id + 1) {
                    party.add(u);
                    raidersOff.add(m);
                }
            }
            t.assertTrue(lair.lairRaidTarget == town.id && party.equals(Set.of(rollCall.get(0), rollCall.get(1))),
                    "with war.lairEnergy false the raid party is " + raidersOff.stream().map(m -> LairRuntime.kindOf(m) + " "
                            + rollCall.indexOf(m.getUUID())).toList() + " (the first two in the roll call, two zombies, expected)");
            LairRuntime.endRaid(t.data, lair, raidersOff);
            t.succeed();
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    /** The record named {@code name} in the base's plan, or null. */
    static com.factionclash.campaign.StructureRecord record(BaseState b, String name) {
        for (com.factionclash.campaign.StructureRecord r : b.structures) {
            if (name.equals(r.name)) {
                return r;
            }
        }
        return null;
    }

    /**
     * The lair's step at {@code tick} (by day) with no settlement in the world but {@code town}: another test's base may
     * still be registered (platforms stand about 29 blocks apart, well within the raid's 300), so for this one call every
     * other settlement record is set aside and then put back, in the same order, before anything else runs.
     */
    private static void stepAlone(GameTestBases.Handle t, BaseState town, long tick) {
        java.util.Map<Integer, BaseState> all = new java.util.LinkedHashMap<>(t.data.bases);
        t.data.bases.values().removeIf(b -> b != town && b.isSettlement());
        try {
            LairRuntime.step(t.helper.getLevel(), t.data, t.base, tick, DAY);
        } finally {
            t.data.bases.clear();
            t.data.bases.putAll(all);
        }
    }
}
