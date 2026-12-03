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
 * monster is waiting for. A spawn on a period that is not a spawn tick waits too. One exception (review finding 7): a
 * repair (rule 3) the lair cannot pay gives way to a muster (rule 5) it can act on and pay on this spawn tick, so a player
 * who breaks a block every period cannot keep the lair from ever buying a monster. Growth by rules 3, 6 and 7 needs
 * {@link LairRules#growthNeed}: the block's price plus {@link LairRules#RESERVE} once a settlement is sensed; rule 4 and
 * spawning spend everything. Nothing here is said in chat; the decision and its reason are for the operators.</p>
 *
 * <p>Pure rules, no Minecraft classes (task T1). The game reads {@link #decide} every director period since task T6
 * ({@code LairRuntime.spend}; tasks T4 and T5 read a shorter interim choice, replaced by this one). An operator's log
 * line tells each change of reason ({@link #describe}, {@link #logDue}).</p>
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
                Decision repair = grow(v, 3, b, REPAIR, LairRules.growthNeed(v.sensed()));
                if (repair.action() == Action.WAIT && spawnCanAct && spawnCanPay) {
                    // a repair it cannot pay gives way to a muster it can (review finding 7): else a player who breaks a
                    // block every period keeps the lair waiting on the repair for good, and it never buys a monster
                    return new Decision(Action.SPAWN, 5, null, kind, MUSTER);
                }
                return repair;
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

    // ------------------------------------------------------------------ the operators' log line (design 4.5)

    /** PROPOSED: the least time between two log lines of one lair (a log line is written when the reason changes). */
    public static final int LOG_EVERY = 1200;

    /**
     * Whether a lair whose decision now has {@code reason} writes its log line at {@code now}: the reason differs from the
     * one last written ({@code lastReason}, null when none has been written since the server started), and at least
     * {@link #LOG_EVERY} ticks have passed since that line ({@code lastAt}). A change that comes sooner is written once
     * the time is up, if the reason still differs then.
     */
    public static boolean logDue(String reason, String lastReason, long now, long lastAt) {
        return reason != null && !reason.equals(lastReason) && (lastReason == null || now - lastAt >= LOG_EVERY);
    }

    /**
     * The decision as the log line tells it, after "Hollow lair N: ": its reason, then what it is about and the energy the
     * choice read, for example "brood (nest NE 14/53, energy 42)", "muster (a zombie, energy 30)", "defend (waits for a
     * skeleton, energy 4)", "repair (waits for spire 51/54, energy 17)" or "save (energy 120)". A building is told by its
     * standing and planned blocks as the choice read them, before this period's block grows.
     */
    public static String describe(Decision d, int energy) {
        String what;
        if (d.building() != null) {
            what = label(d.building().name()) + " " + d.building().standing() + "/" + d.building().planned();
        } else if (d.kind() != null) {
            what = d.kind() == Kind.SKELETON ? "a skeleton" : "a zombie";
        } else {
            what = null;
        }
        StringBuilder out = new StringBuilder(d.reason()).append(" (");
        if (what != null) {
            out.append(d.action() == Action.WAIT ? "waits for " : "").append(what).append(", ");
        }
        return out.append("energy ").append(energy).append(")").toString();
    }

    /** A building's record name as the log line tells it: "spire", or "nest" and its quadrant ("nest NE"). */
    static String label(String name) {
        if (LairView.SPIRE.equals(name)) {
            return "spire";
        }
        for (LairRules.Quadrant q : LairRules.Quadrant.values()) {
            if (LairView.nestName(q).equals(name)) {
                return "nest " + q.name();
            }
        }
        return name;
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
