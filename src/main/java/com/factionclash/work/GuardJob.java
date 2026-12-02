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
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Swordsmen and archers (spec 14): patrol the base, pick up loot from defeated enemies, collect equipment
 * upgrades, and take part in raids that physically travel to a known target, destroy its heart and carry loot home.
 *
 * <p>An archer's or crossbowman's arrows are in its backpack ({@code docs/design/arrows.md} 3, task T3): it keeps its
 * quiver when it unloads ({@link #quiverKeep}), tops it up at every storehouse visit, goes for more at once when it is
 * low and the storehouse had arrows when it last looked, and a ranged raider stops at the storehouse for a raid quiver
 * before it marches ({@link State#RAID_STOCK}), leaving the reserve for the archers at home.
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
        switch (state) {
            case STORAGE -> {
                if (!atStorage(restockTrip ? "the storehouse for arrows" : "the storehouse")) {
                    return;
                }
                unloadNow();
                upgradeEquipment();
                topUpQuiver(homeQuiver(), 0);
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
                lastStorage = now();
                state = State.PATROL;
            }
        }
    }

    // ---------------------------------------------------------------- arrows (docs/design/arrows.md 3)

    /** Whether it shoots arrows from a backpack quiver: a ranged fighter without a hero's kit arrow (that is its arrows). */
    private boolean keepsQuiver() {
        return npc.rangedFighter() && !com.factionclash.npc.Quiver.hasKitArrow(npc);
    }

    /** Raiding with a raid quiver: drafted, and not yet on its march home. */
    private boolean raidingNow() {
        return state != State.RAID_RETURN && isRaider(data().faction(npc.getFaction()));
    }

    /** Its quiver's size now (3.1): 48 at home, 64 on a raid, 1 plain arrow with Infinity; 0 for a soldier with none. */
    private int quiverTarget(boolean raiding) {
        if (!keepsQuiver()) {
            return 0;
        }
        return com.factionclash.logic.combat.ArrowRules.quiverTarget(raiding, com.factionclash.npc.Quiver.freePlain(npc),
                com.factionclash.config.FCConfig.QUIVER_ARROWS.get(), com.factionclash.config.FCConfig.RAID_QUIVER_ARROWS.get());
    }

    private int homeQuiver() {
        return quiverTarget(false);
    }

    /** The arrows its quiver counts: plain ones only with Infinity (its specials are kept besides), else every kind. */
    private int carriedArrows() {
        return com.factionclash.npc.Quiver.freePlain(npc) ? com.factionclash.npc.Quiver.plainCount(npc)
                : com.factionclash.npc.Quiver.count(npc);
    }

    @Override
    protected int quiverKeep() {
        return quiverTarget(raidingNow());
    }

    /**
     * At the storehouse stand: tops its quiver up to {@code target} (special arrows first, then plain; never a tipped
     * arrow that would help its target), never taking the stock below {@code reserve}, by {@code ArrowRules.take}, and
     * notes what is left for the next decision to fetch more. Returns the arrows taken.
     */
    private int topUpQuiver(int target, int reserve) {
        if (target <= 0) {
            return 0;
        }
        boolean freePlain = com.factionclash.npc.Quiver.freePlain(npc);
        int carried = carriedArrows();
        java.util.function.Predicate<ItemStack> takes = freePlain ? com.factionclash.npc.Quiver::plain : com.factionclash.npc.Quiver::shootable;
        int stored = FactionStorage.count(level(), base(), takes);
        int want = com.factionclash.logic.combat.ArrowRules.take(carried, target, stored, reserve);
        int taken = 0;
        if (want > 0 && !freePlain) {
            taken += takeFromStorage(com.factionclash.npc.Quiver::special, want);
        }
        if (want - taken > 0) {
            taken += takeFromStorage(com.factionclash.npc.Quiver::plain, want - taken);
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
        int target = quiverTarget(true);
        return target > 0 && carriedArrows() < target;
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
        status("Took " + took + " arrows for the raid (" + carriedArrows() + " carried)", "Raiding");
        stockSince = -1;
        state = State.RAID_TRAVEL;
    }

    @Override
    protected int keep(net.minecraft.world.item.ItemStack stack) {
        if (CLIMBING_BLOCKS.contains(stack.getItem())) {
            return CARRIED_BLOCKS;
        }
        return stack.is(net.minecraft.world.item.Items.GOLDEN_APPLE) ? 1 : 0;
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
