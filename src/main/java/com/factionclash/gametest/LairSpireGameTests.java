package com.factionclash.gametest;

import com.factionclash.FactionClash;
import com.factionclash.campaign.BaseState;
import com.factionclash.campaign.BaseWatch;
import com.factionclash.campaign.LairBuilding;
import com.factionclash.campaign.LairEnergy;
import com.factionclash.campaign.LairGrowth;
import com.factionclash.campaign.LairRuntime;
import com.factionclash.config.FCConfig;
import com.factionclash.logic.campaign.LairPlans;
import com.factionclash.logic.campaign.LairPolicy;
import com.factionclash.logic.campaign.LairRules;
import com.factionclash.logic.campaign.LairView;
import com.factionclash.logic.campaign.ReconWatch;
import com.factionclash.npc.FactionNpc;
import com.factionclash.structure.LairBuildings;
import com.factionclash.structure.LairBuildings.Placed;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * The Hollow's watch spire and its sense in the game ({@code docs/design/lair_energy.md} 3.2.1, 3.4 and 7.2, task T5):
 * GameTests 2, 3 and 4; test 14's key-off sense is in {@link LairGameTests}. Each test builds a real lair hall on the
 * platform ({@link GameTestBases#registerLair}) and calls the lair's step itself ({@link LairGameTests#step}, with every
 * other base set aside), with {@code skyAccess} (the crown stands 38 above the floor, above the template). Nothing
 * marches: a raid is checked at its launch and ended in the same tick. The fake settlements are records only (a centre
 * and a heart).
 */
@GameTestHolder(FactionClash.MODID)
@PrefixGameTestTemplate(false)
public final class LairSpireGameTests {
    private LairSpireGameTests() {
    }

    /**
     * Clears the air over the hall's roof where the spire grows: the GameTest world is kept from one run to the next, and a
     * run stopped in the middle of a test leaves what grew above the template.
     */
    static void clearSky(ServerLevel level, BlockPos heart) {
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                for (int y = LairPlans.PLINTH_Y; y <= LairPlans.CROWN_Y; y++) {
                    BlockPos p = heart.offset(x, y, z);
                    if (!level.getBlockState(p).isAir()) {
                        level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                    }
                }
            }
        }
    }

    /** The spire's planned cells (roots aside) standing now, by part. */
    static Map<LairPlans.Part, Integer> standing(ServerLevel level, LairBuilding spire) {
        Map<LairPlans.Part, Integer> out = new EnumMap<>(LairPlans.Part.class);
        for (LairPlans.Part part : new LairPlans.Part[]{LairPlans.Part.PLINTH, LairPlans.Part.COLUMN, LairPlans.Part.RIB, LairPlans.Part.CROWN}) {
            out.put(part, 0);
        }
        for (Placed c : LairBuildings.cells(spire)) {
            if (c.counts() && level.getBlockState(c.pos()).is(c.state().getBlock())) {
                out.merge(c.part(), 1, Integer::sum);
            }
        }
        return out;
    }

    /** The column cell at {@code height} (1 to 32) over {@code heart}. */
    static BlockPos column(BlockPos heart, int height) {
        return heart.offset(0, LairPlans.COLUMN_BOTTOM + height - 1, 0);
    }

    /**
     * A garrison of {@link LairRules#MIN_HOME} monsters for the lair (2 zombies and 2 skeletons, held still in the hall), so
     * that its choice does not buy monsters first (rule 2, task T6) while it stays under its cap of 5. Returns them.
     */
    static List<Mob> garrison(GameTestBases.Handle t) {
        List<Mob> out = new ArrayList<>();
        int[][] at = {{10, 10}, {14, 10}, {10, 14}, {16, 10}};
        for (int i = 0; i < at.length; i++) {
            out.add(LairGameTests.monster(t, i % 2 == 0 ? EntityType.ZOMBIE : EntityType.SKELETON, at[i][0], at[i][1]));
        }
        return out;
    }

    /** The lair's step at {@code tick} by day with no settlement in the campaign; 1 when the step was a pulse, else 0. */
    static int stepUnsensed(GameTestBases.Handle t, long tick) {
        LairGameTests.step(t, tick, LairGameTests.DAY, false);
        return LairRules.onPulse(tick) ? 1 : 0;
    }

    /** A settlement's record only (a centre and a heart, no blocks), {@code dx}, {@code dz} from the lair's centre. */
    static BaseState town(GameTestBases.Handle t, int dx, int dz, boolean fallen) {
        BaseState b = new BaseState();
        b.id = GameTestBases.testId();
        b.faction = LairGameTests.ENEMY;
        b.kind = BaseState.Kind.SETTLEMENT;
        b.center = t.base.center.offset(dx, 0, dz);
        b.points.put(BaseState.HEART, b.center);
        b.name = "Spire test settlement";
        b.destroyed = fallen;
        t.data.bases.put(b.id, b);
        t.onCleanup(() -> t.data.bases.remove(b.id));
        return b;
    }

    // ------------------------------------------------------------------ GameTest 2

    /**
     * lair_energy.md 7.2 test 2: with 60 energy, a garrison of 4 under its cap of 5 (task T6: with fewer than 4 it would
     * buy monsters first, rule 2) and no settlement in the campaign the lair grows its spire on its own (rule 4, "seek"),
     * one block a period, and buys nothing. After 5 steps exactly the first 5 plan cells stand, the plinth's middle first; after
     * 24 the plinth (9), the column to 8, its four ribs and 3 more column blocks: the column holds 11 and the sense reads
     * 151 (96 + 5 x 11). The energy has gone down by 2 a block, net of the pulses. A focused recon's sample of the lair from
     * its north gap's axis sees the same grid points before and after (the spire stands on the roof's middle, over no
     * sight line). Variants: with a hole in the roof under the plinth the spire is begun with a root there, which grows
     * first; with someone's dirt in column cell 3 the column grows on above it, and the dirt counts for nothing.
     */
    @GameTest(template = "platform", timeoutTicks = 100, batch = "lair_spire_grow", skyAccess = true)
    public static void aSpireGrowsBlockByBlockOnTheRoof(GameTestHelper h) {
        GameTestBases.Handle t = GameTestBases.registerLair(h, LairGameTests.CENTRE, 100);
        try {
            ServerLevel level = h.getLevel();
            BaseState lair = t.base;
            BlockPos heart = lair.center;
            BlockPos hole = heart.offset(1, LairPlans.ROOF_Y, 1), dirt = column(heart, 3);
            t.onCleanup(() -> {
                level.setBlock(dirt, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                level.setBlock(hole, Blocks.COBBLESTONE.defaultBlockState(), Block.UPDATE_CLIENTS);
            });
            clearSky(level, heart);
            lair.lastLairRaid = Long.MAX_VALUE / 4;
            garrison(t);
            int base = FCConfig.LAIR_DETECT_BASE.get();
            t.assertTrue(LairEnergy.enabled() && base == LairRules.DEFAULT_DETECT_BASE && LairRuntime.senseRange(level, lair) == base
                            && !level.getBlockState(hole).isAir(),
                    "precondition: war.lairEnergy off, war.lairDetectBase changed (" + base + "), a lair with no spire senses "
                            + LairRuntime.senseRange(level, lair) + ", or its roof has a hole");
            // a recon scout on the north gap's axis, 11 blocks out
            FactionNpc scout = LairGameTests.person(t, LairGameTests.ENEMY, 12, 1);
            ReconWatch.Sample before = BaseWatch.reconSample(level, scout, lair, level.getGameTime());
            t.assertTrue(before != null && before.mask() != 0, "precondition: the scout sees none of the lair's grid: " + before);
            lair.lairEnergy = 60;
            long p = LairGameTests.pulseTick(level.getGameTime());
            int pulses = 0;
            for (int i = 0; i < 5; i++) {
                pulses += stepUnsensed(t, p + i * LairRules.PERIOD);
            }
            LairBuilding spire = LairGrowth.building(lair, LairView.SPIRE);
            t.assertTrue(spire != null && spire.origin.equals(heart), "the lair with nothing to sense did not begin its spire: " + lair.lairBuildings);
            List<Placed> cells = LairBuildings.cells(spire);
            int stand = 0;
            boolean firstFive = cells.get(0).pos().equals(heart.offset(0, LairPlans.PLINTH_Y, 0));
            for (int i = 0; i < cells.size(); i++) {
                boolean up = level.getBlockState(cells.get(i).pos()).is(cells.get(i).state().getBlock());
                stand += up ? 1 : 0;
                if (i < 5) {
                    firstFive &= up && cells.get(i).part() == LairPlans.Part.PLINTH;
                }
            }
            t.assertTrue(stand == 5 && firstFive && lair.lairDecision != null && lair.lairDecision.rule() == 4
                            && LairPolicy.SEEK.equals(lair.lairDecision.reason()),
                    "after 5 steps: " + stand + " spire blocks stand (the first 5 of the plinth, its middle first: " + firstFive
                            + "), decision " + lair.lairDecision);
            for (int i = 5; i < 24; i++) {
                pulses += stepUnsensed(t, p + i * LairRules.PERIOD);
            }
            Map<LairPlans.Part, Integer> by = standing(level, spire);
            LairGrowth.Survey s = LairGrowth.survey(level, t.data, lair, spire);
            boolean columnUp = true;
            for (int k = 1; k <= 11; k++) {
                columnUp &= level.getBlockState(column(heart, k)).is(Blocks.BONE_BLOCK);
            }
            t.assertTrue(by.get(LairPlans.Part.PLINTH) == 9 && by.get(LairPlans.Part.COLUMN) == 11 && by.get(LairPlans.Part.RIB) == 4
                            && by.get(LairPlans.Part.CROWN) == 0 && columnUp && level.getBlockState(column(heart, 12)).isAir()
                            && s.standing() == 24 && s.column() == 11,
                    "after 24 steps: " + by + " (the column's first 11 standing: " + columnUp + "), " + s);
            int range = LairRuntime.senseRange(level, lair);
            t.assertTrue(range == base + LairRules.DETECT_PER_BLOCK * 11, "a column of 11 senses " + range + ", not " + (base + 55));
            int expected = 60 + pulses * LairRules.GAIN_DAY - 24 * LairRules.BLOCK_COST;
            t.assertTrue(lair.lairEnergy == expected && lair.lairMobs.size() == LairRules.MIN_HOME,
                    "24 blocks and " + pulses + " pulses left " + lair.lairEnergy + " energy, not " + expected + ", and "
                            + lair.lairMobs.size() + " monsters");
            ReconWatch.Sample after = BaseWatch.reconSample(level, scout, lair, level.getGameTime());
            t.assertTrue(after != null && after.mask() == before.mask(), "the spire changed what the scout sees of the lair's grid: "
                    + Integer.toBinaryString(before.mask()) + " before, " + (after == null ? "none" : Integer.toBinaryString(after.mask())) + " after");
            // a roof hole under the plinth: the spire is begun with a root there, and the root grows first
            GameTestBases.unbuild(level, lair);
            level.setBlock(hole, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            long q = p + 24L * LairRules.PERIOD;
            stepUnsensed(t, q);
            LairBuilding rooted = LairGrowth.building(lair, LairView.SPIRE);
            int roots = 0;
            for (int r : rooted == null ? new int[0] : rooted.roots) {
                roots += r;
            }
            t.assertTrue(rooted != null && roots == 1 && level.getBlockState(hole).is(Blocks.MOSSY_COBBLESTONE)
                            && level.getBlockState(heart.offset(0, LairPlans.PLINTH_Y, 0)).isAir(),
                    "with a roof hole under the plinth: roots " + roots + ", the hole holds " + level.getBlockState(hole)
                            + ", the plinth's middle " + level.getBlockState(heart.offset(0, LairPlans.PLINTH_Y, 0)));
            GameTestBases.unbuild(level, lair);
            level.setBlock(hole, Blocks.COBBLESTONE.defaultBlockState(), Block.UPDATE_ALL);
            // someone's dirt in column cell 3: it is left there and the column grows on above it
            level.setBlock(dirt, Blocks.DIRT.defaultBlockState(), Block.UPDATE_ALL);
            lair.lairEnergy = 60;
            for (int i = 1; i <= 12; i++) {
                stepUnsensed(t, q + i * LairRules.PERIOD);
            }
            LairBuilding third = LairGrowth.building(lair, LairView.SPIRE);
            LairGrowth.Survey s3 = third == null ? null : LairGrowth.survey(level, t.data, lair, third);
            t.assertTrue(s3 != null && level.getBlockState(dirt).is(Blocks.DIRT) && level.getBlockState(column(heart, 1)).is(Blocks.BONE_BLOCK)
                            && level.getBlockState(column(heart, 2)).is(Blocks.BONE_BLOCK) && level.getBlockState(column(heart, 4)).is(Blocks.BONE_BLOCK)
                            && s3.standing() == 12 && s3.column() == 3 && s3.foreign() == 1
                            && LairRuntime.senseRange(level, lair) == base + 3 * LairRules.DETECT_PER_BLOCK,
                    "with dirt in column cell 3, after 12 steps: " + s3 + ", cell 3 holds " + level.getBlockState(dirt) + ", cell 4 "
                            + level.getBlockState(column(heart, 4)) + ", sense " + LairRuntime.senseRange(level, lair));
            level.setBlock(dirt, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            t.succeed();
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    // ------------------------------------------------------------------ GameTest 3

    /**
     * lair_energy.md 7.2 test 3: the lair grows its whole spire by itself (54 blocks, the crown last) and senses 256. A
     * mock player with a pickaxe breaks 3 bone blocks of the column (heights 4, 12 and 20): they drop as items, the spire
     * stays complete and the sense drops by 15, to 241. Under its cap (a garrison of 4, task T6), with energy for a
     * monster, on three spawn ticks the lair grows them back one a period, the lowest first (rule 3, "repair"), and buys
     * nothing; the sense is 256 again, and the next spawn tick buys a monster (rule 5, "muster").
     */
    @GameTest(template = "platform", timeoutTicks = 100, batch = "lair_spire_break", skyAccess = true)
    public static void breakingTheSpireLowersTheRangeAndItRegrows(GameTestHelper h) {
        GameTestBases.Handle t = GameTestBases.registerLair(h, LairGameTests.CENTRE, 100);
        try {
            ServerLevel level = h.getLevel();
            BaseState lair = t.base;
            BlockPos heart = lair.center;
            clearSky(level, heart);
            lair.lastLairRaid = Long.MAX_VALUE / 4;
            garrison(t);
            Set<UUID> known = new HashSet<>(lair.lairMobs);
            int base = FCConfig.LAIR_DETECT_BASE.get(), max = FCConfig.LAIR_DETECT_MAX.get();
            t.assertTrue(LairEnergy.enabled() && base == LairRules.DEFAULT_DETECT_BASE && max == LairRules.DEFAULT_DETECT_MAX,
                    "precondition: war.lairEnergy off or the sense's keys changed (" + base + ", " + max + ")");
            // the whole spire, grown by the lair itself with nothing to sense
            lair.lairEnergy = 200;
            long q = LairGameTests.quietTick(level.getGameTime());
            for (int i = 0; i < LairPlans.SPIRE_BLOCKS; i++) {
                stepUnsensed(t, q + i * LairRules.PERIOD);
            }
            LairBuilding spire = LairGrowth.building(lair, LairView.SPIRE);
            LairGrowth.Survey whole = spire == null ? null : LairGrowth.survey(level, t.data, lair, spire);
            t.assertTrue(whole != null && whole.complete() && whole.standing() == LairPlans.SPIRE_BLOCKS && whole.column() == LairPlans.COLUMN
                            && level.getBlockState(heart.offset(0, LairPlans.CROWN_Y, 0)).is(Blocks.SOUL_LANTERN),
                    "after " + LairPlans.SPIRE_BLOCKS + " steps the spire is " + whole);
            t.assertTrue(LairRuntime.senseRange(level, lair) == max, "a whole spire senses " + LairRuntime.senseRange(level, lair) + ", not " + max);
            // a mock player with a pickaxe breaks 3 bone blocks of the column
            ServerPlayer player = HeroAbilityGameTests.player(t, 12, 1, null, 20);
            player.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_PICKAXE));
            int[] heights = {4, 12, 20};
            for (int k : heights) {
                BlockPos c = column(heart, k);
                t.assertTrue(player.gameMode.destroyBlock(c) && level.getBlockState(c).isAir(), "the player could not break " + c.toShortString());
            }
            AABB around = new AABB(heart).inflate(4, 0, 4).expandTowards(0, LairPlans.CROWN_Y + 2, 0);
            List<ItemEntity> drops = level.getEntitiesOfClass(ItemEntity.class, around, e -> e.getItem().is(Items.BONE_BLOCK));
            int dropped = drops.stream().mapToInt(e -> e.getItem().getCount()).sum();
            drops.forEach(ItemEntity::discard);
            t.assertTrue(dropped == heights.length, "3 bone blocks broken dropped " + dropped + " as items");
            LairGrowth.Survey broken = LairGrowth.survey(level, t.data, lair, spire);
            int range = LairRuntime.senseRange(level, lair);
            t.assertTrue(broken.complete() && broken.missing() == 3 && broken.column() == LairPlans.COLUMN - 3
                            && range == max - 3 * LairRules.DETECT_PER_BLOCK,
                    "3 column blocks broken: " + broken + ", sense " + range + " (" + (max - 15) + " expected)");
            // the repair before anything new: under its cap, with energy for a monster, on spawn ticks
            lair.lairEnergy = 100;
            long p = LairGameTests.pulseTick(q + LairPlans.SPIRE_BLOCKS * (long) LairRules.PERIOD);
            for (int i = 0; i < heights.length; i++) {
                stepUnsensed(t, p + i * (long) LairRules.PULSE);
                BlockPos c = column(heart, heights[i]);
                LairPolicy.Decision d = lair.lairDecision;
                t.assertTrue(d != null && d.rule() == 3 && LairPolicy.REPAIR.equals(d.reason()) && d.building() != null
                                && LairView.SPIRE.equals(d.building().name()) && level.getBlockState(c).is(Blocks.BONE_BLOCK)
                                && lair.lairMobs.equals(known),
                        "spawn tick " + (i + 1) + " after the break: decision " + d + ", column height " + heights[i] + " holds "
                                + level.getBlockState(c) + ", " + lair.lairMobs.size() + " monsters");
            }
            int energy = 100 + heights.length * LairRules.GAIN_DAY - heights.length * LairRules.BLOCK_COST;
            t.assertTrue(LairRuntime.senseRange(level, lair) == max && lair.lairEnergy == energy,
                    "regrown: sense " + LairRuntime.senseRange(level, lair) + ", energy " + lair.lairEnergy + " (" + energy + " expected)");
            stepUnsensed(t, p + heights.length * (long) LairRules.PULSE);
            Mob bought = null;
            for (UUID u : lair.lairMobs) {
                if (!known.contains(u) && level.getEntity(u) instanceof Mob m) {
                    bought = m;
                }
            }
            t.assertTrue(lair.lairMobs.size() == known.size() + 1 && bought != null && lair.lairDecision.rule() == 5
                            && lair.lairEnergy == energy + LairRules.GAIN_DAY - LairRules.cost(LairRuntime.kindOf(bought)),
                    "with the spire whole the next spawn tick: " + lair.lairMobs.size() + " monsters, energy " + lair.lairEnergy
                            + ", decision " + lair.lairDecision);
            t.succeed();
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    // ------------------------------------------------------------------ GameTest 4

    /**
     * lair_energy.md 7.2 test 4: a settlement 150 blocks east and a fallen one 140 blocks south (records only); 5 monsters,
     * the raid's interval passed. With no spire the sense is 96: no raid, and the lair seeks with its spire. Its column
     * grown to 11 (151, the 24th block grown on a step that still read 146), the next step senses the settlement: the raid
     * goes to it (checked at the launch, then ended), never to the nearer fallen one, and the lair, at its cap, would now
     * grow its spire higher only with the reserve kept (task T6, rule 7, "watch farther": 17 energy waits, 18 grows a
     * block). The party keeps the lair's mix (task T6): of 3 zombies and 2 skeletons, the roll call reading the 3 zombies
     * first, it takes a zombie and a skeleton, where the first two in the roll call's order would be two zombies.
     */
    @GameTest(template = "platform", timeoutTicks = 100, batch = "lair_spire_sense", skyAccess = true)
    public static void detectionGatesTheRaidTarget(GameTestHelper h) {
        GameTestBases.Handle t = GameTestBases.registerLair(h, LairGameTests.CENTRE, 100);
        try {
            ServerLevel level = h.getLevel();
            BaseState lair = t.base;
            clearSky(level, lair.center);
            int[][] at = {{10, 10}, {12, 10}, {14, 10}, {10, 14}, {12, 14}};
            long seed = java.util.concurrent.ThreadLocalRandom.current().nextLong();
            for (int i = 0; i < at.length; i++) {
                LairGameTests.monsterAt(t, i < 3 ? EntityType.ZOMBIE : EntityType.SKELETON, at[i][0], at[i][1], seed, i + 1);
            }
            List<LairRules.Kind> order = new ArrayList<>();
            for (UUID u : List.copyOf(lair.lairMobs)) {
                order.add(level.getEntity(u) instanceof Mob m ? LairRuntime.kindOf(m) : null);
            }
            t.assertTrue(order.equals(List.of(LairRules.Kind.ZOMBIE, LairRules.Kind.ZOMBIE, LairRules.Kind.ZOMBIE,
                    LairRules.Kind.SKELETON, LairRules.Kind.SKELETON)), "precondition: the roll call reads the monsters as " + order);
            BaseState town = town(t, 150, 0, false), fallen = town(t, 0, 140, true);
            int interval = FCConfig.LAIR_RAID_INTERVAL_TICKS.get();
            t.assertTrue(lair.lairCap == 5 && LairRuntime.senseRange(level, lair) == LairRules.DEFAULT_DETECT_BASE,
                    "precondition: the cap is " + lair.lairCap + " or the sense with no spire " + LairRuntime.senseRange(level, lair));
            // with the sense at 96 nothing is raided, and the lair seeks
            lair.lairEnergy = 60;
            long p = LairGameTests.quietTick(level.getGameTime());
            lair.lastLairRaid = p - interval;
            LairGameTests.step(t, p, LairGameTests.DAY, false, town, fallen);
            t.assertTrue(lair.lairRaidTarget == -1 && lair.lairDecision != null && lair.lairDecision.rule() == 4,
                    "with the sense at 96: raid target " + lair.lairRaidTarget + ", decision " + lair.lairDecision);
            // the column to 11: 23 more steps of seeking (no raid meanwhile)
            lair.lastLairRaid = Long.MAX_VALUE / 4;
            for (int i = 1; i < 24; i++) {
                LairGameTests.step(t, p + i * LairRules.PERIOD, LairGameTests.DAY, false, town, fallen);
            }
            LairBuilding spire = LairGrowth.building(lair, LairView.SPIRE);
            LairGrowth.Survey s = spire == null ? null : LairGrowth.survey(level, t.data, lair, spire);
            t.assertTrue(s != null && s.standing() == 24 && s.column() == 11 && LairRuntime.senseRange(level, lair) == 151
                            && lair.lairRaidTarget == -1,
                    "after 24 steps of seeking: " + s + ", sense " + LairRuntime.senseRange(level, lair));
            // the next step senses the settlement at 150: no more seeking, and the raid goes to it; with 17 energy the
            // spire waits for the reserve (rule 7)
            long r = p + 24L * LairRules.PERIOD;
            lair.lastLairRaid = r - interval;
            lair.lairEnergy = LairRules.BLOCK_COST + LairRules.RESERVE - 1;
            List<UUID> rollCall = List.copyOf(lair.lairMobs);
            LairGameTests.step(t, r, LairGameTests.DAY, false, town, fallen);
            List<Mob> raiders = new ArrayList<>();
            for (UUID u : lair.lairMobs) {
                if (level.getEntity(u) instanceof Mob m && m.getPersistentData().getInt("factionclash_raid") == town.id + 1) {
                    raiders.add(m);
                }
            }
            LairGrowth.Survey still = LairGrowth.survey(level, t.data, lair, spire);
            LairPolicy.Decision waits = lair.lairDecision;
            t.assertTrue(lair.lairRaidTarget == town.id && raiders.size() == 2 && still.standing() == 24
                            && waits.action() == LairPolicy.Action.WAIT && waits.rule() == 7 && LairPolicy.WATCH.equals(waits.reason()),
                    "with the sense at 151: raid target " + lair.lairRaidTarget + " (" + town.id + " expected; the fallen one is "
                            + fallen.id + ") with " + raiders.size() + " raiders, the spire " + still.standing() + " blocks, decision "
                            + waits);
            // the party by kind: the first zombie and the first skeleton of the roll call
            Set<UUID> party = new HashSet<>();
            raiders.forEach(m -> party.add(m.getUUID()));
            t.assertTrue(party.equals(Set.of(rollCall.get(0), rollCall.get(3))),
                    "the raid party is " + raiders.stream().map(m -> LairRuntime.kindOf(m) + " " + rollCall.indexOf(m.getUUID())).toList()
                            + " (a zombie and a skeleton, the first of each in the roll call, expected)");
            LairRuntime.endRaid(t.data, lair, raiders);
            t.assertTrue(lair.lairRaidTarget == -1, "the raid did not end");
            // with the reserve kept, the spire grows higher: rule 7 grows a block
            lair.lairEnergy = LairRules.BLOCK_COST + LairRules.RESERVE;
            LairGameTests.step(t, r + LairRules.PERIOD, LairGameTests.DAY, false, town, fallen);
            LairGrowth.Survey higher = LairGrowth.survey(level, t.data, lair, spire);
            t.assertTrue(higher.standing() == 25 && lair.lairDecision.action() == LairPolicy.Action.GROW && lair.lairDecision.rule() == 7
                            && lair.lairEnergy == LairRules.RESERVE && lair.lairRaidTarget == -1,
                    "with 18 energy, sensing the settlement: the spire " + higher.standing() + " blocks, decision " + lair.lairDecision
                            + ", energy " + lair.lairEnergy);
            t.succeed();
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }
}
