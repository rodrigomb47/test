package com.factionclash.campaign;

import com.factionclash.FactionClash;
import com.factionclash.config.FCConfig;
import com.factionclash.faction.FactionType;
import com.factionclash.logic.campaign.LairPlans;
import com.factionclash.logic.campaign.LairPolicy;
import com.factionclash.logic.campaign.LairRules;
import com.factionclash.logic.campaign.LairView;
import com.factionclash.structure.LairBuildings;
import com.factionclash.util.ChunkLoading;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * A Hollow lair's step, once per director period ({@code docs/design/lair_energy.md} 4.1; until task T2 this was
 * {@code FactionDirector.lair}). In order: on its first step on this server its chunks are forced (under the energy rules
 * its whole ground, the square of 28 round its centre, so a monster out of a nest ticks with no player near; task T4); the
 * roll call of its monsters (a death on its ground is known at once, one far off after {@link #MISSED_AFTER} ticks
 * away); under the energy rules the pulse of gathering and the kills its monsters carry home ({@link LairEnergy}), then
 * the choice of what to spend on ({@link #spend}: task T4's interim choice, {@link LairPolicy#interim}); the monsters'
 * chunk areas; its raid ({@link #raid}, the 300-block sense kept until the spire is built, task T5).
 *
 * <p><b>Spawning.</b> Under the energy rules a monster is <b>bought</b>, on one period in four, while the lair is under
 * its cap (5, plus 4 for each working nest, at most 12): its kind keeps the lair's mix ({@link LairRules#nextKind}), it
 * costs {@link LairRules#cost} and is paid once it is in the level; a lair that cannot pay waits. It comes out of a
 * working nest if the lair has one (two take turns), else at the hall's spawn point. There is no spawn, and no payment,
 * in peaceful difficulty (vanilla would discard the monster on its next tick) or when no spawn point has a
 * {@link #freeSpawnCell free cell} (a block or someone on it would suffocate the new monster or wall it in). With
 * {@code war.lairEnergy} false the lair is the one of before: its cap grows by one a day, a missing monster is replaced
 * for free, of a random kind (60% zombies), at the hall's spawn point, and nothing grows.</p>
 *
 * <p>The director runs the step only in a started campaign, so GameTests call it themselves, with the period's {@code t}
 * (and, where it matters, the day's time).</p>
 */
public final class LairRuntime {
    /** The director's period (100 ticks). */
    public static final int PERIOD = LairRules.PERIOD;
    /** A monster missing from the level this long (off the lair's ground) is missed: it is presumed dead. */
    public static final int MISSED_AFTER = 6000;
    /** Monsters missing from the level, by the game time they were first missed. */
    private static final Map<UUID, Long> MISSING_SINCE = new HashMap<>();

    private LairRuntime() {
    }

    /** Whether the director runs this lair's step at {@code t} (each base on its own phase of the period). */
    public static boolean due(BaseState lair, long t) {
        return (t + lair.id * 17L) % PERIOD == 0;
    }

    /** The lair's step at {@code t}, with the level's time of day. */
    public static void step(ServerLevel level, CampaignData data, BaseState lair, long t) {
        step(level, data, lair, t, level.getDayTime());
    }

    /** The lair's step at {@code t} and time of day {@code dayTime} (a GameTest passes its own). */
    public static void step(ServerLevel level, CampaignData data, BaseState lair, long t, long dayTime) {
        if (!data.faction(FactionType.HOLLOW).alive || lair.destroyed) {
            return;
        }
        boolean energy = LairEnergy.enabled();
        if (lair.forcedGround == null || lair.forcedGround != energy) {
            // its first step on this server, or the key changed: under the energy rules it forces its whole ground, so a
            // monster out of a nest ticks with no player near; with the key off only its hall's box, the ring released
            // (forced tickets are saved with the world: lair_energy.md 3.2.4)
            ChunkLoading.forceBase(level, lair, true, energy);
            lair.forcedGround = energy;
        }
        List<Mob> mobs = rollCall(level, data, lair, t);
        if (energy && LairRules.onPulse(t)) {
            LairEnergy.pulse(data, lair, dayTime);
        }
        if (energy) {
            LairEnergy.carryHome(data, lair, mobs);
            spend(level, data, lair, mobs, t);
        } else {
            // the lair of before: the cap grows by one a day, and a missing monster is replaced for free
            if (t - lair.lastLairGrowth >= 24000) {
                lair.lastLairGrowth = t;
                lair.lairCap = Math.min(FCConfig.LAIR_MAX_CAP.get(), lair.lairCap + 1);
                data.setDirty();
            }
            if (lair.lairMobs.size() < lair.lairCap && LairRules.onPulse(t)) {
                Mob m = BaseBuilder.spawnLairMob(level, data, lair);
                if (m != null) {
                    mobs.add(m);
                }
            }
        }
        for (Mob m : mobs) {
            ChunkLoading.updateTraveler(m, m.distanceToSqr(lair.center.getX(), m.getY(), lair.center.getZ())
                    > FactionDirector.LAIR_GROUND * FactionDirector.LAIR_GROUND);
        }
        raid(level, data, lair, mobs, t);
    }

    // ------------------------------------------------------------------ the choice (task T4's interim one)

    /**
     * What the lair spends its energy on this period, under the energy rules (lair_energy.md 4, task T4's interim choice,
     * {@link LairPolicy#interim}): its buildings are surveyed, its cap is {@code war.lairBaseCap} plus 4 for each working
     * nest ({@link LairRules#cap}; the cap's daily growth is gone), the next nest's site is searched for one quadrant at a
     * time ({@link LairSites}), and then it repairs a finished building, buys a monster up to its cap, or grows a nest,
     * with "can't act, can't pay". A new nest is begun at its site (checked again first) when the choice first grows it.
     * Returns the decision, also kept in {@link BaseState#lairDecision}.
     */
    static LairPolicy.Decision spend(ServerLevel level, CampaignData data, BaseState lair, List<Mob> mobs, long t) {
        LairView.Building spire = LairView.Building.unbegun(LairView.SPIRE, LairPlans.SPIRE_BLOCKS);
        List<LairView.Building> nests = new ArrayList<>();
        List<LairBuilding> working = new ArrayList<>();
        for (LairBuilding b : lair.lairBuildings) {
            LairGrowth.Survey s = LairGrowth.survey(level, data, lair, b);
            if (b.kind == LairBuilding.Kind.SPIRE) {
                spire = s.building();
            } else {
                nests.add(s.building());
                if (LairRules.nestWorks(s.standing())) {
                    working.add(b);
                }
            }
        }
        int cap = LairRules.cap(FCConfig.LAIR_BASE_CAP.get(), FCConfig.LAIR_MAX_CAP.get(), working.size());
        if (cap != lair.lairCap) {
            lair.lairCap = cap;
            data.setDirty();
        }
        if (lair.nestSite == null && nests.size() < LairRules.NEST_MAX) {
            LairSites.search(level, data, lair, t);
        }
        int zombies = 0, skeletons = 0;
        for (Mob m : mobs) {
            if (kindOf(m) == LairRules.Kind.SKELETON) {
                skeletons++;
            } else {
                zombies++;
            }
        }
        List<BlockPos> points = spawnPoints(lair, working);
        LairView.Builder v = LairView.builder()
                .energy(lair.lairEnergy)
                .monsters(zombies, skeletons)
                .away(Math.max(0, lair.lairMobs.size() - mobs.size()))
                .cap(cap)
                .spawnTick(LairRules.onPulse(t))
                .peaceful(level.getDifficulty() == Difficulty.PEACEFUL)
                .freeSpawnCell(freeSpawnPoint(level, points) != null)
                .spire(spire);
        nests.forEach(v::nest);
        if (lair.nestSite != null && nests.size() < LairRules.NEST_MAX) {
            v.nestSite(LairView.Building.unbegun(lair.nestSite.name(), LairPlans.NEST_BLOCKS));
        }
        LairPolicy.Decision d = LairPolicy.interim(v.build());
        lair.lairDecision = d;
        switch (d.action()) {
            case SPAWN -> {
                Mob m = buy(level, data, lair, d.kind(), points, working.size());
                if (m != null) {
                    mobs.add(m);
                }
            }
            case GROW -> grow(level, data, lair, d.building().name());
            default -> {
            }
        }
        return d;
    }

    /**
     * Grows one block of the lair's building named {@code name}; a nest not begun yet is begun first at the site the search
     * found, if that site is still valid (else the site is dropped and the search goes on next period).
     */
    static LairGrowth.Result grow(ServerLevel level, CampaignData data, BaseState lair, String name) {
        LairBuilding b = LairGrowth.building(lair, name);
        if (b == null) {
            LairSites.Found site = lair.nestSite;
            lair.nestSite = null;
            if (site == null || !site.name().equals(name)) {
                return LairGrowth.Result.CANT_ACT;
            }
            LairSites.Found now = LairSites.recheck(level, data, lair, site);
            if (now == null) {
                return LairGrowth.Result.CANT_ACT;
            }
            b = LairBuildings.nest(level, lair, now.quadrant(), now.origin());
            if (!LairGrowth.begin(data, lair, b)) {
                return LairGrowth.Result.CANT_ACT;
            }
        }
        return LairGrowth.step(level, data, lair, b);
    }

    /**
     * The lair's living monsters in the level, and its roll call: a monster dead on its ground is missed at once (seen
     * there); one gone from the level elsewhere is missed only after {@link #MISSED_AFTER} ticks away (it may be away on
     * a raid, or its chunk not loaded yet after a restart).
     */
    private static List<Mob> rollCall(ServerLevel level, CampaignData data, BaseState lair, long t) {
        List<Mob> mobs = new ArrayList<>();
        for (UUID u : List.copyOf(lair.lairMobs)) {
            Entity e = level.getEntity(u);
            if (e instanceof Mob m && m.isAlive()) {
                mobs.add(m);
                MISSING_SINCE.remove(u);
            } else if (e != null && FactionDirector.atLair(lair, e.blockPosition())) {
                lair.lairMobs.remove(u); // dead at the lair: seen there
                data.setDirty();
            } else {
                // Entities load asynchronously after a restart: only forget a monster after a long absence,
                // otherwise the lair would respawn monsters that still exist (duplication on reload).
                long since = MISSING_SINCE.computeIfAbsent(u, k -> t);
                if (t - since > MISSED_AFTER) {
                    lair.lairMobs.remove(u);
                    MISSING_SINCE.remove(u);
                    data.setDirty();
                }
            }
        }
        return mobs;
    }

    // ------------------------------------------------------------------ buying monsters (lair_energy.md 3.1, 3.3)

    /** The vanilla monster of a kind. */
    public static EntityType<? extends Mob> type(LairRules.Kind kind) {
        return kind == LairRules.Kind.SKELETON ? EntityType.SKELETON : EntityType.ZOMBIE;
    }

    /** The kind a lair monster counts as in the mix: a skeleton (any kind of one), else a zombie. */
    public static LairRules.Kind kindOf(Mob m) {
        return m instanceof AbstractSkeleton ? LairRules.Kind.SKELETON : LairRules.Kind.ZOMBIE;
    }

    /**
     * The kind the lair buys next, from its living monsters in the level (one away and unloaded is not counted by
     * kind: its kind is not known until it loads).
     */
    public static LairRules.Kind nextKind(List<Mob> mobs) {
        int zombies = 0, skeletons = 0;
        for (Mob m : mobs) {
            if (kindOf(m) == LairRules.Kind.SKELETON) {
                skeletons++;
            } else {
                zombies++;
            }
        }
        return LairRules.nextKind(zombies, skeletons);
    }

    /**
     * The lair's spawn points, in the order they are tried (lair_energy.md 3.3): the spawn cell inside each working nest
     * in {@code working}, taking turns ({@link BaseState#nestTurn}: the nest after the last one used comes first), then
     * the hall's {@code SPAWN} point.
     */
    public static List<BlockPos> spawnPoints(BaseState lair, List<LairBuilding> working) {
        List<BlockPos> out = new ArrayList<>();
        int n = working.size();
        int[] cell = LairPlans.spawnCell();
        for (int i = 0; i < n; i++) {
            LairBuilding nest = working.get(Math.floorMod(lair.nestTurn + i, n));
            out.add(nest.origin.offset(cell[0], cell[1], cell[2]));
        }
        BlockPos hall = lair.point(BaseState.SPAWN);
        if (hall != null) {
            out.add(hall);
        }
        return out;
    }

    /** The lair's working nests now (at least {@link LairRules#NEST_WORKS} of their planned blocks standing). */
    public static List<LairBuilding> workingNests(ServerLevel level, BaseState lair) {
        List<LairBuilding> out = new ArrayList<>();
        for (LairBuilding b : lair.lairBuildings) {
            if (b.kind == LairBuilding.Kind.NEST && LairRules.nestWorks(LairGrowth.survey(level, null, lair, b).standing())) {
                out.add(b);
            }
        }
        return out;
    }

    /**
     * Whether a monster may appear at {@code at}: the cell and the one above it hold no solid block (nothing with a
     * collision shape: a player's block on the spawn point would suffocate it) and no fluid, and no living thing stands
     * there (lair_energy.md 3.1).
     */
    public static boolean freeSpawnCell(ServerLevel level, BlockPos at) {
        for (BlockPos p : new BlockPos[]{at, at.above()}) {
            BlockState s = level.getBlockState(p);
            if (!s.getCollisionShape(level, p).isEmpty() || !s.getFluidState().isEmpty()) {
                return false;
            }
        }
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(at).expandTowards(0, 1, 0), LivingEntity::isAlive).isEmpty();
    }

    /** The first of {@code points} with a free cell, or null. */
    public static BlockPos freeSpawnPoint(ServerLevel level, List<BlockPos> points) {
        for (BlockPos p : points) {
            if (level.isLoaded(p) && freeSpawnCell(level, p)) {
                return p;
            }
        }
        return null;
    }

    /** The lair's first spawn point with a free cell (its working nests in turn, then the hall), or null. */
    public static BlockPos freeSpawnPoint(ServerLevel level, BaseState lair) {
        return freeSpawnPoint(level, spawnPoints(lair, workingNests(level, lair)));
    }

    /**
     * Buys a monster of {@code kind} (the choice has checked the cap and the spawn tick) at the first of {@code points}
     * with a free cell: none in peaceful difficulty or with no free spawn cell; none that the lair cannot pay for (it
     * waits). Paid once the monster is in the level, with 8 soul particles at its feet. A monster that comes out of one of
     * the first {@code nests} points (a working nest's) passes the next turn to the other nest. Returns the monster, or
     * null.
     */
    public static Mob buy(ServerLevel level, CampaignData data, BaseState lair, LairRules.Kind kind, List<BlockPos> points, int nests) {
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            return null;
        }
        BlockPos at = freeSpawnPoint(level, points);
        if (at == null) {
            return null;
        }
        int cost = LairRules.cost(kind);
        if (!LairRules.affords(lair.lairEnergy, cost)) {
            return null;
        }
        Mob m = BaseBuilder.spawnLairMob(level, data, lair, type(kind), at);
        if (m == null) {
            return null;
        }
        LairEnergy.add(data, lair, -cost);
        if (points.indexOf(at) < nests) {
            lair.nestTurn = Math.floorMod(lair.nestTurn + points.indexOf(at) + 1, Math.max(1, nests));
        }
        level.sendParticles(ParticleTypes.SOUL, at.getX() + 0.5, at.getY() + 0.1, at.getZ() + 0.5, 8, 0.3, 0.1, 0.3, 0.02);
        return m;
    }

    // ------------------------------------------------------------------ raids (unchanged until task T5)

    /**
     * The lair's raid: once every {@code war.lairRaidIntervalTicks}, with at least 4 monsters, on the nearest standing
     * settlement within 300 blocks, sending max(2, half) of its monsters to break its heart; the raid ends at the target's
     * fall, when no raider is left, or after 24000 ticks.
     */
    static void raid(ServerLevel level, CampaignData data, BaseState lair, List<Mob> mobs, long t) {
        if (lair.lairRaidTarget >= 0) {
            BaseState target = data.base(lair.lairRaidTarget);
            List<Mob> raiders = mobs.stream().filter(m -> m.getPersistentData().getInt("factionclash_raid") == lair.lairRaidTarget + 1).toList();
            boolean over = target == null || target.destroyed || raiders.isEmpty() || t - lair.lastLairRaid > 24000;
            if (!over) {
                BlockPos heart = target.point(BaseState.HEART);
                int atHeart = 0;
                for (Mob m : raiders) {
                    if (m.blockPosition().closerThan(heart, 4.5)) {
                        atHeart++;
                    }
                    if (m.getTarget() == null && m.blockPosition().closerThan(heart, 30)) {
                        m.getNavigation().moveTo(heart.getX() + 0.5, heart.getY(), heart.getZ() + 0.5, 1.0);
                    }
                }
                if (atHeart > 0) {
                    lair.lairRaidProgress += PERIOD * atHeart;
                    level.destroyBlockProgress(-lair.id - 1000, heart, Math.min(9, lair.lairRaidProgress * 10 / 3000));
                    if (lair.lairRaidProgress >= 3000) {
                        level.destroyBlockProgress(-lair.id - 1000, heart, -1);
                        CampaignManager.destroyBase(level, target, FactionType.HOLLOW, "Hollow raiders");
                        over = true;
                    }
                }
            }
            if (over) {
                endRaid(data, lair, raiders);
            }
            return;
        }
        if (t - lair.lastLairRaid < FCConfig.LAIR_RAID_INTERVAL_TICKS.get() || mobs.size() < 4) {
            return;
        }
        // The Hollow senses settlements within its territory (PROPOSED: 300 blocks): an explicit exception to "a faction
        // knows only what its people saw" (docs/design/knowledge.md), its monsters never leave the lair to scout
        BaseState target = null;
        double best = 300 * 300;
        for (BaseState b : data.bases.values()) {
            if (b.isSettlement() && !b.destroyed && b.center.distSqr(lair.center) < best) {
                best = b.center.distSqr(lair.center);
                target = b;
            }
        }
        if (target == null) {
            return;
        }
        int n = Math.max(2, mobs.size() / 2);
        for (int i = 0; i < n && i < mobs.size(); i++) {
            Mob m = mobs.get(i);
            m.getPersistentData().putInt("factionclash_raid", target.id + 1);
            if (m instanceof PathfinderMob pm) {
                pm.restrictTo(target.point(BaseState.HEART), 4);
            }
        }
        lair.lairRaidTarget = target.id;
        lair.lastLairRaid = t;
        lair.lairRaidProgress = 0;
        data.setDirty();
        FactionClash.LOGGER.info("Hollow lair {} raids {} with {} monsters", lair.id, target.faction.displayName, n);
    }

    /** Ends the lair's raid: its raiders are leashed to the lair again. */
    public static void endRaid(CampaignData data, BaseState lair, List<Mob> raiders) {
        for (Mob m : raiders) {
            m.getPersistentData().remove("factionclash_raid");
            if (m instanceof PathfinderMob pm) {
                pm.restrictTo(lair.center, 10);
            }
        }
        lair.lairRaidTarget = -1;
        lair.lairRaidProgress = 0;
        data.setDirty();
    }
}
