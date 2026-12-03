package com.factionclash.gametest;

import com.factionclash.FactionClash;
import com.factionclash.campaign.BaseState;
import com.factionclash.campaign.FactionDirector;
import com.factionclash.campaign.LairBuilding;
import com.factionclash.campaign.LairGrowth;
import com.factionclash.campaign.LairRuntime;
import com.factionclash.logic.campaign.LairPlans;
import com.factionclash.logic.campaign.LairPolicy;
import com.factionclash.logic.campaign.LairRules;
import com.factionclash.logic.campaign.LairRules.Quadrant;
import com.factionclash.logic.campaign.LairView;
import com.factionclash.npc.FactionNpc;
import com.factionclash.structure.LairBuildings;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * The threat to a Hollow lair ({@code docs/design/lair_energy.md} 4.2 and 7.2, test 12; task T6): what its own monsters
 * live through at home. The test calls the lair's step itself, as the other lair tests do ({@link LairGameTests#step},
 * with a record-only town 95 blocks west that the lair senses), and holds its monsters still, so a fight is a blow
 * struck by the test: vanilla keeps a monster's last attacker 100 ticks of the monster's own life, and every step here
 * runs within one game tick, so a blow lasts until the test clears it.
 */
@GameTestHolder(FactionClash.MODID)
@PrefixGameTestTemplate(false)
public final class LairThreatGameTests {
    /** The monster that is fought (relative): outside the hall's west wall, 8 west of the centre. */
    static final BlockPos FOUGHT = new BlockPos(4, 2, 12);
    /** The enemy soldier (relative): outside the hall's east wall, 9 east of the centre. */
    static final BlockPos SOLDIER = new BlockPos(21, 2, 12);

    private LairThreatGameTests() {
    }

    // ------------------------------------------------------------------ GameTest 12

    /**
     * lair_energy.md 7.2 test 12: a lair with a working nest in the platform's north-west quadrant (inner edge 8, ground
     * 17; the other quadrants barren) that has lost one block, 5 monsters and a cap of 9. Unthreatened, it repairs the
     * nest (rule 3). An enemy soldier on the ground hurts one of its monsters: the lair is threatened from that period,
     * and until it reaches its cap it grows nothing (between spawn ticks it waits for the defender, rule 1, "defend") and
     * buys a monster on each spawn tick. The fight over, it stays threatened 600 ticks (the 600th included) and repairs on
     * the period after. Fighting again, it buys to its cap of 9, and at the cap the threat changes nothing: it repairs.
     * Blind (no settlement sensed) and threatened under its cap, it grows its seeking spire while it waits (rule 4). No
     * threat: the same fight with the lair's centre 60 blocks away (a raider at its target), a monster on a raid fighting
     * on the ground, a foe off the ground (the centre 20 blocks west: the monster on the ground, the soldier 29 out), a
     * monster off it (the centre 21 blocks east: the monster 29 out, the soldier on the ground), or a player in creative
     * mode; a player in survival threatens it as the soldier does (equal treatment), and so does a
     * monster that targets a person on the ground. A monster of the lair killed on its ground threatens it from that
     * game time, and a step on the next quiet period (the director's clock is the game time) defends; a generic kill, or
     * a death with the centre 60 blocks away, does not. The operators' log line tells the first step's reason ("repair"),
     * not the defence that comes within 1200 ticks of it, and the defence on its first step 1200 ticks after.
     */
    @GameTest(template = "platform", timeoutTicks = 40, batch = "lair_threat", skyAccess = true)
    public static void aThreatenedLairBuysDefendersAndGrowsNothing(GameTestHelper h) {
        GameTestBases.Handle t = GameTestBases.registerLair(h, LairGameTests.CENTRE, 40);
        try {
            ServerLevel level = h.getLevel();
            BaseState lair = t.base;
            BlockPos home = lair.center;
            LairSpireGameTests.clearSky(level, home);
            lair.lastLairRaid = Long.MAX_VALUE / 4;
            // a working nest in the north-west quadrant, the other quadrants barren (no second nest's site)
            lair.testGround = new int[] {8, 17};
            for (Quadrant q : Quadrant.values()) {
                if (q != Quadrant.NW) {
                    lair.barrenQuadrants.put(q, Long.MAX_VALUE);
                }
            }
            LairBuilding nest = LairBuildings.nest(level, lair, Quadrant.NW, home.offset(-12, 0, -12));
            t.assertTrue(LairGrowth.begin(t.data, lair, nest), "the nest was not begun");
            lair.lairEnergy = 300;
            int grownAll = LairGrowthGameTests.growAll(t, nest);
            t.assertTrue(grownAll == LairPlans.NEST_BLOCKS && LairGrowth.survey(level, t.data, lair, nest).complete(),
                    "the nest grew " + grownAll + " blocks");
            BlockPos wall = null;
            for (LairBuildings.Placed c : LairBuildings.cells(nest)) {
                if (wall == null && c.part() == LairPlans.Part.WALL) {
                    wall = c.pos();
                }
            }
            BlockPos broken = wall;
            Runnable breakWall = () -> level.setBlock(broken, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            breakWall.run();
            // 3 zombies and 2 skeletons; the one fought is a skeleton (a zombie hurt on hard difficulty may call others)
            Mob fought = LairGameTests.monster(t, EntityType.SKELETON, FOUGHT.getX(), FOUGHT.getZ());
            List<Mob> others = new ArrayList<>();
            int[][] at = {{10, 10}, {14, 10}, {10, 14}, {14, 14}};
            for (int i = 0; i < at.length; i++) {
                others.add(LairGameTests.monster(t, i < 3 ? EntityType.ZOMBIE : EntityType.SKELETON, at[i][0], at[i][1]));
            }
            Set<UUID> known = new HashSet<>(lair.lairMobs);
            Deque<BlockPos> places = new ArrayDeque<>(List.of(new BlockPos(8, 2, 8), new BlockPos(9, 2, 8), new BlockPos(16, 2, 16),
                    new BlockPos(17, 2, 16), new BlockPos(8, 2, 16), new BlockPos(16, 2, 8)));
            FactionNpc soldier = LairGameTests.person(t, LairGameTests.ENEMY, SOLDIER.getX(), SOLDIER.getZ());
            t.assertTrue(FactionDirector.atLair(lair, fought.blockPosition()) && FactionDirector.atLair(lair, soldier.blockPosition()),
                    "precondition: the monster or the soldier is off the lair's ground");

            // unthreatened: the repair
            long p = LairGameTests.pulseTick(level.getGameTime());
            lair.lairEnergy = 50;
            LairGameTests.step(t, p + 100, LairGameTests.DAY);
            t.assertTrue(lair.lairCap == 9 && lair.lastThreatAt == 0 && is(lair, LairPolicy.Action.GROW, 3) && standing(t, nest) == 53,
                    "unthreatened: cap " + lair.lairCap + ", last threat " + lair.lastThreatAt + ", decision " + lair.lairDecision
                            + ", the nest " + standing(t, nest));
            // the operators' log line: the first step tells its reason
            t.assertTrue(LairPolicy.REPAIR.equals(lair.lairLoggedReason) && lair.lairLoggedAt == p + 100, "the first step's log line: "
                    + lair.lairLoggedReason + " at " + lair.lairLoggedAt + " (" + LairPolicy.REPAIR + " at " + (p + 100) + " expected)");
            breakWall.run();

            // the fight: between spawn ticks the lair waits for a defender and grows nothing; on a spawn tick it buys one
            hit(fought, soldier);
            t.assertTrue(fought.getLastHurtByMob() == soldier, "precondition: the soldier's blow is not the monster's last hurt");
            int energy = lair.lairEnergy;
            LairGameTests.step(t, p + 200, LairGameTests.DAY);
            t.assertTrue(lair.lastThreatAt == p + 200 && is(lair, LairPolicy.Action.WAIT, 1) && standing(t, nest) == 52
                            && lair.lairEnergy == energy && lair.lairBuildings.size() == 1,
                    "threatened between spawn ticks: last threat " + lair.lastThreatAt + " (" + (p + 200) + "), decision "
                            + lair.lairDecision + ", the nest " + standing(t, nest) + ", energy " + lair.lairEnergy + " (" + energy + ")");
            long s2 = p + LairRules.PULSE;
            LairGameTests.step(t, s2, LairGameTests.DAY);
            List<Mob> fresh = LairGameTests.settleNew(t, known, places);
            t.assertTrue(fresh.size() == 1 && lair.lairMobs.size() == 6 && is(lair, LairPolicy.Action.SPAWN, 1) && standing(t, nest) == 52
                            && lair.lairEnergy == energy + LairRules.GAIN_DAY - LairRules.cost(LairRuntime.kindOf(fresh.get(0))),
                    "threatened on a spawn tick: " + fresh.size() + " new, " + lair.lairMobs.size() + " monsters, decision "
                            + lair.lairDecision + ", the nest " + standing(t, nest) + ", energy " + lair.lairEnergy);
            // the fight over: threatened 600 ticks more, the 600th included, then the repair
            fought.setLastHurtByMob(null);
            LairGameTests.step(t, s2 + LairRules.THREAT_TICKS, LairGameTests.DAY);
            t.assertTrue(lair.lastThreatAt == s2 && is(lair, LairPolicy.Action.WAIT, 1) && standing(t, nest) == 52,
                    "600 ticks after the fight: last threat " + lair.lastThreatAt + " (" + s2 + "), decision " + lair.lairDecision
                            + ", the nest " + standing(t, nest));
            LairGameTests.step(t, s2 + LairRules.THREAT_TICKS + 100, LairGameTests.DAY);
            t.assertTrue(lair.lastThreatAt == s2 && is(lair, LairPolicy.Action.GROW, 3) && standing(t, nest) == 53,
                    "700 ticks after the fight: decision " + lair.lairDecision + ", the nest " + standing(t, nest));
            // the defence came within 1200 ticks of the repair's line, so it was not told, and the repair is told already
            t.assertTrue(LairPolicy.REPAIR.equals(lair.lairLoggedReason) && lair.lairLoggedAt == p + 100,
                    "within 1200 ticks the log line told " + lair.lairLoggedReason + " at " + lair.lairLoggedAt + " ("
                            + LairPolicy.REPAIR + " at " + (p + 100) + " expected)");
            breakWall.run();

            // fighting again: a defender on each spawn tick up to the cap of 9, the nest still broken
            hit(fought, soldier);
            lair.lairEnergy = 100;
            long s = s2 + 2L * LairRules.PULSE;
            for (int n = 7; n <= 9; n++, s += LairRules.PULSE) {
                LairGameTests.step(t, s, LairGameTests.DAY);
                List<Mob> one = LairGameTests.settleNew(t, known, places);
                t.assertTrue(one.size() == 1 && lair.lairMobs.size() == n && is(lair, LairPolicy.Action.SPAWN, 1)
                                && standing(t, nest) == 52 && lair.lastThreatAt == s,
                        "threatened, spawn tick for monster " + n + ": " + one.size() + " new, " + lair.lairMobs.size()
                                + " monsters, decision " + lair.lairDecision + ", the nest " + standing(t, nest));
            }
            // the defence is told on its first step 1200 ticks or more after the last line (the second spawn tick here)
            long told = s2 + 3L * LairRules.PULSE;
            t.assertTrue(LairPolicy.DEFEND.equals(lair.lairLoggedReason) && lair.lairLoggedAt == told, "fighting again, the log line told "
                    + lair.lairLoggedReason + " at " + lair.lairLoggedAt + " (" + LairPolicy.DEFEND + " at " + told + " expected)");
            // at the cap the threat changes nothing: the repair
            long full = s - LairRules.PULSE + 100;
            LairGameTests.step(t, full, LairGameTests.DAY);
            t.assertTrue(lair.lastThreatAt == full && lair.lairMobs.size() == 9 && is(lair, LairPolicy.Action.GROW, 3)
                            && standing(t, nest) == 53,
                    "threatened at the cap: last threat " + lair.lastThreatAt + ", " + lair.lairMobs.size() + " monsters, decision "
                            + lair.lairDecision + ", the nest " + standing(t, nest));
            // a generic kill on the ground is no threat (the stamp stays that of the fight); blind and threatened under the
            // cap, the lair grows its seeking spire while it waits for the spawn tick
            LairGameTests.genericKill(others.get(0));
            t.assertTrue(lair.lastThreatAt == full && lair.lairMobs.size() == 8, "a generic kill on the ground: last threat "
                    + lair.lastThreatAt + " (" + full + "), " + lair.lairMobs.size() + " monsters");
            LairGameTests.step(t, full + 100, LairGameTests.DAY, false);
            LairBuilding spire = LairGrowth.building(lair, LairView.SPIRE);
            t.assertTrue(lair.lastThreatAt == full + 100 && is(lair, LairPolicy.Action.GROW, 4) && spire != null
                            && LairGrowth.survey(level, t.data, lair, spire).standing() == 1,
                    "blind and threatened under the cap: decision " + lair.lairDecision + ", the spire "
                            + (spire == null ? "not begun" : LairGrowth.survey(level, t.data, lair, spire).standing() + " blocks"));
            fought.setLastHurtByMob(null);

            // no threat: the same fight with the centre 60 blocks away (a raider at its target: both off the ground)
            long q = full + 200;
            hit(fought, soldier);
            lair.lastThreatAt = 0;
            lair.center = home.offset(60, 0, 0);
            try {
                LairGameTests.step(t, q, LairGameTests.DAY);
            } finally {
                lair.center = home;
            }
            t.assertTrue(lair.lastThreatAt == 0, "the fight with the centre 60 blocks away threatened the lair");
            // a monster on a raid fighting on the ground
            fought.getPersistentData().putInt("factionclash_raid", 1);
            q = quietAfter(q);
            LairGameTests.step(t, q, LairGameTests.DAY);
            fought.getPersistentData().remove("factionclash_raid");
            t.assertTrue(lair.lastThreatAt == 0, "a raider's fight on the ground threatened the lair");
            // the foe off the ground: the centre 20 blocks west, the monster 12 from it, the soldier 29
            lair.center = home.offset(-20, 0, 0);
            try {
                t.assertTrue(FactionDirector.atLair(lair, fought.blockPosition()) && !FactionDirector.atLair(lair, soldier.blockPosition()),
                        "precondition: with the centre 20 west the monster is off the ground or the soldier on it");
                q = quietAfter(q);
                LairGameTests.step(t, q, LairGameTests.DAY);
            } finally {
                lair.center = home;
            }
            t.assertTrue(lair.lastThreatAt == 0, "a foe off the ground threatened the lair");
            // the monster off the ground: the centre 21 blocks east, the monster 29 from it, the soldier 12
            lair.center = home.offset(21, 0, 0);
            try {
                t.assertTrue(!FactionDirector.atLair(lair, fought.blockPosition()) && FactionDirector.atLair(lair, soldier.blockPosition()),
                        "precondition: with the centre 21 east the monster is on the ground or the soldier off it");
                q = quietAfter(q);
                LairGameTests.step(t, q, LairGameTests.DAY);
            } finally {
                lair.center = home;
            }
            t.assertTrue(lair.lastThreatAt == 0, "a fight of a monster off the ground threatened the lair");
            // the same fight at home: threatened (the step's centre back where it was)
            q = quietAfter(q);
            LairGameTests.step(t, q, LairGameTests.DAY);
            t.assertTrue(lair.lastThreatAt == q, "the soldier's fight at home did not threaten the lair");
            fought.setLastHurtByMob(null);
            // a player: in creative mode no threat; in survival a threat, as the soldier's
            ServerPlayer creative = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "lair-test-creative")) {
                @Override
                public boolean isCreative() {
                    return true;
                }
            };
            BlockPos pa = h.absolutePos(new BlockPos(20, 2, 6));
            creative.moveTo(pa.getX() + 0.5, pa.getY(), pa.getZ() + 0.5, 0F, 0F);
            hit(fought, creative);
            lair.lastThreatAt = 0;
            q = quietAfter(q);
            LairGameTests.step(t, q, LairGameTests.DAY);
            t.assertTrue(fought.getLastHurtByMob() == creative && lair.lastThreatAt == 0, "a creative player's blow threatened the lair");
            ServerPlayer player = HeroAbilityGameTests.player(t, 20, 6, null, 20);
            hit(fought, player);
            q = quietAfter(q);
            LairGameTests.step(t, q, LairGameTests.DAY);
            t.assertTrue(fought.getLastHurtByMob() == player && lair.lastThreatAt == q,
                    "a survival player's blow on the ground did not threaten the lair: " + lair.lastThreatAt);
            fought.setLastHurtByMob(null);
            // a monster that targets a person on the ground
            lair.lastThreatAt = 0;
            others.get(1).setTarget(soldier);
            q = quietAfter(q);
            LairGameTests.step(t, q, LairGameTests.DAY);
            others.get(1).setTarget(null);
            t.assertTrue(lair.lastThreatAt == q, "a monster that targets the soldier on the ground did not threaten the lair");

            // a death: on the ground a threat from that game time; a generic kill or a death far off is none
            lair.lastThreatAt = 0;
            LairGameTests.killBy(others.get(1), level.damageSources().mobAttack(soldier));
            long now = level.getGameTime();
            t.assertTrue(!others.get(1).isAlive() && lair.lastThreatAt == LairRules.threatStamp(now),
                    "a monster killed on the ground: last threat " + lair.lastThreatAt + " (" + now + ")");
            // the choice reads that stamp on the director's clock (the game time): the next quiet period defends
            long after = quietAfter(now);
            LairGameTests.step(t, after, LairGameTests.DAY);
            t.assertTrue(lair.lastThreatAt == LairRules.threatStamp(now) && is(lair, LairPolicy.Action.WAIT, 1),
                    "a period after a monster was killed on the ground: last threat " + lair.lastThreatAt + ", decision "
                            + lair.lairDecision);
            lair.lastThreatAt = 0;
            LairGameTests.genericKill(others.get(2));
            t.assertTrue(!others.get(2).isAlive() && lair.lastThreatAt == 0, "a generic kill on the ground threatened the lair");
            lair.center = home.offset(60, 0, 0);
            try {
                LairGameTests.killBy(others.get(3), level.damageSources().mobAttack(soldier));
            } finally {
                lair.center = home;
            }
            t.assertTrue(!others.get(3).isAlive() && lair.lastThreatAt == 0, "a monster killed with the centre 60 blocks away threatened the lair");
            t.succeed();
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    /** A blow of {@code by}'s on {@code m} (1 damage): {@code by} becomes the monster's last attacker. */
    static void hit(Mob m, LivingEntity by) {
        m.invulnerableTime = 0;
        m.hurt(by instanceof net.minecraft.world.entity.player.Player pl ? m.damageSources().playerAttack(pl)
                : m.damageSources().mobAttack(by), 1.0F);
    }

    /** The next period after {@code q} that is no spawn tick (so no monster is bought while the test checks a threat). */
    static long quietAfter(long q) {
        long n = q + LairRules.PERIOD;
        return LairRules.onPulse(n) ? n + LairRules.PERIOD : n;
    }

    /** Whether the lair's last decision is {@code action} by rule {@code rule}. */
    static boolean is(BaseState lair, LairPolicy.Action action, int rule) {
        return lair.lairDecision != null && lair.lairDecision.action() == action && lair.lairDecision.rule() == rule;
    }

    /** The nest's planned blocks standing now. */
    static int standing(GameTestBases.Handle t, LairBuilding nest) {
        return LairGrowth.survey(t.helper.getLevel(), t.data, t.base, nest).standing();
    }
}
