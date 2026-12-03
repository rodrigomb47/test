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
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * A Hollow lair's step, once per director period ({@code docs/design/lair_energy.md} 4.1; until task T2 this was
 * {@code FactionDirector.lair}). In order: on its first step on this server its chunks are forced (under the energy rules
 * its whole ground, the square of 28 round its centre, so a monster out of a nest ticks with no player near; task T4); the
 * roll call of its monsters (a death on its ground is known at once, one far off after {@link #MISSED_AFTER} ticks
 * away); under the energy rules the pulse of gathering, the threat its monsters see at home ({@link #threat}) and the
 * kills its monsters carry home ({@link LairEnergy}), then the choice of what to spend on ({@link #spend}: the full
 * choice, {@link LairPolicy#decide}, since task T6); the monsters' chunk areas; its raid ({@link #raid}) on the nearest
 * settlement it senses.
 *
 * <p><b>The sense</b> (task T5, lair_energy.md 3.4). Under the energy rules a lair senses every standing settlement whose
 * centre lies within its {@link #senseRange range}, horizontally from its centre: {@code war.lairDetectBase} plus 5 for
 * each standing bone block of its watch spire's column, at most {@code war.lairDetectMax}. It reads only where a
 * settlement stands and whether it has fallen. The range is read once a step, before anything grows, and both the choice
 * (a lair that senses nothing grows its spire first) and the raid read that one value. With {@code war.lairEnergy}
 * false the sense of before: any standing settlement within 300 blocks, in 3D.</p>
 *
 * <p><b>Spawning.</b> Under the energy rules a monster is <b>bought</b>, on one period in four, while the lair is under
 * its cap (5, plus 4 for each working nest, at most 12): its kind keeps the lair's mix ({@link LairRules#nextKind}), it
 * costs {@link LairRules#cost} and is paid once it is in the level; a lair that cannot pay waits. It comes out of a
 * working nest if the lair has one (two take turns), else at the hall's spawn point. There is no spawn, and no payment,
 * in peaceful difficulty (vanilla would discard the monster on its next tick) or when no spawn point has a
 * {@link #freeSpawnCell free cell} (a block or someone on it would suffocate the new monster or wall it in). With
 * {@code war.lairEnergy} false the lair is the one of before: its cap grows by one a day, a missing monster is replaced
 * for free, of a random kind (60% zombies), at the hall's spawn point, nothing grows, nothing threatens it, and its raid
 * party is the first of its monsters in the roll call's order.</p>
 *
 * <p><b>The threat</b> (task T6, lair_energy.md 4.2). Under the energy rules a lair is threatened for
 * {@link LairRules#THREAT_TICKS} after one of its monsters, on its ground and not on a raid, targets a person on the
 * ground or was hurt by one ({@link #threat}, read each step), or after one of its monsters dies on its ground
 * ({@link #monsterDied}). A threatened lair under its cap buys defenders first (rule 1 of the choice).</p>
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
        // the sense, read once this step before anything grows: the choice and the raid read the same range
        int range = senseRange(level, lair);
        if (energy) {
            threat(data, lair, mobs, t);
            LairEnergy.carryHome(data, lair, mobs);
            spend(level, data, lair, mobs, t, range);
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
        raid(level, data, lair, mobs, t, range);
    }

    // ------------------------------------------------------------------ the sense (lair_energy.md 3.4, task T5)

    /** The sense of before, with {@code war.lairEnergy} false: any standing settlement within this many blocks, in 3D. */
    public static final int OLD_SENSE = 300;

    /**
     * How far the lair senses settlements now: under the energy rules {@code war.lairDetectBase} plus
     * {@link LairRules#DETECT_PER_BLOCK} for each standing bone block of its spire's column (the standing cells, not the
     * unbroken run from the plinth), at most {@code war.lairDetectMax} ({@link LairRules#range}); a lair with no spire
     * senses {@code war.lairDetectBase}. With {@code war.lairEnergy} false, {@link #OLD_SENSE}.
     */
    public static int senseRange(ServerLevel level, BaseState lair) {
        if (!LairEnergy.enabled()) {
            return OLD_SENSE;
        }
        LairBuilding spire = LairGrowth.building(lair, LairView.SPIRE);
        int column = spire == null ? 0 : LairGrowth.survey(level, null, lair, spire).column();
        return LairRules.range(FCConfig.LAIR_DETECT_BASE.get(), FCConfig.LAIR_DETECT_MAX.get(), column);
    }

    /**
     * The range {@link #senseRange} gives now, changing nothing (the dump, task T7): its spire surveyed with
     * {@link LairGrowth#peek}, so a building found whole is not marked complete by an operator's look.
     */
    public static int rangeNow(ServerLevel level, BaseState lair) {
        if (!LairEnergy.enabled()) {
            return OLD_SENSE;
        }
        LairBuilding spire = LairGrowth.building(lair, LairView.SPIRE);
        int column = spire == null ? 0 : LairGrowth.peek(level, spire).column();
        return LairRules.range(FCConfig.LAIR_DETECT_BASE.get(), FCConfig.LAIR_DETECT_MAX.get(), column);
    }

    /**
     * The settlement the lair senses nearest within {@code range}, or null: under the energy rules the nearest standing
     * settlement whose centre lies within the range horizontally, the edge included ({@link LairRules#nearestSensed});
     * with {@code war.lairEnergy} false the nearest standing one closer than {@link #OLD_SENSE} in 3D, as before. It
     * reads only where each settlement stands and whether it has fallen.
     */
    public static BaseState sensed(CampaignData data, BaseState lair, int range) {
        if (!LairEnergy.enabled()) {
            BaseState target = null;
            double best = (double) OLD_SENSE * OLD_SENSE;
            for (BaseState b : data.bases.values()) {
                if (b.isSettlement() && !b.destroyed && b.center.distSqr(lair.center) < best) {
                    best = b.center.distSqr(lair.center);
                    target = b;
                }
            }
            return target;
        }
        List<LairRules.Place> places = new ArrayList<>();
        for (BaseState b : data.bases.values()) {
            if (b.isSettlement() && b.center != null) {
                places.add(new LairRules.Place(b.id, b.center.getX(), b.center.getZ(), b.destroyed));
            }
        }
        LairRules.Place p = LairRules.nearestSensed(lair.center.getX(), lair.center.getZ(), range, places);
        return p == null ? null : data.base(p.id());
    }

    // ------------------------------------------------------------------ the threat (lair_energy.md 4.2, task T6)

    /**
     * Whether {@code e} is a person whose fight threatens a lair: a faction NPC or hero (not a display copy), or a player
     * in survival or adventure mode ({@link LairEnergy#person}, a creative player left out).
     */
    public static boolean threatPerson(Entity e) {
        return e != null && e.isAlive() && LairEnergy.person(e) && !(e instanceof ServerPlayer p && p.isCreative());
    }

    /**
     * Reads the threat its monsters see at home, under the energy rules, at the period {@code t}: when one of its living
     * {@code mobs} on its ground and not on a raid targets a person on the ground, or was last hurt by one (vanilla keeps
     * that 100 ticks, one period), the lair's {@link BaseState#lastThreatAt} becomes {@code t}
     * ({@link LairRules#threatens}). Raiders fighting at their target are no threat to the lair. Returns whether it was
     * threatened this step.
     */
    public static boolean threat(CampaignData data, BaseState lair, List<Mob> mobs, long t) {
        for (Mob m : mobs) {
            boolean onGround = FactionDirector.atLair(lair, m.blockPosition());
            boolean onRaid = m.getPersistentData().getInt("factionclash_raid") > 0;
            for (LivingEntity foe : new LivingEntity[]{m.getTarget(), m.getLastHurtByMob()}) {
                if (foe != null && LairRules.threatens(onGround, onRaid, threatPerson(foe),
                        FactionDirector.atLair(lair, foe.blockPosition()))) {
                    lair.lastThreatAt = LairRules.threatStamp(t);
                    data.setDirty();
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * A monster of {@code lair} died ({@code FCEvents.onDeath}): under the energy rules, a death on the lair's own
     * ground threatens the lair from that moment ({@code gameTime}), whatever killed it, but a generic kill (an
     * operator's {@code /kill}, the Hollow's fall) is no death in the world, as it gives no kill energy either. Returns
     * whether the lair was threatened.
     */
    public static boolean monsterDied(ServerLevel level, CampaignData data, BaseState lair, LivingEntity dead, DamageSource source) {
        if (!LairEnergy.enabled() || lair == null || lair.destroyed || level.dimension() != Level.OVERWORLD
                || source.is(DamageTypes.GENERIC_KILL) || !FactionDirector.atLair(lair, dead.blockPosition())) {
            return false;
        }
        lair.lastThreatAt = LairRules.threatStamp(level.getGameTime());
        data.setDirty();
        return true;
    }

    // ------------------------------------------------------------------ the choice (lair_energy.md 4.3, task T6)

    /**
     * What the lair spends its energy on this period, under the energy rules (lair_energy.md 4, {@link LairPolicy#decide}):
     * its buildings are surveyed, its cap is {@code war.lairBaseCap} plus 4 for each working nest ({@link LairRules#cap};
     * the cap's daily growth is gone), whether it senses a settlement within {@code range} is read ({@link #sensed}) and
     * whether it is threatened ({@link BaseState#lastThreatAt}, within {@link LairRules#THREAT_TICKS} of {@code t}), the
     * next nest's site is searched for one quadrant at a time ({@link LairSites}), and then the eight rules of 4.3 choose,
     * with "can't act, can't pay" and the reserve. The spire is begun on the roof, and a new nest at its site (checked
     * again first), when the choice first grows it. Returns the decision, also kept in {@link BaseState#lairDecision}; a
     * line in the server log tells it when its reason changes ({@link LairPolicy#logDue}), at most one a lair every
     * {@link LairPolicy#LOG_EVERY} ticks.
     */
    static LairPolicy.Decision spend(ServerLevel level, CampaignData data, BaseState lair, List<Mob> mobs, long t, int range) {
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
        Set<BlockPos> shut = shutNests(level, working);
        LairView.Builder v = LairView.builder()
                .energy(lair.lairEnergy)
                .monsters(zombies, skeletons)
                .away(Math.max(0, lair.lairMobs.size() - mobs.size()))
                .cap(cap)
                .spawnTick(LairRules.onPulse(t))
                .peaceful(level.getDifficulty() == Difficulty.PEACEFUL)
                .freeSpawnCell(freeSpawnPoint(level, points, shut) != null)
                .range(range)
                .sensed(sensed(data, lair, range) != null)
                .threatened(LairRules.threatened(t, lair.lastThreatAt))
                .spire(spire);
        nests.forEach(v::nest);
        if (lair.nestSite != null && nests.size() < LairRules.NEST_MAX) {
            v.nestSite(LairView.Building.unbegun(lair.nestSite.name(), LairPlans.NEST_BLOCKS));
        }
        int read = lair.lairEnergy;
        LairPolicy.Decision d = LairPolicy.decide(v.build());
        lair.lairDecision = d;
        if (LairPolicy.logDue(d.reason(), lair.lairLoggedReason, t, lair.lairLoggedAt)) {
            // the operators' line (lair_energy.md 4.5): never said in chat
            FactionClash.LOGGER.info("Hollow lair {}: {}", lair.id, LairPolicy.describe(d, read));
            LairLog.write(LairLog.decision(lair, d, read, t)); // the same, for tools/rolltrack.py (task T7)
            lair.lairLoggedReason = d.reason();
            lair.lairLoggedAt = t;
        }
        switch (d.action()) {
            case SPAWN -> {
                Mob m = buy(level, data, lair, d.kind(), points, working.size(), shut);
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
     * Grows one block of the lair's building named {@code name}. A spire not begun yet is begun first on the hall's roof
     * over the heart, with a root in each roof hole under its plinth ({@link LairBuildings#spire}; task T5); a nest not begun
     * yet at the site the search found, if that site is still valid (else the site is dropped and the search goes on next
     * period).
     */
    static LairGrowth.Result grow(ServerLevel level, CampaignData data, BaseState lair, String name) {
        LairBuilding b = LairGrowth.building(lair, name);
        if (b == null && LairView.SPIRE.equals(name)) {
            b = LairBuildings.spire(level, lair);
            if (!LairGrowth.begin(data, lair, b)) {
                return LairGrowth.Result.CANT_ACT;
            }
        } else if (b == null) {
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

    /**
     * The spawn cells of the nests in {@code working} that a monster could not walk out of now ({@link LairBuildings#wayOut},
     * review findings 1 and 6): a player's blocks across the mouth, ground risen beyond it. A monster bought there would be
     * shut in for good (lair monsters break nothing), so such a nest is passed over as one whose spawn cell is taken; it
     * still works (its cap stands).
     */
    public static Set<BlockPos> shutNests(ServerLevel level, List<LairBuilding> working) {
        Set<BlockPos> out = new HashSet<>();
        int[] cell = LairPlans.spawnCell();
        for (LairBuilding nest : working) {
            if (!LairBuildings.wayOut(level, nest)) {
                out.add(nest.origin.offset(cell[0], cell[1], cell[2]));
            }
        }
        return out;
    }

    /** The first of {@code points} with a free cell and not in {@code shut} (a nest with no way out), or null. */
    public static BlockPos freeSpawnPoint(ServerLevel level, List<BlockPos> points, Set<BlockPos> shut) {
        for (BlockPos p : points) {
            if (!shut.contains(p) && level.isLoaded(p) && freeSpawnCell(level, p)) {
                return p;
            }
        }
        return null;
    }

    /**
     * The lair's first spawn point with a free cell (its working nests in turn, those a monster can walk out of, then the
     * hall), or null.
     */
    public static BlockPos freeSpawnPoint(ServerLevel level, BaseState lair) {
        List<LairBuilding> working = workingNests(level, lair);
        return freeSpawnPoint(level, spawnPoints(lair, working), shutNests(level, working));
    }

    /**
     * Buys a monster of {@code kind} (the choice has checked the cap and the spawn tick) at the first of {@code points}
     * with a free cell that is not in {@code shut} (a nest a monster could not walk out of, {@link #shutNests}): none in
     * peaceful difficulty or with no free spawn cell; none that the lair cannot pay for (it
     * waits). Paid once the monster is in the level, with 8 soul particles at its feet. A monster that comes out of one of
     * the first {@code nests} points (a working nest's) passes the next turn to the other nest. Returns the monster, or
     * null.
     */
    public static Mob buy(ServerLevel level, CampaignData data, BaseState lair, LairRules.Kind kind, List<BlockPos> points, int nests,
                          Set<BlockPos> shut) {
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            return null;
        }
        BlockPos at = freeSpawnPoint(level, points, shut);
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

    // ------------------------------------------------------------------ raids

    /**
     * The lair's raid: once every {@code war.lairRaidIntervalTicks}, with at least 4 monsters, on the nearest standing
     * settlement it senses within {@code range} ({@link #sensed}; task T5: the spire's range under the energy rules, 300
     * in 3D with them off), sending max(2, half) of its monsters ({@link #party}) to break its heart; the raid ends at the
     * target's fall, when no raider is left, or after 24000 ticks. A raid under way keeps its target whatever the range
     * does.
     */
    static void raid(ServerLevel level, CampaignData data, BaseState lair, List<Mob> mobs, long t, int range) {
        if (lair.lairRaidTarget >= 0) {
            BaseState target = data.base(lair.lairRaidTarget);
            List<Mob> raiders = mobs.stream().filter(m -> m.getPersistentData().getInt("factionclash_raid") == lair.lairRaidTarget + 1).toList();
            boolean over = target == null || target.destroyed || raiders.isEmpty() || t - lair.lastLairRaid > 24000;
            // why it is over, for the operators' FC_LAIR raid_end line (lair_energy.md 7.4, task T7)
            String why = target == null || target.destroyed ? "target_gone" : raiders.isEmpty() ? "no_raiders" : "timeout";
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
                        why = "fell";
                    }
                }
            }
            if (over) {
                LairLog.write(LairLog.raidEnd(lair, lair.lairRaidTarget, target, raiders, lair.lastLairRaid, t, why));
                endRaid(data, lair, raiders);
            }
            return;
        }
        if (t - lair.lastLairRaid < FCConfig.LAIR_RAID_INTERVAL_TICKS.get() || mobs.size() < 4) {
            return;
        }
        // The Hollow senses settlements within its range: an explicit exception to "a faction knows only what its people
        // saw" (docs/design/knowledge.md 9), kept by the owner; its monsters never leave the lair to scout
        BaseState target = sensed(data, lair, range);
        if (target == null) {
            return;
        }
        List<Mob> party = party(mobs, LairEnergy.enabled());
        int n = party.size();
        for (Mob m : party) {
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
        LairLog.write(LairLog.raid(lair, target, party, t));
    }

    /**
     * The raid party from the lair's living {@code mobs} (in the roll call's order): under the energy rules
     * ({@code byKind}) taken in turn by kind, each time the kind furthest above its share of the lair's mix at the launch
     * ({@link LairRules#party}; task T6), the first of that kind in the roll call's order, so those left at home keep the
     * mix; with {@code war.lairEnergy} false the first max(2, half) in the roll call's order, as before.
     */
    public static List<Mob> party(List<Mob> mobs, boolean byKind) {
        int n = LairRules.partySize(mobs.size());
        if (!byKind) {
            return new ArrayList<>(mobs.subList(0, n));
        }
        int zombies = 0, skeletons = 0;
        for (Mob m : mobs) {
            if (kindOf(m) == LairRules.Kind.SKELETON) {
                skeletons++;
            } else {
                zombies++;
            }
        }
        List<Mob> left = new ArrayList<>(mobs);
        List<Mob> out = new ArrayList<>();
        for (LairRules.Kind k : LairRules.party(zombies, skeletons)) {
            for (int i = 0; i < left.size(); i++) {
                if (kindOf(left.get(i)) == k) {
                    out.add(left.remove(i));
                    break;
                }
            }
        }
        return out;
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
