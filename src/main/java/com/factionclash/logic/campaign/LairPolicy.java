package com.factionclash.logic.campaign;

import com.factionclash.logic.campaign.LairRules.Kind;
import com.factionclash.logic.campaign.LairView.Building;

import java.util.ArrayList;
import java.util.List;

/**
 * The Hollow's choice ({@code docs/design/lair_energy.md} 4.3): what a lair does with its energy this director period,
 * from its own view ({@link LairView}). The rules, in order:
 *
 * <ol>
 *   <li>threatened and under the cap: <b>spawn</b> ("defend"). While it waits for the spawn, only rule 4 may grow (the
 *   spire while nothing is sensed), and nothing else runs;</li>
 *   <li>fewer than {@link LairRules#MIN_HOME} monsters (and under the cap): <b>spawn</b> ("rebuild the garrison");</li>
 *   <li>a complete building misses growable cells: <b>grow</b> it, the spire first while nothing is sensed, else the
 *   nests first ("repair");</li>
 *   <li>no settlement sensed and the spire unfinished: <b>grow the spire</b> ("seek");</li>
 *   <li>under the cap: <b>spawn</b> ("muster");</li>
 *   <li>an unfinished nest, or fewer than {@link LairRules#NEST_MAX} nests begun and a quadrant with a site: <b>grow a
 *   nest</b>, the begun one first ("brood");</li>
 *   <li>the spire unfinished: <b>grow the spire</b> ("watch farther");</li>
 *   <li>otherwise <b>save</b> ("save").</li>
 * </ol>
 *
 * <p><b>Can't act, can't pay.</b> A rule whose action cannot happen this period gives way to the next rule: a spawn in
 * peaceful difficulty or with no free spawn cell, a growth with no cell it can grow. A rule that could act but cannot pay
 * <b>waits</b>: the lair saves for it and nothing below it runs, so the lair never spends on a nest the energy a needed
 * monster is waiting for. A spawn on a period that is not a spawn tick waits too. Growth by rules 3, 6 and 7 needs
 * {@link LairRules#growthNeed}: the block's price plus {@link LairRules#RESERVE} once a settlement is sensed; rule 4 and
 * spawning spend everything. Nothing here is said in chat; the decision and its reason are for the operators.</p>
 *
 * <p>Pure rules, no Minecraft classes (task T1); the game reads {@link #decide} from task T6, and until then
 * {@link #interim}, a shorter choice (tasks T4 and T5).</p>
 */
public final class LairPolicy {
    private LairPolicy() {
    }

    /** What a lair does this period. */
    public enum Action {
        /** Buy a monster of the decision's kind. */
        SPAWN,
        /** Grow one block of the decision's building. */
        GROW,
        /** Save for the decision's spawn or block, which it cannot pay yet; nothing below its rule runs. */
        WAIT,
        /** Nothing to buy: keep the energy (up to {@link LairRules#ENERGY_MAX}). */
        SAVE
    }

    public static final String DEFEND = "defend";
    public static final String GARRISON = "rebuild the garrison";
    public static final String REPAIR = "repair";
    public static final String SEEK = "seek";
    public static final String MUSTER = "muster";
    public static final String BROOD = "brood";
    public static final String WATCH = "watch farther";
    public static final String SAVING = "save";

    /**
     * A decision: its {@code action}, the {@code rule} (1 to 8) that made it, the {@code building} to grow or waited for
     * (null for a spawn or a save), the {@code kind} to spawn or waited for (null for a growth or a save), and the
     * {@code reason} shown to operators.
     */
    public record Decision(Action action, int rule, Building building, Kind kind, String reason) {
    }

    /** The decision for a lair with view {@code v}. */
    public static Decision decide(LairView v) {
        boolean underCap = v.monsters() < v.cap();
        Kind kind = LairRules.nextKind(v.zombies(), v.skeletons());
        boolean spawnCanAct = underCap && !v.peaceful() && v.freeSpawnCell();
        boolean spawnCanPay = v.spawnTick() && LairRules.affords(v.energy(), LairRules.cost(kind));

        // 1. defend: under threat, buy defenders; while waiting, only the seeking spire grows
        if (v.threatened() && spawnCanAct) {
            if (spawnCanPay) {
                return new Decision(Action.SPAWN, 1, null, kind, DEFEND);
            }
            Decision seek = seek(v);
            if (seek != null && seek.action() == Action.GROW) {
                return seek;
            }
            return new Decision(Action.WAIT, 1, null, kind, DEFEND);
        }
        // 2. rebuild the garrison
        if (spawnCanAct && v.monsters() < LairRules.MIN_HOME) {
            return new Decision(spawnCanPay ? Action.SPAWN : Action.WAIT, 2, null, kind, GARRISON);
        }
        // 3. repair
        List<Building> broken = new ArrayList<>();
        if (!v.sensed()) {
            broken.add(v.spire());
        }
        broken.addAll(v.nests());
        if (v.sensed()) {
            broken.add(v.spire());
        }
        for (Building b : broken) {
            if (b.complete() && b.growable()) {
                return grow(v, 3, b, REPAIR, LairRules.growthNeed(v.sensed()));
            }
        }
        // 4. seek
        Decision seek = seek(v);
        if (seek != null) {
            return seek;
        }
        // 5. muster
        if (spawnCanAct) {
            return new Decision(spawnCanPay ? Action.SPAWN : Action.WAIT, 5, null, kind, MUSTER);
        }
        // 6. brood: the begun nest first, then a new one at the quadrant's site
        for (Building n : v.nests()) {
            if (!n.complete() && n.growable()) {
                return grow(v, 6, n, BROOD, LairRules.growthNeed(v.sensed()));
            }
        }
        if (v.nests().size() < LairRules.NEST_MAX && v.nestSite() != null && v.nestSite().growable()) {
            return grow(v, 6, v.nestSite(), BROOD, LairRules.growthNeed(v.sensed()));
        }
        // 7. watch farther
        if (!v.spire().complete() && v.spire().growable()) {
            return grow(v, 7, v.spire(), WATCH, LairRules.growthNeed(v.sensed()));
        }
        // 8. save
        return new Decision(Action.SAVE, 8, null, null, SAVING);
    }

    /**
     * The interim choice of tasks T4 and T5, before the full choice is wired in (T6): <b>repair</b> a complete building
     * that misses growable cells (the spire first while no settlement is sensed, else the nests first; rule 3, "repair"),
     * else <b>grow the spire</b> while no settlement is sensed and it is unfinished (rule 4, "seek", spending everything;
     * task T5), else <b>spawn</b> while under the cap (rule 5, "muster"), else <b>grow a nest</b>, the begun one first (rule
     * 6, "brood"), else <b>save</b> (rule 8). "Can't act, can't pay" as in {@link #decide}: a rule that cannot act this
     * period gives way to the next, one that could act but cannot pay (or a spawn off a spawn tick) waits and nothing below
     * it runs. It keeps no reserve, reads no threat and no {@link LairRules#MIN_HOME}, and does not grow the spire past
     * what it needs to sense a settlement (rule 7, "watch farther"; task T6 brings them all); since a spawn that can act
     * waits off its spawn tick, a lair under its cap never broods.
     */
    public static Decision interim(LairView v) {
        boolean underCap = v.monsters() < v.cap();
        Kind kind = LairRules.nextKind(v.zombies(), v.skeletons());
        boolean spawnCanAct = underCap && !v.peaceful() && v.freeSpawnCell();
        boolean spawnCanPay = v.spawnTick() && LairRules.affords(v.energy(), LairRules.cost(kind));
        // repair: the spire first while nothing is sensed (task T5), else the nests first
        List<Building> broken = new ArrayList<>();
        if (!v.sensed()) {
            broken.add(v.spire());
        }
        broken.addAll(v.nests());
        if (v.sensed()) {
            broken.add(v.spire());
        }
        for (Building b : broken) {
            if (b.complete() && b.growable()) {
                return grow(v, 3, b, REPAIR, LairRules.BLOCK_COST);
            }
        }
        // seek: the spire while nothing is sensed (task T5)
        Decision seek = seek(v);
        if (seek != null) {
            return seek;
        }
        // spawn to the cap
        if (spawnCanAct) {
            return new Decision(spawnCanPay ? Action.SPAWN : Action.WAIT, 5, null, kind, MUSTER);
        }
        // brood: the begun nest first, then a new one at the quadrant's site
        for (Building n : v.nests()) {
            if (!n.complete() && n.growable()) {
                return grow(v, 6, n, BROOD, LairRules.BLOCK_COST);
            }
        }
        if (v.nests().size() < LairRules.NEST_MAX && v.nestSite() != null && v.nestSite().growable()) {
            return grow(v, 6, v.nestSite(), BROOD, LairRules.BLOCK_COST);
        }
        return new Decision(Action.SAVE, 8, null, null, SAVING);
    }

    /** Rule 4: the spire, while nothing is sensed and it is unfinished; null when the rule does not apply or cannot act. */
    private static Decision seek(LairView v) {
        if (v.sensed() || v.spire().complete() || !v.spire().growable()) {
            return null;
        }
        return grow(v, 4, v.spire(), SEEK, LairRules.BLOCK_COST);
    }

    private static Decision grow(LairView v, int rule, Building b, String reason, int need) {
        return new Decision(LairRules.affords(v.energy(), need) ? Action.GROW : Action.WAIT, rule, b, null, reason);
    }
}
