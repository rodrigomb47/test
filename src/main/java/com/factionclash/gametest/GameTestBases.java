package com.factionclash.gametest;

import com.factionclash.campaign.BaseState;
import com.factionclash.campaign.CampaignData;
import com.factionclash.campaign.Recruitment;
import com.factionclash.campaign.WorkplaceState;
import com.factionclash.faction.FactionType;
import com.factionclash.npc.FactionNpc;
import com.factionclash.npc.NpcRole;
import com.factionclash.registry.ModEntities;
import com.factionclash.storage.StorageCategory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Small registered bases for GameTests whose workers must find their home base. A test base sits on the platform
 * (centre at relative (12, 2, 12)) with a tiny walls box and work radius, so the jobs' searches never leave the
 * platform, and it is put into the campaign data like a real one. Every test that registers one must clean it up:
 * {@link Handle#cleanup} removes the base, its workplaces and the roster entries of the NPCs registered through it.
 * It runs on {@link Handle#succeed}, {@link Handle#fail}, when a {@link Handle#guard guarded} check throws, and,
 * scheduled two ticks before the timeout, when the test runs out of time.
 */
public final class GameTestBases {
    /** Test base ids start here, clear of real bases and of the older fakeBase ids (900000-909999). */
    private static final int FIRST_ID = 990100;
    private static final AtomicInteger NEXT = new AtomicInteger();
    /** Whether this server has registered a test base yet: the bases a stopped run left behind are cleared before the first. */
    private static final java.util.concurrent.atomic.AtomicBoolean PURGED = new java.util.concurrent.atomic.AtomicBoolean();

    private GameTestBases() {
    }

    /**
     * A fresh id from the test range for a record a test makes itself (a settlement record with no blocks): a leftover is
     * removed before the next run's first test base, as any test base is.
     */
    public static int testId() {
        return FIRST_ID + NEXT.getAndIncrement();
    }

    /**
     * Arms a ranged NPC with {@code n} plain arrows in its backpack ({@code docs/design/arrows.md} 2.1, task T3: an NPC's
     * arrows are the arrows it carries, as a player's are; the old one-arrow slot holds a hero's kit arrow only).
     */
    public static FactionNpc quiver(FactionNpc npc, int n) {
        return quiver(npc, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ARROW, n));
    }

    /** Arms it with these arrows in its backpack (a tipped or spectral stack, say). */
    public static FactionNpc quiver(FactionNpc npc, net.minecraft.world.item.ItemStack arrows) {
        com.factionclash.work.Crafting.addAll(npc.inventory(), arrows.copy());
        npc.inventory().setChanged();
        return npc;
    }

    /** A test base with the storehouse stand at relative (4, 2, 4). */
    public static Handle register(GameTestHelper h, FactionType faction, int half, int radius, int timeoutTicks) {
        return register(h, faction, half, radius, timeoutTicks, new BlockPos(4, 2, 4));
    }

    /**
     * Registers a settlement for {@code faction} centred at relative (12, 2, 12): walls half-size {@code half}
     * ({@link BaseState#testHalf}), work radius {@code radius} ({@link BaseState#testRadius}), MIN/MAX one block
     * outside the walls (y -1 to +8), the storehouse stand at {@code storageStand} (relative) and the four storage
     * chests of the older fakeBase at relative (2..5, 2, 2).
     */
    public static Handle register(GameTestHelper h, FactionType faction, int half, int radius, int timeoutTicks, BlockPos storageStand) {
        return register(h, faction, half, radius, timeoutTicks, storageStand, new BlockPos(12, 2, 12));
    }

    /**
     * As {@link #register(GameTestHelper, FactionType, int, int, int, BlockPos)}, centred at {@code center} (relative)
     * instead: a test field with two bases (a recon scout's home in one corner and the base it watches) needs the home
     * out of the middle.
     */
    public static Handle register(GameTestHelper h, FactionType faction, int half, int radius, int timeoutTicks, BlockPos storageStand,
                                  BlockPos center) {
        CampaignData data = CampaignData.get(h.getLevel().getServer());
        if (PURGED.compareAndSet(false, true)) {
            purgeLeftovers(data);
        }
        BaseState b = new BaseState();
        b.id = FIRST_ID + NEXT.getAndIncrement();
        b.faction = faction;
        b.name = "Test base " + b.id;
        b.center = h.absolutePos(center);
        b.points.put(BaseState.SPAWN, b.center);
        b.points.put(BaseState.STORAGE_STAND, h.absolutePos(storageStand));
        b.points.put(BaseState.MIN, b.center.offset(-(half + 1), -1, -(half + 1)));
        b.points.put(BaseState.MAX, b.center.offset(half + 1, 8, half + 1));
        b.testHalf = half;
        b.testRadius = radius;
        for (int i = 0; i < 4; i++) {
            BlockPos p = new BlockPos(2 + i, 2, 2);
            h.setBlock(p, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH));
            b.storage(i == 0 ? StorageCategory.FOOD : StorageCategory.GENERAL).add(h.absolutePos(p));
        }
        data.bases.put(b.id, b);
        Handle handle = new Handle(h, data, b);
        if (timeoutTicks - 2 > h.getTick()) {
            // a timeout must not leave a phantom base behind; the test's own tick count, so a base registered
            // after the start is still cleaned up before the test runs out of time
            h.runAtTickTime(timeoutTicks - 2, handle::cleanup);
        }
        return handle;
    }

    /** The seed of a test lair's hall (its moss and broken wall tops); the roof is closed whatever it gives. */
    private static final long LAIR_SEED = 20261126L;

    /**
     * A real Hollow lair for a GameTest ({@code docs/design/lair_energy.md} 7.2): the {@code LairLayout} hall built with a
     * fixed random around {@code relCentre} (relative; its floor one block below), its roof closed (no holes), registered
     * as a lair of the Hollow with an id from the test range, at the starting cap ({@code war.lairBaseCap}) and with no
     * monsters (a test spawns or buys its own), with the Hollow standing. Its chunks are not forced (the test's area is
     * loaded): its {@link BaseState#forcedGround} starts as if they were, and a test of the forcing sets it to null (task
     * T4). Its quadrants hold no nest site ({@link BaseState#testGround} with no origin) until the test sets its own.
     * Cleanup discards every monster of the lair (the entities in its {@code lairMobs}, and what
     * {@link Handle#track} was given), releases the chunk areas the lair's step held for them, removes every block the
     * buildings the test began have grown (task T3) and drops their plans, releases any chunk its step forced, removes the record and gives the Hollow back its state as
     * it was. A test that places nests sets {@link BaseState#testGround} to bring the quadrants onto its field.
     * In the {@code platform} template the centre (12, 2, 12) puts the hall's floor on the platform's floor and its
     * roof at relative y 6, within the template.
     */
    public static Handle registerLair(GameTestHelper h, BlockPos relCentre, int timeoutTicks) {
        net.minecraft.server.level.ServerLevel level = h.getLevel();
        CampaignData data = CampaignData.get(level.getServer());
        if (PURGED.compareAndSet(false, true)) {
            purgeLeftovers(data);
        }
        BlockPos c = h.absolutePos(relCentre);
        com.factionclash.structure.Blueprint bp = com.factionclash.structure.LairLayout.generate(c,
                net.minecraft.util.RandomSource.create(LAIR_SEED));
        int inner = com.factionclash.structure.LairLayout.HALF - 1;
        for (int x = -inner; x <= inner; x++) {
            for (int z = -inner; z <= inner; z++) {
                bp.set(x, 4, z, Blocks.COBBLESTONE.defaultBlockState());
            }
        }
        bp.placeAll(level);
        BaseState lair = new BaseState();
        lair.id = FIRST_ID + NEXT.getAndIncrement();
        lair.faction = FactionType.HOLLOW;
        lair.kind = BaseState.Kind.LAIR;
        lair.center = c.immutable();
        lair.name = "Test lair " + lair.id;
        lair.points.putAll(bp.markers);
        lair.lairCap = com.factionclash.config.FCConfig.LAIR_BASE_CAP.get();
        lair.lastLairGrowth = level.getGameTime();
        lair.lastLairRaid = level.getGameTime();
        // no nest site on a test platform unless the test brings the quadrants onto its field (task T4: the search finds
        // no origin and marks each quadrant barren); and its ground counts as forced already, so its step forces nothing
        // in the shared test world unless the test asks (sets forcedGround to null)
        lair.testGround = new int[] {com.factionclash.logic.campaign.LairRules.GROUND + 1, 0};
        lair.forcedGround = com.factionclash.campaign.LairEnergy.enabled();
        data.bases.put(lair.id, lair);
        Handle handle = new Handle(h, data, lair);
        // the Hollow stands for the test (a fallen Hollow's lairs neither step nor gather); the cleanup gives it back its
        // state as it was
        com.factionclash.campaign.FactionState hollow = data.faction(FactionType.HOLLOW);
        hollow.alive = true;
        hollow.eliminatedAt = 0;
        handle.onCleanup(() -> {
            for (UUID u : List.copyOf(lair.lairMobs)) {
                net.minecraft.world.entity.Entity e = level.getEntity(u);
                if (e instanceof net.minecraft.world.entity.Mob m) {
                    com.factionclash.util.ChunkLoading.releaseTraveler(m);
                }
                if (e != null) {
                    e.discard();
                }
            }
            lair.lairMobs.clear();
            unbuild(level, lair);
            // whatever its step forced (task T4), released: NeoForge's tickets are not the framework's to clear
            com.factionclash.util.ChunkLoading.forceBase(level, lair, false);
        });
        if (timeoutTicks - 2 > h.getTick()) {
            h.runAtTickTime(timeoutTicks - 2, handle::cleanup);
        }
        return handle;
    }

    /**
     * Removes a test lair's buildings (task T3): every grown block removed, the top first so nothing it held up drops (a
     * cell held by another block, the field's floor under a nest's roots, stays), then the records. The spire stands above
     * a template, where the framework never clears. The cleanup of {@link #registerLair} calls it, and a test that grows a
     * building again from nothing (task T5's spire variants) calls it between its cases.
     */
    static void unbuild(net.minecraft.server.level.ServerLevel level, BaseState lair) {
        for (com.factionclash.campaign.LairBuilding b : List.copyOf(lair.lairBuildings)) {
            List<com.factionclash.structure.LairBuildings.Placed> cells = com.factionclash.structure.LairBuildings.cells(b);
            for (int i = cells.size() - 1; i >= 0; i--) {
                BlockPos p = cells.get(i).pos();
                if (level.isLoaded(p) && level.getBlockState(p).is(cells.get(i).state().getBlock())) {
                    level.setBlock(p, Blocks.AIR.defaultBlockState(), net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
                }
            }
        }
        lair.lairBuildings.clear();
        lair.structures.removeIf(com.factionclash.structure.LairBuildings::lairRecord);
        lair.invalidatePlanIndex();
    }

    /**
     * The GameTest world ({@code run/world}) is kept from one run to the next, and a run stopped in the middle of a test (a
     * timeout's kill) leaves that test's base in the campaign data (and members of it in the roster). Before this run's first test base, every test base
     * (an id from {@link #FIRST_ID}) still there is removed with its workplaces: none of this run's is registered yet, and
     * a leftover was found by a test that looks a faction's settlement up (an operator's raid from the faction's first
     * standing settlement, found in the review of the focused reconnaissance round, sent nobody from another run's base).
     */
    private static void purgeLeftovers(CampaignData data) {
        List<Integer> stale = data.bases.keySet().stream().filter(id -> id >= FIRST_ID).toList();
        for (int id : stale) {
            BaseState b = data.bases.remove(id);
            if (b != null) {
                b.workplaces.forEach(data.workplaces::remove);
            }
        }
        // and the roster entries an earlier run left for its test bases (a member whose test did not clean it up): ids restart at
        // FIRST_ID every run, so they would be counted as this run's members of the base that gets the same id (the director's
        // census of a test base, task T8)
        int members = 0;
        for (com.factionclash.campaign.FactionState f : data.factions.values()) {
            int before = f.roster.size();
            f.roster.values().removeIf(r -> r.baseId >= FIRST_ID);
            members += before - f.roster.size();
        }
        if (!stale.isEmpty() || members > 0) {
            com.factionclash.FactionClash.LOGGER.info("GameTest bases left by an earlier run removed: {}, and {} roster entries", stale, members);
            data.setDirty();
        }
    }

    /** A registered test base and what was added for it. */
    public static final class Handle {
        public final GameTestHelper helper;
        public final CampaignData data;
        public final BaseState base;
        private final List<FactionNpc> npcs = new ArrayList<>();
        private final List<net.minecraft.world.entity.Entity> extras = new ArrayList<>();
        private final List<UUID> absent = new ArrayList<>();
        private final List<Runnable> undo = new ArrayList<>();
        private boolean cleaned;
        /** The faction's survival as it was at the registration (a faction never eliminated when it had no state). */
        private final boolean factionAlive;
        private final long factionEliminatedAt;
        /**
         * The faction's strikes seen and open recon orders at the registration (recon.md 6 and 2.1): a test's enemies
         * killed or noticed at its base write strikes into the faction's shared state, which later tests' councils read.
         */
        private final java.util.Map<FactionType, Long> factionStruckBy;
        private final List<com.factionclash.campaign.ReconOrder> factionReconOrders;
        /** ...and when its council last ordered an urgent recon of each enemy (task R3). */
        private final java.util.Map<FactionType, Long> factionUrgentAt;
        /** ...and its sightings of enemy fighters and its last raid's recon heroes (tasks R11 and R9): a test's enemies seen at its base. */
        private final com.factionclash.logic.campaign.Sightings factionSightings;
        private final List<String> factionRaidReconHeroes;

        private Handle(GameTestHelper helper, CampaignData data, BaseState base) {
            this.helper = helper;
            this.data = data;
            this.base = base;
            com.factionclash.campaign.FactionState f = data.factions.get(base.faction);
            this.factionAlive = f == null || f.alive;
            this.factionEliminatedAt = f == null ? 0 : f.eliminatedAt;
            this.factionStruckBy = f == null ? java.util.Map.of() : new java.util.HashMap<>(f.struckBy);
            this.factionReconOrders = f == null ? List.of() : new ArrayList<>(f.reconOrders);
            this.factionUrgentAt = f == null ? java.util.Map.of() : new java.util.HashMap<>(f.reconUrgentAt);
            this.factionSightings = f == null ? new com.factionclash.logic.campaign.Sightings() : f.sightings.copy();
            this.factionRaidReconHeroes = f == null ? List.of() : new ArrayList<>(f.raidReconHeroes);
        }

        /** Spawns an NPC of the base's faction at relative (x, 2, z) and registers it as a member of the base. */
        public FactionNpc npc(int x, int z, NpcRole role) {
            FactionNpc n = helper.spawn(ModEntities.FACTION_NPC.get(), new BlockPos(x, 2, z));
            n.faction(base.faction);
            n.role(role);
            register(n);
            return n;
        }

        /** Makes an NPC a member of the base, with a roster entry that cleanup removes again. */
        public FactionNpc register(FactionNpc n) {
            n.setBaseId(base.id);
            Recruitment.register(data, n, base);
            npcs.add(n);
            return n;
        }

        /** An entity the test spawned (a monster, an enemy) that cleanup discards too, so it never outlives the test. */
        public <E extends net.minecraft.world.entity.Entity> E track(E e) {
            extras.add(e);
            return e;
        }

        /**
         * A living member of the base in {@code role} with no entity in the test (away, in an unloaded chunk): only its
         * roster entry, which cleanup removes again. Its last known place lies far off, so it is never reported missing.
         */
        public UUID absentWorker(NpcRole role) {
            com.factionclash.campaign.NpcRecord r = new com.factionclash.campaign.NpcRecord();
            r.uuid = UUID.randomUUID();
            r.name = "Absent " + role.displayName;
            r.role = role;
            r.baseId = base.id;
            r.lastPos = new BlockPos(1_000_000, 64, 1_000_000);
            r.lastSeen = helper.getLevel().getGameTime();
            data.faction(base.faction).roster.put(r.uuid, r);
            absent.add(r.uuid);
            return r.uuid;
        }

        /** Something cleanup does too (for example clearing blocks the test built above the platform's template). */
        public void onCleanup(Runnable r) {
            undo.add(r);
        }

        /** Adds a workplace to the base with a fresh id (removed again by cleanup). */
        public WorkplaceState addWorkplace(WorkplaceState w) {
            if (w.origin == null) {
                w.origin = base.center;
            }
            return data.addWorkplace(base, w);
        }

        /** A plain workplace of this type at {@code origin} (absolute), facing east, added to the base. */
        public WorkplaceState addWorkplace(WorkplaceState.Type type, BlockPos origin) {
            WorkplaceState w = new WorkplaceState();
            w.type = type;
            w.origin = origin;
            w.extent = origin;
            return addWorkplace(w);
        }

        /** Wraps a check so that a failing assertion also cleans up before the test fails. */
        public Runnable guard(Runnable check) {
            return () -> {
                try {
                    check.run();
                } catch (RuntimeException | Error e) {
                    cleanup();
                    throw e;
                }
            };
        }

        /** Runs a guarded check every tick until the test ends. */
        public void onEachTick(Runnable check) {
            helper.onEachTick(guard(check));
        }

        /** Asserts like {@link GameTestHelper#assertTrue}, cleaning up first when it fails. */
        public void assertTrue(boolean condition, String message) {
            if (!condition) {
                fail(message);
            }
        }

        public void succeed() {
            cleanup();
            helper.succeed();
        }

        public void fail(String message) {
            cleanup();
            helper.fail(message);
        }

        /**
         * Removes the base from the campaign, every workplace it owns, and the roster entries and entities of the NPCs
         * registered through this handle. Safe to call more than once.
         */
        public void cleanup() {
            if (cleaned) {
                return;
            }
            cleaned = true;
            for (int id : List.copyOf(base.workplaces)) {
                data.workplaces.remove(id);
            }
            base.workplaces.clear();
            data.bases.remove(base.id);
            var roster = data.faction(base.faction).roster;
            var news = data.faction(base.faction).news;
            for (FactionNpc n : npcs) {
                UUID u = n.getUUID();
                roster.remove(u);
                news.remove(u); // what it carried home dies with the test (a raid's end, a death it saw)
                n.discard();
            }
            npcs.clear();
            absent.forEach(roster::remove);
            absent.clear();
            extras.forEach(net.minecraft.world.entity.Entity::discard);
            extras.clear();
            undo.forEach(Runnable::run);
            undo.clear();
            // a test whose base was its faction's last to fall eliminated that faction: it stands again for the next test,
            // whose members would otherwise die on their first tick (CampaignManager.diesWithFaction)
            com.factionclash.campaign.FactionState f = data.factions.get(base.faction);
            if (f != null) {
                f.alive = factionAlive;
                f.eliminatedAt = factionEliminatedAt;
                f.struckBy.clear();
                f.struckBy.putAll(factionStruckBy);
                f.reconOrders.clear();
                f.reconOrders.addAll(factionReconOrders);
                f.reconUrgentAt.clear();
                f.reconUrgentAt.putAll(factionUrgentAt);
                f.sightings.clear();
                f.sightings.fileAll(factionSightings);
                f.raidReconHeroes.clear();
                f.raidReconHeroes.addAll(factionRaidReconHeroes);
            }
            data.setDirty();
        }
    }
}
