package com.factionclash.gametest;

import com.factionclash.FactionClash;
import com.factionclash.campaign.BaseState;
import com.factionclash.campaign.BaseWatch;
import com.factionclash.campaign.LairBuilding;
import com.factionclash.campaign.LairGrowth;
import com.factionclash.campaign.LairLog;
import com.factionclash.campaign.LairRuntime;
import com.factionclash.campaign.ReconOrder;
import com.factionclash.campaign.ReconOrders;
import com.factionclash.campaign.Report;
import com.factionclash.command.FCCommands;
import com.factionclash.config.FCConfig;
import com.factionclash.faction.FactionType;
import com.factionclash.logic.campaign.LairPlans;
import com.factionclash.logic.campaign.LairRules;
import com.factionclash.npc.FactionNpc;
import com.factionclash.npc.NpcRole;
import com.factionclash.structure.LairBuildings;
import com.factionclash.work.ScoutJob;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * What players and operators are told of a lair's buildings ({@code docs/design/lair_energy.md} 4.5 and 7.4, task T7): a
 * passing look ({@link BaseWatch#look}) adds the spire and the nests in sight to its report's text, with one ray to the
 * spire's highest standing block and one to each nest's roof centre; a building behind a screen is not told, and a spire
 * in view never makes a lair seen by itself. The dump's lair fields ({@link FCCommands#lairDump}) change nothing, and the
 * {@code FC_LAIR} death record ({@link LairLog#death}) names the killer. The lair stands in the 32 x 32
 * {@code mobility_field} with its quadrants brought onto it ({@link BaseState#testGround}), with {@code skyAccess} (the
 * spire rises above the template).
 */
@GameTestHolder(FactionClash.MODID)
@PrefixGameTestTemplate(false)
public final class LairLookGameTests {
    /** The column blocks the test's spire grows: its top 20 above the hall's roof, told "about 20". */
    static final int COLUMN = 19;

    private LairLookGameTests() {
    }

    /** The building in {@code o}'s {@code lairBuildings} with the record name {@code name}, or null. */
    private static JsonObject dumped(JsonObject o, String name) {
        for (JsonElement e : o.getAsJsonArray("lairBuildings")) {
            if (e.getAsJsonObject().get("name").getAsString().equals(name)) {
                return e.getAsJsonObject();
            }
        }
        return null;
    }

    /**
     * lair_energy.md 7.4, task T7's test: a whole nest in the south-east quadrant and a spire grown to 19 column blocks (its
     * top 20 above the roof). An enemy NPC outside the hall, south-east of it, with one of the lair's monsters in sight (so
     * the lair is seen) and a clear view of both: the look's report reads "The Hollow lair seen, a spire about 20 high, 1
     * nest". A stone screen between it and the nest leaves the spire alone in the text. From the hall's roof, with no
     * monster in sight and the hall's inside out of view, the spire is in view but the look sees no lair (null). Fallen,
     * seen from inside its hall with its heart's place in view, it is ruins with no word of its buildings. The dump's
     * lair fields read the buildings without marking one complete; the death record names a player, an NPC with its
     * faction, and an operator's kill with no killer.
     */
    @GameTest(template = LairGrowthGameTests.FIELD, timeoutTicks = 100, batch = "lair_look", skyAccess = true)
    public static void aLookTellsTheSpireAndTheNestInSight(GameTestHelper h) {
        GameTestBases.Handle t = GameTestBases.registerLair(h, LairGrowthGameTests.CENTRE, 100);
        try {
            ServerLevel level = h.getLevel();
            BaseState lair = t.base;
            lair.testGround = LairGrowthGameTests.GROUND.clone();
            LairSpireGameTests.clearSky(level, lair.center);
            lair.lairEnergy = LairRules.ENERGY_MAX;
            // a whole nest in the south-east quadrant, on the field's floor
            LairBuilding nest = LairBuildings.nest(level, lair, LairRules.Quadrant.SE, lair.center.offset(9, 0, 9));
            t.assertTrue(LairGrowth.begin(t.data, lair, nest), "the nest was not begun");
            LairGrowthGameTests.growAll(t, nest);
            LairGrowth.Survey ns = LairGrowth.peek(level, nest);
            t.assertTrue(ns.standing() == LairPlans.NEST_BLOCKS && nest.complete, "the nest did not grow whole: " + ns);
            // the spire, grown to 19 column blocks
            LairBuilding spire = LairBuildings.spire(level, lair);
            t.assertTrue(LairGrowth.begin(t.data, lair, spire), "the spire was not begun");
            lair.lairEnergy = LairRules.ENERGY_MAX;
            for (int i = 0; i < 100 && LairGrowth.peek(level, spire).column() < COLUMN; i++) {
                LairGrowth.step(level, t.data, lair, spire);
            }
            t.assertTrue(LairGrowth.peek(level, spire).column() == COLUMN
                            && level.getBlockState(LairSpireGameTests.column(lair.center, COLUMN)).is(Blocks.BONE_BLOCK)
                            && level.getBlockState(LairSpireGameTests.column(lair.center, COLUMN + 1)).isAir(),
                    "the spire's column is " + LairGrowth.peek(level, spire).column() + " blocks, not " + COLUMN);
            Mob zombie = LairGameTests.monster(t, EntityType.ZOMBIE, 27, 18);
            FactionNpc scout = LairGameTests.person(t, LairGameTests.ENEMY, 30, 20);
            long now = level.getGameTime();
            String seen = Report.positionNote(FactionType.HOLLOW, Report.Kind.LAIR);

            // in sight of both, with a monster in sight: the lair seen, the spire about 20 high, 1 nest
            BaseWatch.LairSeen both = BaseWatch.lairSeen(level, scout, lair);
            Report r = BaseWatch.look(level, scout, lair, now);
            t.assertTrue(both.spireHeight() == COLUMN + 1 && both.nests() == 1,
                    "in sight of both the look saw a spire " + both.spireHeight() + " high and " + both.nests() + " nests");
            t.assertTrue(r != null && r.note.equals(seen + ", a spire about 20 high, 1 nest"),
                    "the look's report: " + (r == null ? "none" : r.note));

            // a stone screen between it and the nest: the spire alone
            for (int x = 27; x <= 30; x++) {
                for (int y = 2; y <= 5; y++) {
                    h.setBlock(new BlockPos(x, y, 23), Blocks.STONE);
                }
            }
            BaseWatch.LairSeen screened = BaseWatch.lairSeen(level, scout, lair);
            Report r2 = BaseWatch.look(level, scout, lair, now + 1);
            t.assertTrue(screened.spireHeight() == COLUMN + 1 && screened.nests() == 0
                            && r2 != null && r2.note.equals(seen + ", a spire about 20 high"),
                    "behind the screen: " + screened + ", the report " + (r2 == null ? "none" : r2.note));

            // on the hall's roof with no monster in sight: the spire in view, but nothing of the lair itself, so no report
            lair.lairMobs.remove(zombie.getUUID());
            zombie.discard();
            BlockPos roof = lair.center.offset(0, LairPlans.ROOF_Y + 1, 5);
            scout.teleportTo(roof.getX() + 0.5, roof.getY(), roof.getZ() + 0.5);
            BaseWatch.LairSeen above = BaseWatch.lairSeen(level, scout, lair);
            Report r3 = BaseWatch.look(level, scout, lair, now + 2);
            t.assertTrue(above.spireHeight() == COLUMN + 1 && r3 == null,
                    "on the roof the look saw a spire " + above.spireHeight() + " high and reported " + (r3 == null ? "nothing" : r3.note));

            // a fallen lair (its heart broken) seen from inside its hall, its heart's place in view: ruins, whatever of its
            // buildings stands
            BlockPos heart = lair.point(BaseState.HEART);
            BlockState heartBlock = level.getBlockState(heart);
            t.onCleanup(() -> level.setBlock(heart, heartBlock, net.minecraft.world.level.block.Block.UPDATE_CLIENTS));
            level.setBlock(heart, Blocks.AIR.defaultBlockState(), net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
            lair.destroyed = true;
            BlockPos inside = lair.center.offset(3, 0, 0);
            scout.teleportTo(inside.getX() + 0.5, inside.getY(), inside.getZ() + 0.5);
            Report fallen = BaseWatch.look(level, scout, lair, now + 3);
            lair.destroyed = false;
            level.setBlock(heart, heartBlock, net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
            t.assertTrue(fallen != null && fallen.fallen && fallen.note.equals(BaseWatch.ruins(lair, now).note),
                    "a fallen lair's look: " + (fallen == null ? "none" : fallen.note));

            // the dump reads the buildings and marks none complete
            nest.complete = false;
            JsonObject o = new JsonObject();
            FCCommands.lairDump(level, t.data, lair, o);
            JsonObject dn = dumped(o, nest.name()), ds = dumped(o, spire.name());
            int range = LairRules.range(FCConfig.LAIR_DETECT_BASE.get(), FCConfig.LAIR_DETECT_MAX.get(), COLUMN);
            // (the settlement the lair senses now: another test's base may stand within its range on the shared floor)
            BaseState sensed = LairRuntime.sensed(t.data, lair, range);
            t.assertTrue(!nest.complete && dn != null && !dn.get("complete").getAsBoolean() && dn.get("works").getAsBoolean()
                            && dn.get("standing").getAsInt() == LairPlans.NEST_BLOCKS && dn.get("planned").getAsInt() == LairPlans.NEST_BLOCKS
                            && ds != null && ds.get("column").getAsInt() == COLUMN && o.get("lairRange").getAsInt() == range
                            && o.get("lairDecision").isJsonNull() && o.get("lairSensed").getAsInt() == (sensed == null ? -1 : sensed.id),
                    "the dump: " + o + ", the nest's record complete " + nest.complete);
            nest.complete = true;

            // the death record: its place and its killer
            Mob skeleton = LairGameTests.monster(t, EntityType.SKELETON, 26, 18);
            ServerPlayer player = HeroAbilityGameTests.player(t, 28, 16, null, 20);
            JsonObject byPlayer = LairLog.death(lair, skeleton, level.damageSources().playerAttack(player), true, now);
            JsonObject byNpc = LairLog.death(lair, skeleton, level.damageSources().mobAttack(scout), true, now);
            JsonObject byOperator = LairLog.death(lair, skeleton, level.damageSources().genericKill(), false, now);
            t.assertTrue(byPlayer.get("ev").getAsString().equals("death") && byPlayer.get("lair").getAsInt() == lair.id
                            && byPlayer.get("mob").getAsString().equals("skeleton") && byPlayer.get("onGround").getAsBoolean()
                            && byPlayer.get("raid").getAsInt() == -1 && !byPlayer.get("generic").getAsBoolean()
                            && byPlayer.getAsJsonObject("killer").get("type").getAsString().equals("player"),
                    "killed by a player: " + byPlayer);
            t.assertTrue(byNpc.getAsJsonObject("killer").get("type").getAsString().equals("npc")
                            && byNpc.getAsJsonObject("killer").get("faction").getAsString().equals(LairGameTests.ENEMY.id),
                    "killed by an NPC: " + byNpc);
            t.assertTrue(byOperator.get("generic").getAsBoolean() && !byOperator.get("counted").getAsBoolean()
                            && byOperator.getAsJsonObject("killer").get("type").getAsString().equals("none"),
                    "an operator's kill: " + byOperator);
            t.succeed();
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    /**
     * lair_energy.md 4.5 (task T7), a recon's look: the lair of {@code ReconTripGameTests.lairRecon} (its walls of half 3
     * with a gap in each, its band scaled to 15 to 17, three zombies inside), with a spire record whose plinth and first 4
     * column blocks the test sets in place over it (its top 5 above the hall's roof level, told "about 5"). The scout
     * watches from the north gap's axis; once a sample has seen the spire (the report it would bring says so), the test
     * takes the spire down and saves and loads the scout. The report filed at home still says ", a spire about 5 high":
     * the trip keeps the most it saw over its samples, and keeps it through a save. Its count is untouched (3 monsters).
     */
    @GameTest(template = LairGrowthGameTests.FIELD, timeoutTicks = 4000, batch = "lair_look_recon", skyAccess = true)
    public static void aLairReconBringsTheBuildingsItSaw(GameTestHelper h) {
        ReconTripGameTests.Field fl = ReconTripGameTests.field(h, 4000, 0, false);
        GameTestBases.Handle t = fl.t();
        FactionNpc[] scout = new FactionNpc[1];
        ReconOrder order;
        List<BlockPos> spireBlocks = new ArrayList<>();
        try {
            ServerLevel level = h.getLevel();
            fl.f().reconOrders.clear(); // the lair's order instead of the settlement's
            t.data.bases.remove(fl.target().id);
            BaseState lair = new BaseState();
            lair.faction = FactionType.HOLLOW;
            lair.kind = BaseState.Kind.LAIR;
            lair.center = h.absolutePos(new BlockPos(16, 2, 18));
            lair.name = "Recon test lair";
            lair.testHalf = 3;
            lair.testRadius = 2;
            lair.testStandoff = 15;
            lair.testSight = 17;
            t.data.addBase(lair);
            t.onCleanup(() -> t.data.bases.remove(lair.id));
            BlockState stone = Blocks.STONE.defaultBlockState();
            for (int x = 13; x <= 19; x++) {
                for (int z = 15; z <= 21; z++) {
                    boolean wall = x == 13 || x == 19 || z == 15 || z == 21;
                    boolean gap = (x == 13 || x == 19) && Math.abs(z - 18) <= 1 || (z == 15 || z == 21) && Math.abs(x - 16) <= 1;
                    if (wall && !gap) {
                        for (int y = 2; y <= 5; y++) {
                            BlockPos p = new BlockPos(x, y, z);
                            h.setBlock(p, stone);
                            fl.built().add(p);
                        }
                    }
                }
            }
            // the spire's record, its plinth and the first 4 blocks of its column set in place (placed by the test, not grown)
            LairBuilding spire = LairBuildings.spire(level, lair);
            lair.lairBuildings.add(spire);
            for (LairBuildings.Placed c : LairBuildings.cells(spire)) {
                boolean low = c.part() == LairPlans.Part.PLINTH
                        || c.part() == LairPlans.Part.COLUMN && c.pos().getY() <= lair.center.getY() + LairPlans.COLUMN_BOTTOM + 3;
                if (low) {
                    level.setBlock(c.pos(), c.state(), net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
                    spireBlocks.add(c.pos());
                }
            }
            t.onCleanup(() -> spireBlocks.forEach(p -> level.setBlock(p, Blocks.AIR.defaultBlockState(),
                    net.minecraft.world.level.block.Block.UPDATE_CLIENTS)));
            for (int[] at : new int[][]{{15, 18}, {16, 19}, {17, 17}}) {
                Zombie z = t.track(h.spawn(EntityType.ZOMBIE, new BlockPos(at[0], 2, at[1])));
                z.setNoAi(true);
                z.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET));
            }
            long now = level.getGameTime();
            KnowledgeGameTests.deliver(t, fl.f(), KnowledgeGameTests.delivered(Report.Kind.LAIR, lair.center, FactionType.HOLLOW, now, null, 0), now);
            order = new ReconOrder(lair.center, FactionType.HOLLOW, Report.Kind.LAIR, t.base.id, now, false);
            fl.f().reconOrders.add(order);
            scout[0] = t.npc(5, 7, NpcRole.SCOUT);
            scout[0].equip(new ItemStack(Items.IRON_SWORD));
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
        String told = ", a spire about 5 high";
        boolean[] reloaded = {false};
        t.onEachTick(() -> {
            ScoutJob job = (ScoutJob) scout[0].job();
            Report carried = job.reconReport();
            if (!reloaded[0] && carried != null && carried.note.endsWith(told)) {
                // a sample saw the spire: it comes down, and the scout is saved and loaded with what it saw
                spireBlocks.forEach(p -> h.getLevel().setBlock(p, Blocks.AIR.defaultBlockState(),
                        net.minecraft.world.level.block.Block.UPDATE_CLIENTS));
                scout[0] = (FactionNpc) ReconTripGameTests.reload(t, ReconTripGameTests.unload(scout[0]));
                Report after = ((ScoutJob) scout[0].job()).reconReport();
                t.assertTrue(after != null && after.note.endsWith(told), "after the load the trip would bring: "
                        + (after == null ? "nothing" : after.note));
                reloaded[0] = true;
                return;
            }
            Report kept = ReconOrders.report(fl.f(), order);
            if (kept == null || kept.recon == null) {
                return;
            }
            t.assertTrue(reloaded[0], "no sample saw the spire before the report was filed: " + kept.note);
            t.assertTrue(kept.recon.good() && kept.recon.soldiers() == 3, "the lair's 3 monsters counted: " + kept.recon);
            t.assertTrue(kept.note.endsWith(told), "the filed report should still tell the spire it saw: " + kept.note);
            t.succeed();
        });
    }
}
