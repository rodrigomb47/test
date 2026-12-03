package com.factionclash.work;

import com.factionclash.campaign.BaseWatch;
import com.factionclash.campaign.Report;
import com.factionclash.faction.FactionType;
import com.factionclash.logic.campaign.Intel;
import com.factionclash.logic.campaign.ReconOptic;
import com.factionclash.logic.campaign.ReconRules;
import com.factionclash.logic.campaign.ReconRules.Side;
import com.factionclash.logic.campaign.ReconWatch;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * A recon scout's trip ({@code docs/design/recon.md} 3.5 and 3.6, task R4b): what its order named (the target as its
 * faction reported it: position, faction, kind), the sides it tries in order, how far it got, the column it climbs at,
 * its pillar, the looks of its climb, its watch and what it brings home. {@link ScoutJob} drives it; this holds the state
 * and saves it with the job, so a reload resumes the trip where it was: on the way, on the pillar, midway through the
 * watch (the faces it counted kept by UUID, {@link BaseWatch#saveWatch}).
 *
 * <p>What it brings home is held apart from the scout's other reports ({@link #brought}): never capped with them, told at
 * the station first, lost with the scout if it dies on the way.</p>
 */
final class ReconTrip {
    /** Where the trip stands. */
    enum Phase {
        /** At home: dirt from the storehouse, or dug by hand, before it sets out. */
        PREPARE,
        /** On the way to the side it tries, round the base outside the standoff where it must. */
        APPROACH,
        /** Walking to the foot of a vantage column on that side. */
        FOOT,
        /** At the column: the climb and its looks, the watch, the way down. */
        PILLAR,
        /**
         * Done at the target: going home with what it saw, first round the base by the corners of the standoff's square to
         * the side facing home when it is on another ({@link #waypoints}), not across the enemy's alarm box (a monster
         * met on the way is stepped round; enemy soldiers that turn it home in a retreat send it straight home, as on
         * any trip).
         */
        DONE
    }

    /** What it does at its column. */
    enum Step {
        /** Building up and looking after each block (or the look from the ground at a lair). */
        CLIMB,
        /** Watching from the top. */
        WATCH,
        /** Taking the pillar down (to the next side, or home). */
        DOWN
    }

    /** Why the trip at the target ended. */
    enum End {
        /** It has not ended. */
        NONE,
        /** The watch is over (or the trip's time ran out): home with the report. */
        HOME,
        /** Hurt, or its pillar broken under it: down, and home in a retreat. */
        RETREAT
    }

    // ---- the order, as the faction knows its target ----
    final BlockPos target;
    final FactionType subject;
    final Report.Kind kind;
    final boolean urgent;
    /** From home to the target (blocks), for the trip's plan ({@code Whereabouts.reconPlan}). */
    final double distance;
    /** The sides this trip tries, in order ({@link ReconRules#tripSides}), and the one it is at. */
    final List<Side> sides;
    int side;
    /** The sides tried so far on this trip (a mask). */
    int tried;
    Phase phase = Phase.PREPARE;

    // ---- the column ----
    /** The foot of the column it walks to or stands at (null: none chosen on this side yet), and its rise over the floor. */
    BlockPos foot;
    int rise;
    /** The pillar at the column (saved). */
    Scaffold.Pillar pillar;
    Step step = Step.CLIMB;
    /** The first height whose look was good (-1: none yet), and the height of the climb's last look (-1: none). */
    int firstGood = -1;
    int lookedAt = -1;
    /** The best single look of the trip (for a blind report): its yard points, middle, time and height. */
    int bestPoints;
    boolean bestMiddle;
    long bestAt;
    int bestHeight;
    /** The watch (null until it starts), when it started, and the vantage it is kept from ("pillar 12"). */
    ReconWatch watch;
    long watchStartedAt;
    String vantage = "";
    /**
     * The instrument raised to its eye for the watch's samples that counted ({@link ReconOptic#id}: "spyglass", empty for
     * the eyes; task R12, and since the owner's rule of 2026-11-26 only an instrument in use at the sample): the watch's
     * report's tag. Cleared at the watch's start, set by each sample taken that saw the base.
     */
    String optic = "";
    /** The instrument in use at the trip's best single look (the tag of a blind report from it; empty for the eyes). */
    String bestOptic = "";
    End end = End.NONE;
    String why = "";
    /**
     * The trip ended at a settlement's column it could not climb for want of dirt (recon.md 3.8): it brings nothing of the
     * target home ({@link #brought} is null), and at the station its order is given back with no side tried and no failure.
     */
    boolean noDirt;
    /**
     * Its order had been given back for want of dirt once already when this trip took it: a climb short of dirt then counts
     * as any (the side tried, the blind look a failure), so a faction with no dirt to be had in its home area does not send
     * its scout out for ever on an order that never ends.
     */
    boolean dirtRetry;
    /**
     * The operators' record of the hold after the watch (recon.md 3.5, task R6; read by {@code /fc admin dump} and the watch's
     * {@code FC_RECON} line, never by the trip): how often it held still for an enemy close below, for how many ticks in
     * all, and since when it holds now (-1: it does not).
     */
    int holds;
    long heldTicks;
    long holdSince = -1;
    /**
     * A lair's buildings its samples saw (lair_energy.md 4.5, task T7): the tallest spire and the most nests of any one
     * sample ({@code BaseWatch.lairSeen}), added to the report's text it brings home. Text for players only.
     */
    BaseWatch.LairSeen buildings = BaseWatch.LairSeen.NONE;

    // ---- not saved: worked out again after a load ----
    /** The operators' truth of the target's box at the watch's last sample ({@code BaseWatch.truth}; null: not taken yet). */
    BaseWatch.Truth endTruth;
    /** The columns found on this side, best first, and the one it tries; the corners still to walk by; the walk's ticks. */
    List<ReconVantage.Vantage> columns;
    int columnIndex;
    List<ReconRules.Point> waypoints;
    int walkTicks, routeFailBase;
    /** How long the leg it walks now may take (worked out at the leg's start from its length). */
    long legBudget;

    ReconTrip(BlockPos target, FactionType subject, Report.Kind kind, boolean urgent, double distance, List<Side> sides) {
        this.target = target.immutable();
        this.subject = subject;
        this.kind = kind;
        this.urgent = urgent;
        this.distance = distance;
        this.sides = List.copyOf(sides);
    }

    boolean lair() {
        return kind == Report.Kind.LAIR;
    }

    /** "the Stoneguard settlement", "the Hollow lair". */
    String what() {
        return com.factionclash.campaign.ReconOrder.what(subject, kind);
    }

    /** The side it is at now (null once every side was tried). */
    Side current() {
        return side < sides.size() ? sides.get(side) : null;
    }

    /**
     * A look from height {@code height}, taken through {@code optic} (the instrument in use at that moment, {@link ReconOptic#id};
     * empty for the eyes): kept when it is the best of the trip (most points, then the middle).
     */
    void looked(ReconWatch.Sample s, int height, String optic) {
        lookedAt = height;
        if (s == null) {
            return;
        }
        boolean better = bestAt <= 0 || s.points() > bestPoints || s.points() == bestPoints && s.middle() && !bestMiddle;
        if (better) {
            bestPoints = s.points();
            bestMiddle = s.middle();
            bestAt = Math.max(1, s.at());
            bestHeight = height;
            bestOptic = optic == null ? "" : optic;
        }
    }

    /**
     * What the trip found at the target ({@code docs/design/recon.md} 4): the watch's focused report (good, or cut short
     * before {@link ReconRules#MIN_WATCH_TICKS} and so blind), else a blind report from its best look ("could not see
     * inside", with the share of the yard that look had: no count), else nothing (it never looked at the yard). By
     * {@code by}, the scout's name.
     */
    Intel.Recon result(String by) {
        if (watch != null && !watch.empty()) {
            return watch.recon(vantage, by, optic);
        }
        if (bestAt > 0) {
            String v = ReconRules.vantage(bestHeight, rise);
            return new Intel.Recon(0, 0, Map.of(), Intel.coverage(bestPoints), bestMiddle, 0, bestAt, v, by, Set.of(), bestOptic);
        }
        return null;
    }

    /**
     * The report it brings to the station: its target at the reported position, with what it found ({@link #result}) and
     * the sides it tried; null when it found nothing and tried no side (it never got there), or when it could not climb for
     * want of dirt ({@link #noDirt}). Only one with a recon is filed among the faction's reports; one without tells the order
     * its sides ({@code ReconOrders.atStation}).
     */
    Report brought(String by, long now) {
        if (noDirt) {
            return null;
        }
        Intel.Recon r = result(by);
        if (r == null && tried == 0) {
            return null;
        }
        String note = what().substring(4) + (r == null ? ", no vantage found" : r.good() ? ", " + r.soldiers()
                + (lair() ? " monsters" : " soldiers") + " counted from " + r.vantage() + through(r) : ", could not see inside");
        note += buildings.text();
        Report rep = new Report(kind, target, r == null ? now : Math.max(1, r.at()), subject, r == null || !r.good() ? 0 : r.soldiers(),
                Character.toUpperCase(note.charAt(0)) + note.substring(1));
        rep.recon = r;
        rep.reconSidesTried = tried;
        return rep;
    }

    /** " with a spyglass" for a recon watched through an instrument, nothing for the eyes. */
    static String through(Intel.Recon r) {
        ReconOptic o = ReconOptic.of(r);
        return o.none() ? "" : " with " + o.name();
    }

    CompoundTag save() {
        CompoundTag t = new CompoundTag();
        t.putLong("target", target.asLong());
        if (subject != null) {
            t.putString("subject", subject.id);
        }
        t.putString("kind", kind.name());
        t.putBoolean("urgent", urgent);
        t.putDouble("distance", distance);
        int[] s = new int[sides.size()];
        for (int i = 0; i < s.length; i++) {
            s[i] = sides.get(i).ordinal();
        }
        t.putIntArray("sides", s);
        t.putInt("side", side);
        t.putInt("tried", tried);
        t.putString("phase", phase.name());
        if (foot != null) {
            t.putLong("foot", foot.asLong());
            t.putInt("rise", rise);
        }
        if (pillar != null) {
            t.put("pillar", pillar.save());
        }
        t.putString("step", step.name());
        t.putInt("firstGood", firstGood);
        t.putInt("bestPoints", bestPoints);
        t.putBoolean("bestMiddle", bestMiddle);
        t.putLong("bestAt", bestAt);
        t.putInt("bestHeight", bestHeight);
        if (watch != null) {
            t.put("watch", BaseWatch.saveWatch(watch));
            t.putLong("watchStartedAt", watchStartedAt);
        }
        t.putString("vantage", vantage);
        if (!bestOptic.isEmpty()) {
            t.putString("bestOptic", bestOptic);
        }
        if (!optic.isEmpty()) {
            t.putString("optic", optic);
        }
        t.putString("end", end.name());
        t.putString("why", why);
        if (noDirt) {
            t.putBoolean("noDirt", true);
        }
        if (dirtRetry) {
            t.putBoolean("dirtRetry", true);
        }
        if (holds > 0) {
            t.putInt("holds", holds);
            t.putLong("heldTicks", heldTicks);
            t.putLong("holdSince", holdSince);
        }
        if (buildings.spireHeight() > 0 || buildings.nests() > 0) {
            t.putInt("spireSeen", buildings.spireHeight());
            t.putInt("nestsSeen", buildings.nests());
        }
        return t;
    }

    /** A trip as {@link #save} wrote it, or null when it cannot be read (an unknown kind). */
    static ReconTrip load(CompoundTag t) {
        Report.Kind kind;
        try {
            kind = Report.Kind.valueOf(t.getString("kind"));
        } catch (IllegalArgumentException e) {
            return null;
        }
        List<Side> sides = new ArrayList<>();
        for (int o : t.getIntArray("sides")) {
            if (o >= 0 && o < Side.values().length) {
                sides.add(Side.values()[o]);
            }
        }
        ReconTrip r = new ReconTrip(BlockPos.of(t.getLong("target")), t.contains("subject") ? FactionType.byId(t.getString("subject")) : null,
                kind, t.getBoolean("urgent"), t.getDouble("distance"), sides);
        r.side = t.getInt("side");
        r.tried = t.getInt("tried") & Side.ALL;
        r.phase = valueOf(Phase.class, t.getString("phase"), Phase.APPROACH);
        if (t.contains("foot")) {
            r.foot = BlockPos.of(t.getLong("foot"));
            r.rise = t.getInt("rise");
        }
        r.pillar = t.contains("pillar") ? Scaffold.Pillar.load(t.getCompound("pillar")) : null;
        r.step = valueOf(Step.class, t.getString("step"), Step.CLIMB);
        r.firstGood = t.contains("firstGood") ? t.getInt("firstGood") : -1;
        r.bestPoints = t.getInt("bestPoints");
        r.bestMiddle = t.getBoolean("bestMiddle");
        r.bestAt = t.getLong("bestAt");
        r.bestHeight = t.getInt("bestHeight");
        if (t.contains("watch")) {
            r.watch = BaseWatch.loadWatch(t.getCompound("watch"));
            r.watchStartedAt = t.getLong("watchStartedAt");
        }
        r.vantage = t.getString("vantage");
        r.optic = ReconOptic.byId(t.getString("optic")).id();
        r.bestOptic = ReconOptic.byId(t.getString("bestOptic")).id();
        r.end = valueOf(End.class, t.getString("end"), End.NONE);
        r.why = t.getString("why");
        r.noDirt = t.getBoolean("noDirt");
        r.dirtRetry = t.getBoolean("dirtRetry");
        r.holds = t.getInt("holds");
        r.heldTicks = t.getLong("heldTicks");
        r.buildings = new BaseWatch.LairSeen(Math.max(0, t.getInt("spireSeen")), Math.max(0, t.getInt("nestsSeen")));
        r.holdSince = t.contains("holdSince") ? t.getLong("holdSince") : -1;
        if (r.phase == Phase.PILLAR && r.pillar == null) {
            r.phase = Phase.FOOT; // (a pillar that could not be read: the column is walked to again)
        }
        if (r.phase == Phase.FOOT && r.foot == null) {
            r.phase = Phase.APPROACH;
        }
        return r;
    }

    private static <E extends Enum<E>> E valueOf(Class<E> c, String name, E fallback) {
        try {
            return Enum.valueOf(c, name);
        } catch (IllegalArgumentException e) {
            return fallback;
        }
    }
}
