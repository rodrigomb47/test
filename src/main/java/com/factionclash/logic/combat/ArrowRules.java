package com.factionclash.logic.combat;

import java.util.Collection;

/**
 * Pure rules of arrows that are used up ({@code docs/design/arrows.md}; task T1): the owner's request of 2026-11-25,
 * "archers should consume arrows normally, starting faction bases start with a large amount of arrows in their
 * storage". No Minecraft classes, unit-tested ({@code ArrowRulesTest}). The game reads them from the later tasks on:
 * the starting stock and the ledger (T2), the quiver and its restock (T3), the cost of a shot (T4), the sweep (T6),
 * running dry (T7), the council and the hire (T8), the blacksmith (T9) and the trader (T11). Since T11 the game reads
 * every rule here: {@link #usable} and {@link #takesSidearm} are short forms of {@link #drawOrder} and
 * {@link #spareSidearms}, which the game calls directly.
 *
 * <p>The same rules hold for every faction member: a shot costs what vanilla's {@code EnchantmentHelper.processAmmoUse}
 * says it costs, for an NPC as for a player, and nothing here reads whether anyone is a player.
 *
 * <p>Two measures of stock (arrows.md 3.4): "the base's arrows" are its storehouse <b>plus</b> the arrows carried by
 * its members at home (filling a quiver moves arrows, it does not use them), read by {@link #arrowCrafts},
 * {@link #effectiveTarget}, {@link #tradeBudget} and {@link #shortage}; "stored" is the storehouse alone, read by
 * {@link #take}, {@link #partyShares} and {@link #rangedHireOk}, the rules about what is in the chests.
 */
public final class ArrowRules {
    private ArrowRules() {
    }

    // ---- config defaults and ranges (arrows.md 7; the keys are added by the tasks that read them) ----

    /** {@code campaign.starterArrows}: 8 stacks in each starting settlement's storehouse (arrows.md 4.3, owner's answer 1). */
    public static final int DEFAULT_STARTER_ARROWS = 512, MAX_STARTER_ARROWS = 4096;
    /** {@code war.quiverArrows}: what a ranged soldier carries at home, about 100 s of continuous fire (3.1). */
    public static final int DEFAULT_QUIVER_ARROWS = 48, MIN_QUIVER_ARROWS = 8, MAX_QUIVER_ARROWS = 64;
    /** {@code war.raidQuiverArrows}: what a raider carries, a full stack, since it cannot restock away (3.1). */
    public static final int DEFAULT_RAID_QUIVER_ARROWS = 64, MIN_RAID_QUIVER_ARROWS = 16, MAX_RAID_QUIVER_ARROWS = 128;
    /** {@code war.arrowReserve}: what raiders leave in the storehouse for the home archers (3.2). */
    public static final int DEFAULT_ARROW_RESERVE = 64, MAX_ARROW_RESERVE = 512;
    /** {@code war.arrowTarget}: the base's arrows the blacksmith and the trader keep up (5.1, 5.4); see {@link #effectiveTarget}. */
    public static final int DEFAULT_ARROW_TARGET = 256, MAX_ARROW_TARGET = 2048;

    // ---- constants (arrows.md 7, all PROPOSED) ----

    /** Below this many arrows a soldier at home fetches more now, not at its next visit (3.2); also the party's "armed" line (6.2). */
    public static final int RESTOCK_AT = 16;
    /** A ranged soldier out of arrows runs to its storehouse stand mid-fight only within this many blocks of it (3.3). */
    public static final double RESUPPLY_RANGE = 32;
    /** ... and only while no enemy stands within this many blocks of it (3.3): it would be cut down turning its back. */
    public static final double RESUPPLY_CLEAR = 4;
    /** A sweep fetches the arrows it can see within this many blocks of where it stands (2.4). */
    public static final double SWEEP_RADIUS = 12;
    /** A sweep lasts at most this many ticks (2.4). */
    public static final int SWEEP_TICKS = 600;
    /**
     * A soldier sweeps only within this many ticks of its last shot or blow (2.4): vanilla discards an arrow in the
     * ground when it has lain there 1200 ticks ({@code AbstractArrow.tickDespawn}).
     */
    public static final long SWEEP_WINDOW = 1200;
    /**
     * No sweep while an enemy it can see is nearer than this (2.4): {@code Pursuit.WATCH}, the distance at which a
     * soldier lets a target go, compared the same way ({@code distance < WATCH}).
     */
    public static final double SWEEP_CLEAR = 24;
    /** At most this many arrow crafts in one blacksmith plan, 64 arrows, so its tool orders never wait long (5.1). */
    public static final int ARROW_ORDER_MAX = 16;
    /** Arrows one craft makes: vanilla's recipe, flint + stick + feather ({@code Crafting.ARROWS}). */
    public static final int ARROWS_PER_CRAFT = 4;
    /** At most this many gravel blocks dug for flint in one session, about 1.5 minutes with a stone shovel (5.1). */
    public static final int FLINT_SESSION = 16;
    /** The trader buys at most this many arrows a trip: 8 emeralds at a novice fletcher's price (5.4). */
    public static final int TRADE_BUY_MAX = 128;
    /** What a ranged recruit pays in arrows ({@code Recruitment}: 1 arrow, or its materials). */
    public static final int RECRUIT_BILL = 1;
    /** The base's arrows shortage (6.10): on below this many ... */
    public static final int SHORTAGE_BELOW = 128;
    /** ... and over only from this many, so a stock hovering at the line does not flap (as the wood line's). */
    public static final int SHORTAGE_RECOVERED = 192;

    // ---- which arrows are shot, and in what order (arrows.md 2.1) ----

    /** An arrow's class (2.1). */
    public enum Kind {
        /** {@code minecraft:arrow}, or a tipped arrow with no effect. */
        PLAIN,
        /** A spectral arrow, or a tipped arrow whose effects are all harmful or neutral: shot first. */
        SPECIAL,
        /** A tipped arrow with any beneficial effect: never shot, and never taken by a soldier. */
        NEVER
    }

    /** An effect's category; the names are those of vanilla's {@code MobEffectCategory}, so the game maps them by name. */
    public enum Category {
        BENEFICIAL, HARMFUL, NEUTRAL
    }

    /**
     * An arrow's class from the categories of the effects its shot applies (for a tipped arrow, its
     * {@code PotionContents}; none for a plain or spectral arrow, whose entity applies no potion). Any beneficial effect
     * makes it {@link Kind#NEVER} (a Healing arrow, or Turtle Master's Resistance beside its Slowness); otherwise a
     * spectral arrow or any harmful or neutral effect makes it {@link Kind#SPECIAL}; otherwise it is {@link Kind#PLAIN}.
     */
    public static Kind kind(boolean spectral, Collection<Category> effects) {
        if (effects.contains(Category.BENEFICIAL)) {
            return Kind.NEVER;
        }
        return spectral || !effects.isEmpty() ? Kind.SPECIAL : Kind.PLAIN;
    }

    /** What {@link #drawOrder} returns for an arrow that is not shot at this target. */
    public static final int NOT_SHOT = -1;

    /**
     * The order in which an archer draws its arrows at a target (2.1, 2.2), lower first, or {@link #NOT_SHOT}:
     * <ul>
     * <li>a {@link Kind#NEVER} arrow is never shot;</li>
     * <li>an arrow that carries Instant Damage ({@code harming}) is never shot at the undead (it heals them:
     * {@code isInvertedHealAndHarm});</li>
     * <li>special arrows (0) come before plain ones (1), as a player loads its best arrows; but against the undead an
     * arrow whose only effect is Poison ({@code poisonOnly}) comes after the plain ones (2): the undead ignore it.</li>
     * </ul>
     * {@code undeadTarget}: the target's type is in vanilla's {@code inverted_healing_and_harm} tag; vanilla 1.21.1's
     * {@code ignores_poison_and_regen} holds the same entities (both are {@code #undead}), so one flag serves both rules.
     */
    public static int drawOrder(Kind kind, boolean harming, boolean poisonOnly, boolean undeadTarget) {
        if (kind == Kind.NEVER || harming && undeadTarget) {
            return NOT_SHOT;
        }
        if (kind == Kind.PLAIN) {
            return 1;
        }
        return poisonOnly && undeadTarget ? 2 : 0;
    }

    /** Whether an archer shoots this arrow at this target at all ({@link #drawOrder} is not {@link #NOT_SHOT}). */
    public static boolean usable(Kind kind, boolean harming, boolean undeadTarget) {
        return drawOrder(kind, harming, false, undeadTarget) != NOT_SHOT;
    }

    // ---- carrying and restock (arrows.md 3) ----

    /**
     * The arrows a ranged soldier keeps (3.1): {@code quiver} at home, {@code raidQuiver} on a raid, and 1 when its
     * weapon spares plain arrows ({@code freePlain}: Infinity, by vanilla's {@code processAmmoUse} on a plain arrow);
     * the target then counts plain arrows only, and it keeps any special arrows it holds besides.
     */
    public static int quiverTarget(boolean raiding, boolean freePlain, int quiver, int raidQuiver) {
        if (freePlain) {
            return 1;
        }
        return raiding ? raidQuiver : quiver;
    }

    /**
     * How many arrows to take from the storehouse (3.2): up to the quiver target, never taking the stock below the
     * reserve ({@code war.arrowReserve} for a raider, 0 at home), and never a negative count (a full quiver, or a stock
     * already at or under the reserve, takes nothing; what is above the target is deposited by the keep rule).
     */
    public static int take(int carried, int target, int stored, int reserve) {
        return Math.max(0, Math.min(target - carried, stored - reserve));
    }

    /**
     * Whether a soldier on patrol goes to the storehouse now for arrows (3.2): it carries fewer than
     * {@link #RESTOCK_AT} (or than its quiver target, when that is smaller: a quiver of 8, or the 1 plain arrow of an
     * Infinity bow, is never "low" while full), it is at home with no target, and the storehouse had arrows it could
     * take when it last saw it. {@code lastSeen} is that count, or -1 when it has not looked since its job started
     * (a new recruit, a reload, an older save): one trip then finds out, and a trip that finds none sets it to 0, so it
     * waits for its next regular visit instead of walking to an empty storehouse again and again.
     */
    public static boolean restockNow(int carried, int target, boolean atHome, boolean hasTarget, int lastSeen) {
        return carried < Math.min(RESTOCK_AT, target) && atHome && !hasTarget && lastSeen != 0;
    }

    // ---- the base's arrows: crafting, trade, shortage (arrows.md 5, 6.10) ----

    /**
     * The garrison's ranged places: the director hires soldiers while it has fewer than {@code maxSoldiers} (12,
     * {@code FactionDirector}) and a ranged one while its ranged soldiers are fewer than
     * {@code round(rangedShare x (soldiers + 1))}, so at most {@code round(rangedShare x maxSoldiers)}: 5 at 0.4.
     */
    public static int rangedCap(double rangedShare, int maxSoldiers) {
        return (int) Math.round(rangedShare * maxSoldiers);
    }

    /**
     * The target the base's arrows are kept up to (7): {@code war.arrowTarget}, but never less than a full ranged
     * garrison's quivers plus one, so no config can stall the ranged hire for good (6.3): with a ranged place free, the
     * quivers at home hold at most {@code (rangedCap - 1) x quiver}, so a storehouse too short for the hire
     * ({@link #rangedHireOk}) keeps the base's arrows under this target, and the blacksmith fletches.
     */
    public static int effectiveTarget(int arrowTarget, int rangedCap, int quiverArrows) {
        return Math.max(arrowTarget, rangedCap * quiverArrows + 1);
    }

    /**
     * The blacksmith's arrow order (5.1): crafts of 4 arrows enough to bring the base's arrows to the target (rounded
     * up), limited by flint, feathers, sticks and {@link #ARROW_ORDER_MAX}; none at or above the target.
     */
    public static int arrowCrafts(int baseArrows, int target, int flint, int feathers, int sticks) {
        int missing = target - baseArrows;
        if (missing <= 0) {
            return 0;
        }
        int need = (missing + ARROWS_PER_CRAFT - 1) / ARROWS_PER_CRAFT;
        return Math.max(0, Math.min(Math.min(need, ARROW_ORDER_MAX), Math.min(flint, Math.min(feathers, sticks))));
    }

    /**
     * The gravel the blacksmith takes to dig flint out of (5.1, task T9): while the base's arrows are below the target,
     * enough gravel to bring the flint up to the feathers (the input arrows run short of first), at most
     * {@link #FLINT_SESSION} and what is stored; none at or above the target, or with as much flint as feathers. Each
     * gravel block placed and dug again and again becomes exactly one flint (vanilla's gravel loot: flint, else the gravel
     * back).
     */
    public static int flintSession(int baseArrows, int target, int gravel, int feathers, int flint) {
        if (baseArrows >= target) {
            return 0;
        }
        return Math.max(0, Math.min(FLINT_SESSION, Math.min(feathers - flint, gravel)));
    }

    /**
     * The trader's arrow budget for a trip (5.4), set at home from the base's arrows as it sees them there: what is
     * short of the target, at most {@code cap} ({@link #TRADE_BUY_MAX}), none at or above the target. At the village it
     * spends from this budget, never from a look at the storehouse from afar.
     */
    public static int tradeBudget(int seenBaseArrows, int target, int cap) {
        return Math.max(0, Math.min(target - seenBaseArrows, cap));
    }

    /**
     * What the base can do about an arrow shortage, for its line (6.10; arrows.md 13, finding 4): what its blacksmith and
     * its trader can do with what the base has, not only that they are there. With a blacksmith ({@code smith}): it
     * fletches with feathers and flint, or gravel to dig flint from (its arrow order and flint session); else the clause
     * names what it lacks. With a trader: it buys when it knows a trading village within its range ({@code village}) and
     * has something to pay with ({@code pay}); else the clause names which it lacks. Empty with neither.
     */
    public static java.util.List<String> shortageClauses(boolean smith, int feathers, int flint, int gravel, boolean trader,
                                                         boolean village, boolean pay) {
        java.util.List<String> out = new java.util.ArrayList<>();
        if (smith) {
            boolean flintOrGravel = flint > 0 || gravel > 0;
            if (feathers > 0 && flintOrGravel) {
                out.add("the blacksmith fletches");
            } else if (feathers <= 0 && !flintOrGravel) {
                out.add("the blacksmith has no feathers and no flint or gravel to fletch with");
            } else if (feathers <= 0) {
                out.add("the blacksmith has no feathers to fletch with");
            } else {
                out.add("the blacksmith has no flint or gravel to fletch with");
            }
        }
        if (trader) {
            out.add(!village ? "the trader knows no village to buy from" : pay ? "the trader buys" : "the trader has nothing to pay with");
        }
        return out;
    }

    /**
     * The base's arrows shortage line (6.10), with hysteresis: on below {@link #SHORTAGE_BELOW}, and once on, over only
     * from {@link #SHORTAGE_RECOVERED}.
     */
    public static boolean shortage(boolean wasShort, int baseArrows) {
        return wasShort ? baseArrows < SHORTAGE_RECOVERED : baseArrows < SHORTAGE_BELOW;
    }

    // ---- recruitment (arrows.md 6.3) ----

    /**
     * Whether the director may hire a ranged soldier (6.3): the storehouse holds a full quiver after the recruit's
     * bill, {@code quiverArrows + RECRUIT_BILL} arrows (49 by default).
     */
    public static boolean rangedHireOk(int stored, int quiverArrows) {
        return stored >= quiverArrows + RECRUIT_BILL;
    }

    // ---- the sweep (arrows.md 2.4) ----

    /**
     * Whether a soldier may sweep up the arrows round it now (2.4): it shot or struck within the last
     * {@link #SWEEP_WINDOW} ticks ({@code sinceFight}, negative when it never has), no enemy it can see is nearer than
     * {@link #SWEEP_CLEAR} ({@code nearestSeenEnemy}, {@code Double.POSITIVE_INFINITY} when it sees none), it is not
     * raiding, and at night it stands inside its walls. (It has no target either: its job, where the sweep runs, is
     * paused while it has one.)
     */
    public static boolean sweepSafe(long sinceFight, double nearestSeenEnemy, boolean raiding, boolean night, boolean insideWalls) {
        return sinceFight >= 0 && sinceFight < SWEEP_WINDOW && !(nearestSeenEnemy < SWEEP_CLEAR) && !raiding
                && (!night || insideWalls);
    }

    // ---- sidearms and running dry (arrows.md 3.3, 5.1) ----

    /**
     * Whether a ranged soldier out of arrows breaks off its fight and runs to its storehouse stand for more (3.3, task
     * T7): it has no arrow it can shoot at its target ({@code canShoot} false), it carries fewer arrows than its quiver
     * target (with a full quiver of arrows it cannot shoot at this target, Harming at the undead say, the storehouse
     * would give it nothing it can shoot), it stands within {@link #RESUPPLY_RANGE} of the stand ({@code toStand}) and in
     * its home area, the storehouse had arrows when it last saw it ({@code lastSeen}: 0 none, -1 not seen since its job
     * started: one run finds out, as for {@link #restockNow}), and no enemy stands within {@link #RESUPPLY_CLEAR}
     * ({@code nearestEnemy}, {@code Double.POSITIVE_INFINITY} with none): it would be cut down turning its back.
     */
    public static boolean resupplyRun(boolean canShoot, int carried, int target, double toStand, boolean atHome, int lastSeen,
                                      double nearestEnemy) {
        return !canShoot && carried < target && toStand <= RESUPPLY_RANGE && atHome && lastSeen != 0
                && !(nearestEnemy <= RESUPPLY_CLEAR);
    }

    /**
     * The swords and axes the storehouse can spare for archers (3.3): those stored, less the melee soldiers at home that
     * have no sword or axe of their own. One definition for the archer that takes one and for the blacksmith that makes
     * them ({@link #sidearmOrder}), so every sidearm the blacksmith makes for an archer is one an archer may take.
     */
    public static int spareSidearms(int storedSwordsAndAxes, int meleeAtHomeWithout) {
        return Math.max(0, storedSwordsAndAxes - meleeAtHomeWithout);
    }

    /** Whether an archer with no sidearm takes one (3.3): at least one is spare. */
    public static boolean takesSidearm(int storedSwordsAndAxes, int meleeAtHomeWithout) {
        return spareSidearms(storedSwordsAndAxes, meleeAtHomeWithout) >= 1;
    }

    /** The blacksmith's sidearm order (5.1): one stone sword for each ranged member at home without one, less the spares. */
    public static int sidearmOrder(int rangedAtHomeWithout, int spare) {
        return Math.max(0, rangedAtHomeWithout - spare);
    }

    /**
     * A spent raider (3.3): a ranged raider with no arrow it can shoot and no sidearm leaves the raid when its fight is
     * over, as a wounded raider does.
     */
    public static boolean spent(boolean ranged, boolean raiding, boolean hasArrow, boolean hasSidearm) {
        return ranged && raiding && !hasArrow && !hasSidearm;
    }

    // ---- the council's own party (arrows.md 6.2) ----

    /**
     * The storehouse's arrows above the reserve handed out to a raid party in pick order (6.2), so two archers never
     * count the same arrows: each ranged soldier in turn gets what it would take at its stock stop
     * ({@link #take} up to {@code raidQuiver}) from what the ones before it left. {@code carried[i]} is the arrows the
     * i-th pick carries, negative for a soldier that is not ranged (it gets 0).
     */
    public static int[] partyShares(int[] carried, int stored, int reserve, int raidQuiver) {
        int[] quivers = new int[carried.length];
        for (int i = 0; i < carried.length; i++) {
            quivers[i] = carried[i] < 0 ? 0 : raidQuiver;
        }
        return partyShares(carried, quivers, stored, reserve);
    }

    /**
     * {@link #partyShares(int[], int, int, int)} with each pick's own raid quiver ({@code raidQuivers[i]}: 64, the 1
     * plain arrow of an Infinity bow, 0 or less for a soldier that is not ranged, which gets 0 whatever it carries),
     * as each takes at its own stock stop (task T8).
     */
    public static int[] partyShares(int[] carried, int[] raidQuivers, int stored, int reserve) {
        int[] shares = new int[carried.length];
        int left = stored;
        for (int i = 0; i < carried.length; i++) {
            if (carried[i] < 0 || raidQuivers[i] <= 0) {
                continue;
            }
            shares[i] = take(carried[i], raidQuivers[i], left, reserve);
            left -= shares[i];
        }
        return shares;
    }

    /** Whether a ranged pick counts as armed in its party (6.2): at least {@link #RESTOCK_AT} arrows carried plus its share. */
    public static boolean armedForParty(int carried, int share) {
        return carried + share >= RESTOCK_AT;
    }

    /**
     * As {@link #armedForParty(int, int)} for a pick whose raid quiver is {@code raidQuiver}: at least
     * {@link #RESTOCK_AT}, or its whole quiver when that is smaller (an Infinity bow's 1 plain arrow is never short), as
     * the below-16 rule reads it ({@link #restockNow}).
     */
    public static boolean armedForParty(int carried, int share, int raidQuiver) {
        return carried + share >= Math.min(RESTOCK_AT, raidQuiver);
    }

    /**
     * A ranged pick's weapon tier for its party's power (6.2), on {@code ToolKind.tierOf}'s scale (-1 nothing, 0 wood or
     * gold, 1 stone or a bow, 2 iron, 3 diamond, 4 netherite), so {@code FactionDirector.power} reads it in place of the
     * held weapon's: its bow ({@code bowTier}) when armed ({@link #armedForParty}), else its sidearm ({@code sidearmTier},
     * -1 with none: {@code power} counts that as 0, fists).
     */
    public static int effectiveTier(int carried, int share, int bowTier, int sidearmTier) {
        return bowTier >= 0 && armedForParty(carried, share) ? bowTier : sidearmTier;
    }

    /** {@link #effectiveTier(int, int, int, int)} for a pick whose raid quiver is {@code raidQuiver} ({@link #armedForParty(int, int, int)}). */
    public static int effectiveTier(int carried, int share, int raidQuiver, int bowTier, int sidearmTier) {
        return bowTier >= 0 && armedForParty(carried, share, raidQuiver) ? bowTier : sidearmTier;
    }
}
