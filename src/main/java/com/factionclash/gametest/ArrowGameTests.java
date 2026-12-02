package com.factionclash.gametest;

import com.factionclash.FactionClash;
import com.factionclash.campaign.BaseBuilder;
import com.factionclash.campaign.BaseState;
import com.factionclash.campaign.FactionState;
import com.factionclash.campaign.Logistics;
import com.factionclash.command.FCCommands;
import com.factionclash.config.FCConfig;
import com.factionclash.faction.FactionType;
import com.factionclash.logic.campaign.Whereabouts;
import com.factionclash.npc.FactionNpc;
import com.factionclash.npc.NpcRole;
import com.factionclash.storage.FactionStorage;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Arrows that are used up ({@code docs/design/arrows.md}, the owner's request of 2026-11-25), task by task: T2, the
 * starting stock (each starting storehouse holds {@code campaign.starterArrows}; an older save's settlements get them
 * once on the director's pass; what does not fit is owed and delivered as room is made) and the base's arrows, the
 * storehouse's plus those its members at home carry, sampled by the logistics ledger with its shortage line; T3, carry
 * and restock (an NPC's arrows are in its backpack; no arrow, no shot; the quiver kept at an unload, topped up at the
 * storehouse, fetched at once below 16; a raider's quiver with the reserve left at home; an older save's arrow moved
 * from the old slot). Each base test runs on its own registered test base (four single chests: one food, three
 * general, 108 slots in all).
 */
@GameTestHolder(FactionClash.MODID)
@PrefixGameTestTemplate(false)
public final class ArrowGameTests {
    private ArrowGameTests() {
    }

    static final FactionType SIDE = FactionType.GROVE_COVENANT;

    /** Every slot of the base's chests emptied. */
    private static void clearChests(ServerLevel level, BaseState b) {
        for (Container c : FactionStorage.all(level, b)) {
            c.clearContent();
            c.setChanged();
        }
    }

    /** Every slot of the base's chests filled with full stacks of cobblestone, except {@code free} slots (the last ones). */
    private static void fillChests(ServerLevel level, BaseState b, int free) {
        clearChests(level, b);
        int total = 0;
        for (Container c : FactionStorage.all(level, b)) {
            total += c.getContainerSize();
        }
        int filled = 0;
        for (Container c : FactionStorage.all(level, b)) {
            for (int i = 0; i < c.getContainerSize() && filled < total - free; i++, filled++) {
                c.setItem(i, new ItemStack(Items.COBBLESTONE, 64));
            }
            c.setChanged();
        }
    }

    /** Arrow stacks in the base's chests above one stack's size (a slot cut down to 64 loses the rest). */
    private static int oversizeArrowStacks(ServerLevel level, BaseState b) {
        int n = 0;
        for (Container c : FactionStorage.all(level, b)) {
            for (int i = 0; i < c.getContainerSize(); i++) {
                ItemStack s = c.getItem(i);
                if (Logistics.isArrow(s) && s.getCount() > s.getMaxStackSize()) {
                    n++;
                }
            }
        }
        return n;
    }

    /** The base saved and loaded again, put back in the campaign under its id (the handle's cleanup removes it by id). */
    private static BaseState reload(GameTestBases.Handle t, BaseState b) {
        var registries = t.helper.getLevel().registryAccess();
        BaseState loaded = BaseState.load(b.save(registries), registries);
        t.data.bases.put(loaded.id, loaded);
        return loaded;
    }

    /**
     * {@code aStartingBaseHasItsArrows} (arrows.md 9.2, task T2): a new campaign's starter supplies put exactly
     * {@code campaign.starterArrows} arrows in the storehouse (the old 4 gone), in stacks of at most 64, and mark the
     * grant; the director's pass after it adds none. A settlement of an older save (its starter supplies granted, the
     * arrow keys absent from its saved tag) is granted them once on the director's pass: into a storehouse with 3 free
     * slots go 3 stacks and the rest is owed, the debt survives a save, a pass with no room delivers nothing and loses
     * nothing, and once room is made the next pass delivers the rest, after which no pass adds more. A new campaign's
     * grant into a full storehouse owes every arrow instead of losing them, and they come at the next pass with room. A
     * lair and a ruin flagged as an older save get nothing.
     */
    @GameTest(template = "platform", timeoutTicks = 60, batch = "arrows_stock")
    public static void aStartingBaseHasItsArrows(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        GameTestBases.Handle t = GameTestBases.register(h, SIDE, 4, 8, 60);
        try {
            int starter = FCConfig.STARTER_ARROWS.get();
            BaseState b = t.base;
            clearChests(level, b);
            t.assertTrue(Logistics.storedArrows(level, b) == 0, "the test storehouse did not start empty");

            // a new campaign's starter supplies
            BaseBuilder.grantStarterSupplies(level, t.data, b);
            t.assertTrue(Logistics.storedArrows(level, b) == starter,
                    "a new campaign's storehouse holds " + Logistics.storedArrows(level, b) + " arrows, not " + starter);
            t.assertTrue(oversizeArrowStacks(level, b) == 0, "an arrow stack above 64 lies in a chest slot");
            BaseBuilder.starterArrows(level, t.data, b);
            t.assertTrue(Logistics.storedArrows(level, b) == starter,
                    "the director's pass after a new campaign's grant added arrows: " + Logistics.storedArrows(level, b));
            t.assertTrue(b.arrowsGranted && b.arrowsOwed == 0, "the grant is not marked: granted " + b.arrowsGranted + ", owed " + b.arrowsOwed);

            // an older save: starter supplies granted before the arrows were, the arrow keys absent from its tag
            clearChests(level, b);
            var registries = level.registryAccess();
            CompoundTag tag = b.save(registries);
            tag.remove("arrowsGranted");
            tag.remove("arrowsOwed");
            BaseState old = BaseState.load(tag, registries);
            t.assertTrue(old.starterGranted && !old.arrowsGranted && old.arrowsOwed == 0,
                    "an older save's settlement loads as granted " + old.arrowsGranted + ", owed " + old.arrowsOwed);
            t.data.bases.put(old.id, old);
            fillChests(level, old, 3);
            int fits = Math.min(starter, 3 * 64);
            BaseBuilder.starterArrows(level, t.data, old);
            t.assertTrue(old.arrowsGranted, "the director's pass did not grant an older save's settlement its arrows");
            t.assertTrue(Logistics.storedArrows(level, old) == fits && old.arrowsOwed == starter - fits,
                    "into 3 free slots: " + Logistics.storedArrows(level, old) + " in and " + old.arrowsOwed + " owed, not "
                            + fits + " and " + (starter - fits));

            // the debt survives a save, and a pass with no room delivers nothing and loses nothing
            BaseState saved = reload(t, old);
            t.assertTrue(saved.arrowsGranted && saved.arrowsOwed == starter - fits,
                    "after a save: granted " + saved.arrowsGranted + ", owed " + saved.arrowsOwed);
            BaseBuilder.starterArrows(level, t.data, saved);
            t.assertTrue(Logistics.storedArrows(level, saved) == fits && saved.arrowsOwed == starter - fits,
                    "a pass with no room: " + Logistics.storedArrows(level, saved) + " in, " + saved.arrowsOwed + " owed");

            // room made: the next pass delivers the rest, and no pass after it adds more
            for (Container c : FactionStorage.all(level, saved)) {
                for (int i = 0; i < c.getContainerSize(); i++) {
                    if (c.getItem(i).is(Items.COBBLESTONE)) {
                        c.setItem(i, ItemStack.EMPTY);
                    }
                }
                c.setChanged();
            }
            BaseBuilder.starterArrows(level, t.data, saved);
            t.assertTrue(Logistics.storedArrows(level, saved) == starter && saved.arrowsOwed == 0,
                    "once room is made: " + Logistics.storedArrows(level, saved) + " in, " + saved.arrowsOwed + " owed");
            BaseBuilder.starterArrows(level, t.data, saved);
            t.assertTrue(Logistics.storedArrows(level, saved) == starter, "a later pass granted the arrows again: "
                    + Logistics.storedArrows(level, saved));
            t.assertTrue(oversizeArrowStacks(level, saved) == 0, "an owed arrow stack above 64 lies in a chest slot");

            // a new campaign's grant into a full storehouse: every arrow owed, none lost, delivered once there is room
            saved.starterGranted = false;
            saved.arrowsGranted = false;
            saved.arrowsOwed = 0;
            fillChests(level, saved, 0);
            BaseBuilder.grantStarterSupplies(level, t.data, saved);
            t.assertTrue(saved.arrowsGranted && saved.arrowsOwed == starter && Logistics.storedArrows(level, saved) == 0,
                    "a full storehouse's grant: granted " + saved.arrowsGranted + ", owed " + saved.arrowsOwed + ", in "
                            + Logistics.storedArrows(level, saved));
            clearChests(level, saved);
            BaseBuilder.starterArrows(level, t.data, saved);
            t.assertTrue(Logistics.storedArrows(level, saved) == starter && saved.arrowsOwed == 0,
                    "the owed arrows of a new campaign's grant: " + Logistics.storedArrows(level, saved) + " in, "
                            + saved.arrowsOwed + " owed");

            // a lair and a ruin flagged as an older save get nothing
            clearChests(level, saved);
            saved.arrowsGranted = false;
            saved.kind = BaseState.Kind.LAIR;
            BaseBuilder.starterArrows(level, t.data, saved);
            t.assertTrue(!saved.arrowsGranted && Logistics.storedArrows(level, saved) == 0, "a lair was granted starting arrows");
            saved.kind = BaseState.Kind.SETTLEMENT;
            saved.destroyed = true;
            BaseBuilder.starterArrows(level, t.data, saved);
            t.assertTrue(!saved.arrowsGranted && Logistics.storedArrows(level, saved) == 0, "a ruin was granted starting arrows");
            t.succeed();
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    /**
     * {@code theBasesArrowsAreTheStoreAndQuiversAtHome} (arrows.md 3.4, 6.10, task T2): the ledger's arrows are the
     * storehouse's (every arrow a soldier shoots: plain, spectral, tipped with a harmful effect; since task T3 not a
     * tipped arrow with a beneficial effect) plus the backpacks of the base's members at home; a member
     * the roll call has away is not counted, nor the single arrow in a soldier's own arrow slot (a hero's kit arrow lives
     * there: no stock). The shortage line comes on below 128 and goes off only from 192. The dump shows the base's arrows
     * and the faction's arrow counters (zeros until the tasks that count them), and the counters survive a save, absent
     * in an older one as zeros.
     */
    @GameTest(template = "platform", timeoutTicks = 60, batch = "arrows_ledger")
    public static void theBasesArrowsAreTheStoreAndQuiversAtHome(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        GameTestBases.Handle t = GameTestBases.register(h, SIDE, 4, 8, 60);
        try {
            BaseState b = t.base;
            clearChests(level, b);
            ItemStack spectral = new ItemStack(Items.SPECTRAL_ARROW, 10);
            ItemStack tipped = new ItemStack(Items.TIPPED_ARROW, 10);
            tipped.set(DataComponents.POTION_CONTENTS, new PotionContents(Potions.SLOWNESS));
            FactionStorage.insert(level, b, new ItemStack(Items.ARROW, 50));
            FactionStorage.insert(level, b, spectral);
            FactionStorage.insert(level, b, tipped);
            // (since task T3 a tipped arrow that would help its target is no stock: archers never shoot it)
            FactionStorage.insert(level, b, PotionContents.createItemStack(Items.TIPPED_ARROW, Potions.HEALING).copyWithCount(6));
            t.assertTrue(Logistics.storedArrows(level, b) == 70, "the storehouse counts " + Logistics.storedArrows(level, b)
                    + " arrows, not 70 (a Healing arrow counted?)");

            FactionNpc home = t.npc(12, 12, NpcRole.ARCHER);
            home.inventory().addItem(new ItemStack(Items.ARROW, 20));
            home.setAmmo(com.factionclash.hero.HeroKit.mark(new ItemStack(Items.ARROW), "fx_arrows_ledger")); // (only a kit arrow sits there)
            FactionNpc away = t.npc(14, 12, NpcRole.ARCHER);
            away.inventory().addItem(new ItemStack(Items.ARROW, 30));
            t.data.faction(SIDE).roster.get(away.getUUID()).where = Whereabouts.State.AWAY;
            int carried = Logistics.carriedArrowsAtHome(level, t.data, b);
            t.assertTrue(carried == 20, "the members at home carry " + carried + " arrows by the count, not 20 (the one at home's"
                    + " backpack, not its arrow slot, nor the one away)");
            t.assertTrue(Logistics.measure(level, t.data, b, Logistics.Resource.ARROWS) == 90,
                    "the base's arrows: " + Logistics.measure(level, t.data, b, Logistics.Resource.ARROWS) + ", not 70 + 20");

            // the shortage line: on below 128, off only from 192
            long now = level.getGameTime();
            Logistics.tick(level, t.data, b, now);
            t.assertTrue(b.shortages.contains("ARROWS"), "90 arrows are not short: " + b.shortages);
            FactionStorage.insert(level, b, new ItemStack(Items.ARROW, 64));
            FactionStorage.insert(level, b, new ItemStack(Items.ARROW, 37));
            Logistics.tick(level, t.data, b, now + Logistics.SAMPLE_TICKS);
            t.assertTrue(Logistics.ledger(b, Logistics.Resource.ARROWS).latest() == 191 && b.shortages.contains("ARROWS"),
                    "at 191 the shortage must hold: latest " + Logistics.ledger(b, Logistics.Resource.ARROWS).latest() + ", " + b.shortages);
            FactionStorage.insert(level, b, new ItemStack(Items.ARROW, 1));
            Logistics.tick(level, t.data, b, now + 2 * Logistics.SAMPLE_TICKS);
            t.assertTrue(!b.shortages.contains("ARROWS"), "at 192 the shortage must be over: " + b.shortages);

            // the dump: the base's arrows and the faction's counters
            b.arrowsGranted = true;
            b.arrowsOwed = 7;
            JsonObject snap = FCCommands.snapshot(level);
            JsonObject arrows = null;
            for (JsonElement e : snap.getAsJsonArray("bases")) {
                if (e.getAsJsonObject().get("id").getAsInt() == b.id) {
                    arrows = e.getAsJsonObject().getAsJsonObject("arrows");
                }
            }
            t.assertTrue(arrows != null && arrows.get("store").getAsInt() == 172 && arrows.get("carried").getAsInt() == 20
                            && arrows.get("granted").getAsBoolean() && arrows.get("owed").getAsInt() == 7,
                    "the dump's arrows of the base: " + arrows);
            JsonObject stats = null;
            for (JsonElement e : snap.getAsJsonArray("factions")) {
                if (e.getAsJsonObject().get("faction").getAsString().equals(SIDE.id)) {
                    stats = e.getAsJsonObject().getAsJsonObject("arrowStats");
                }
            }
            t.assertTrue(stats != null && stats.keySet().equals(java.util.Set.of("fired", "pickedUp", "crafted", "bought", "ranDry")),
                    "the dump's arrow counters: " + stats);

            // the counters survive a save; absent in an older one, zeros
            CompoundTag ft = t.data.faction(SIDE).save();
            ft.putIntArray("arrowStats", new int[]{1, 2, 3, 4, 5});
            FactionState loaded = FactionState.load(ft);
            t.assertTrue(java.util.Arrays.equals(loaded.arrowStats, new int[]{1, 2, 3, 4, 5})
                            && java.util.Arrays.equals(loaded.save().getIntArray("arrowStats"), new int[]{1, 2, 3, 4, 5}),
                    "the arrow counters after a save: " + java.util.Arrays.toString(loaded.arrowStats));
            ft.remove("arrowStats");
            t.assertTrue(java.util.Arrays.equals(FactionState.load(ft).arrowStats, new int[5]), "an older save's counters are not zeros");
            t.succeed();
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    // ---------------------------------------------------------------- task T3: carry and restock

    /** A soldier's guard job state (private), by name. */
    private static String guardState(FactionNpc n) {
        return String.valueOf(guardField(n, "state"));
    }

    private static Object guardField(FactionNpc n, String name) {
        try {
            var f = com.factionclash.work.GuardJob.class.getDeclaredField(name);
            f.setAccessible(true);
            return f.get(n.job());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Sets a soldier's guard job state (private) by name, as a campaign would bring it there. */
    private static void guardState(FactionNpc n, String state) {
        try {
            var f = com.factionclash.work.GuardJob.class.getDeclaredField("state");
            f.setAccessible(true);
            @SuppressWarnings({"unchecked", "rawtypes"})
            Object value = Enum.valueOf((Class) f.getType(), state);
            f.set(n.job(), value);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** The arrows of {@code item} in a container's slots. */
    private static int countIn(net.minecraft.world.Container c, java.util.function.Predicate<ItemStack> f) {
        return com.factionclash.work.Inv.count(c, f);
    }

    private static int stored(ServerLevel level, BaseState b, java.util.function.Predicate<ItemStack> f) {
        return FactionStorage.count(level, b, f);
    }

    private static ItemStack tipped(net.minecraft.core.Holder<net.minecraft.world.item.alchemy.Potion> potion, int n) {
        return PotionContents.createItemStack(Items.TIPPED_ARROW, potion).copyWithCount(n);
    }

    private static boolean isPotion(ItemStack s, net.minecraft.core.Holder<net.minecraft.world.item.alchemy.Potion> potion) {
        PotionContents pc = s.get(DataComponents.POTION_CONTENTS);
        return s.is(Items.TIPPED_ARROW) && pc != null && pc.is(potion);
    }

    /** An archer with a bow and no AI goals of its own besides combat (no base, so no job runs). */
    private static FactionNpc archer(GameTestHelper h, int x, int z) {
        FactionNpc a = h.spawn(com.factionclash.registry.ModEntities.FACTION_NPC.get(), new net.minecraft.core.BlockPos(x, 2, z));
        a.faction(SIDE);
        a.role(NpcRole.ARCHER);
        a.equip(new ItemStack(Items.BOW));
        return a;
    }

    /**
     * {@code anArcherWithNoArrowsDoesNotShoot} (arrows.md 9.2, task T3): the read side is the backpack. An archer with
     * no arrow in its backpack, one with only Healing arrows (never shot) and one with only Harming arrows facing a husk
     * (Harming heals the undead) fire no arrow in 200 ticks and fight in melee instead; one with plain arrows beside them
     * shoots (the test can see shots). Arrows are counted by their shooter, each husk has a wall behind it, and a mixed
     * backpack draws its plain arrow at a husk and its Harming arrow at a living enemy, the stack keeping its count while
     * shots are free (T3).
     */
    @GameTest(template = "platform", timeoutTicks = 260, batch = "arrows_noarrows")
    public static void anArcherWithNoArrowsDoesNotShoot(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        FactionNpc empty = archer(h, 3, 3), healing = archer(h, 9, 3), harming = archer(h, 15, 3), plain = archer(h, 21, 3);
        GameTestBases.quiver(healing, tipped(Potions.HEALING, 8));
        GameTestBases.quiver(harming, tipped(Potions.HARMING, 8));
        GameTestBases.quiver(plain, 8);
        FactionNpc[] archers = {empty, healing, harming, plain};
        net.minecraft.world.entity.monster.Husk[] husks = new net.minecraft.world.entity.monster.Husk[4];
        for (int i = 0; i < 4; i++) {
            for (int y = 2; y <= 4; y++) {
                for (int x = 3 + 6 * i - 2; x <= 3 + 6 * i + 2; x++) {
                    h.setBlock(new net.minecraft.core.BlockPos(x, y, 15), net.minecraft.world.level.block.Blocks.STONE); // backstop
                }
            }
            husks[i] = h.spawn(net.minecraft.world.entity.EntityType.HUSK, new net.minecraft.core.BlockPos(3 + 6 * i, 2, 13));
            husks[i].setNoAi(true);
            husks[i].setPersistenceRequired();
            archers[i].setTarget(husks[i]);
        }
        // the read side, statically: no usable arrow, and the draw order of a mixed backpack
        h.assertTrue(!com.factionclash.npc.Quiver.has(empty, husks[0]) && !com.factionclash.npc.Quiver.has(healing, husks[1])
                && !com.factionclash.npc.Quiver.has(healing, null) && !com.factionclash.npc.Quiver.has(harming, husks[2]),
                "an archer with no arrow it would shoot at its target has one");
        h.assertTrue(com.factionclash.npc.Quiver.has(harming, plain) && com.factionclash.npc.Quiver.has(plain, husks[3]),
                "a Harming arrow at a living enemy, or a plain one at a husk, is not usable");
        FactionNpc mixed = archer(h, 12, 8);
        mixed.setNoAi(true);
        GameTestBases.quiver(mixed, tipped(Potions.HARMING, 3));
        GameTestBases.quiver(mixed, 3);
        ItemStack atHusk = com.factionclash.npc.Quiver.draw(mixed, mixed.getMainHandItem(), husks[0]);
        ItemStack atLiving = com.factionclash.npc.Quiver.draw(mixed, mixed.getMainHandItem(), plain);
        h.assertTrue(atHusk.is(Items.ARROW) && isPotion(atLiving, Potions.HARMING),
                "the draw order: at a husk " + atHusk + ", at a living enemy " + atLiving);
        h.assertTrue(com.factionclash.npc.Quiver.count(mixed) == 6, "a draw took an arrow while shots are free: " + com.factionclash.npc.Quiver.count(mixed));
        mixed.discard();

        java.util.Map<java.util.UUID, java.util.Set<java.util.UUID>> shots = new java.util.HashMap<>();
        for (FactionNpc a : archers) {
            shots.put(a.getUUID(), new java.util.HashSet<>());
        }
        net.minecraft.world.phys.AABB box = new net.minecraft.world.phys.AABB(h.absolutePos(net.minecraft.core.BlockPos.ZERO)).inflate(48);
        h.onEachTick(() -> {
            for (net.minecraft.world.entity.projectile.AbstractArrow arrow : level.getEntitiesOfClass(
                    net.minecraft.world.entity.projectile.AbstractArrow.class, box)) {
                if (arrow.getOwner() != null && shots.containsKey(arrow.getOwner().getUUID())) {
                    shots.get(arrow.getOwner().getUUID()).add(arrow.getUUID());
                }
            }
        });
        h.runAtTickTime(240, () -> {
            try {
                h.assertTrue(shots.get(empty.getUUID()).isEmpty(), "the archer with an empty backpack shot " + shots.get(empty.getUUID()).size());
                h.assertTrue(shots.get(healing.getUUID()).isEmpty(), "the archer with only Healing arrows shot " + shots.get(healing.getUUID()).size());
                h.assertTrue(shots.get(harming.getUUID()).isEmpty(), "the archer with only Harming arrows shot at a husk: "
                        + shots.get(harming.getUUID()).size());
                h.assertTrue(!shots.get(plain.getUUID()).isEmpty(), "the archer with plain arrows never shot (the test sees no shot)");
                for (FactionNpc a : new FactionNpc[]{empty, healing, harming}) {
                    boolean struck = false;
                    for (net.minecraft.world.entity.monster.Husk z : husks) {
                        struck |= z.getLastHurtByMob() == a;
                    }
                    h.assertTrue(struck, a.npcName() + " did not fight in melee (no husk struck by it)");
                }
                h.assertTrue(countIn(healing.inventory(), x -> isPotion(x, Potions.HEALING)) == 8
                        && countIn(plain.inventory(), x -> x.is(Items.ARROW)) == 8, "a backpack's arrows changed while shots are free");
                h.succeed();
            } finally {
                for (FactionNpc a : archers) {
                    a.discard();
                }
                for (net.minecraft.world.entity.monster.Husk z : husks) {
                    z.discard();
                }
            }
        });
    }

    /**
     * {@code anArcherRestocksFromTheStorehouse} (arrows.md 3.1, 3.2, 9.2, task T3). The storehouse holds 100 arrows (40
     * spectral, 60 plain) and the archer 2 plain and 5 Healing: at its first visit it leaves the Healing arrows and takes
     * the spectral ones first, leaving with 48 and 54 in store. Handed 30 more, its next visit keeps 48 across both kinds
     * (40 spectral and 8 plain) and puts 30 back. Down to 10 it goes to the storehouse at once and comes back with 48. With
     * the storehouse emptied and 10 left it goes once, finds none, and does not go again within 400 ticks.
     */
    @GameTest(template = "platform", timeoutTicks = 2000, batch = "arrows_restock")
    public static void anArcherRestocksFromTheStorehouse(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        GameTestBases.Handle t = GameTestBases.register(h, SIDE, 4, 8, 2000);
        try {
            BaseState b = t.base;
            clearChests(level, b);
            FactionStorage.insert(level, b, new ItemStack(Items.SPECTRAL_ARROW, 40));
            FactionStorage.insert(level, b, new ItemStack(Items.ARROW, 60));
            FactionNpc a = t.npc(12, 12, NpcRole.ARCHER);
            a.equip(new ItemStack(Items.BOW));
            GameTestBases.quiver(a, 2);
            GameTestBases.quiver(a, tipped(Potions.HEALING, 5));
            java.util.function.Predicate<ItemStack> healing = x -> isPotion(x, Potions.HEALING);
            int[] phase = {0};
            int[] since = {0};
            int[] trips = {0};
            String[] last = {""};
            t.onEachTick(() -> {
                int now = (int) h.getTick();
                String st = guardState(a);
                boolean enteredStorage = st.equals("STORAGE") && !last[0].equals("STORAGE");
                boolean backOnPatrol = st.equals("PATROL") && !last[0].equals("PATROL");
                last[0] = st;
                if (enteredStorage) {
                    trips[0]++;
                }
                switch (phase[0]) {
                    case 0 -> {
                        if (backOnPatrol && now > 2) {
                            int carried = com.factionclash.npc.Quiver.count(a);
                            t.assertTrue(carried == 48 && countIn(a.inventory(), x -> x.is(Items.SPECTRAL_ARROW)) == 40
                                    && countIn(a.inventory(), healing) == 0,
                                    "after the first visit it carries " + carried + " (spectral " + countIn(a.inventory(), x -> x.is(Items.SPECTRAL_ARROW))
                                            + ", Healing " + countIn(a.inventory(), healing) + "), not 48 with the 40 spectral first and no Healing");
                            t.assertTrue(Logistics.storedArrows(level, b) == 54 && stored(level, b, healing) == 5,
                                    "the storehouse holds " + Logistics.storedArrows(level, b) + " arrows and " + stored(level, b, healing)
                                            + " Healing, not 54 and 5");
                            t.assertTrue(((Integer) guardField(a, "arrowsSeen")) == 54, "it saw " + guardField(a, "arrowsSeen") + " left, not 54");
                            GameTestBases.quiver(a, 30); // more than its quiver: 40 spectral + 38 plain
                            guardState(a, "STORAGE");
                            last[0] = "STORAGE";
                            phase[0] = 1;
                        }
                    }
                    case 1 -> {
                        if (backOnPatrol) {
                            int carried = com.factionclash.npc.Quiver.count(a);
                            t.assertTrue(carried == 48 && countIn(a.inventory(), x -> x.is(Items.SPECTRAL_ARROW)) == 40,
                                    "with 78 at a visit it keeps " + carried + " (spectral " + countIn(a.inventory(), x -> x.is(Items.SPECTRAL_ARROW))
                                            + "), not 48 across both kinds, the spectral first");
                            t.assertTrue(Logistics.storedArrows(level, b) == 84, "the storehouse holds " + Logistics.storedArrows(level, b) + ", not 84");
                            phase[0] = 2;
                            since[0] = now;
                        }
                    }
                    case 2 -> {
                        if (now - since[0] == 40) {
                            // low: 10 plain arrows left
                            a.inventory().removeAllItems();
                            GameTestBases.quiver(a, 10);
                            trips[0] = 0;
                            since[0] = now;
                            phase[0] = 3;
                        }
                    }
                    case 3 -> {
                        if (backOnPatrol && trips[0] == 1) {
                            int carried = com.factionclash.npc.Quiver.count(a);
                            t.assertTrue(carried == 48 && Logistics.storedArrows(level, b) == 46,
                                    "the trip below 16: carries " + carried + ", storehouse " + Logistics.storedArrows(level, b) + ", not 48 and 46");
                            t.assertTrue(now - since[0] < 400, "the trip below 16 took " + (now - since[0]) + " ticks");
                            phase[0] = 4;
                            since[0] = now;
                        }
                    }
                    case 4 -> {
                        if (now - since[0] == 40) {
                            // the storehouse emptied behind its back, and it is low again
                            for (Container c : FactionStorage.all(level, b)) {
                                for (int i = 0; i < c.getContainerSize(); i++) {
                                    if (Logistics.isArrow(c.getItem(i))) {
                                        c.setItem(i, ItemStack.EMPTY);
                                    }
                                }
                                c.setChanged();
                            }
                            a.inventory().removeAllItems();
                            GameTestBases.quiver(a, 10);
                            trips[0] = 0;
                            since[0] = now;
                            phase[0] = 5;
                        }
                    }
                    case 5 -> {
                        if (backOnPatrol && trips[0] == 1) {
                            t.assertTrue(((Integer) guardField(a, "arrowsSeen")) == 0, "an empty storehouse was seen as "
                                    + guardField(a, "arrowsSeen"));
                            phase[0] = 6;
                            since[0] = now;
                        }
                    }
                    case 6 -> {
                        t.assertTrue(trips[0] == 1, "it walked to the storehouse it saw empty again: " + trips[0] + " trips");
                        if (now - since[0] >= 400) {
                            t.assertTrue(com.factionclash.npc.Quiver.count(a) == 10, "it carries " + com.factionclash.npc.Quiver.count(a));
                            t.succeed();
                        }
                    }
                    default -> {
                    }
                }
            });
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    /**
     * {@code aRaiderTakesAFullQuiverButLeavesTheReserve} (arrows.md 3.2, 9.2, task T3): two archers with no arrows are
     * drafted before their job's first run, the storehouse holding 100. Each stops at the storehouse before it marches:
     * between them they take 36 (a raid quiver is 64, and the reserve of 64 stays for the archers at home), and both then
     * march.
     */
    @GameTest(template = "platform", timeoutTicks = 600, batch = "arrows_raidstock")
    public static void aRaiderTakesAFullQuiverButLeavesTheReserve(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        GameTestBases.Handle t = GameTestBases.register(h, SIDE, 4, 8, 600);
        try {
            BaseState b = t.base;
            clearChests(level, b);
            FactionStorage.insert(level, b, new ItemStack(Items.ARROW, 64));
            FactionStorage.insert(level, b, new ItemStack(Items.ARROW, 36));
            BaseState target = new BaseState();
            target.faction = FactionType.STONEGUARD;
            target.name = "Arrows raid test target";
            target.center = h.absolutePos(new net.minecraft.core.BlockPos(12, 2, 400)); // far: they only set out
            target.points.put(BaseState.HEART, target.center);
            t.data.addBase(target);
            t.onCleanup(() -> t.data.bases.remove(target.id));
            FactionNpc r1 = t.npc(12, 12, NpcRole.ARCHER), r2 = t.npc(14, 12, NpcRole.ARCHER);
            for (FactionNpc r : new FactionNpc[]{r1, r2}) {
                r.equip(new ItemStack(Items.BOW));
            }
            HeroRaidGameTests.raid(t, target, r1, r2); // drafted before their jobs ever ran
            boolean[] stocked = {false, false};
            t.onEachTick(() -> {
                FactionNpc[] rs = {r1, r2};
                for (int i = 0; i < 2; i++) {
                    String st = guardState(rs[i]);
                    t.assertTrue(!st.equals("PATROL") && !st.equals("STORAGE") || h.getTick() < 2,
                            "a drafted archer went " + st + " instead of to its raid");
                    stocked[i] |= st.equals("RAID_TRAVEL") || st.equals("RAID_ASSAULT");
                }
                if (stocked[0] && stocked[1]) {
                    int c1 = com.factionclash.npc.Quiver.count(r1), c2 = com.factionclash.npc.Quiver.count(r2);
                    t.assertTrue(c1 + c2 == 36 && Math.max(c1, c2) == 36, "the raiders took " + c1 + " and " + c2 + ", not 36 between them");
                    t.assertTrue(Logistics.storedArrows(level, b) == 64, "the storehouse kept " + Logistics.storedArrows(level, b)
                            + ", not the reserve of 64");
                    t.succeed();
                }
            });
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    /**
     * {@code anOldSavesArrowMovesToTheBackpack} (arrows.md 6.11, 9.2, task T3): an NPC saved before T3 with its arrow in
     * the old one-arrow slot ({@code FcAmmo}) loads with that arrow in its backpack and the slot empty, also when the tag
     * is loaded twice (one arrow, not two), and saves it in the backpack. With a full backpack the arrow is not dropped
     * while it loads; it lies at the NPC's feet after its first tick (once, after a double load), and if saved before
     * that tick it is written back to the slot's key, not lost. A hero's kit arrow stays in the slot.
     */
    @GameTest(template = "platform", timeoutTicks = 60, batch = "arrows_oldsave")
    public static void anOldSavesArrowMovesToTheBackpack(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        var registries = level.registryAccess();
        FactionNpc source = archer(h, 6, 6);
        source.inventory().addItem(new ItemStack(Items.IRON_INGOT, 3));
        CompoundTag tag = source.saveWithoutId(new CompoundTag());
        source.discard();
        tag.put("FcAmmo", new ItemStack(Items.ARROW).save(registries)); // what an older build wrote
        FactionNpc copy = new FactionNpc(com.factionclash.registry.ModEntities.FACTION_NPC.get(), level);
        copy.load(tag);
        copy.load(tag);
        h.assertTrue(countIn(copy.inventory(), x -> x.is(Items.ARROW)) == 1 && copy.ammo().isEmpty()
                        && countIn(copy.inventory(), x -> x.is(Items.IRON_INGOT)) == 3,
                "after a double load: " + countIn(copy.inventory(), x -> x.is(Items.ARROW)) + " arrows in the backpack, slot " + copy.ammo());
        CompoundTag again = copy.saveWithoutId(new CompoundTag());
        h.assertTrue(!again.contains("FcAmmo"), "the moved arrow was saved in the old slot's key again");

        // a hero's kit arrow stays in the slot
        CompoundTag kit = tag.copy();
        kit.put("FcAmmo", com.factionclash.hero.HeroKit.mark(new ItemStack(Items.ARROW), "fx_arrows_oldsave").save(registries));
        FactionNpc kitted = new FactionNpc(com.factionclash.registry.ModEntities.FACTION_NPC.get(), level);
        kitted.load(kit);
        h.assertTrue(com.factionclash.hero.HeroKit.isKit(kitted.ammo()) && countIn(kitted.inventory(), x -> x.is(Items.ARROW)) == 0,
                "a kit arrow left the slot: slot " + kitted.ammo());

        // a full backpack: the arrow waits for the first tick, then lies at its feet, once
        FactionNpc full = archer(h, 12, 12);
        for (int i = 0; i < full.inventory().getContainerSize(); i++) {
            full.inventory().setItem(i, new ItemStack(Items.COBBLESTONE, 64));
        }
        CompoundTag fullTag = full.saveWithoutId(new CompoundTag());
        full.discard();
        ItemStack old = tipped(Potions.LONG_SLOWNESS, 1);
        fullTag.put("FcAmmo", old.save(registries));
        fullTag.putUUID("UUID", java.util.UUID.randomUUID());
        FactionNpc unticked = new FactionNpc(com.factionclash.registry.ModEntities.FACTION_NPC.get(), level);
        unticked.load(fullTag);
        h.assertTrue(unticked.saveWithoutId(new CompoundTag()).contains("FcAmmo"),
                "an arrow with no room, saved before the first tick, was not written back (lost)");
        FactionNpc loaded = new FactionNpc(com.factionclash.registry.ModEntities.FACTION_NPC.get(), level);
        loaded.load(fullTag);
        loaded.load(fullTag);
        net.minecraft.world.phys.Vec3 at = loaded.position();
        net.minecraft.world.phys.AABB near = new net.minecraft.world.phys.AABB(at, at).inflate(3);
        java.util.function.Supplier<Integer> lying = () -> {
            int n = 0;
            for (net.minecraft.world.entity.item.ItemEntity e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, near)) {
                if (isPotion(e.getItem(), Potions.LONG_SLOWNESS)) {
                    n += e.getItem().getCount();
                }
            }
            return n;
        };
        int before = lying.get();
        level.addFreshEntity(loaded);
        h.assertTrue(lying.get() == before, "the arrow was dropped while the NPC joined the world");
        h.runAfterDelay(3, () -> {
            try {
                h.assertTrue(lying.get() - before == 1, "after its first tick " + (lying.get() - before) + " arrows lie at its feet, not 1");
                h.assertTrue(loaded.ammo().isEmpty() && countIn(loaded.inventory(), x -> x.is(Items.COBBLESTONE)) == 18 * 64,
                        "its slot or backpack changed: slot " + loaded.ammo());
                h.succeed();
            } finally {
                loaded.discard();
                for (net.minecraft.world.entity.item.ItemEntity e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, near)) {
                    if (isPotion(e.getItem(), Potions.LONG_SLOWNESS)) {
                        e.discard();
                    }
                }
            }
        });
    }
}
