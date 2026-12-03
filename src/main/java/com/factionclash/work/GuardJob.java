package com.factionclash.work;

import com.factionclash.campaign.BaseState;
import com.factionclash.campaign.CampaignManager;
import com.factionclash.campaign.FactionState;
import com.factionclash.npc.FactionNpc;
import com.factionclash.storage.FactionStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Swordsmen and archers (spec 14): patrol the base, pick up loot from defeated enemies, collect equipment
 * upgrades, and take part in raids that physically travel to a known target, destroy its heart and carry loot home.
 *
 * <p>An archer's or crossbowman's arrows are in its backpack ({@code docs/design/arrows.md} 3, task T3): it keeps its
 * quiver when it unloads ({@link #quiverKeep}), tops it up at every storehouse visit, goes for more at once when it is
 * low and the storehouse had arrows when it last looked, and a ranged raider stops at the storehouse for a raid quiver
 * before it marches ({@link State#RAID_STOCK}), leaving the reserve for the archers at home. After a fight, a soldier on
 * patrol sweeps up the arrows it can see round it before they despawn ({@link #sweep}, arrows.md 2.4, task T6).
 *
 * <p>Out of arrows (arrows.md 3.3, task T7): near its storehouse it runs there mid-fight
 * ({@code combat.ResupplyGoal}, which calls {@link #wantsResupply} and {@link #resupplyAtStand}); a ranged soldier carries
 * a sidearm, the best sword or axe its storehouse can spare ({@link #sidearms}), taken at its storehouse stops and kept
 * when it unloads ({@link #keep}), drawn by {@code Quiver.armForFight}; and a ranged raider with neither an arrow nor a
 * sidearm leaves its raid ({@link #raidTravel}).
 */
public class GuardJob extends Job {
    /** {@code RAID_STOCK} is appended (saved by name): an older save never holds it. */
    enum State { PATROL, STORAGE, RAID_TRAVEL, RAID_ASSAULT, RAID_LOOT, RAID_RETURN, RAID_STOCK }

    /** A raider that cannot reach the storehouse stand within this many ticks marches with what it has (arrows.md 3.2). */
    static final int RAID_STOCK_TICKS = 600;

    private State state = State.STORAGE;
    private BlockPos post;
    private int timer;
    private long lastStorage;
    private int assault;
    /**
     * The arrows it could take that the storehouse held when it last looked (arrows.md 3.2; saved), -1 when it has not
     * looked since its job started: a soldier low on arrows walks to a storehouse it saw empty only at its next regular
     * visit. A visit that left it still low having taken nothing records 0 (no room in its backpack, or none of the
     * kind it takes), so it never walks back and forth.
     */
    private int arrowsSeen = -1;
    /** Its storehouse visit is the trip for arrows (the status says so). */
    private boolean restockTrip;
    /** When it began its raid's stop at the storehouse (-1: not stocking). Not saved: a reload starts the 600 ticks again. */
    private long stockSince = -1;

    public GuardJob(FactionNpc npc) {
        super(npc);
    }

    @Override
    public String workplaceInfo() {
        FactionState f = data().faction(npc.getFaction());
        if (isRaider(f)) {
            BaseState t = data().base(f.raidTarget);
            return "Raid on " + (t == null ? "?" : t.faction.displayName + " at " + t.center.toShortString()) + " (" + state + ")";
        }
        return "Guard post " + (post == null ? "none" : post.toShortString());
    }

    private boolean isRaider(FactionState f) {
        return f.raidTarget >= 0 && f.raiders.contains(npc.getUUID());
    }

    @Override
    protected void run() {
        BaseState home = base();
        if (home == null) {
            status("No home base", "Idle");
            waitFor(400);
            return;
        }
        // its bow back in its hand if the fight that made it draw its sidearm is over (FactionNpc's tick does this every
        // tick; here too, so its job never runs a tick with the bow put away)
        com.factionclash.npc.Quiver.armForFight(npc);
        pickUpLoot();
        FactionState f = data().faction(npc.getFaction());
        if (isRaider(f) && state != State.RAID_STOCK && state != State.RAID_TRAVEL && state != State.RAID_ASSAULT
                && state != State.RAID_LOOT && state != State.RAID_RETURN) {
            // drafted: a ranged raider first takes a raid quiver at the storehouse (arrows.md 3.2)
            state = needsRaidStock() ? State.RAID_STOCK : State.RAID_TRAVEL;
            stockSince = -1;
        }
        if (!isRaider(f) && state == State.RAID_STOCK) {
            state = State.STORAGE; // called off before it left home: back to its home quiver, not a march home
        }
        if (!isRaider(f) && (state == State.RAID_TRAVEL || state == State.RAID_ASSAULT || state == State.RAID_LOOT)) {
            state = State.RAID_RETURN;
        }
        if (state != State.PATROL && sweepSince >= 0) {
            endSweep(); // drafted, or off to the storehouse: the sweep is part of the patrol
        }
        switch (state) {
            case STORAGE -> {
                if (!atStorage(restockTrip ? "the storehouse for arrows" : "the storehouse")) {
                    return;
                }
                unloadNow();
                upgradeEquipment();
                topUpQuiver(homeQuiver(), 0);
                takeSidearm();
                restockTrip = false;
                if (Inv.count(npc.inventory(), x -> x.is(net.minecraft.world.item.Items.GOLDEN_APPLE)) == 0) {
                    takeFromStorage(x -> x.is(net.minecraft.world.item.Items.GOLDEN_APPLE), 1); // for a bad fight
                }
                stockClimbingBlocks();
                lastStorage = now();
                state = State.PATROL;
                post = null;
            }
            case PATROL -> patrol(home);
            case RAID_STOCK -> raidStock();
            case RAID_TRAVEL -> raidTravel(f);
            case RAID_ASSAULT -> raidAssault(f);
            case RAID_LOOT -> raidLoot(f);
            case RAID_RETURN -> {
                if (!atStorage()) {
                    status("Returning home from the raid", "Returning");
                    return;
                }
                unloadNow(); // (a raid quiver above the home quiver is cargo now)
                f.leaveRaid(npc.getUUID()); // the last one home saw the raid end (FactionState.raidLast)
                data().setDirty();
                topUpQuiver(homeQuiver(), 0); // the stop of its march home fills its home quiver (arrows.md 3.2)
                takeSidearm();
                lastStorage = now();
                state = State.PATROL;
            }
        }
    }

    // ---------------------------------------------------------------- arrows (docs/design/arrows.md 3)

    /** Whether it shoots arrows from a backpack quiver: a ranged fighter without a hero's kit arrow (that is its arrows). */
    private boolean keepsQuiver() {
        return keepsQuiver(npc);
    }

    /**
     * Whether {@code n} shoots arrows from a backpack quiver (a ranged fighter without a hero's kit arrow). One
     * definition for its job and for the council's party (arrows.md 6.2, task T8).
     */
    public static boolean keepsQuiver(FactionNpc n) {
        return n.rangedFighter() && !com.factionclash.npc.Quiver.hasKitArrow(n);
    }

    /** Raiding with a raid quiver: drafted, and not yet on its march home. */
    private boolean raidingNow() {
        return state != State.RAID_RETURN && isRaider(data().faction(npc.getFaction()));
    }

    /** Its quiver's size now (3.1): 48 at home, 64 on a raid, 1 plain arrow with Infinity; 0 for a soldier with none. */
    private int quiverTarget(boolean raiding) {
        return quiverTarget(npc, raiding);
    }

    /** {@code n}'s quiver size (3.1), as its own job reads it: the council's party reads its raid quiver here too (task T8). */
    public static int quiverTarget(FactionNpc n, boolean raiding) {
        if (!keepsQuiver(n)) {
            return 0;
        }
        return com.factionclash.logic.combat.ArrowRules.quiverTarget(raiding, com.factionclash.npc.Quiver.freePlain(n),
                com.factionclash.config.FCConfig.QUIVER_ARROWS.get(), com.factionclash.config.FCConfig.RAID_QUIVER_ARROWS.get());
    }

    private int homeQuiver() {
        return quiverTarget(false);
    }

    /**
     * The arrows its quiver counts: with Infinity only those it shoots for nothing ({@code Quiver.free}: plain
     * {@code minecraft:arrow}; its paid arrows are kept besides), else every kind.
     */
    private int carriedArrows() {
        return carriedArrows(npc);
    }

    /** The arrows {@code n}'s quiver counts, as its own job reads them (the council's party too, task T8). */
    public static int carriedArrows(FactionNpc n) {
        return com.factionclash.npc.Quiver.freePlain(n) ? com.factionclash.npc.Quiver.freeCount(n)
                : com.factionclash.npc.Quiver.count(n);
    }

    @Override
    protected int quiverKeep() {
        return quiverTarget(raidingNow());
    }

    /**
     * At the storehouse stand: tops its quiver up to {@code target} (special arrows first, then plain; never a tipped
     * arrow that would help its target; with Infinity only an arrow it shoots for nothing, {@code Quiver.free}: a tipped
     * arrow with no effect is paid for, so it is not that arrow), never taking the stock below {@code reserve}, by
     * {@code ArrowRules.take}, and notes what is left for the next decision to fetch more. Returns the arrows taken.
     */
    private int topUpQuiver(int target, int reserve) {
        if (target <= 0) {
            return 0;
        }
        boolean freePlain = com.factionclash.npc.Quiver.freePlain(npc);
        int carried = carriedArrows();
        java.util.function.Predicate<ItemStack> takes = freePlain ? s -> com.factionclash.npc.Quiver.free(npc, s)
                : com.factionclash.npc.Quiver::shootable;
        int stored = FactionStorage.count(level(), base(), takes);
        int want = com.factionclash.logic.combat.ArrowRules.take(carried, target, stored, reserve);
        int taken = 0;
        if (want > 0 && !freePlain) {
            taken += takeFromStorage(com.factionclash.npc.Quiver::special, want);
        }
        if (want - taken > 0) {
            taken += takeFromStorage(freePlain ? takes : com.factionclash.npc.Quiver::plain, want - taken);
        }
        boolean stillLow = carried + taken < Math.min(com.factionclash.logic.combat.ArrowRules.RESTOCK_AT, target);
        arrowsSeen = taken == 0 && stillLow ? 0 : Math.max(0, stored - taken);
        return taken;
    }

    /** Whether it should fetch arrows now, not at its next regular visit (arrows.md 3.2, {@code ArrowRules.restockNow}). */
    private boolean lowOnArrows() {
        int target = homeQuiver();
        if (target <= 0) {
            return false;
        }
        boolean atHome = com.factionclash.campaign.RollCall.inHomeArea(data(), npc.getFaction(), level(), npc.blockPosition());
        return com.factionclash.logic.combat.ArrowRules.restockNow(carriedArrows(), target, atHome, npc.getTarget() != null, arrowsSeen);
    }

    /** Whether a drafted soldier stops at the storehouse for a raid quiver: a ranged one carrying less than it. */
    private boolean needsRaidStock() {
        return stopsForRaidStock(npc);
    }

    /**
     * Whether {@code n}, drafted, stops at the storehouse for a raid quiver before it marches ({@link State#RAID_STOCK}):
     * a ranged soldier carrying less than one. There it takes its share of the arrows and a sidearm if it has none. One
     * definition for its job and its council's party (arrows.md 6.2).
     */
    public static boolean stopsForRaidStock(FactionNpc n) {
        int target = quiverTarget(n, true);
        return target > 0 && carriedArrows(n) < target;
    }

    /**
     * Whether {@code n} would march on a raid with nothing to fight with but its fists, a spent raider (arrows.md 3.3):
     * a ranged soldier with a quiver, no arrow it can shoot ({@code Quiver.canShoot}; or {@code share}, the arrows it
     * would take at its stock stop, for the bow or crossbow it carries) and no sidearm, in hand, in its backpack or
     * {@code handedSidearm} at its stock stop. One rule for the raider on its march ({@link #raidTravel}: it leaves the
     * raid) and for its council's pick ({@code FactionDirector.party}: it stays home), so the council never counts a
     * soldier that would turn home on its first march tick (arrows.md 13, finding 5).
     */
    public static boolean spentRaider(FactionNpc n, int share, boolean handedSidearm) {
        ItemStack weapon = com.factionclash.npc.Quiver.rangedWeapon(n);
        boolean shoots = com.factionclash.npc.Quiver.canShoot(n, null)
                || share > 0 && !weapon.isEmpty() && !com.factionclash.npc.Quiver.loadBlocks(weapon, null);
        return com.factionclash.logic.combat.ArrowRules.spent(keepsQuiver(n), true, shoots,
                com.factionclash.npc.Quiver.hasSidearm(n) || handedSidearm);
    }

    /**
     * {@link State#RAID_STOCK}: the drafted ranged soldier walks to the storehouse stand and takes up to a raid quiver,
     * leaving {@code war.arrowReserve} for the archers at home, then marches; one that cannot reach the stand in
     * {@link #RAID_STOCK_TICKS} marches with what it has. The council's raid plan is unchanged: the stop fits in the
     * muster's allowance.
     */
    private void raidStock() {
        if (stockSince < 0) {
            stockSince = now();
        }
        if (!needsRaidStock()) {
            stockSince = -1;
            state = State.RAID_TRAVEL;
            return;
        }
        if (now() - stockSince > RAID_STOCK_TICKS) {
            status("Could not reach the storehouse - marching with " + carriedArrows() + " arrows", "Raiding");
            stockSince = -1;
            state = State.RAID_TRAVEL;
            return;
        }
        if (!atStorage("the storehouse for raid arrows")) {
            return;
        }
        int took = topUpQuiver(quiverTarget(true), com.factionclash.config.FCConfig.ARROW_RESERVE.get());
        takeSidearm();
        status("Took " + took + " arrows for the raid (" + carriedArrows() + " carried)", "Raiding");
        stockSince = -1;
        state = State.RAID_TRAVEL;
    }

    /**
     * What it keeps when it unloads: its climbing blocks, a golden apple, and for a ranged soldier its sidearm (the best
     * sword or axe in its backpack, unless it holds its sidearm already; arrows.md 3.3, task T7) and its bow or crossbow
     * while that waits in its backpack (only while it fights with its sidearm). A second sword, axe or bow is cargo.
     */
    @Override
    protected int keep(net.minecraft.world.item.ItemStack stack) {
        if (CLIMBING_BLOCKS.contains(stack.getItem())) {
            return CARRIED_BLOCKS;
        }
        if (stack.is(net.minecraft.world.item.Items.GOLDEN_APPLE)) {
            return 1;
        }
        if (keepsQuiver()) {
            // (the very stack: Job counts what it keeps per item, so the other swords of that item are cargo)
            if (com.factionclash.npc.Quiver.isSidearm(stack) && !com.factionclash.npc.Quiver.isSidearm(npc.getMainHandItem())) {
                int slot = com.factionclash.npc.Quiver.sidearmSlot(npc);
                return slot >= 0 && npc.inventory().getItem(slot) == stack ? 1 : 0;
            }
            if (!npc.getRole().tool.matches(npc.getMainHandItem())) {
                int slot = com.factionclash.npc.Quiver.stowedWeaponSlot(npc);
                return slot >= 0 && npc.inventory().getItem(slot) == stack ? 1 : 0;
            }
        }
        return 0;
    }

    /**
     * While it fights with its sidearm, out of arrows, its bow waits in its backpack: {@code Job.survival} does not put
     * the bow back in its hand meanwhile ({@code Quiver.armForFight} does, once it has arrows again).
     */
    @Override
    protected boolean usesOtherTool() {
        return keepsQuiver() && com.factionclash.npc.Quiver.sidearmDrawn(npc)
                && !com.factionclash.npc.Quiver.has(npc, npc.getTarget());
    }

    // ---------------------------------------------------------------- sidearms (docs/design/arrows.md 3.3, task T7)

    /**
     * A storehouse's swords and axes and the members at home that need one of their own (arrows.md 3.3). The members
     * counted are those its faction sees at home ({@code FactionDirector.seenAtHome}) whose role's tool is a sword
     * (swordsmen, scouts, butchers, cave explorers) or an axe (axe fighters, woodcutters) and that have none of that
     * kind in hand or backpack: their upgrade at the storehouse takes the best of their kind first.
     */
    public record Sidearms(int swords, int swordsNeeded, int axes, int axesNeeded) {
        /** The swords the storehouse can spare for archers ({@code ArrowRules.spareSidearms}). */
        public int spareSwords() {
            return com.factionclash.logic.combat.ArrowRules.spareSidearms(swords, swordsNeeded);
        }

        /** The axes the storehouse can spare for archers. */
        public int spareAxes() {
            return com.factionclash.logic.combat.ArrowRules.spareSidearms(axes, axesNeeded);
        }

        /** Every sidearm it can spare, both kinds: the one count for the archer that takes one and the blacksmith (T9). */
        public int spare() {
            return spareSwords() + spareAxes();
        }
    }

    /**
     * The sidearms of {@code b}'s storehouse ({@link Sidearms}), counted kind by kind: a sword spare for an archer is one
     * no swordsman at home is waiting for, an axe one no axe fighter or woodcutter is. One definition for the archer that
     * takes a sidearm ({@link #takeSidearm}) and the blacksmith that makes them (arrows.md 5.1, task T9).
     */
    public static Sidearms sidearms(net.minecraft.server.level.ServerLevel level, com.factionclash.campaign.CampaignData data, BaseState b) {
        int swords = FactionStorage.count(level, b, com.factionclash.npc.ToolKind.SWORD::matches);
        int axes = FactionStorage.count(level, b, com.factionclash.npc.ToolKind.AXE::matches);
        int swordsNeeded = 0, axesNeeded = 0;
        FactionState f = data.factions.get(b.faction);
        if (f != null) {
            for (com.factionclash.campaign.NpcRecord r : f.roster.values()) {
                if (!r.alive || r.baseId != b.id || !com.factionclash.campaign.FactionDirector.seenAtHome(level, data, f, r)
                        || !(level.getEntity(r.uuid) instanceof FactionNpc n) || n.rangedFighter() || !n.needsRoleTool()) {
                    continue;
                }
                com.factionclash.npc.ToolKind k = n.getRole().tool;
                if ((k == com.factionclash.npc.ToolKind.SWORD || k == com.factionclash.npc.ToolKind.AXE) && !k.matches(n.tool())
                        && Inv.first(n.inventory(), k::matches).isEmpty()) {
                    if (k == com.factionclash.npc.ToolKind.SWORD) {
                        swordsNeeded++;
                    } else {
                        axesNeeded++;
                    }
                }
            }
        }
        return new Sidearms(swords, swordsNeeded, axes, axesNeeded);
    }

    /**
     * At the storehouse stand, a ranged soldier with no sidearm takes one (arrows.md 3.3): the best sword or axe the
     * storehouse can spare ({@link #sidearms}). The members at home waiting for one of that kind will take the best ones,
     * so of each kind it may take the one after theirs (by {@code gearScore}: material, then enchantments), and of those
     * the better. With none to spare it takes none. Returns whether it took one.
     */
    private boolean takeSidearm() {
        if (!keepsQuiver() || com.factionclash.npc.Quiver.hasSidearm(npc)) {
            return false;
        }
        BaseState b = base();
        Sidearms arms = sidearms(level(), data(), b);
        ItemStack pick = ItemStack.EMPTY;
        int pickScore = Integer.MIN_VALUE;
        for (com.factionclash.npc.ToolKind k : List.of(com.factionclash.npc.ToolKind.SWORD, com.factionclash.npc.ToolKind.AXE)) {
            boolean swords = k == com.factionclash.npc.ToolKind.SWORD;
            if ((swords ? arms.spareSwords() : arms.spareAxes()) < 1) {
                continue;
            }
            List<ItemStack> stock = new ArrayList<>();
            for (net.minecraft.world.Container c : FactionStorage.all(level(), b)) {
                for (int i = 0; i < c.getContainerSize(); i++) {
                    ItemStack s = c.getItem(i);
                    if (k.matches(s) && com.factionclash.npc.Quiver.isSidearm(s)) {
                        for (int n = 0; n < s.getCount(); n++) {
                            stock.add(s);
                        }
                    }
                }
            }
            stock.sort(java.util.Comparator.comparingInt((ItemStack s) -> -gearScore(s, com.factionclash.npc.ToolKind.tierOf(s))));
            int needed = swords ? arms.swordsNeeded() : arms.axesNeeded();
            if (needed < stock.size()) {
                ItemStack c = stock.get(needed);
                int score = gearScore(c, com.factionclash.npc.ToolKind.tierOf(c));
                if (score > pickScore) {
                    pick = c;
                    pickScore = score;
                }
            }
        }
        if (pick.isEmpty()) {
            return false;
        }
        ItemStack got = FactionStorage.extractExact(level(), b, pick);
        if (got.isEmpty()) {
            return false;
        }
        ItemStack rest = Crafting.addAll(npc.inventory(), got);
        if (!rest.isEmpty()) {
            FactionStorage.insert(level(), b, rest); // no room in its backpack
            return false;
        }
        npc.inventory().setChanged();
        return true;
    }

    // ---------------------------------------------------------------- out of arrows mid-fight (arrows.md 3.3, task T7)

    /**
     * Whether it runs to its storehouse stand for arrows now, mid-fight ({@code ArrowRules.resupplyRun}, read by
     * {@code combat.ResupplyGoal}): no arrow it can shoot at {@code target}, fewer than its quiver, within
     * {@code RESUPPLY_RANGE} of the stand in its home area, the storehouse had arrows when it last looked, and no enemy
     * within {@code RESUPPLY_CLEAR}.
     */
    public boolean wantsResupply(LivingEntity target) {
        BaseState b = base();
        BlockPos stand = b == null ? null : b.point(BaseState.STORAGE_STAND);
        if (stand == null || !keepsQuiver()) {
            return false;
        }
        boolean canShoot = com.factionclash.npc.Quiver.has(npc, target);
        int qt = quiverTarget(raidingNow());
        if (canShoot || carriedArrows() >= qt || arrowsSeen == 0) {
            return false; // (the cheap checks first: this runs every other tick of a fight)
        }
        if (com.factionclash.npc.Quiver.loadBlocks(com.factionclash.npc.Quiver.rangedWeapon(npc), target)) {
            return false; // a crossbow loaded with what it will not shoot at this target: arrows would not help (finding 2)
        }
        double toStand = Math.sqrt(npc.distanceToSqr(Vec3.atBottomCenterOf(stand)));
        boolean atHome = com.factionclash.campaign.RollCall.inHomeArea(data(), npc.getFaction(), level(), npc.blockPosition());
        return com.factionclash.logic.combat.ArrowRules.resupplyRun(false, carriedArrows(), qt, toStand, atHome, arrowsSeen,
                nearestEnemy(com.factionclash.logic.combat.ArrowRules.RESUPPLY_CLEAR));
    }

    /** The storehouse stand it runs to ({@link #wantsResupply}), or null. */
    public BlockPos resupplyStand() {
        BaseState b = base();
        return b == null ? null : b.point(BaseState.STORAGE_STAND);
    }

    /**
     * At the storehouse stand mid-fight ({@code combat.ResupplyGoal}): fills its quiver as a storehouse visit does, by the
     * same target and reserve as its keep rule and its raid stop (a raider leaves {@code war.arrowReserve}), and takes a
     * sidearm if it has none. A visit that finds no arrows records 0, so it does not run there again until its next
     * regular visit looks. Returns the arrows taken.
     */
    public int resupplyAtStand() {
        boolean raiding = raidingNow();
        int took = topUpQuiver(quiverTarget(raiding), raiding ? com.factionclash.config.FCConfig.ARROW_RESERVE.get() : 0);
        takeSidearm();
        return took;
    }

    /** How far off the nearest enemy within {@code dist} stands ({@code Double.POSITIVE_INFINITY} with none). */
    private double nearestEnemy(double dist) {
        double best = Double.POSITIVE_INFINITY;
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, npc.getBoundingBox().inflate(dist),
                e -> e != npc && e.isAlive() && !e.isSpectator() && npc.isEnemy(e))) {
            best = Math.min(best, npc.distanceTo(e));
        }
        return best;
    }

    /** PROPOSED: blocks a soldier carries to build itself up to an enemy standing out of reach (as a player carries a stack). */
    static final int CARRIED_BLOCKS = 8;
    /** PROPOSED: it only takes them while the storehouse keeps at least this many of that block for the builders. */
    static final int STOCK_FLOOR = 64;
    static final java.util.Set<net.minecraft.world.item.Item> CLIMBING_BLOCKS = java.util.Set.of(net.minecraft.world.item.Items.DIRT,
            net.minecraft.world.item.Items.COBBLESTONE, net.minecraft.world.item.Items.COBBLED_DEEPSLATE);

    /**
     * Like a player heading out with a stack of blocks: a few blocks of dirt or cobblestone to build itself up a block or
     * two to an enemy standing out of reach ({@link com.factionclash.combat.Pursuit}). Only from a storehouse with
     * plenty of that block, so builders and the blacksmith never go short.
     */
    private void stockClimbingBlocks() {
        int have = Inv.count(npc.inventory(), x -> CLIMBING_BLOCKS.contains(x.getItem()));
        for (net.minecraft.world.item.Item item : List.of(net.minecraft.world.item.Items.DIRT, net.minecraft.world.item.Items.COBBLESTONE,
                net.minecraft.world.item.Items.COBBLED_DEEPSLATE)) {
            if (have >= CARRIED_BLOCKS) {
                return;
            }
            int stock = FactionStorage.count(level(), base(), x -> x.is(item));
            if (stock - (CARRIED_BLOCKS - have) >= STOCK_FLOOR) {
                have += takeFromStorage(x -> x.is(item), CARRIED_BLOCKS - have);
            }
        }
    }

    private void patrol(BaseState home) {
        if (sweep(home)) {
            return; // the arrows round it despawn; the storehouse's and its post wait (arrows.md 2.4)
        }
        if (now() - lastStorage > 6000 || (cargoCount() > 0 && Inv.freeSlots(npc.inventory()) < 6)) {
            state = State.STORAGE;
            return;
        }
        if (lowOnArrows()) {
            // fewer than 16 and the storehouse had arrows when it last looked: fetch them now (arrows.md 3.2)
            status("Low on arrows - going to the storehouse", "Travelling");
            restockTrip = true;
            state = State.STORAGE;
            return;
        }
        if (post == null) {
            post = choosePost(home);
            timer = 0;
        }
        if (!goTo(post, 2.0, "guard post")) {
            return;
        }
        status("On guard at " + post.toShortString(), "Guarding");
        if (++timer > 160 + level().random.nextInt(200)) {
            post = null;
        }
    }

    // ---------------------------------------------------------------- the sweep (docs/design/arrows.md 2.4, task T6)

    /** PROPOSED: a sweep gives up on an arrow it has walked toward this long without getting it (one stuck out of reach). */
    static final int SWEEP_ARROW_TICKS = 200;
    /** PROPOSED: ... or that is still there this long after it arrived beside it: two of its touch checks (every 10 ticks). */
    static final int SWEEP_ARRIVED_TICKS = 20;
    /** How close it walks to an arrow: well inside its touch box (its box grown by 1 x 0.5 x 1, about 1.3 blocks out). */
    static final double SWEEP_REACH = 1.0;
    /** PROPOSED: while it is not sweeping, it looks whether to begin every this many ticks (an entity query and sight lines). */
    static final int SWEEP_LOOK_TICKS = 10;

    /** The fight its last sweep was for (its last blow or shot, {@code FactionNpc.lastAttackTick}): one sweep a fight. */
    private long sweptFight = Long.MIN_VALUE;
    /** When its sweep began (-1: not sweeping). Not saved: a reload ends it, and forgets the fight too. */
    private long sweepSince = -1;
    /** Where it stood when its sweep began: it fetches only the arrows within {@code SWEEP_RADIUS} of here. */
    private Vec3 sweepFrom;
    /** The arrow it is walking to, since when, and how many ticks it has stood beside it. */
    private AbstractArrow sweepArrow;
    private long sweepArrowSince;
    private int sweepArrived;
    /** Arrows this sweep gave up on: it could not get to them. */
    private final java.util.Set<java.util.UUID> sweepSkipped = new java.util.HashSet<>();

    /**
     * The sweep after a fight (arrows.md 2.4, task T6), the first thing its patrol does: arrows despawn 1200 ticks after
     * they land, so a soldier that shot or struck within the last {@code SWEEP_WINDOW} ticks, with no enemy it can see
     * nearer than {@code SWEEP_CLEAR}, not raiding, and at night standing inside its walls ({@code ArrowRules.sweepSafe}),
     * walks to the arrows anyone may pick up that lie in the ground within {@code SWEEP_RADIUS} of where it stood when it
     * began and that it can see from where it stands (a line of sight from its eyes, as it sees an enemy; at night only
     * those inside its walls), the nearest first. Its touch ({@code FactionNpc}'s tick, task T5) picks each one up. It
     * begins once it sees one such arrow (its last shots may still be flying when the fight ends), sweeps for at most
     * {@code SWEEP_TICKS} and stops at once when an enemy comes into sight, when the window closes, when its backpack has
     * no room for an arrow, or when it sees no arrow left to fetch: one sweep a fight. True while it sweeps (the rest of
     * the patrol waits).
     */
    private boolean sweep(BaseState home) {
        long since = npc.sinceAttack();
        if (sweepSince < 0) {
            if (since < 0 || npc.lastAttackTick() == sweptFight || npc.tickCount % SWEEP_LOOK_TICKS != 0) {
                return false; // never fought since it was loaded, or this fight is swept
            }
            if (!com.factionclash.logic.combat.ArrowRules.sweepSafe(since, Double.POSITIVE_INFINITY, false, false, true)) {
                sweptFight = npc.lastAttackTick(); // the fight's window has closed: its arrows have despawned
                return false;
            }
            if (!roomForArrow()) {
                return false; // it looks again: it may unload
            }
            sweepFrom = npc.position();
            sweepSkipped.clear();
            AbstractArrow first = nextArrow(home);
            if (first == null || !sweepSafeNow(home, since)) {
                // it looks again: its last shots may still be flying or shaking in the ground, the enemy may go, it may
                // walk back inside; the fight is not swept until a sweep begins
                sweepFrom = null;
                return false;
            }
            sweptFight = npc.lastAttackTick();
            sweepSince = now();
            sweepArrow = first;
            sweepArrowSince = now();
            sweepArrived = 0;
        } else if (now() - sweepSince >= com.factionclash.logic.combat.ArrowRules.SWEEP_TICKS || !roomForArrow()
                || !sweepSafeNow(home, since)) {
            endSweep();
            return false;
        }
        if (sweepArrow == null || !com.factionclash.npc.Quiver.pickable(sweepArrow)) {
            sweepArrow = nextArrow(home);
            sweepArrowSince = now();
            sweepArrived = 0;
            if (sweepArrow == null) {
                endSweep(); // none left that it can see
                return false;
            }
        }
        AbstractArrow a = sweepArrow;
        status("Collecting arrows after the fight", "Collecting");
        com.factionclash.npc.NpcNavigator.Result r = npc.navigator().travel(BlockPos.containing(a.position()), SWEEP_REACH, 1.0);
        if (r == com.factionclash.npc.NpcNavigator.Result.ARRIVED) {
            sweepArrived++;
        }
        if (r == com.factionclash.npc.NpcNavigator.Result.FAILED || sweepArrived > SWEEP_ARRIVED_TICKS
                || now() - sweepArrowSince > SWEEP_ARROW_TICKS) {
            // out of its reach (stuck high in a wall, behind water): it leaves this one and goes on to the next
            sweepSkipped.add(a.getUUID());
            sweepArrow = null;
            npc.navigator().reset();
        }
        return true;
    }

    /** {@code ArrowRules.sweepSafe} now, as this soldier sees it. */
    private boolean sweepSafeNow(BaseState home, long since) {
        FactionState f = data().faction(npc.getFaction());
        return com.factionclash.logic.combat.ArrowRules.sweepSafe(since, nearestSeenEnemy(), isRaider(f), isNight(),
                com.factionclash.campaign.BaseZones.insideWalls(home, npc.blockPosition(), 0));
    }

    /**
     * How far off the nearest enemy it can see is ({@code Double.POSITIVE_INFINITY} with none within
     * {@code SWEEP_CLEAR}): any enemy ({@code FactionNpc.isEnemy}: a monster, another faction's NPC, an enemy player),
     * one it has given up on included, that its senses reach and that is in its line of sight.
     */
    private double nearestSeenEnemy() {
        double best = Double.POSITIVE_INFINITY;
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class,
                npc.getBoundingBox().inflate(com.factionclash.logic.combat.ArrowRules.SWEEP_CLEAR),
                e -> e != npc && e.isAlive() && !e.isSpectator() && npc.isEnemy(e))) {
            double d = npc.distanceTo(e);
            if (d < best && npc.senses(e) && npc.getSensing().hasLineOfSight(e)) {
                best = d;
            }
        }
        return best;
    }

    /**
     * The nearest arrow it may fetch now: one anyone may pick up ({@code Quiver.pickable}: in the ground, done shaking,
     * {@code ALLOWED}), within {@code SWEEP_RADIUS} of where the sweep began, not given up on, at night inside its walls,
     * and in its line of sight from where it stands (an arrow behind a wall is not known to it). Null with none.
     */
    private AbstractArrow nextArrow(BaseState home) {
        double radius = com.factionclash.logic.combat.ArrowRules.SWEEP_RADIUS;
        boolean night = isNight();
        AbstractArrow best = null;
        double bestD = Double.MAX_VALUE;
        for (AbstractArrow a : level().getEntitiesOfClass(AbstractArrow.class, new AABB(sweepFrom, sweepFrom).inflate(radius),
                a -> com.factionclash.npc.Quiver.pickable(a) && !sweepSkipped.contains(a.getUUID())
                        && a.position().distanceToSqr(sweepFrom) <= radius * radius)) {
            if (night && !com.factionclash.campaign.BaseZones.insideWalls(home, a.blockPosition(), 0)) {
                continue;
            }
            double d = npc.distanceToSqr(a);
            if (d < bestD && npc.hasLineOfSight(a)) {
                best = a;
                bestD = d;
            }
        }
        return best;
    }

    /** Whether its backpack takes one more arrow (a sweep with no room would pick nothing up). */
    private boolean roomForArrow() {
        return Inv.fits(npc.inventory(), new ItemStack(net.minecraft.world.item.Items.ARROW));
    }

    /** The sweep is over: it goes back to a guard post. */
    private void endSweep() {
        sweepSince = -1;
        sweepFrom = null;
        sweepArrow = null;
        sweepSkipped.clear();
        npc.navigator().reset();
        post = null;
    }

    private BlockPos choosePost(BaseState b) {
        List<BlockPos> posts = new ArrayList<>();
        for (String k : List.of(BaseState.GATE_WEST, BaseState.GATE_EAST, BaseState.SPAWN, BaseState.STATION_STAND, BaseState.STAGING)) {
            BlockPos p = b.point(k);
            if (p != null) {
                posts.add(k.startsWith("gate") ? p.offset(Integer.signum(b.center.getX() - p.getX()) * 2, 0, 0) : p);
            }
        }
        if (posts.isEmpty()) {
            return b.center;
        }
        return posts.get(level().random.nextInt(posts.size()));
    }

    private void pickUpLoot() {
        if (npc.tickCount % 10 != 0) {
            return;
        }
        for (ItemEntity item : level().getEntitiesOfClass(ItemEntity.class, npc.getBoundingBox().inflate(2.0), ItemEntity::isAlive)) {
            ItemStack s = item.getItem();
            int room = Inv.room(npc.inventory(), s);
            if (room <= 0) {
                continue;
            }
            int take = Math.min(room, s.getCount());
            Crafting.addAll(npc.inventory(), s.split(take));
            if (s.isEmpty()) {
                item.discard();
            } else {
                item.setItem(s);
            }
            npc.take(item, take);
        }
    }

    private void raidTravel(FactionState f) {
        BaseState target = data().base(f.raidTarget);
        if (target == null) {
            state = State.RAID_RETURN;
            return;
        }
        if (com.factionclash.campaign.BaseWatch.seesFall(npc, target)) {
            // its heart is gone and the raider sees it: the ruins' storehouse is there for the taking, and the party brings
            // the ruins home (FactionDirector.partySawRuins). A fall it cannot see (far off on the march) is not its news
            // (knowledge review of 2026-11-19)
            com.factionclash.campaign.FactionDirector.partySawRuins(data(), f, target, now());
            state = State.RAID_LOOT;
            return;
        }
        if (npc.getHealth() < npc.getMaxHealth() * 0.35F) {
            f.leaveRaid(npc.getUUID());
            state = State.RAID_RETURN;
            return;
        }
        if (spentRaider(npc, 0, false)) {
            // spent: no arrow left it can shoot (or no bow to shoot it with) and no sidearm, so its fists are all it has
            // (arrows.md 3.3); it walks home like a wounded raider, its fight over (its job runs only between fights)
            status("Out of arrows - leaving the raid", "Returning");
            f.leaveRaid(npc.getUUID());
            data().setDirty();
            state = State.RAID_RETURN;
            return;
        }
        if (f.raidMusteredAt == 0 && f.raidRally != Long.MIN_VALUE) {
            // muster: gather at the rally point and go in together, not one by one
            BlockPos rally = BlockPos.of(f.raidRally);
            if (level().isLoaded(rally)) {
                rally = level().getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, rally);
            }
            if (!goTo(rally, 6.0, "the rally point")) {
                status("Marching to the rally point before " + target.faction.displayName, "Raiding");
                return;
            }
            int here = 0;
            java.util.List<java.util.UUID> gathered = new java.util.ArrayList<>();
            for (java.util.UUID u : f.raiders) {
                if (level().getEntity(u) instanceof FactionNpc r && r.isAlive() && r.blockPosition().closerThan(rally, 12)) {
                    here++;
                    gathered.add(u);
                }
            }
            if (here * 10 >= f.raiders.size() * 7 || now() - f.raidStartedAt > com.factionclash.logic.campaign.Whereabouts.RAID_MUSTER_TICKS) {
                f.raidMusteredAt = now();
                data().setDirty();
                // the party at the rally point saw it: its faction hears it when one of them is home (docs/design/missing_npcs.md
                // 5; review of 2026-11-19: it was said at home at once)
                com.factionclash.campaign.RollCall.tellOrCarry(level(), data(), npc.getFaction(),
                        gathered, "The raid party (" + here + " of " + f.raiders.size() + ") has gathered - assault on "
                        + target.faction.displayName + "!", null);
            } else {
                status("At the rally point, waiting for the raid party (" + here + "/" + f.raiders.size() + ")", "Raiding");
                return;
            }
        }
        if (goTo(target.point(BaseState.HEART), 3.5, "the raid target")) {
            state = State.RAID_ASSAULT;
            assault = 0;
        } else {
            status("Marching on " + target.faction.displayName + " at " + target.center.toShortString(), "Raiding");
        }
    }

    private void raidAssault(FactionState f) {
        BaseState target = data().base(f.raidTarget);
        if (target == null || target.destroyed) {
            com.factionclash.campaign.FactionDirector.partySawRuins(data(), f, target, now()); // (at the heart: it sees it broken)
            state = State.RAID_LOOT;
            return;
        }
        BlockPos heart = target.point(BaseState.HEART);
        if (!com.factionclash.npc.NpcNavigator.within(npc, heart, 4.0)) {
            state = State.RAID_TRAVEL;
            return;
        }
        lookAt(heart);
        assault++;
        level().destroyBlockProgress(npc.getId(), heart, Math.min(9, assault / 40));
        status("Attacking the " + target.faction.displayName + " heart (" + Math.min(100, assault * 100 / 400) + "%)", "Assaulting");
        if (assault % 20 == 0) {
            npc.swing(InteractionHand.MAIN_HAND);
        }
        if (assault >= 400) {
            level().destroyBlockProgress(npc.getId(), heart, -1);
            CampaignManager.destroyBase(level(), target, npc.getFaction(), npc.npcName());
            state = State.RAID_LOOT;
        }
    }

    private void raidLoot(FactionState f) {
        BaseState target = data().base(f.raidTarget);
        if (target == null || !target.isSettlement() || target.allStoragePositions().isEmpty()) {
            state = State.RAID_RETURN;
            return;
        }
        if (!goTo(target.point(BaseState.STORAGE_STAND), 2.5, "the enemy storehouse")) {
            return;
        }
        int taken = 0;
        for (int i = 0; i < 6 && Inv.freeSlots(npc.inventory()) > 1; i++) {
            List<ItemStack> got = FactionStorage.extract(level(), target, s -> true, 64);
            for (ItemStack s : got) {
                ItemStack rest = Crafting.addAll(npc.inventory(), s);
                if (!rest.isEmpty()) {
                    FactionStorage.insert(level(), target, rest);
                }
                taken += s.getCount();
            }
            if (got.isEmpty()) {
                break;
            }
        }
        npc.swing(InteractionHand.MAIN_HAND);
        status("Looted " + taken + " items", "Looting");
        state = State.RAID_RETURN;
    }

    @Override
    public void onPause() {
        super.onPause();
        if (sweepSince >= 0) {
            endSweep(); // a fight (or a flight) breaks it off; the next fight has a sweep of its own
        }
        if (state == State.PATROL) {
            post = null;
        }
    }

    @Override
    public void save(CompoundTag tag, HolderLookup.Provider provider) {
        tag.putString("state", state.name());
        tag.putInt("assault", assault);
        tag.putInt("arrowsSeen", arrowsSeen);
    }

    @Override
    public void load(CompoundTag tag, HolderLookup.Provider provider) {
        try {
            state = State.valueOf(tag.getString("state"));
        } catch (IllegalArgumentException e) {
            state = State.STORAGE;
        }
        assault = tag.getInt("assault");
        arrowsSeen = tag.contains("arrowsSeen") ? tag.getInt("arrowsSeen") : -1; // absent before arrows.md T3: unknown
    }
}
