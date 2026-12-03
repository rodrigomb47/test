package com.factionclash.logic.campaign;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The Hollow's energy ({@code docs/design/lair_energy.md}, task T1): what a lair gathers and what its monsters and
 * buildings cost, its cap with nests, how far it senses settlements with its watch spire, which monster it buys next,
 * who goes on its raid, when it is threatened, and where on its ground a nest may stand. The owner's request of
 * 2026-11-25: "monster lairs can automatically gather energy and spend energy. Its energy can be spent on extra buildings
 * nearby, more monsters or increasing detection range". Pure rules, no Minecraft classes. The choice that spends the
 * energy is {@link LairPolicy}; the buildings' plans are {@link LairPlans}.
 *
 * <p>Read by the game since tasks T2 to T6 ({@code LairRuntime}, {@code LairEnergy}). Every constant is PROPOSED
 * (BALANCE.md, "The Hollow's energy"), and the two range defaults are the config keys {@code war.lairDetectBase} and
 * {@code war.lairDetectMax} (task T2).</p>
 */
public final class LairRules {
    private LairRules() {
    }

    // ------------------------------------------------------------------ energy (design 2)

    /** PROPOSED: the most energy a lair holds; gathering beyond it is lost. A whole nest and a full raid's replacements. */
    public static final int ENERGY_MAX = 300;
    /** PROPOSED: the ticks between two pulses of gathering (today's spawn tick). */
    public static final int PULSE = 400;
    /** The director's period: the lair's step runs every 100 ticks ({@code FactionDirector.PERIOD}). */
    public static final int PERIOD = 100;
    /** PROPOSED: energy a pulse gathers by day. */
    public static final int GAIN_DAY = 1;
    /** PROPOSED: energy a pulse gathers at night (35 day pulses and 25 night pulses make 110 a day). */
    public static final int GAIN_NIGHT = 3;
    /** Night's window in the day's 24000 ticks: from dusk (13000) to dawn (23000), as {@code Job.isNight}. */
    public static final long NIGHT_START = 13000, NIGHT_END = 23000;
    /** PROPOSED: energy a person's death on the lair's ground gives, and a kill one of its monsters carries home. */
    public static final int KILL_ENERGY = 10;

    /** Whether {@code dayTime} (the level's day time, any day) is night for the lair: 13000 to 22999 of the day. */
    public static boolean night(long dayTime) {
        long d = Math.floorMod(dayTime, 24000L);
        return d >= NIGHT_START && d < NIGHT_END;
    }

    /** What one pulse gathers: {@link #GAIN_NIGHT} at night, else {@link #GAIN_DAY}. */
    public static int gain(boolean night) {
        return night ? GAIN_NIGHT : GAIN_DAY;
    }

    /** {@code energy} plus {@code n}, held between 0 and {@link #ENERGY_MAX}. */
    public static int add(int energy, int n) {
        return (int) Math.max(0, Math.min(ENERGY_MAX, (long) energy + n));
    }

    /** {@code energy} after one pulse at {@code dayTime}. */
    public static int pulse(int energy, long dayTime) {
        return add(energy, gain(night(dayTime)));
    }

    /** Whether the director's period that starts at {@code t} is a pulse: one period in four (as today's spawn tick). */
    public static boolean onPulse(long t) {
        return Math.floorMod(t / PERIOD, (long) (PULSE / PERIOD)) == 0;
    }

    /** How a death feeds a lair (design 2.2). */
    public enum Credit {
        /** It gives nothing. */
        NONE,
        /** The lair gains {@link #KILL_ENERGY} at once: a person died on its own ground. */
        AT_ONCE,
        /** The lair's monster that killed the person carries {@link #KILL_ENERGY} home; it is given once that monster is back. */
        CARRIED
    }

    /**
     * How the death of someone feeds a lair. {@code person}: a faction NPC, a hero or a player (never an animal, a wild
     * monster or one of the Hollow's own); {@code genericKill}: a death that is no death in the world (a faction's fall
     * killing its members, an operator's {@code /kill}); {@code onGround}: it died on this lair's ground ({@link #onGround},
     * the horizontal 28 blocks); {@code byOwnMonster}: the killer (the death's source entity, a skeleton for its arrow) is
     * one of this lair's monsters. A death on the ground counts once, at once, whoever killed it.
     */
    public static Credit credit(boolean person, boolean genericKill, boolean onGround, boolean byOwnMonster) {
        if (!person || genericKill) {
            return Credit.NONE;
        }
        if (onGround) {
            return Credit.AT_ONCE;
        }
        return byOwnMonster ? Credit.CARRIED : Credit.NONE;
    }

    // ------------------------------------------------------------------ costs (design 3.1)

    /** The monsters a lair buys: vanilla zombies and skeletons only (no spiders or creepers: the hard defence is kept). */
    public enum Kind {
        ZOMBIE,
        SKELETON
    }

    /** PROPOSED: a zombie's price, the cheapest. */
    public static final int ZOMBIE_COST = 12;
    /** PROPOSED: a skeleton's price, the lair's better defender. */
    public static final int SKELETON_COST = 16;
    /** PROPOSED: a building block's price, spire and nest alike, paid as each block grows. */
    public static final int BLOCK_COST = 2;
    /**
     * PROPOSED: the energy growth keeps back once a settlement is sensed (a skeleton's price), so a loss can always be
     * replaced. The seeking spire (rule 4 of {@link LairPolicy}) and spawning spend everything.
     */
    public static final int RESERVE = 16;
    /** PROPOSED: the fewest monsters a lair keeps at home before anything else (the raid threshold). */
    public static final int MIN_HOME = 4;

    /** The price of a monster of {@code kind}. */
    public static int cost(Kind kind) {
        return kind == Kind.ZOMBIE ? ZOMBIE_COST : SKELETON_COST;
    }

    /** Whether {@code energy} covers {@code cost}. */
    public static boolean affords(int energy, int cost) {
        return energy >= cost;
    }

    /**
     * The energy a lair needs to grow one block: its price, plus {@link #RESERVE} once a settlement is sensed. Rules 3, 6
     * and 7 of {@link LairPolicy} use it; rule 4 runs only while nothing is sensed, so it spends everything.
     */
    public static int growthNeed(boolean sensed) {
        return BLOCK_COST + (sensed ? RESERVE : 0);
    }

    // ------------------------------------------------------------------ the cap (design 3.3) and nests (3.2.2)

    /** PROPOSED: the cap a working nest adds. */
    public static final int NEST_CAP = 4;
    /** PROPOSED: the most nests a lair grows (two quadrants always stay free). */
    public static final int NEST_MAX = 2;
    /** PROPOSED: a nest works while at least this many of its {@link LairPlans#NEST_BLOCKS} planned blocks stand (90%). */
    public static final int NEST_WORKS = 48;

    /**
     * The lair's cap: {@code baseCap} ({@code war.lairBaseCap}, 5) plus {@link #NEST_CAP} for each working nest (at most
     * {@link #NEST_MAX}), never more than {@code maxCap} ({@code war.lairMaxCap}, 12): 5, 9, then 12.
     */
    public static int cap(int baseCap, int maxCap, int workingNests) {
        int nests = Math.max(0, Math.min(NEST_MAX, workingNests));
        return Math.max(0, Math.min(maxCap, baseCap + NEST_CAP * nests));
    }

    /** Whether a nest with {@code standing} of its planned blocks standing works (its roots do not count). */
    public static boolean nestWorks(int standing) {
        return standing >= NEST_WORKS;
    }

    // ------------------------------------------------------------------ detection (design 3.4)

    /** PROPOSED: the range a lair senses settlements within with no spire (the default of {@code war.lairDetectBase}). */
    public static final int DEFAULT_DETECT_BASE = 96;
    /** PROPOSED: the most range a spire gives (the default of {@code war.lairDetectMax}). */
    public static final int DEFAULT_DETECT_MAX = 256;
    /** PROPOSED: the range each standing block of the spire's column adds (32 blocks reach 256). */
    public static final int DETECT_PER_BLOCK = 5;

    /**
     * How far a lair senses settlements, horizontally from its centre: {@code base} plus {@link #DETECT_PER_BLOCK} for
     * each standing block of its spire's column ({@code column}, 0 to {@link LairPlans#COLUMN}; the standing cells, not
     * the unbroken run from the plinth), never more than {@code max}, which caps the base too.
     */
    public static int range(int base, int max, int column) {
        int c = Math.max(0, Math.min(LairPlans.COLUMN, column));
        return Math.min(max, base + DETECT_PER_BLOCK * c);
    }

    /**
     * A settlement as the lair's sense reads it: only where it stands and whether it has fallen. It never reads a
     * defence, a roster or a hero.
     */
    public record Place(int id, int x, int z, boolean fallen) {
    }

    /** Whether a point {@code x}, {@code z} lies within {@code range} of the lair's centre, horizontally (the edge included). */
    public static boolean senses(int cx, int cz, int range, int x, int z) {
        long dx = x - cx, dz = z - cz;
        return dx * dx + dz * dz <= (long) range * range;
    }

    /**
     * The nearest standing settlement whose centre the lair at {@code cx}, {@code cz} senses within {@code range}
     * (horizontally; fallen ones skipped), or null when it senses none. Of two at the same distance, the first listed.
     */
    public static Place nearestSensed(int cx, int cz, int range, List<Place> settlements) {
        Place best = null;
        long bestD = Long.MAX_VALUE;
        for (Place p : settlements) {
            if (p.fallen() || !senses(cx, cz, range, p.x(), p.z())) {
                continue;
            }
            long dx = p.x() - cx, dz = p.z() - cz;
            long d = dx * dx + dz * dz;
            if (d < bestD) {
                bestD = d;
                best = p;
            }
        }
        return best;
    }

    // ------------------------------------------------------------------ which monster next (design 3.3)

    /** PROPOSED: the lair's target mix, 7 zombies to 5 skeletons (today's 60/40 rounded to a full lair of 12). */
    public static final int ZOMBIE_SHARE = 7, SKELETON_SHARE = 5;

    /**
     * The kind a lair with {@code zombies} and {@code skeletons} buys next: the kind whose share of its monsters, once
     * it is added, falls furthest below its target ({@link #ZOMBIE_SHARE} : {@link #SKELETON_SHARE}). Ties go to the
     * zombie. From none the order is zombie, skeleton, zombie, skeleton, zombie (3 : 2 at five), and on to 7 : 5 at twelve.
     */
    public static Kind nextKind(int zombies, int skeletons) {
        long n1 = (long) zombies + skeletons + 1, whole = ZOMBIE_SHARE + SKELETON_SHARE;
        // how far below its target each kind's share would fall once added, in units of 1 / (whole * n1)
        long zombieShort = ZOMBIE_SHARE * n1 - whole * (zombies + 1L);
        long skeletonShort = SKELETON_SHARE * n1 - whole * (skeletons + 1L);
        return zombieShort >= skeletonShort ? Kind.ZOMBIE : Kind.SKELETON;
    }

    // ------------------------------------------------------------------ raids (design 4.4)

    /** A raid party's size from {@code monsters}: half of them, at least 2, never more than there are (today's rule). */
    public static int partySize(int monsters) {
        return Math.max(0, Math.min(monsters, Math.max(2, monsters / 2)));
    }

    /**
     * A raid party from a lair with {@code zombies} and {@code skeletons}, in the order its raiders are taken: each time
     * the kind furthest above its share of the lair's mix at the launch, among those left at home, so those left keep
     * that mix. Ties go to the zombie. Its size is {@link #partySize}.
     */
    public static List<Kind> party(int zombies, int skeletons) {
        int total = zombies + skeletons;
        int z = zombies, s = skeletons;
        List<Kind> out = new ArrayList<>();
        for (int i = partySize(total); i > 0; i--) {
            int home = z + s;
            // a kind's excess at home over its share of the launch mix, times the launch total (the two sum to 0)
            long zombieExcess = (long) z * total - (long) zombies * home;
            boolean zombie = z > 0 && (s == 0 || zombieExcess >= 0);
            out.add(zombie ? Kind.ZOMBIE : Kind.SKELETON);
            if (zombie) {
                z--;
            } else {
                s--;
            }
        }
        return out;
    }

    // ------------------------------------------------------------------ the threat (design 4.2)

    /** PROPOSED: a lair stays threatened this long after its last threat (the settlement alarm's {@code NOTICE_MEMORY}). */
    public static final int THREAT_TICKS = 600;

    /**
     * Whether a lair's monster's fight threatens the lair: the monster is on the lair's ground and not on a raid, and
     * the one it targets, or that hurt it, is a person (a faction NPC or hero, or a player in survival or adventure)
     * also on the ground. Raiders fighting at their target are no threat to the lair. (A lair monster's death on the
     * ground is a threat too, without this test.)
     */
    public static boolean threatens(boolean monsterOnGround, boolean monsterOnRaid, boolean foeIsPerson, boolean foeOnGround) {
        return monsterOnGround && !monsterOnRaid && foeIsPerson && foeOnGround;
    }

    /** The time recorded as a lair's last threat: the game time, never 0 (0, an old save's default, means none). */
    public static long threatStamp(long gameTime) {
        return Math.max(1, gameTime);
    }

    /** Whether a lair whose last threat came at {@code lastThreatAt} (0: never) is threatened at {@code now}. */
    public static boolean threatened(long now, long lastThreatAt) {
        return lastThreatAt > 0 && now >= lastThreatAt && now - lastThreatAt <= THREAT_TICKS;
    }

    // ------------------------------------------------------------------ the ground and its quadrants (design 3.2.2)

    /**
     * The lair's own ground: within this many blocks of its centre, horizontally (a circle). {@code FactionDirector.LAIR_GROUND}
     * reads it (the roll call, the kill energy, the threat).
     */
    public static final int GROUND = 28;
    /**
     * PROPOSED: the inner edge of the diagonal quadrants: every nest cell has min(|dx|, |dz|) at least this, outside the
     * leash (10) and every sight line along the hall's four gap axes (design 3.2.3).
     */
    public static final int QUADRANT_MIN = 12;
    /** A nest's footprint is this many cells square. */
    public static final int NEST_SIZE = 5;

    /** The four diagonal quadrants, in the order a lair tries them (north is -z, east is +x). */
    public enum Quadrant {
        NE(1, -1), SE(1, 1), SW(-1, 1), NW(-1, -1);

        /** The signs of x and z in this quadrant. */
        public final int sx, sz;

        Quadrant(int sx, int sz) {
            this.sx = sx;
            this.sz = sz;
        }

        /** Its short name in a building's record ({@code hollow_nest_ne} and so on). */
        public String id() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }

        /** The quadrant of a cell {@code dx}, {@code dz} from the centre, or null on an axis. */
        public static Quadrant of(int dx, int dz) {
            if (dx == 0 || dz == 0) {
                return null;
            }
            return dx > 0 ? (dz < 0 ? NE : SE) : (dz > 0 ? SW : NW);
        }
    }

    /** Whether a cell {@code dx}, {@code dz} from the centre lies on a ground of {@code radius} (horizontal, the edge included). */
    public static boolean onGround(int dx, int dz, int radius) {
        return (long) dx * dx + (long) dz * dz <= (long) radius * radius;
    }

    /**
     * Whether a cell {@code dx}, {@code dz} from the centre may hold a nest: min(|dx|, |dz|) at least {@code inner}
     * ({@link #QUADRANT_MIN}) and on the ground of {@code radius} ({@link #GROUND}). A GameTest passes its own smaller pair.
     */
    public static boolean quadrantCell(int dx, int dz, int inner, int radius) {
        return Math.min(Math.abs(dx), Math.abs(dz)) >= inner && onGround(dx, dz, radius);
    }

    /** A nest's origin: the footprint's corner with the least x and z, from the lair's centre. */
    public record Origin(int x, int z) {
        /** The footprint's middle cell. */
        public int midX() {
            return x + NEST_SIZE / 2;
        }

        public int midZ() {
            return z + NEST_SIZE / 2;
        }
    }

    /** Whether the whole footprint at {@code o} lies in {@code q} with every cell a {@link #quadrantCell}. */
    public static boolean fits(Quadrant q, Origin o, int inner, int radius) {
        for (int i = 0; i < NEST_SIZE; i++) {
            for (int j = 0; j < NEST_SIZE; j++) {
                int dx = o.x() + i, dz = o.z() + j;
                if (Quadrant.of(dx, dz) != q || !quadrantCell(dx, dz, inner, radius)) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Every origin in {@code q} whose footprint {@link #fits}: 34 per quadrant with 12 and 28. Ordered by x, then z. */
    public static List<Origin> origins(Quadrant q, int inner, int radius) {
        List<Origin> out = new ArrayList<>();
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                Origin o = new Origin(x, z);
                if (fits(q, o, inner, radius)) {
                    out.add(o);
                }
            }
        }
        return out;
    }

    /** A side of a nest's footprint, by its outward direction. */
    public enum Side {
        WEST(-1, 0), EAST(1, 0), NORTH(0, -1), SOUTH(0, 1);

        public final int dx, dz;

        Side(int dx, int dz) {
            this.dx = dx;
            this.dz = dz;
        }
    }

    /**
     * The side a nest at {@code o} in {@code q} opens its mouth on: of its two sides that face the hall (one along x,
     * one along z), the one whose middle cell lies nearer the lair's centre; on a tie the side facing along x.
     */
    public static Side mouth(Quadrant q, Origin o) {
        int last = NEST_SIZE - 1, mid = NEST_SIZE / 2;
        Side xSide = q.sx > 0 ? Side.WEST : Side.EAST;
        int xs = q.sx > 0 ? o.x() : o.x() + last;
        Side zSide = q.sz > 0 ? Side.NORTH : Side.SOUTH;
        int zs = q.sz > 0 ? o.z() : o.z() + last;
        long alongX = (long) xs * xs + (long) (o.z() + mid) * (o.z() + mid);
        long alongZ = (long) (o.x() + mid) * (o.x() + mid) + (long) zs * zs;
        return alongX <= alongZ ? xSide : zSide;
    }

    /**
     * PROPOSED: the most the ground beyond a nest's mouth may lie below the nest's floor for a monster to walk out (review
     * finding 1): a monster with nothing to chase takes a fall of up to 3 blocks (vanilla's comfortable fall), and a step
     * up out of the mouth is no way out (the nest's roof over the mouth leaves no head room to jump).
     */
    public static final int MOUTH_DROP = 3;

    // ------------------------------------------------------------------ where a nest may go (design 3.2.3)

    /** PROPOSED: the most the ground's height may vary across a nest's footprint (so at most 2 roots per column). */
    public static final int SITE_SPREAD = 2;
    /** PROPOSED: the footprint's ground lies within this many blocks (up or down) of the hall's ground. */
    public static final int SITE_DEPTH = 6;
    /** PROPOSED: the margin added to the largest configured work radius to make the settlement clearance. */
    public static final int CLEAR_MARGIN = 8;
    /** PROPOSED: a nest cell lies more than this from every workplace record's origin (a mine's mouth, a fishing stand). */
    public static final int WORKPLACE_MARGIN = 8;
    /** PROPOSED: a nest cell lies at least this far inside the map's edge ({@code MapBounds}). */
    public static final int MAP_MARGIN = 8;
    /** PROPOSED: a quadrant with no valid origin is tried again this long after (a day). */
    public static final int BARREN_TICKS = 24000;

    /**
     * The settlement clearance: a nest cell lies more than this (Chebyshev) from every standing settlement's centre. The
     * largest of the configured {@code mineSiteRadius}, {@code forestRadius}, {@code fishingRadius} and
     * {@code homeAreaRadius}, plus {@link #CLEAR_MARGIN}: 72 with the defaults (64 each).
     */
    public static int clearance(int mineSiteRadius, int forestRadius, int fishingRadius, int homeAreaRadius) {
        return Math.max(Math.max(mineSiteRadius, forestRadius), Math.max(fishingRadius, homeAreaRadius)) + CLEAR_MARGIN;
    }

    /** Whether a cell {@code x}, {@code z} lies more than {@code margin} (Chebyshev) from a point {@code px}, {@code pz}. */
    public static boolean clearOf(int x, int z, int px, int pz, int margin) {
        return Math.max(Math.abs(x - px), Math.abs(z - pz)) > margin;
    }

    /** The spread of a footprint's ground heights: the highest less the lowest (0 for none). */
    public static int spread(int[] grounds) {
        if (grounds.length == 0) {
            return 0;
        }
        int lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE;
        for (int g : grounds) {
            lo = Math.min(lo, g);
            hi = Math.max(hi, g);
        }
        return hi - lo;
    }

    /**
     * Whether a footprint's ground heights ({@code grounds}: the top solid block of each column) make a nest site
     * against the hall's ground {@code lairGround} (the top of its floor): a spread of at most {@link #SITE_SPREAD}, every
     * column within {@link #SITE_DEPTH} of the hall's ground.
     */
    public static boolean groundAccepted(int[] grounds, int lairGround) {
        if (grounds.length == 0 || spread(grounds) > SITE_SPREAD) {
            return false;
        }
        for (int g : grounds) {
            if (Math.abs(g - lairGround) > SITE_DEPTH) {
                return false;
            }
        }
        return true;
    }

    /** A nest's floor (its y = 0): one above the highest ground under its footprint. */
    public static int nestFloor(int[] grounds) {
        int hi = Integer.MIN_VALUE;
        for (int g : grounds) {
            hi = Math.max(hi, g);
        }
        return hi + 1;
    }

    /** The roots under a column whose ground is {@code ground}, below a nest's floor {@code floor}: up to the floor. */
    public static int roots(int ground, int floor) {
        return Math.max(0, floor - 1 - ground);
    }

    /** A valid site found in a quadrant, with the spread of its ground. */
    public record Site(Quadrant quadrant, Origin origin, int spread) {
        /** The squared horizontal distance of its footprint's middle from the lair's centre. */
        public long distSq() {
            return (long) origin.midX() * origin.midX() + (long) origin.midZ() * origin.midZ();
        }
    }

    /** The choice between valid sites: the least spread, then the nearest the centre, then by x and z. */
    public static final Comparator<Site> SITE_ORDER = Comparator.comparingInt(Site::spread)
            .thenComparingLong(Site::distSq)
            .thenComparingInt(s -> s.origin().x())
            .thenComparingInt(s -> s.origin().z());

    // ------------------------------------------------------------------ what a look sees (design 4.5, task T7)

    /**
     * PROPOSED: a look tells a spire's height to the nearest this many blocks once it is this tall ("a spire about 20
     * high"); a lower one exactly.
     */
    public static final int SEEN_HEIGHT_STEP = 5;

    /**
     * A spire's height as a look tells it, from its true {@code height} (blocks from the hall's roof up to its highest
     * standing block: the plinth alone is 1, the whole spire with its crown 34): below {@link #SEEN_HEIGHT_STEP} exactly,
     * else to the nearest multiple of it, halves up (12 is "about 10", 13 "about 15", 34 "about 35"). 0 or less: no spire.
     */
    public static int seenHeight(int height) {
        if (height < SEEN_HEIGHT_STEP) {
            return Math.max(0, height);
        }
        return (height + SEEN_HEIGHT_STEP / 2) / SEEN_HEIGHT_STEP * SEEN_HEIGHT_STEP;
    }

    /**
     * What a look adds to a lair's report for the buildings it saw (design 4.5): ", a spire about 20 high, 1 nest", ", a
     * spire about 5 high", ", 2 nests", or nothing. {@code spireHeight}: the true height of the spire seen
     * ({@link #seenHeight} tells it), 0 or less for none seen; {@code nests}: the nests seen. Text for players only: no
     * faction's choice reads it.
     */
    public static String seenText(int spireHeight, int nests) {
        StringBuilder out = new StringBuilder();
        if (spireHeight > 0) {
            out.append(", a spire about ").append(seenHeight(spireHeight)).append(" high");
        }
        if (nests > 0) {
            out.append(", ").append(nests).append(nests == 1 ? " nest" : " nests");
        }
        return out.toString();
    }
}
