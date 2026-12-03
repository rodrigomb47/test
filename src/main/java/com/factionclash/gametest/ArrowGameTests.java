package com.factionclash.gametest;

import com.factionclash.FactionClash;
import com.factionclash.campaign.BaseBuilder;
import com.factionclash.campaign.BaseState;
import com.factionclash.campaign.FactionState;
import com.factionclash.campaign.Logistics;
import com.factionclash.command.FCCommands;
import com.factionclash.config.FCConfig;
import com.factionclash.faction.FactionType;
import com.factionclash.hero.HeroEntity;
import com.factionclash.hero.HeroKit;
import com.factionclash.hero.HeroManager;
import com.factionclash.hero.HeroRegistry;
import com.factionclash.logic.campaign.Whereabouts;
import com.factionclash.npc.FactionNpc;
import com.factionclash.npc.NpcRole;
import com.factionclash.npc.Quiver;
import com.factionclash.storage.FactionStorage;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.AABB;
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
 * general, 108 slots in all); T4, each shot uses its arrow up as a player's does (a bow's shot and a crossbow's bolt
 * take one; a crossbow already loaded fires its load first; Infinity spares plain arrows; never an arrow that would help
 * the target; a hero's kit arrow is never used up and its shots cannot be picked up); T5, pickup by touch (a player
 * picks up an NPC's shot, and every faction NPC picks up the arrows it touches by a survival player's rule); T6, the
 * sweep (after a fight a soldier fetches the arrows it can see round it, never one behind a wall, and only within the
 * window after its last shot or blow and with no enemy in sight); T7, out of arrows (a run to the storehouse mid-fight,
 * the sidearm drawn and put away, a spent raider leaving its raid); T8, the council's own party (a dry archer counts its
 * sidearm) and the ranged hire that needs a quiver in store; T9, the blacksmith's arrow and sidearm orders and the
 * flint it digs out of gravel beside the workshop stand; T10, the starting pen's chickens and the butcher's culls; T11,
 * the trader's arrow budget, the plain arrows it buys from a fletcher and the flint and feathers it keeps. Every
 * shooting test has a wall behind its targets and counts the arrows by their shooter.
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
     * shoots (the test can see shots), one arrow a shot since task T4. Arrows are counted by their shooter, each husk has
     * a wall behind it, and a mixed backpack draws its plain arrow at a husk and its Harming arrow at a living enemy,
     * each draw taking its own arrow (T4).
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
        h.assertTrue(countIn(mixed.inventory(), x -> x.is(Items.ARROW)) == 2 && countIn(mixed.inventory(), x -> isPotion(x, Potions.HARMING)) == 2,
                "each draw takes its own arrow (task T4): " + mixed.inventory().getItem(0) + ", " + mixed.inventory().getItem(1));
        mixed.discard();

        java.util.Map<java.util.UUID, java.util.Set<java.util.UUID>> shots = new java.util.HashMap<>();
        for (FactionNpc a : archers) {
            shots.put(a.getUUID(), new java.util.HashSet<>());
        }
        net.minecraft.world.phys.AABB box = new net.minecraft.world.phys.AABB(h.absolutePos(net.minecraft.core.BlockPos.ZERO)).inflate(48);
        Runnable track = () -> {
            for (net.minecraft.world.entity.projectile.AbstractArrow arrow : level.getEntitiesOfClass(
                    net.minecraft.world.entity.projectile.AbstractArrow.class, box)) {
                if (arrow.getOwner() != null && shots.containsKey(arrow.getOwner().getUUID())) {
                    shots.get(arrow.getOwner().getUUID()).add(arrow.getUUID());
                }
            }
        };
        h.onEachTick(track);
        h.runAtTickTime(240, () -> {
            try {
                track.run(); // a shot of this very tick is counted before the backpack is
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
                h.assertTrue(countIn(healing.inventory(), x -> isPotion(x, Potions.HEALING)) == 8, "a Healing arrow was taken");
                h.assertTrue(countIn(plain.inventory(), x -> x.is(Items.ARROW)) == 8 - shots.get(plain.getUUID()).size(),
                        "each shot uses one arrow (task T4): " + shots.get(plain.getUUID()).size() + " shots, "
                                + countIn(plain.inventory(), x -> x.is(Items.ARROW)) + " of 8 left");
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
     * march: each carries a stone sword, so the one left with no arrow is not a spent raider (task T7).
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
                // a sidearm each (task T7): the one the reserve leaves with no arrow is not spent, so it marches too
                com.factionclash.work.Crafting.addAll(r.inventory(), new ItemStack(Items.STONE_SWORD));
                r.inventory().setChanged();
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

    // ---------------------------------------------------------------- task T4: each shot uses an arrow

    /** A wall 4 high and 7 wide across x = {@code x}, z {@code z} - 3 to + 3: the backstop behind a target. */
    private static void backstop(GameTestHelper h, int x, int z) {
        for (int y = 2; y <= 5; y++) {
            for (int dz = -3; dz <= 3; dz++) {
                h.setBlock(new BlockPos(x, y, z + dz), net.minecraft.world.level.block.Blocks.STONE);
            }
        }
    }

    /** The arrows {@code shooter} fired that are still in the world near the test, by UUID. */
    private static java.util.Map<java.util.UUID, AbstractArrow> shotsOf(GameTestHelper h, net.minecraft.world.entity.Entity shooter) {
        java.util.Map<java.util.UUID, AbstractArrow> out = new java.util.LinkedHashMap<>();
        for (AbstractArrow a : h.getLevel().getEntitiesOfClass(AbstractArrow.class, new AABB(h.absolutePos(BlockPos.ZERO)).inflate(48),
                a -> a.getOwner() == shooter)) {
            out.put(a.getUUID(), a);
        }
        return out;
    }

    /**
     * One shot of {@code shooter} at {@code target}, as its ranged goal makes it ({@code performRangedAttack}): the one
     * arrow it put in the world, read on the tick it flies, or null when it shot none.
     */
    private static AbstractArrow shoot(GameTestHelper h, FactionNpc shooter, LivingEntity target) {
        java.util.Set<java.util.UUID> before = new java.util.HashSet<>(shotsOf(h, shooter).keySet());
        shooter.performRangedAttack(target, 1.0F);
        AbstractArrow fired = null;
        for (var e : shotsOf(h, shooter).entrySet()) {
            if (!before.contains(e.getKey())) {
                h.assertTrue(fired == null, "one shot put two arrows in the world");
                fired = e.getValue();
            }
        }
        return fired;
    }

    /** An enemy soldier standing still (a living target: no arrow heals it). */
    private static FactionNpc foe(GameTestHelper h, int x, int z) {
        FactionNpc f = h.spawn(com.factionclash.registry.ModEntities.FACTION_NPC.get(), new BlockPos(x, 2, z));
        f.faction(FactionType.STONEGUARD);
        f.role(NpcRole.SWORDSMAN);
        f.setNoAi(true);
        return f;
    }

    /** A husk standing still (undead: Harming heals it, Poison does nothing to it; it does not burn in daylight). */
    private static Husk husk(GameTestHelper h, int x, int z) {
        Husk z0 = h.spawn(EntityType.HUSK, new BlockPos(x, 2, z));
        z0.setNoAi(true);
        z0.setPersistenceRequired();
        return z0;
    }

    private static int stat(GameTestBases.Handle t, FactionState.ArrowStat st) {
        FactionState f = t.data.factions.get(t.base.faction);
        return f == null ? 0 : f.arrowStats[st.ordinal()];
    }

    /**
     * {@code aBowShotUsesOneArrow} (arrows.md 2.2, 2.3, 9.2, task T4; it replaces the spec's acceptance 9, an arrow never
     * used up, which the owner's request superseded). An archer with 5 Poison arrows: after its first shot 4 are left
     * and one arrow flies that anyone may pick up ({@code ALLOWED}, as a player's shot), its pickup item the Poison
     * arrow it drew; after three, 2; after five none, and a sixth shot fires nothing. Its faction counts 5 arrows fired
     * and one time out of arrows.
     */
    @GameTest(template = "platform", timeoutTicks = 40, batch = "arrows_bowshot")
    public static void aBowShotUsesOneArrow(GameTestHelper h) {
        GameTestBases.Handle t = GameTestBases.register(h, SIDE, 2, 3, 40);
        try {
            backstop(h, 15, 12);
            FactionNpc archer = t.npc(3, 12, NpcRole.ARCHER); // a member: its faction's counters exist
            archer.setNoAi(true);
            archer.equip(new ItemStack(Items.BOW));
            GameTestBases.quiver(archer, tipped(Potions.POISON, 5));
            FactionNpc target = t.track(foe(h, 12, 12));
            int fired = stat(t, FactionState.ArrowStat.FIRED), dry = stat(t, FactionState.ArrowStat.RAN_DRY);
            int[] leftAfter = {4, 3, 2, 1, 0};
            for (int i = 0; i < 5; i++) {
                AbstractArrow a = shoot(h, archer, target);
                int left = countIn(archer.inventory(), x -> isPotion(x, Potions.POISON));
                t.assertTrue(a != null, "shot " + (i + 1) + " fired no arrow");
                t.assertTrue(left == leftAfter[i], "after shot " + (i + 1) + " " + left + " arrows are left, not " + leftAfter[i]);
                t.assertTrue(a.pickup == AbstractArrow.Pickup.ALLOWED, "shot " + (i + 1) + " cannot be picked up as a player's can: " + a.pickup);
                ItemStack item = a.getPickupItemStackOrigin();
                t.assertTrue(isPotion(item, Potions.POISON) && item.getCount() == 1, "shot " + (i + 1) + " is not the Poison arrow drawn: " + item);
            }
            t.assertTrue(shoot(h, archer, target) == null, "an archer with no arrow left shot one");
            t.assertTrue(archer.ammo().isEmpty(), "the old arrow slot holds " + archer.ammo());
            int dFired = stat(t, FactionState.ArrowStat.FIRED) - fired, dDry = stat(t, FactionState.ArrowStat.RAN_DRY) - dry;
            t.assertTrue(dFired == 5 && dDry == 1, "the faction counted " + dFired + " arrows fired and " + dDry + " times out of arrows, not 5 and 1");
            t.succeed();
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    /**
     * {@code aCrossbowLoadsOneArrow} (arrows.md 2.2, 9.2, task T4). A crossbowman with 5 arrows: each bolt takes one (2
     * left after three), and each can be picked up. A crossbow stored charged (here with a spectral arrow) fires its load
     * first and takes nothing from the backpack, and is then empty; with a load it would not shoot at its target (a
     * Healing arrow) it has nothing to shoot and shoots nothing, its backpack arrow and the load both kept: a player's
     * crossbow is not charged again over its load (arrows.md 13, finding 2). And a crossbowman whose crossbow is loaded fires
     * at once, as a player's crossbow does when used, not after a 25-tick charge (an addition, named in arrows.md 11.1).
     */
    @GameTest(template = "platform", timeoutTicks = 60, batch = "arrows_crossbow")
    public static void aCrossbowLoadsOneArrow(GameTestHelper h) {
        GameTestBases.Handle t = GameTestBases.register(h, SIDE, 2, 3, 60);
        try {
            backstop(h, 15, 18);
            backstop(h, 15, 6);
            FactionNpc xbow = t.npc(3, 18, NpcRole.CROSSBOWMAN);
            xbow.setNoAi(true);
            xbow.equip(new ItemStack(Items.CROSSBOW));
            GameTestBases.quiver(xbow, 5);
            FactionNpc target = t.track(foe(h, 12, 18));
            for (int i = 0; i < 3; i++) {
                AbstractArrow a = shoot(h, xbow, target);
                t.assertTrue(a != null && a.shotFromCrossbow() && a.pickup == AbstractArrow.Pickup.ALLOWED,
                        "bolt " + (i + 1) + " missing, not a crossbow's or not pickable: " + (a == null ? null : a.pickup));
            }
            t.assertTrue(Quiver.count(xbow) == 2, "after three bolts " + Quiver.count(xbow) + " of 5 arrows are left, not 2");
            ItemStack crossbow = xbow.getMainHandItem();
            crossbow.set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.of(new ItemStack(Items.SPECTRAL_ARROW)));
            AbstractArrow load = shoot(h, xbow, target);
            t.assertTrue(load instanceof net.minecraft.world.entity.projectile.SpectralArrow && load.pickup == AbstractArrow.Pickup.ALLOWED,
                    "the stored charge did not fire first: " + (load == null ? null : load.getPickupItemStackOrigin()));
            t.assertTrue(Quiver.count(xbow) == 2 && !net.minecraft.world.item.CrossbowItem.isCharged(xbow.getMainHandItem()),
                    "firing the load took " + (2 - Quiver.count(xbow)) + " from the backpack or left the crossbow charged");
            xbow.getMainHandItem().set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.of(tipped(Potions.HEALING, 1)));
            t.assertTrue(!Quiver.has(xbow, target) && Quiver.count(xbow) == 2,
                    "a crossbow loaded with a Healing arrow has something to shoot (it cannot be charged over that load)");
            AbstractArrow over = shoot(h, xbow, target);
            t.assertTrue(over == null && Quiver.count(xbow) == 2 && isPotion(loadOf(xbow.getMainHandItem()), Potions.HEALING),
                    "with a Healing load a bolt was shot over it (" + (over == null ? null : over.getPickupItemStackOrigin())
                            + "), or the load was fired or lost: " + Quiver.count(xbow) + " arrows left");

            // a loaded crossbow fires as soon as its goal shoots (a charge would take 25 ticks)
            FactionNpc quick = h.spawn(com.factionclash.registry.ModEntities.FACTION_NPC.get(), new BlockPos(3, 2, 6));
            t.track(quick);
            quick.faction(SIDE);
            quick.role(NpcRole.CROSSBOWMAN);
            quick.equip(new ItemStack(Items.CROSSBOW));
            quick.getMainHandItem().set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.of(new ItemStack(Items.ARROW)));
            Husk z = t.track(husk(h, 11, 6));
            quick.setTarget(z);
            t.assertTrue(Quiver.has(quick, z) && Quiver.count(quick) == 0, "a crossbow loaded with an arrow is not something to shoot");
            long start = h.getTick();
            int[] firstBolt = {-1};
            t.onEachTick(() -> {
                if (firstBolt[0] < 0 && !shotsOf(h, quick).isEmpty()) {
                    firstBolt[0] = (int) (h.getTick() - start);
                }
            });
            h.runAtTickTime(start + 22, t.guard(() -> {
                t.assertTrue(firstBolt[0] >= 0, "the loaded crossbow did not fire within 22 ticks (a charge takes 25)");
                t.assertTrue(!net.minecraft.world.item.CrossbowItem.isCharged(quick.getMainHandItem()), "the crossbow is still charged after its bolt");
                t.succeed();
            }));
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    /**
     * {@code infinitySparesPlainArrowsOnly} (arrows.md 2.2, 2.3, 9.2, task T4): vanilla's rule, not the mod's. An archer
     * with an Infinity bow and 1 plain arrow shoots four times and still has it; each shot is free and so cannot be
     * picked up ({@code CREATIVE_ONLY}), and none is counted as fired. Given 2 Slowness arrows, it shoots one first
     * (special before plain) and that one is used up, and pickable.
     */
    @GameTest(template = "platform", timeoutTicks = 40, batch = "arrows_infinity")
    public static void infinitySparesPlainArrowsOnly(GameTestHelper h) {
        GameTestBases.Handle t = GameTestBases.register(h, SIDE, 2, 3, 40);
        try {
            backstop(h, 15, 12);
            FactionNpc archer = t.npc(3, 12, NpcRole.ARCHER);
            archer.setNoAi(true);
            ItemStack bow = new ItemStack(Items.BOW);
            bow.enchant(h.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.INFINITY), 1);
            archer.equip(bow);
            GameTestBases.quiver(archer, 1);
            FactionNpc target = t.track(foe(h, 12, 12));
            t.assertTrue(Quiver.freePlain(archer), "an Infinity bow does not spare a plain arrow");
            int fired = stat(t, FactionState.ArrowStat.FIRED);
            for (int i = 0; i < 4; i++) {
                AbstractArrow a = shoot(h, archer, target);
                t.assertTrue(a != null && a.pickup == AbstractArrow.Pickup.CREATIVE_ONLY,
                        "Infinity shot " + (i + 1) + " missing or pickable: " + (a == null ? null : a.pickup));
            }
            t.assertTrue(Quiver.plainCount(archer) == 1, "Infinity used up the plain arrow: " + Quiver.plainCount(archer) + " left");
            t.assertTrue(stat(t, FactionState.ArrowStat.FIRED) == fired, "free shots were counted as arrows fired");
            GameTestBases.quiver(archer, tipped(Potions.SLOWNESS, 2));
            AbstractArrow slow = shoot(h, archer, target);
            t.assertTrue(slow != null && isPotion(slow.getPickupItemStackOrigin(), Potions.SLOWNESS) && slow.pickup == AbstractArrow.Pickup.ALLOWED,
                    "the Slowness arrow was not shot first, or its shot is not pickable");
            t.assertTrue(countIn(archer.inventory(), x -> isPotion(x, Potions.SLOWNESS)) == 1 && Quiver.plainCount(archer) == 1,
                    "Infinity spared the Slowness arrow, or took the plain one");
            t.assertTrue(stat(t, FactionState.ArrowStat.FIRED) == fired + 1, "the Slowness arrow was not counted as fired");
            t.succeed();
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    /**
     * {@code arrowsThatWouldHelpTheTargetAreNotShot} (arrows.md 2.1, 9.2, task T4), with every shot costing its arrow.
     * An archer with only Healing arrows shoots nothing at an enemy soldier and keeps them; one with Healing and plain
     * arrows shoots its plain ones and keeps every Healing one (a Healing arrow is no special arrow). One with Harming
     * and plain arrows shoots Harming first at an enemy soldier, plain ones at a husk (Harming would heal it), and with
     * only Harming left has nothing to shoot at the husk. (The storehouse's Healing arrows are never taken:
     * {@code anArcherRestocksFromTheStorehouse}, task T3.)
     */
    @GameTest(template = "platform", timeoutTicks = 40, batch = "arrows_helpful")
    public static void arrowsThatWouldHelpTheTargetAreNotShot(GameTestHelper h) {
        FactionNpc healer = archer(h, 3, 6), mixed = archer(h, 3, 12), harmer = archer(h, 3, 18);
        FactionNpc[] archers = {healer, mixed, harmer};
        backstop(h, 15, 9);
        backstop(h, 15, 18);
        FactionNpc soldier = foe(h, 12, 9);
        Husk husk = husk(h, 12, 18);
        try {
            for (FactionNpc a : archers) {
                a.setNoAi(true);
            }
            GameTestBases.quiver(healer, tipped(Potions.HEALING, 4));
            GameTestBases.quiver(mixed, tipped(Potions.HEALING, 4));
            GameTestBases.quiver(mixed, 4);
            GameTestBases.quiver(harmer, tipped(Potions.HARMING, 3));
            GameTestBases.quiver(harmer, 3);
            h.assertTrue(shoot(h, healer, soldier) == null && countIn(healer.inventory(), x -> isPotion(x, Potions.HEALING)) == 4,
                    "an archer with only Healing arrows shot one");
            for (int i = 0; i < 4; i++) {
                AbstractArrow a = shoot(h, mixed, soldier);
                h.assertTrue(a != null && a.getPickupItemStackOrigin().is(Items.ARROW),
                        "shot " + (i + 1) + " with Healing and plain arrows: " + (a == null ? "none" : a.getPickupItemStackOrigin()));
            }
            h.assertTrue(shoot(h, mixed, soldier) == null && countIn(mixed.inventory(), x -> isPotion(x, Potions.HEALING)) == 4,
                    "a Healing arrow was shot once the plain ones were gone");
            AbstractArrow first = shoot(h, harmer, soldier);
            h.assertTrue(first != null && isPotion(first.getPickupItemStackOrigin(), Potions.HARMING),
                    "at an enemy soldier the Harming arrow does not go first: " + (first == null ? "none" : first.getPickupItemStackOrigin()));
            for (int i = 0; i < 3; i++) {
                AbstractArrow a = shoot(h, harmer, husk);
                h.assertTrue(a != null && a.getPickupItemStackOrigin().is(Items.ARROW),
                        "at a husk shot " + (i + 1) + " is " + (a == null ? "none" : a.getPickupItemStackOrigin()) + ", not a plain arrow");
            }
            h.assertTrue(shoot(h, harmer, husk) == null, "with only Harming arrows left it shot one at a husk");
            h.assertTrue(countIn(harmer.inventory(), x -> isPotion(x, Potions.HARMING)) == 2 && Quiver.plainCount(harmer) == 0,
                    "the Harming archer's backpack: " + countIn(harmer.inventory(), x -> isPotion(x, Potions.HARMING)) + " Harming, "
                            + Quiver.plainCount(harmer) + " plain");
            h.succeed();
        } finally {
            for (FactionNpc a : archers) {
                a.discard();
            }
            soldier.discard();
            husk.discard();
        }
    }

    /** A test hero of a weapon style given to the test base, its fixture removed by the cleanup. */
    private static HeroEntity testHero(GameTestBases.Handle t, String id, String style, int x, int z) {
        String visual = "{\"form\":\"adult\",\"build\":\"standard\",\"base\":\"adult_f\",\"style\":\"" + style + "\",\"height_px\":52,"
                + "\"head_y\":42,\"render_scale\":0.56,\"scale\":1.0,\"animation_chain\":[\"_fallback\",\"_style_fists\",\"_core\"],"
                + "\"texture\":{\"width\":256,\"height\":128}}";
        HeroRegistry.Transient fx = HeroRegistry.registerTransient(id, visual,
                HeroRegistry.fixtureDefinition(id, com.factionclash.logic.hero.HeroIdentity.nameFromId(id), style, ""));
        net.minecraft.server.MinecraftServer server = t.helper.getLevel().getServer();
        t.onCleanup(() -> {
            HeroManager.forget(server, id);
            fx.close();
        });
        HeroManager.Result r = HeroManager.give(server, id, t.base.faction, t.base, t.helper.absolutePos(new BlockPos(x, 2, z)));
        t.assertTrue(r.ok(), "give failed: " + r.message());
        r.hero().combat().boss().introPlayedToday(true);
        r.hero().setNoAi(true);
        return r.hero();
    }

    /** {@code HeroMovement.kind} (package-private): the air poise kind of a projectile's hit. */
    private static Object airHit(net.minecraft.world.entity.Entity p) {
        try {
            var m = com.factionclash.hero.HeroMovement.class.getDeclaredMethod("kind", net.minecraft.world.entity.Entity.class);
            m.setAccessible(true);
            return m.invoke(null, p);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * {@code aBowHerosKitArrowStaysAndCannotBePickedUp} (arrows.md 6.7, 9.2, task T4; the owner's answer 2). A bow hero
     * shoots its bound kit arrow three times and still holds it, and the 3 arrows in its backpack are untouched; each
     * shot is free, so it cannot be picked up ({@code CREATIVE_ONLY}), its pickup item carries no kit mark, and it is
     * the hero's basic hit. A crossbow hero's bolt is free too, and still weighs as one bolt in the air (30 poise), not
     * as a multishot's free side bolt (15), which an untagged free bolt still does.
     */
    @GameTest(template = "platform", timeoutTicks = 60, batch = "arrows_herokit")
    public static void aBowHerosKitArrowStaysAndCannotBePickedUp(GameTestHelper h) {
        GameTestBases.Handle t = GameTestBases.register(h, SIDE, 2, 11, 60);
        try {
            backstop(h, 15, 6);
            backstop(h, 15, 18);
            HeroEntity bow = testHero(t, "fx_arrows_bow", "bow", 3, 6);
            HeroEntity xbow = testHero(t, "fx_arrows_xbow", "crossbow", 3, 18);
            t.assertTrue(HeroKit.isKit(bow.ammo()) && bow.getMainHandItem().is(Items.BOW) && HeroKit.isKit(xbow.ammo())
                    && xbow.getMainHandItem().is(Items.CROSSBOW), "precondition: the heroes' kits: " + bow.ammo() + ", " + xbow.getMainHandItem());
            GameTestBases.quiver(bow, 3);
            FactionNpc s1 = t.track(foe(h, 12, 6)), s2 = t.track(foe(h, 12, 18));
            int fired = stat(t, FactionState.ArrowStat.FIRED);
            for (int i = 0; i < 3; i++) {
                AbstractArrow a = shoot(h, bow, s1);
                t.assertTrue(a != null && a.pickup == AbstractArrow.Pickup.CREATIVE_ONLY,
                        "the bow hero's shot " + (i + 1) + " is missing or pickable: " + (a == null ? null : a.pickup));
                t.assertTrue(!HeroKit.isKit(a.getPickupItemStackOrigin()) && a.getPersistentData().getBoolean(HeroEntity.BASIC_ARROW_TAG),
                        "its shot carries the kit mark or is not its basic hit");
            }
            t.assertTrue(HeroKit.isKit(bow.ammo()) && bow.ammo().getCount() == 1, "the kit arrow was used up: " + bow.ammo());
            t.assertTrue(Quiver.plainCount(bow) == 3 && stat(t, FactionState.ArrowStat.FIRED) == fired,
                    "the hero's backpack arrows were used (" + Quiver.plainCount(bow) + " of 3 left) or its shots were counted");
            AbstractArrow bolt = shoot(h, xbow, s2);
            t.assertTrue(bolt != null && bolt.shotFromCrossbow() && bolt.pickup == AbstractArrow.Pickup.CREATIVE_ONLY && HeroKit.isKit(xbow.ammo()),
                    "the crossbow hero's bolt is missing, pickable, or used its kit arrow");
            t.assertTrue(airHit(bolt) == com.factionclash.logic.hero.MovementRules.AirHit.BOLT,
                    "the crossbow hero's free bolt weighs as " + airHit(bolt) + ", not as one bolt");
            ItemStack free = new ItemStack(Items.ARROW);
            free.set(DataComponents.INTANGIBLE_PROJECTILE, net.minecraft.util.Unit.INSTANCE);
            AbstractArrow side = new net.minecraft.world.entity.projectile.Arrow(h.getLevel(), s2, free, new ItemStack(Items.CROSSBOW));
            t.assertTrue(airHit(side) == com.factionclash.logic.hero.MovementRules.AirHit.MULTISHOT_BOLT,
                    "an untagged free bolt weighs as " + airHit(side) + ", not as a multishot's side bolt");
            t.succeed();
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    // ---------------------------------------------------------------- task T5: pickup by touch

    /** A survival player, as the game makes one for a mod (not in the level, never ticked): it only picks arrows up here. */
    private static net.neoforged.neoforge.common.util.FakePlayer survivalPlayer(ServerLevel level, String name) {
        return new net.neoforged.neoforge.common.util.FakePlayer(level, new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), name)) {
            @Override
            public boolean isCreative() {
                return false;
            }

            @Override
            public boolean isSpectator() {
                return false;
            }
        };
    }

    /**
     * {@code aPlayerPicksUpAnNpcArrow} (arrows.md 2.3, 9.2, 9.3, task T5). An archer's shot that used its arrow (a Poison
     * one) lands in a wall between it and its target, with no NPC within reach of where it lands. Once it is in the
     * ground and done shaking, a survival player touching it (vanilla's {@code AbstractArrow.playerTouch}) gets the
     * Poison arrow it was, and the arrow is gone. A shot left {@code DISALLOWED}, as a mob's, would stay (9.3).
     */
    @GameTest(template = "platform", timeoutTicks = 100, batch = "arrows_playerpickup")
    public static void aPlayerPicksUpAnNpcArrow(GameTestHelper h) {
        GameTestBases.Handle t = GameTestBases.register(h, SIDE, 2, 3, 100);
        try {
            backstop(h, 9, 12); // the shot lands here, 6 blocks from the archer and 4 from its target
            backstop(h, 16, 12); // and a wall behind the target, should it fly over
            FactionNpc archer = t.npc(3, 12, NpcRole.ARCHER);
            archer.setNoAi(true);
            archer.equip(new ItemStack(Items.BOW));
            GameTestBases.quiver(archer, tipped(Potions.POISON, 2));
            FactionNpc target = t.track(foe(h, 13, 12));
            AbstractArrow a = shoot(h, archer, target);
            t.assertTrue(a != null && a.pickup == AbstractArrow.Pickup.ALLOWED,
                    "the archer's shot is missing or cannot be picked up: " + (a == null ? null : a.pickup));
            t.track(a);
            net.neoforged.neoforge.common.util.FakePlayer player = survivalPlayer(h.getLevel(), "arrows-pickup-player");
            boolean[] done = {false};
            t.onEachTick(() -> {
                if (done[0]) {
                    return;
                }
                t.assertTrue(a.isAlive(), "the archer's arrow was gone before the player touched it (taken by an NPC, or it hit something)");
                t.assertTrue(h.getTick() < 80, "the archer's arrow never came to rest in the wall: in the ground " + a.inGround
                        + ", shaking " + a.shakeTime + ", at " + a.blockPosition().toShortString());
                if (!a.inGround || a.shakeTime > 0) {
                    return;
                }
                done[0] = true;
                a.playerTouch(player);
                int got = countIn(player.getInventory(), x -> isPotion(x, Potions.POISON));
                t.assertTrue(!a.isAlive() && got == 1, "a survival player touching the NPC's arrow in the ground got " + got
                        + " Poison arrows (the arrow " + (a.isAlive() ? "is still there, " + a.pickup : "is gone") + ")");
                t.assertTrue(countIn(archer.inventory(), x -> isPotion(x, Potions.POISON)) == 1,
                        "the archer holds " + countIn(archer.inventory(), x -> isPotion(x, Potions.POISON)) + " Poison arrows, not 1");
                t.succeed();
            });
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    /** Where a test arrow is put down: relative (x, y, z), falling from there to the floor unless it hovers. */
    private static AbstractArrow putDown(GameTestBases.Handle t, AbstractArrow a, double x, double y, double z, boolean hovers) {
        net.minecraft.world.phys.Vec3 p = t.helper.absoluteVec(new net.minecraft.world.phys.Vec3(x, y, z));
        a.moveTo(p.x, p.y, p.z, 0F, 0F);
        a.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
        a.setNoGravity(hovers);
        t.helper.getLevel().addFreshEntity(a);
        return t.track(a);
    }

    /** A player's arrow, made as vanilla's bow makes one ({@code ArrowItem.createArrow}, owned by the player). */
    private static AbstractArrow playersArrow(ServerLevel level, net.minecraft.world.entity.player.Player p, ItemStack arrow) {
        return ((net.minecraft.world.item.ArrowItem) arrow.getItem()).createArrow(level, arrow, p, new ItemStack(Items.BOW));
    }

    /** An NPC's touch box, as a player's ({@code Player.aiStep}): its box grown by 1 x 0.5 x 1. */
    private static AABB touchBox(FactionNpc n) {
        return n.getBoundingBox().inflate(1.0, 0.5, 1.0);
    }

    /** Whether an arrow could be picked up now but for its {@code pickup}: in the ground and done shaking. */
    private static boolean settled(AbstractArrow a) {
        return a.isAlive() && a.inGround && a.shakeTime <= 0;
    }

    /**
     * {@code anNpcPicksUpAPlayersArrowButNotASkeletons} (arrows.md 2.4, 9.2, 9.3, task T5). A worker (no AI: the test walks
     * it 0.15 blocks a tick, a player's walking pace, along a line) passes over arrows lying in the ground. It takes a
     * player's arrow (a Slowness tipped one, which it gets as it was) and its faction counts one arrow picked up. It
     * leaves, as a survival player would: a skeleton's arrow ({@code DISALLOWED}), a player's Infinity shot
     * ({@code CREATIVE_ONLY}), a player's arrow that is not in the ground (hovering in its touch box above its head), a
     * player's arrow 3 blocks to the side of its line (outside the box), and a player's thrown trident (no arrow: vanilla
     * lets only its thrower pick it up). A second worker with a full backpack walks over a
     * player's arrow and leaves it where it is. Each arrow that must stay was in the ground (but the hovering one), done
     * shaking, and inside the box (beside the line, for the one to the side) for at least 12 ticks, so the workers' checks
     * every 10 ticks saw it.
     */
    @GameTest(template = "platform", timeoutTicks = 200, batch = "arrows_npcpickup")
    public static void anNpcPicksUpAPlayersArrowButNotASkeletons(GameTestHelper h) {
        GameTestBases.Handle t = GameTestBases.register(h, SIDE, 2, 3, 200);
        try {
            ServerLevel level = h.getLevel();
            net.neoforged.neoforge.common.util.FakePlayer player = survivalPlayer(level, "arrows-touch-player");
            net.minecraft.world.entity.monster.Skeleton skeleton = EntityType.SKELETON.create(level); // never added to the level
            t.assertTrue(skeleton != null, "precondition: no skeleton could be made");
            FactionNpc walker = t.npc(3, 12, NpcRole.FARMER), full = t.npc(3, 6, NpcRole.FARMER);
            walker.setNoAi(true);
            full.setNoAi(true);
            for (int i = 0; i < full.inventory().getContainerSize(); i++) {
                full.inventory().setItem(i, new ItemStack(Items.DIRT, 64));
            }
            ItemStack infinite = new ItemStack(Items.ARROW);
            infinite.set(DataComponents.INTANGIBLE_PROJECTILE, net.minecraft.util.Unit.INSTANCE); // as a bow with Infinity marks it
            AbstractArrow players = putDown(t, playersArrow(level, player, tipped(Potions.SLOWNESS, 1)), 6.5, 2.3, 12.5, false);
            AbstractArrow skeletons = putDown(t, ProjectileUtil.getMobArrow(skeleton, new ItemStack(Items.ARROW), 1.0F, new ItemStack(Items.BOW)),
                    9.5, 2.3, 12.5, false);
            AbstractArrow infinity = putDown(t, playersArrow(level, player, infinite), 12.5, 2.3, 12.5, false);
            AbstractArrow hovering = putDown(t, playersArrow(level, player, new ItemStack(Items.ARROW)),
                    15.5, 2 + walker.getBbHeight() + 0.35, 12.5, true);
            AbstractArrow aside = putDown(t, playersArrow(level, player, new ItemStack(Items.ARROW)), 9.5, 2.3, 15.5, false);
            AbstractArrow underFull = putDown(t, playersArrow(level, player, new ItemStack(Items.ARROW)), 6.5, 2.3, 6.5, false);
            AbstractArrow trident = putDown(t, new net.minecraft.world.entity.projectile.ThrownTrident(level, player, new ItemStack(Items.TRIDENT)),
                    17.5, 2.3, 12.5, false);
            t.assertTrue(players.pickup == AbstractArrow.Pickup.ALLOWED && hovering.pickup == AbstractArrow.Pickup.ALLOWED
                    && aside.pickup == AbstractArrow.Pickup.ALLOWED && underFull.pickup == AbstractArrow.Pickup.ALLOWED
                    && trident.pickup == AbstractArrow.Pickup.ALLOWED,
                    "precondition: a player's arrows and trident can be picked up (the trident by its thrower only)");
            t.assertTrue(skeletons.pickup == AbstractArrow.Pickup.DISALLOWED, "precondition: a skeleton's arrow is " + skeletons.pickup);
            t.assertTrue(infinity.pickup == AbstractArrow.Pickup.CREATIVE_ONLY, "precondition: an Infinity shot is " + infinity.pickup);
            int picked = stat(t, FactionState.ArrowStat.PICKED_UP);
            AbstractArrow[] stay = {skeletons, infinity, hovering, aside, underFull, trident};
            String[] names = {"the skeleton's arrow", "the Infinity shot", "the arrow not in the ground", "the arrow beside its line",
                    "the arrow under the worker with a full backpack", "the player's thrown trident"};
            int[] streak = new int[stay.length], best = new int[stay.length];
            double[] walkerX = {3.5}, fullX = {3.5};
            boolean[] started = {false};
            t.onEachTick(() -> {
                if (!started[0]) {
                    started[0] = settled(players) && settled(skeletons) && settled(infinity) && settled(aside) && settled(underFull)
                            && settled(trident);
                    t.assertTrue(h.getTick() < 60, "the test's arrows never came to rest on the floor");
                    return;
                }
                for (int i = 0; i < stay.length; i++) {
                    AbstractArrow a = stay[i];
                    FactionNpc w = a == underFull ? full : walker;
                    boolean seen = a == hovering ? a.isAlive() && !a.inGround && touchBox(w).intersects(a.getBoundingBox())
                            : a == aside ? settled(a) && Math.abs(w.getX() - a.getX()) < 1.55
                            : settled(a) && touchBox(w).intersects(a.getBoundingBox());
                    streak[i] = seen ? streak[i] + 1 : 0;
                    best[i] = Math.max(best[i], streak[i]);
                }
                if (walkerX[0] < 18.5) {
                    walkerX[0] += 0.15;
                    net.minecraft.world.phys.Vec3 p = h.absoluteVec(new net.minecraft.world.phys.Vec3(walkerX[0], 2, 12.5));
                    walker.moveTo(p.x, p.y, p.z, -90F, 0F);
                }
                if (fullX[0] < 9.5) {
                    fullX[0] += 0.15;
                    net.minecraft.world.phys.Vec3 p = h.absoluteVec(new net.minecraft.world.phys.Vec3(fullX[0], 2, 6.5));
                    full.moveTo(p.x, p.y, p.z, -90F, 0F);
                }
                if (walkerX[0] < 18.5 || fullX[0] < 9.5) {
                    return;
                }
                int got = countIn(walker.inventory(), x -> isPotion(x, Potions.SLOWNESS));
                int arrows = countIn(walker.inventory(), Quiver::isArrow);
                t.assertTrue(!players.isAlive() && got == 1 && arrows == 1, "the worker walking over a player's Slowness arrow holds " + got
                        + " Slowness arrows and " + arrows + " arrows in all, not 1 (the arrow " + (players.isAlive() ? "is still there" : "is gone") + ")");
                for (int i = 0; i < stay.length; i++) {
                    t.assertTrue(stay[i].isAlive(), names[i] + " was picked up");
                }
                for (int i = 0; i < stay.length; i++) {
                    t.assertTrue(best[i] >= 12, "precondition: " + names[i] + " was within the worker's reach, pickable but for its rule, for "
                            + best[i] + " ticks, not 12");
                }
                t.assertTrue(countIn(full.inventory(), Quiver::isArrow) == 0, "the worker with a full backpack holds an arrow");
                t.assertTrue(countIn(walker.inventory(), x -> x.is(Items.TRIDENT)) == 0, "the worker holds the player's trident");
                int dPicked = stat(t, FactionState.ArrowStat.PICKED_UP) - picked;
                t.assertTrue(dPicked == 1, "the faction counted " + dPicked + " arrows picked up, not 1");
                t.succeed();
            });
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    // ---------------------------------------------------------------- task T6: the sweep after a fight

    /** Whether a soldier's guard job is sweeping now (its private sweep clock is running). */
    private static boolean sweeping(FactionNpc n) {
        return ((Long) guardField(n, "sweepSince")) >= 0;
    }

    /** Puts a soldier's last landed blow or shot (private) {@code ago} ticks back, as a fight that long ago leaves it. */
    private static void lastAttackAgo(FactionNpc n, long ago) {
        try {
            var f = FactionNpc.class.getDeclaredField("lastAttackTime");
            f.setAccessible(true);
            f.setLong(n, n.tickCount - ago);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** One of {@code archer}'s shots lying on the floor at relative (x, z): anyone may pick it up, as its shots since T4. */
    private static AbstractArrow lyingShot(GameTestBases.Handle t, FactionNpc archer, double x, double z) {
        AbstractArrow a = ProjectileUtil.getMobArrow(archer, new ItemStack(Items.ARROW), 1.0F, new ItemStack(Items.BOW));
        a.pickup = AbstractArrow.Pickup.ALLOWED; // as performRangedAttack leaves a shot that used an arrow
        return putDown(t, a, x, 2.3, z, false);
    }

    /**
     * {@code soldiersSweepTheirArrowsAfterAFight} (arrows.md 2.4, 9.2, 9.3, task T6). Two archers on patrol at their
     * post in the middle of the yard, the walls 11 out, with arrows anyone may pick up lying round them: three 8 or 9
     * blocks off in the open, one in a stone room whose only door faces away from the yard (behind a wall: it can be
     * walked to but not seen from the yard), and one near the far corner, in sight and 6 blocks past the south-east one
     * but more than 12 blocks from the post. For 400 ticks neither fetches any: one has never fought, the other's last
     * shot was 1300 ticks ago (past the 1200-tick window). Then the second shoots once for real (into the room's wall, on
     * the yard side) while an enemy it does not fight, a zombified piglin with no AI, stands in its sight 8 blocks off:
     * it does not sweep for 60 ticks. Once the piglin is gone it sweeps, within 600 ticks picks up the three arrows in the
     * open and its own shot (its backpack and its faction's count both show four arrows picked up), and ends its sweep
     * leaving the arrow behind the wall and the one beyond 12 blocks of where it began (though within 12 of where it
     * picked up the south-east one). One sweep a fight (what makes its 600 ticks a limit): back on guard at its post, it
     * leaves an arrow laid 6 blocks off in its sight once that sweep is over, still inside the fight's window, for 100
     * ticks. Each arrow lay in the ground in the open, in its sight and within reach of a sweep from its post, for the
     * whole of the first stretch, and the hidden one out of its sight; the test passes by day and by night (all of it
     * inside the walls).
     */
    @GameTest(template = "platform", timeoutTicks = 2000, batch = "arrows_sweep")
    public static void soldiersSweepTheirArrowsAfterAFight(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        GameTestBases.Handle t = GameTestBases.register(h, SIDE, 11, 8, 2000);
        try {
            BaseState b = t.base;
            clearChests(level, b);
            // a stone room 3 high round (4..6, 11..13), its one door in the west wall at (3, 12): the arrow in it lies
            // behind a wall, reachable on foot round the room, seen only from the west of the door
            for (int y = 2; y <= 4; y++) {
                for (int i = 0; i <= 4; i++) {
                    h.setBlock(new BlockPos(7, y, 10 + i), net.minecraft.world.level.block.Blocks.STONE);
                    h.setBlock(new BlockPos(3 + i, y, 10), net.minecraft.world.level.block.Blocks.STONE);
                    h.setBlock(new BlockPos(3 + i, y, 14), net.minecraft.world.level.block.Blocks.STONE);
                    if (i != 2 || y == 4) {
                        h.setBlock(new BlockPos(3, y, 10 + i), net.minecraft.world.level.block.Blocks.STONE);
                    }
                }
            }
            FactionNpc idle = t.npc(6, 4, NpcRole.ARCHER), veteran = t.npc(4, 6, NpcRole.ARCHER);
            for (FactionNpc a : new FactionNpc[]{idle, veteran}) {
                a.equip(new ItemStack(Items.BOW));
                GameTestBases.quiver(a, 10);
            }
            AbstractArrow[] open = new AbstractArrow[3];
            AbstractArrow[] hidden = new AbstractArrow[1], far = new AbstractArrow[1], shot = new AbstractArrow[1], late = new AbstractArrow[1];
            net.minecraft.world.entity.monster.ZombifiedPiglin[] piglin = new net.minecraft.world.entity.monster.ZombifiedPiglin[1];
            String[] openNames = {"the arrow 8 blocks east", "the arrow 9 blocks south-east", "the arrow 8 blocks north-east"};
            int[] phase = {0};
            long[] at = {0, 0};
            int[] before = {0, 0};
            StringBuilder trail = new StringBuilder(); // the arrows it walked to, and the ones it gave up on
            Object[] lastPick = {null};
            net.minecraft.world.phys.Vec3[] from = {null};
            java.util.Set<java.util.UUID> skipped = new java.util.HashSet<>();
            java.util.function.Function<Object, String> nameOf = o -> {
                if (o == null) {
                    return "none";
                }
                for (int i = 0; i < open.length; i++) {
                    if (o == open[i]) {
                        return openNames[i];
                    }
                }
                return o == shot[0] ? "its shot" : o == hidden[0] ? "the hidden arrow" : o == far[0] ? "the far arrow" : "another arrow";
            };
            Runnable sightAndReach = () -> {
                for (FactionNpc a : phase[0] == 1 ? new FactionNpc[]{idle, veteran} : new FactionNpc[]{veteran}) {
                    t.assertTrue(guardState(a).equals("PATROL"), "precondition: " + a.npcName() + " is not on patrol: " + guardState(a));
                    for (int i = 0; i < open.length; i++) {
                        t.assertTrue(settled(open[i]) && a.hasLineOfSight(open[i]) && a.distanceTo(open[i]) < 12,
                                "precondition: " + openNames[i] + " is not in the ground, in " + a.npcName() + "'s sight and within 12 blocks"
                                        + " (settled " + settled(open[i]) + ", seen " + a.hasLineOfSight(open[i]) + ", "
                                        + String.format("%.1f", a.distanceTo(open[i])) + " blocks)");
                    }
                    t.assertTrue(settled(far[0]) && a.hasLineOfSight(far[0]) && a.distanceTo(far[0]) > 13,
                            "precondition: the far arrow is not in the ground, in sight and over 13 blocks off ("
                                    + String.format("%.1f", a.distanceTo(far[0])) + ")");
                    t.assertTrue(settled(hidden[0]) && !a.hasLineOfSight(hidden[0]) && a.distanceTo(hidden[0]) < 10,
                            "precondition: the arrow behind the wall is not in the ground, out of " + a.npcName()
                                    + "'s sight and within 10 blocks (seen " + a.hasLineOfSight(hidden[0]) + ")");
                }
            };
            t.onEachTick(() -> {
                long now = h.getTick();
                switch (phase[0]) {
                    case 0 -> {
                        // both have been to the storehouse and stand guard at the post in the middle of the yard
                        if (guardState(idle).equals("PATROL") && guardState(veteran).equals("PATROL")
                                && idle.distanceToSqr(h.absoluteVec(new net.minecraft.world.phys.Vec3(12.5, 2, 12.5))) < 9
                                && veteran.distanceToSqr(h.absoluteVec(new net.minecraft.world.phys.Vec3(12.5, 2, 12.5))) < 9) {
                            open[0] = lyingShot(t, veteran, 20.5, 12.5);
                            open[1] = lyingShot(t, veteran, 19.5, 18.5);
                            open[2] = lyingShot(t, veteran, 18.5, 6.5);
                            far[0] = lyingShot(t, veteran, 22.5, 23.5); // 6 blocks past the south-east one
                            hidden[0] = lyingShot(t, veteran, 5.5, 12.5);
                            lastAttackAgo(veteran, com.factionclash.logic.combat.ArrowRules.SWEEP_WINDOW + 100);
                            at[0] = now;
                            phase[0] = 1;
                        }
                        t.assertTrue(now < 400, "precondition: the archers never stood guard at their post");
                    }
                    case 1 -> {
                        // no sweep: one never fought, the other fought before the window
                        t.assertTrue(!sweeping(idle), "the archer that never fought began a sweep");
                        t.assertTrue(!sweeping(veteran), "the archer whose last shot was " + veteran.sinceAttack()
                                + " ticks ago (past the 1200-tick window) began a sweep");
                        for (AbstractArrow a : new AbstractArrow[]{open[0], open[1], open[2], far[0], hidden[0]}) {
                            t.assertTrue(a.isAlive(), "an arrow was taken with no fight in the window");
                        }
                        if (now - at[0] == 20 || now - at[0] == 400) {
                            sightAndReach.run();
                            t.assertTrue(idle.sinceAttack() == -1, "precondition: the archer that never fought reads a fight "
                                    + idle.sinceAttack() + " ticks ago");
                            long since = veteran.sinceAttack();
                            t.assertTrue(since >= com.factionclash.logic.combat.ArrowRules.SWEEP_WINDOW && since < 2000,
                                    "precondition: the veteran's last shot reads " + since + " ticks ago");
                        }
                        if (now - at[0] == 400) {
                            idle.discard(); // one soldier in the fight: only it may pick arrows up from here on
                            piglin[0] = t.track(h.spawn(EntityType.ZOMBIFIED_PIGLIN, new BlockPos(12, 2, 4)));
                            piglin[0].setNoAi(true);
                            piglin[0].setPersistenceRequired();
                            Husk target = EntityType.HUSK.create(level); // a target the shot is aimed at, never in the world
                            t.assertTrue(target != null, "precondition: no husk could be made");
                            net.minecraft.world.phys.Vec3 p = h.absoluteVec(new net.minecraft.world.phys.Vec3(8.5, 2, 12.5));
                            target.moveTo(p.x, p.y, p.z, 0F, 0F);
                            shot[0] = shoot(h, veteran, target); // the fight: a real shot, into the outer face of the room's east wall
                            t.assertTrue(shot[0] != null && shot[0].pickup == AbstractArrow.Pickup.ALLOWED,
                                    "precondition: the veteran's shot " + (shot[0] == null ? "put no arrow in the world" : "is " + shot[0].pickup));
                            t.track(shot[0]);
                            at[0] = now;
                            phase[0] = 2;
                        }
                    }
                    case 2 -> {
                        // an enemy in its sight: no sweep
                        t.assertTrue(!sweeping(veteran), "it began a sweep with an enemy in sight "
                                + String.format("%.1f", veteran.distanceTo(piglin[0])) + " blocks off");
                        t.assertTrue(veteran.getTarget() == null, "precondition: it took the zombified piglin as its target");
                        if (now - at[0] == 60) {
                            t.assertTrue(veteran.hasLineOfSight(piglin[0]) && veteran.distanceTo(piglin[0]) < 24,
                                    "precondition: the zombified piglin is not in its sight within 24 blocks");
                            long since = veteran.sinceAttack();
                            t.assertTrue(since >= 0 && since < com.factionclash.logic.combat.ArrowRules.SWEEP_WINDOW,
                                    "precondition: its shot reads " + since + " ticks ago");
                            for (AbstractArrow a : open) {
                                t.assertTrue(a.isAlive(), "an arrow was taken while an enemy was in sight");
                            }
                            sightAndReach.run();
                            piglin[0].discard();
                            before[0] = countIn(veteran.inventory(), Quiver::isArrow);
                            before[1] = stat(t, FactionState.ArrowStat.PICKED_UP);
                            at[0] = now;
                            phase[0] = 3;
                        }
                    }
                    case 3 -> {
                        // the enemy gone: the sweep
                        if (sweeping(veteran)) {
                            net.minecraft.world.phys.Vec3 start = (net.minecraft.world.phys.Vec3) guardField(veteran, "sweepFrom");
                            t.assertTrue(settled(shot[0]) && veteran.hasLineOfSight(shot[0]) && shot[0].position().distanceTo(start) < 11,
                                    "precondition: its shot is not in the ground, in its sight and within 11 blocks of where its sweep began"
                                            + String.format(" (%.1f blocks, seen %b)", shot[0].position().distanceTo(start), veteran.hasLineOfSight(shot[0])));
                            t.assertTrue(far[0].position().distanceTo(start) > 12.5, "precondition: the far arrow is "
                                    + String.format("%.1f", far[0].position().distanceTo(start)) + " blocks from where its sweep began");
                            at[1] = now;
                            phase[0] = 4;
                        } else {
                            t.assertTrue(now - at[0] < 40, "it did not begin to sweep with its shot " + veteran.sinceAttack()
                                    + " ticks ago and no enemy in sight");
                        }
                    }
                    case 4 -> {
                        if (sweeping(veteran)) {
                            t.assertTrue(now - at[1] <= com.factionclash.logic.combat.ArrowRules.SWEEP_TICKS + 1,
                                    "its sweep lasted over " + com.factionclash.logic.combat.ArrowRules.SWEEP_TICKS + " ticks");
                            Object pick = guardField(veteran, "sweepArrow");
                            if (pick != lastPick[0]) {
                                lastPick[0] = pick;
                                trail.append(" +").append(now - at[1]).append(" ").append(nameOf.apply(pick)).append(";");
                            }
                            @SuppressWarnings("unchecked")
                            java.util.Set<java.util.UUID> s = (java.util.Set<java.util.UUID>) guardField(veteran, "sweepSkipped");
                            skipped.addAll(s);
                            from[0] = (net.minecraft.world.phys.Vec3) guardField(veteran, "sweepFrom");
                            return;
                        }
                        for (int i = 0; i < open.length; i++) {
                            t.assertTrue(!open[i].isAlive(), openNames[i] + " was not picked up in its sweep of " + (now - at[1]) + " ticks");
                        }
                        net.minecraft.world.phys.Vec3 sp = shot[0].position().subtract(net.minecraft.world.phys.Vec3.atLowerCornerOf(h.absolutePos(BlockPos.ZERO)));
                        t.assertTrue(!shot[0].isAlive(), "its own shot was not picked up (" + (shot[0].inGround ? "in the ground" : "not in the ground")
                                + String.format(" at %.2f %.2f %.2f", sp.x, sp.y, sp.z) + ", seen " + veteran.hasLineOfSight(shot[0])
                                + ", given up on " + skipped.contains(shot[0].getUUID()) + ", pickable " + com.factionclash.npc.Quiver.pickable(shot[0])
                                + String.format(", %.1f blocks from where the sweep began", shot[0].position().distanceTo(from[0]))
                                + ", day time " + (level.getDayTime() % 24000) + ", sweep ended +" + (now - at[1]) + "; walked to:" + trail + ")");
                        t.assertTrue(hidden[0].isAlive(), "the arrow behind the wall was fetched");
                        t.assertTrue(far[0].isAlive(), "the arrow more than 12 blocks from where its sweep began was fetched");
                        int got = countIn(veteran.inventory(), Quiver::isArrow) - before[0];
                        int counted = stat(t, FactionState.ArrowStat.PICKED_UP) - before[1];
                        t.assertTrue(got == 4 && counted == 4, "its backpack gained " + got + " arrows and its faction counted " + counted
                                + " picked up, not 4 and 4");
                        at[1] = now;
                        phase[0] = 5;
                    }
                    case 5 -> {
                        // its sweep is over: back to its post, with no second sweep for this fight
                        t.assertTrue(!sweeping(veteran), "it began a second sweep for the same fight, " + (now - at[1])
                                + " ticks after its first ended");
                        if (guardState(veteran).equals("PATROL")
                                && veteran.distanceToSqr(h.absoluteVec(new net.minecraft.world.phys.Vec3(12.5, 2, 12.5))) < 6.25) {
                            late[0] = lyingShot(t, veteran, 12.5, 18.5); // 6 blocks south of its post, off its way back
                            at[0] = now;
                            phase[0] = 6;
                        }
                        t.assertTrue(now - at[1] < 300, "precondition: it was not back at its post 300 ticks after its sweep");
                    }
                    case 6 -> {
                        t.assertTrue(!sweeping(veteran), "it began a second sweep for the same fight (an arrow laid "
                                + (now - at[0]) + " ticks ago in its sight, its shot " + veteran.sinceAttack() + " ticks ago)");
                        if (now - at[0] >= 100) {
                            // the negative is not empty: that arrow was there to fetch, inside the window, with room for it
                            long since = veteran.sinceAttack();
                            t.assertTrue(settled(late[0]) && veteran.hasLineOfSight(late[0]) && veteran.distanceTo(late[0]) < 12,
                                    "precondition: the late arrow is not in the ground, in its sight and within 12 blocks (settled "
                                            + settled(late[0]) + ", seen " + veteran.hasLineOfSight(late[0]) + ", "
                                            + String.format("%.1f", veteran.distanceTo(late[0])) + " blocks)");
                            t.assertTrue(since >= 0 && since < com.factionclash.logic.combat.ArrowRules.SWEEP_WINDOW,
                                    "precondition: its shot reads " + since + " ticks ago at the end");
                            t.assertTrue(guardState(veteran).equals("PATROL"), "precondition: it is not on patrol: " + guardState(veteran));
                            t.assertTrue(com.factionclash.work.Inv.fits(veteran.inventory(), new ItemStack(Items.ARROW)),
                                    "precondition: its backpack has no room for an arrow");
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

    // ---------------------------------------------------------------- task T7: out of arrows

    /** Sets one of a soldier's guard job fields (private), as a campaign would leave it. */
    private static void guardSet(FactionNpc n, String name, Object value) {
        try {
            var f = com.factionclash.work.GuardJob.class.getDeclaredField(name);
            f.setAccessible(true);
            f.set(n.job(), value);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Its job waits this many ticks (a tick of it then stops after its errands). */
    private static void jobWait(FactionNpc n, int ticks) {
        try {
            var f = com.factionclash.work.Job.class.getDeclaredField("waitTicks");
            f.setAccessible(true);
            f.setInt(n.job(), ticks);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Its run-to-the-storehouse goal. */
    private static com.factionclash.combat.ResupplyGoal resupply(FactionNpc n) {
        for (var g : n.goalSelector.getAvailableGoals()) {
            if (g.getGoal() instanceof com.factionclash.combat.ResupplyGoal r) {
                return r;
            }
        }
        throw new IllegalStateException("no ResupplyGoal");
    }

    private static boolean resupplying(FactionNpc n) {
        return n.goalSelector.getAvailableGoals().stream().anyMatch(g -> g.isRunning() && g.getGoal() instanceof com.factionclash.combat.ResupplyGoal);
    }

    /** Holds a test's enemy at {@code at} (absolute): no drift from the blows and shots it takes; {@code heal}: never killed by them. */
    private static void hold(LivingEntity e, net.minecraft.world.phys.Vec3 at, boolean heal) {
        e.teleportTo(at.x, at.y, at.z);
        e.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
        if (heal) {
            e.setHealth(e.getMaxHealth());
        }
    }

    /** Puts an NPC at {@code at} (absolute), its walk stopped. */
    private static void place(FactionNpc n, net.minecraft.world.phys.Vec3 at) {
        n.teleportTo(at.x, at.y, at.z);
        n.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
        n.getNavigation().stop();
        n.navigator().reset();
    }

    /** Every arrow taken out of the base's chests and out of an NPC's backpack. */
    private static void stripArrows(ServerLevel level, BaseState b, FactionNpc n) {
        for (Container c : FactionStorage.all(level, b)) {
            for (int i = 0; i < c.getContainerSize(); i++) {
                if (Logistics.isArrow(c.getItem(i))) {
                    c.setItem(i, ItemStack.EMPTY);
                }
            }
            c.setChanged();
        }
        for (int i = 0; i < n.inventory().getContainerSize(); i++) {
            if (Quiver.isArrow(n.inventory().getItem(i))) {
                n.inventory().setItem(i, ItemStack.EMPTY);
            }
        }
        n.inventory().setChanged();
    }

    private static int arrowsSeen(FactionNpc n) {
        return (Integer) guardField(n, "arrowsSeen");
    }

    private static String blocks(double d) {
        return String.format("%.1f", d);
    }

    /**
     * {@code anArcherOutOfArrowsRunsToTheStorehouse} (arrows.md 3.3, 9.2, task T7). An archer with a bow and no arrows
     * fights a husk (no AI, held in place) 22.6 blocks from its storehouse stand, inside its home area; the storehouse
     * holds 100 arrows and it saw them there. With the husk 1 block off it does not run in 60 ticks (an enemy within 4
     * would cut it down as it turned its back). With the stand moved 50 blocks off it does not run while the husk is more
     * than 4 blocks off. With the stand back and the husk 10 blocks off it runs at once, takes a quiver (48: 52 are left,
     * and it notes them) and shoots the husk again (an arrow of its own, by UUID, into a wall behind it). With the
     * storehouse emptied and its arrows gone it runs once more (it saw 52 there), finds none and notes 0, and for a new
     * enemy it then does not run. And a run that brings back nothing it can shoot at its target is not made again: 100
     * Strong Harming arrows in the storehouse, its backpack full but for a stack of 20 Harming arrows (Harming heals the
     * undead, and the stronger kind does not fit that stack), it runs once, takes none, still sees 100 there, and does not
     * run again for that husk. Every "no run" stretch checks each tick that the rest of the rule held: dry, its target
     * alive, the stand within 32 and it at home, the stock seen, and no enemy within 4 where that is not the point.
     */
    @GameTest(template = "platform", timeoutTicks = 1400, batch = "arrows_resupply")
    public static void anArcherOutOfArrowsRunsToTheStorehouse(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        GameTestBases.Handle t = GameTestBases.register(h, SIDE, 4, 16, 1400);
        try {
            BaseState b = t.base;
            clearChests(level, b);
            FactionStorage.insert(level, b, new ItemStack(Items.ARROW, 64));
            FactionStorage.insert(level, b, new ItemStack(Items.ARROW, 36));
            backstop(h, 17, 12); // behind the husk's far spot (14, 12) as the archer sees it from the stand (4, 4)
            BlockPos stand = b.point(BaseState.STORAGE_STAND);
            FactionNpc a = t.npc(20, 20, NpcRole.ARCHER);
            a.equip(new ItemStack(Items.BOW));
            guardState(a, "PATROL");
            guardSet(a, "lastStorage", level.getGameTime());
            guardSet(a, "arrowsSeen", 100);
            Husk[] foe = {t.track(husk(h, 21, 20))};
            a.setTarget(foe[0]);
            net.minecraft.world.phys.Vec3 home = h.absoluteVec(new net.minecraft.world.phys.Vec3(20.5, 2, 20.5));
            net.minecraft.world.phys.Vec3 near = h.absoluteVec(new net.minecraft.world.phys.Vec3(21.5, 2, 20.5));
            net.minecraft.world.phys.Vec3 far = h.absoluteVec(new net.minecraft.world.phys.Vec3(14.5, 2, 12.5));
            net.minecraft.world.phys.Vec3[] pinAt = {near};
            int[] phase = {0};
            int[] at = {0};
            java.util.Set<java.util.UUID> shots = new java.util.HashSet<>();
            t.onEachTick(() -> {
                int now = (int) h.getTick();
                Husk z = foe[0];
                hold(z, pinAt[0], true);
                int runs = resupply(a).runs();
                boolean dry = !Quiver.has(a, z);
                BlockPos standNow = b.point(BaseState.STORAGE_STAND);
                double toStand = Math.sqrt(a.distanceToSqr(net.minecraft.world.phys.Vec3.atBottomCenterOf(standNow)));
                boolean atHome = com.factionclash.campaign.RollCall.inHomeArea(t.data, SIDE, level, a.blockPosition());
                double d = a.distanceTo(z);
                String why = " (dry " + dry + ", target " + (a.getTarget() == z) + ", " + blocks(toStand) + " blocks from the stand, at home "
                        + atHome + ", saw " + arrowsSeen(a) + ", the husk " + blocks(d) + " blocks off, carries " + Quiver.count(a) + ")";
                switch (phase[0]) {
                    case 0 -> {
                        t.assertTrue(runs == 0, "it ran for the storehouse with an enemy " + blocks(d) + " blocks off");
                        t.assertTrue(dry && a.getTarget() == z && toStand <= 32 && atHome && arrowsSeen(a) == 100
                                && d <= com.factionclash.logic.combat.ArrowRules.RESUPPLY_CLEAR, "precondition broken" + why);
                        if (now >= 60) {
                            b.points.put(BaseState.STORAGE_STAND, h.absolutePos(new BlockPos(12, 2, -38))); // about 50 blocks off
                            place(a, home);
                            pinAt[0] = far;
                            hold(z, far, true);
                            phase[0] = 1;
                            at[0] = now;
                        }
                    }
                    case 1 -> {
                        t.assertTrue(runs == 0, "it ran for a storehouse " + blocks(toStand) + " blocks off");
                        t.assertTrue(dry && a.getTarget() == z && toStand > com.factionclash.logic.combat.ArrowRules.RESUPPLY_RANGE && atHome
                                && arrowsSeen(a) == 100 && d > com.factionclash.logic.combat.ArrowRules.RESUPPLY_CLEAR, "precondition broken" + why);
                        if (now - at[0] >= 20 || d <= 5) {
                            t.assertTrue(now - at[0] >= 10, "precondition: the husk was within 5 blocks of it after " + (now - at[0]) + " ticks");
                            b.points.put(BaseState.STORAGE_STAND, stand);
                            place(a, home);
                            shots.addAll(shotsOf(h, a).keySet());
                            phase[0] = 2;
                            at[0] = now;
                        }
                    }
                    case 2 -> {
                        if (runs == 0) {
                            t.assertTrue(now - at[0] < 10, "it did not run for its storehouse" + why);
                            return;
                        }
                        t.assertTrue(runs == 1, "it ran " + runs + " times for one storehouse visit");
                        boolean shotAgain = shotsOf(h, a).keySet().stream().anyMatch(u -> !shots.contains(u));
                        if (!shotAgain) {
                            t.assertTrue(now - at[0] < 400, "it did not shoot again within 400 ticks: " + a.status() + why);
                            return;
                        }
                        int stored = Logistics.storedArrows(level, b), carried = Quiver.count(a);
                        t.assertTrue(stored == 52, "the storehouse holds " + stored + " arrows, not 52 after a quiver of 48");
                        t.assertTrue(carried > 0 && carried < 48, "it carries " + carried + " after shooting");
                        t.assertTrue(arrowsSeen(a) == 52, "it saw " + arrowsSeen(a) + " left, not 52");
                        // the storehouse emptied behind its back, and its own arrows gone: it saw 52 there
                        stripArrows(level, b, a);
                        place(a, home);
                        phase[0] = 3;
                        at[0] = now;
                    }
                    case 3 -> {
                        if (runs == 1) {
                            t.assertTrue(now - at[0] < 10, "it did not run for the 52 arrows it saw" + why);
                            return;
                        }
                        if (resupplying(a)) {
                            t.assertTrue(now - at[0] < 300, "its run took 300 ticks: " + a.status());
                            return;
                        }
                        t.assertTrue(runs == 2, "it ran " + runs + " times, not twice");
                        t.assertTrue(arrowsSeen(a) == 0, "an empty storehouse was seen as " + arrowsSeen(a));
                        // a new enemy 12.8 blocks off: it does not run to a storehouse it saw empty
                        z.discard();
                        foe[0] = t.track(husk(h, 14, 12));
                        a.setTarget(foe[0]);
                        phase[0] = 4;
                        at[0] = now;
                    }
                    case 4 -> {
                        t.assertTrue(runs == 2, "it ran for a storehouse it saw empty (" + (now - at[0]) + " ticks after its new fight began)");
                        t.assertTrue(dry && a.getTarget() == z && toStand <= 32 && atHome && Quiver.count(a) < 48
                                && d > com.factionclash.logic.combat.ArrowRules.RESUPPLY_CLEAR, "precondition broken" + why);
                        if (now - at[0] >= 40 || d <= 5) {
                            t.assertTrue(now - at[0] >= 10, "precondition: the husk was within 5 blocks of it after " + (now - at[0]) + " ticks");
                            // nothing it can shoot at the husk: Strong Harming in the storehouse, and its backpack full but for
                            // a stack of 20 Harming arrows, into which the stronger kind does not go
                            FactionStorage.insert(level, b, tipped(Potions.STRONG_HARMING, 64));
                            FactionStorage.insert(level, b, tipped(Potions.STRONG_HARMING, 36));
                            a.inventory().clearContent();
                            for (int i = 0; i < a.inventory().getContainerSize() - 1; i++) {
                                a.inventory().setItem(i, new ItemStack(Items.STONE_BRICKS, 64));
                            }
                            a.inventory().setItem(a.inventory().getContainerSize() - 1, tipped(Potions.HARMING, 20));
                            a.inventory().setChanged();
                            guardSet(a, "arrowsSeen", 100);
                            place(a, home);
                            phase[0] = 5;
                            at[0] = now;
                        }
                    }
                    case 5 -> {
                        if (runs == 2) {
                            t.assertTrue(now - at[0] < 10, "it did not run for the 100 arrows it saw" + why);
                            return;
                        }
                        t.assertTrue(runs == 3, "it ran " + (runs - 2) + " times for that husk, each run bringing back nothing it can shoot at it");
                        if (resupplying(a)) {
                            t.assertTrue(now - at[0] < 300, "its run took 300 ticks: " + a.status());
                            return;
                        }
                        t.assertTrue(runs == 3, "it ran " + runs + " times, not 3");
                        t.assertTrue(Quiver.count(a) == 20 && arrowsSeen(a) == 100 && dry && Logistics.storedArrows(level, b) == 100,
                                "precondition: it should have taken none and still see 100" + why);
                        phase[0] = 6;
                        at[0] = now;
                    }
                    case 6 -> {
                        t.assertTrue(runs == 3, "it ran again for that husk " + (now - at[0])
                                + " ticks after a run that brought back nothing it can shoot at it");
                        t.assertTrue(dry && a.getTarget() == z && toStand <= 32 && atHome && arrowsSeen(a) == 100 && Quiver.count(a) < 48
                                && d > com.factionclash.logic.combat.ArrowRules.RESUPPLY_CLEAR, "precondition broken" + why);
                        if (now - at[0] >= 40 || d <= 5) {
                            t.assertTrue(now - at[0] >= 10, "precondition: the husk was within 5 blocks of it after " + (now - at[0]) + " ticks");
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
     * {@code anArcherDrawsItsSidearm} (arrows.md 3.3, 9.2, 9.3, task T7). An archer with a bow, no arrows and some cargo,
     * and a swordsman at home with no sword (no AI: it waits for one). The storehouse holds an iron sword: at its first
     * visit the archer takes none (that one is the swordsman's: none to spare). With a stone sword added, its next visit
     * takes the stone one and leaves the iron one (the swordsman gets the best). Out of arrows and fighting a husk (no AI),
     * it has the sword in hand within 20 ticks and the bow in its backpack (ticks of its job meanwhile leave them so), and
     * its first blow is a sword's, not a fist's; once the husk is dead its bow is back in its hand. In a second fight it draws the sword again; given 16 arrows with
     * the husk within its kite distance (6) it keeps the sword (30 ticks); with the husk moved 8 blocks off the bow comes
     * back and it shoots (an arrow of its own, by UUID, into a wall behind the husk). At its next unload, with a second
     * swordsman now waiting for a sword (so the storehouse could not spare one again), it keeps its one sidearm, the stone
     * sword, and leaves its cargo and a wooden axe it carried in the storehouse.
     */
    @GameTest(template = "platform", timeoutTicks = 1200, batch = "arrows_sidearm")
    public static void anArcherDrawsItsSidearm(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        GameTestBases.Handle t = GameTestBases.register(h, SIDE, 4, 16, 1200);
        try {
            BaseState b = t.base;
            clearChests(level, b);
            FactionStorage.insert(level, b, new ItemStack(Items.IRON_SWORD));
            backstop(h, 21, 12);
            FactionNpc swordsman = t.npc(8, 18, NpcRole.SWORDSMAN);
            swordsman.setNoAi(true); // it waits at home for a sword of its own
            FactionNpc a = t.npc(12, 12, NpcRole.ARCHER);
            a.equip(new ItemStack(Items.BOW));
            com.factionclash.work.Crafting.addAll(a.inventory(), new ItemStack(Items.STONE_BRICKS, 20));
            a.inventory().setChanged();
            net.minecraft.world.phys.Vec3 spot = h.absoluteVec(new net.minecraft.world.phys.Vec3(9.5, 2, 12.5));
            net.minecraft.world.phys.Vec3 away = h.absoluteVec(new net.minecraft.world.phys.Vec3(18.5, 2, 12.5));
            Husk[] foe = {null};
            int[] phase = {0};
            int[] at = {0};
            double[] fist = {0};
            float[] hp = {0};
            boolean[] stray = {false};
            String[] last = {""};
            java.util.Set<java.util.UUID> shots = new java.util.HashSet<>();
            java.util.function.Predicate<ItemStack> sidearm = Quiver::isSidearm;
            t.onEachTick(() -> {
                int now = (int) h.getTick();
                String st = guardState(a);
                boolean backOnPatrol = st.equals("PATROL") && !last[0].equals("PATROL");
                last[0] = st;
                ItemStack hand = a.getMainHandItem();
                switch (phase[0]) {
                    case 0 -> {
                        if (backOnPatrol && now > 2) {
                            t.assertTrue(swordsman.getMainHandItem().isEmpty() && countIn(swordsman.inventory(), sidearm) == 0
                                    && com.factionclash.campaign.RollCall.inHomeArea(t.data, SIDE, level, swordsman.blockPosition()),
                                    "precondition: the swordsman holds " + swordsman.getMainHandItem() + " or is not at home");
                            t.assertTrue(!Quiver.hasSidearm(a), "it took a sword the swordsman at home has none of: " + a.inventory());
                            t.assertTrue(com.factionclash.work.GuardJob.sidearms(level, t.data, b).spare() == 0, "the storehouse counts "
                                    + com.factionclash.work.GuardJob.sidearms(level, t.data, b) + " with the swordsman waiting for its sword");
                            t.assertTrue(stored(level, b, x -> x.is(Items.IRON_SWORD)) == 1 && stored(level, b, x -> x.is(Items.STONE_BRICKS)) == 20,
                                    "the storehouse lost its iron sword or did not get the cargo");
                            FactionStorage.insert(level, b, new ItemStack(Items.STONE_SWORD));
                            guardState(a, "STORAGE");
                            last[0] = "STORAGE";
                            phase[0] = 1;
                        }
                    }
                    case 1 -> {
                        if (backOnPatrol) {
                            int arms = countIn(a.inventory(), sidearm);
                            t.assertTrue(arms == 1 && countIn(a.inventory(), x -> x.is(Items.STONE_SWORD)) == 1,
                                    "with one sword to spare it carries " + arms + " sidearms (stone " + countIn(a.inventory(), x -> x.is(Items.STONE_SWORD)) + ")");
                            t.assertTrue(stored(level, b, x -> x.is(Items.IRON_SWORD)) == 1 && stored(level, b, x -> x.is(Items.STONE_SWORD)) == 0,
                                    "it did not leave the iron sword for the swordsman");
                            t.assertTrue(arrowsSeen(a) == 0, "precondition: it saw " + arrowsSeen(a) + " arrows in an empty storehouse");
                            foe[0] = t.track(husk(h, 9, 12));
                            fist[0] = a.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
                            hp[0] = foe[0].getHealth();
                            a.setTarget(foe[0]);
                            phase[0] = 2;
                            at[0] = now;
                        }
                    }
                    case 2 -> {
                        Husk z = foe[0];
                        hold(z, spot, false);
                        if (!stray[0] && hand.is(Items.STONE_SWORD)) {
                            // ticks of its job in the fight (the work goal can run once more after a target is set): its
                            // job must not put the bow back in its hand while it has nothing to shoot, neither in its
                            // errands (a tick that stops there, its job waiting) nor in its run
                            stray[0] = true;
                            jobWait(a, 1);
                            a.job().tick();
                            t.assertTrue(a.getMainHandItem().is(Items.STONE_SWORD) && countIn(a.inventory(), x -> x.is(Items.BOW)) == 1,
                                    "a waiting tick of its job in the fight put " + a.getMainHandItem() + " in its hand");
                            a.job().tick();
                            t.assertTrue(a.getMainHandItem().is(Items.STONE_SWORD) && countIn(a.inventory(), x -> x.is(Items.BOW)) == 1,
                                    "a tick of its job in the fight put " + a.getMainHandItem() + " in its hand");
                        }
                        if (now - at[0] >= 20) {
                            t.assertTrue(hand.is(Items.STONE_SWORD) && countIn(a.inventory(), x -> x.is(Items.BOW)) == 1,
                                    "20 ticks into a fight with no arrows it holds " + hand + " (bow in its backpack: "
                                            + countIn(a.inventory(), x -> x.is(Items.BOW)) + ")");
                        }
                        if (z.getHealth() < hp[0]) {
                            float drop = hp[0] - z.getHealth();
                            t.assertTrue(hand.is(Items.STONE_SWORD) && stray[0], "its first blow came with " + hand + " in hand");
                            t.assertTrue(drop > fist[0] + 2.0, "its first blow took " + drop + " health, a fist's (" + fist[0] + "), not a sword's");
                            z.kill();
                            phase[0] = 3;
                            at[0] = now;
                        } else {
                            t.assertTrue(now - at[0] < 300, "it landed no blow in 300 ticks, holding " + hand);
                        }
                    }
                    case 3 -> {
                        if (hand.getItem() instanceof net.minecraft.world.item.BowItem) {
                            t.assertTrue(countIn(a.inventory(), x -> x.is(Items.STONE_SWORD)) == 1, "the sword is not back in its backpack");
                            foe[0] = t.track(husk(h, 9, 12));
                            a.setTarget(foe[0]);
                            phase[0] = 4;
                            at[0] = now;
                        } else {
                            t.assertTrue(now - at[0] < 5, "its fight over, it still holds " + hand);
                        }
                    }
                    case 4 -> {
                        Husk z = foe[0];
                        hold(z, spot, true);
                        if (hand.is(Items.STONE_SWORD) && a.distanceTo(z) <= 3) {
                            GameTestBases.quiver(a, 16);
                            phase[0] = 5;
                            at[0] = now;
                        } else {
                            t.assertTrue(now - at[0] < 200, "in its second fight it holds " + hand + ", " + blocks(a.distanceTo(z)) + " blocks off");
                        }
                    }
                    case 5 -> {
                        Husk z = foe[0];
                        hold(z, spot, true);
                        t.assertTrue(a.distanceTo(z) <= 5.5 && Quiver.has(a, z), "precondition: the husk is " + blocks(a.distanceTo(z))
                                + " blocks off, arrows " + Quiver.count(a));
                        t.assertTrue(hand.is(Items.STONE_SWORD), "with an enemy " + blocks(a.distanceTo(z)) + " blocks off it put its sword away for "
                                + hand);
                        if (now - at[0] >= 30) {
                            hold(z, away, true);
                            shots.addAll(shotsOf(h, a).keySet());
                            phase[0] = 6;
                            at[0] = now;
                        }
                    }
                    case 6 -> {
                        Husk z = foe[0];
                        hold(z, away, true);
                        if (now - at[0] >= 5) {
                            t.assertTrue(hand.getItem() instanceof net.minecraft.world.item.BowItem, "with arrows and the husk "
                                    + blocks(a.distanceTo(z)) + " blocks off it still holds " + hand);
                        }
                        if (shotsOf(h, a).keySet().stream().anyMatch(u -> !shots.contains(u))) {
                            z.kill();
                            // a second swordsman waiting for a sword: were the archer to leave its sword at the unload, the
                            // storehouse could not spare it again
                            t.npc(10, 18, NpcRole.SWORDSMAN).setNoAi(true);
                            com.factionclash.work.Crafting.addAll(a.inventory(), new ItemStack(Items.STONE_BRICKS, 20));
                            com.factionclash.work.Crafting.addAll(a.inventory(), new ItemStack(Items.WOODEN_AXE));
                            a.inventory().setChanged();
                            guardState(a, "STORAGE");
                            last[0] = "STORAGE";
                            phase[0] = 7;
                            at[0] = now;
                        } else {
                            t.assertTrue(now - at[0] < 200, "it did not shoot the husk 8 blocks off within 200 ticks, holding " + hand);
                        }
                    }
                    case 7 -> {
                        if (backOnPatrol) {
                            t.assertTrue(countIn(a.inventory(), sidearm) == 1 && countIn(a.inventory(), x -> x.is(Items.STONE_SWORD)) == 1,
                                    "after an unload it carries " + countIn(a.inventory(), sidearm) + " sidearms (stone sword "
                                            + countIn(a.inventory(), x -> x.is(Items.STONE_SWORD)) + "), not its one stone sword");
                            t.assertTrue(countIn(a.inventory(), x -> x.is(Items.STONE_BRICKS) || x.is(Items.WOODEN_AXE)) == 0
                                    && stored(level, b, x -> x.is(Items.WOODEN_AXE)) == 1 && stored(level, b, x -> x.is(Items.STONE_BRICKS)) == 40,
                                    "it did not leave its cargo and the wooden axe in the storehouse");
                            t.assertTrue(stored(level, b, x -> x.is(Items.STONE_SWORD)) == 0 && stored(level, b, x -> x.is(Items.IRON_SWORD)) == 1,
                                    "the storehouse's swords changed at its unload");
                            t.assertTrue(hand.getItem() instanceof net.minecraft.world.item.BowItem, "it went to the storehouse holding " + hand);
                            t.succeed();
                        } else {
                            t.assertTrue(now - at[0] < 400, "it did not unload within 400 ticks: " + a.status());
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
     * {@code aSpentRaiderLeavesTheRaid} (arrows.md 3.3, 9.2, task T7). Two archers drafted into a raid on a far base and
     * marching, neither with an arrow (and each having seen the storehouse empty): one has no sidearm, the other a stone
     * sword in its backpack. Each fights a husk (no AI): while they fight both stay in the party (40 ticks). Once the
     * husks are dead the one with neither an arrow nor a sidearm leaves the raid at its job's next run and heads home,
     * while the one with its sword marches on with the party (40 ticks more). Neither is wounded.
     */
    @GameTest(template = "platform", timeoutTicks = 400, batch = "arrows_spent")
    public static void aSpentRaiderLeavesTheRaid(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        GameTestBases.Handle t = GameTestBases.register(h, SIDE, 4, 8, 400);
        try {
            BaseState b = t.base;
            clearChests(level, b);
            BaseState target = new BaseState();
            target.faction = FactionType.STONEGUARD;
            target.name = "Spent raider test target";
            target.center = h.absolutePos(new BlockPos(12, 2, 400)); // far: they only set out
            target.points.put(BaseState.HEART, target.center);
            t.data.addBase(target);
            t.onCleanup(() -> t.data.bases.remove(target.id));
            FactionNpc spent = t.npc(8, 12, NpcRole.ARCHER), armed = t.npc(16, 12, NpcRole.ARCHER);
            for (FactionNpc r : new FactionNpc[]{spent, armed}) {
                r.equip(new ItemStack(Items.BOW));
            }
            com.factionclash.work.Crafting.addAll(armed.inventory(), new ItemStack(Items.STONE_SWORD));
            armed.inventory().setChanged();
            FactionState f = HeroRaidGameTests.raid(t, target, spent, armed);
            for (FactionNpc r : new FactionNpc[]{spent, armed}) {
                guardState(r, "RAID_TRAVEL");
                guardSet(r, "arrowsSeen", 0);
            }
            net.minecraft.world.phys.Vec3 p1 = h.absoluteVec(new net.minecraft.world.phys.Vec3(6.5, 2, 12.5));
            net.minecraft.world.phys.Vec3 p2 = h.absoluteVec(new net.minecraft.world.phys.Vec3(18.5, 2, 12.5));
            Husk z1 = t.track(husk(h, 6, 12)), z2 = t.track(husk(h, 18, 12));
            spent.setTarget(z1);
            armed.setTarget(z2);
            int[] phase = {0};
            int[] at = {0};
            t.onEachTick(() -> {
                int now = (int) h.getTick();
                t.assertTrue(spent.getHealth() > spent.getMaxHealth() * 0.35F && armed.getHealth() > armed.getMaxHealth() * 0.35F,
                        "precondition: a raider is wounded");
                t.assertTrue(!Quiver.has(spent, null) && !Quiver.has(armed, null) && !Quiver.hasSidearm(spent) && Quiver.hasSidearm(armed),
                        "precondition: an arrow appeared, or the sidearms changed");
                switch (phase[0]) {
                    case 0 -> {
                        if (z1.isAlive()) {
                            hold(z1, p1, true);
                        }
                        if (z2.isAlive()) {
                            hold(z2, p2, true);
                        }
                        t.assertTrue(f.raiders.contains(spent.getUUID()) && f.raiders.contains(armed.getUUID()),
                                "a raider left the party in the middle of its fight");
                        t.assertTrue(spent.getTarget() == z1 && armed.getTarget() == z2, "precondition: a raider lost its target");
                        if (now >= 40) {
                            z1.kill();
                            z2.kill();
                            phase[0] = 1;
                            at[0] = now;
                        }
                    }
                    case 1 -> {
                        if (!f.raiders.contains(spent.getUUID())) {
                            t.assertTrue(guardState(spent).equals("RAID_RETURN"), "the spent raider left the party but is " + guardState(spent));
                            t.assertTrue(f.raiders.contains(armed.getUUID()), "the raider with a sword left the party too");
                            phase[0] = 2;
                            at[0] = now;
                        } else {
                            t.assertTrue(now - at[0] < 100, "the spent raider is still in the party 100 ticks after its fight: "
                                    + guardState(spent) + ", " + spent.status());
                        }
                    }
                    case 2 -> {
                        t.assertTrue(f.raiders.contains(armed.getUUID()) && !guardState(armed).equals("RAID_RETURN"),
                                "the raider with a sword left the raid: " + guardState(armed) + ", " + armed.status());
                        if (now - at[0] >= 40) {
                            t.assertTrue(guardState(armed).equals("RAID_TRAVEL"), "the raider with a sword is " + guardState(armed));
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

    // ---------------------------------------------------------------- the council's own party and the ranged hire (task T8)

    /** A member of the council test's base with no AI, of {@code level}, holding {@code weapon}. */
    private static FactionNpc soldier(GameTestBases.Handle t, int x, int z, NpcRole role, int level, net.minecraft.world.item.Item weapon) {
        FactionNpc n = KnowledgeGameTests.member(t, x, z, role);
        n.restoreProgress(level, 0, java.util.Map.of());
        n.equip(new ItemStack(weapon));
        return n;
    }

    private static boolean near(double a, double b) {
        return Math.abs(a - b) < 1e-9;
    }

    private static String names(java.util.List<FactionNpc> picks, java.util.Map<FactionNpc, String> name) {
        return picks.stream().map(n -> name.getOrDefault(n, "?")).toList().toString();
    }

    /**
     * {@code aDryArcherCountsItsSidearm} (arrows.md 6.2, 9.2, task T8): in its own council's party an archer whose arrows
     * carried plus its share of the storehouse's stock above the reserve are short of 16 counts its sidearm's tier (an
     * iron sword: 1.5), and with none its fists (1.0); with 16 it counts its bow (1.25). What anyone sees of it,
     * {@code power()} (an enemy's scout, the sightings, the garrison's {@code soldierPower}), is unchanged: its bow. The
     * stock is handed out in pick order, so the second archer does not count the arrows the first takes, and the reserve
     * is never handed out. Archers short of 16 go after the others (the order within each kept), and one that would march
     * with no arrow and no sidearm is no pick at all: it would leave the raid on its first march tick (arrows.md 13,
     * finding 5; {@code aDryArcherWithNoSidearmStaysHome}). The war council's party
     * and an operator's raid both pick that way and count that power: against an empty yard the council sends its two
     * swordsmen and its best dry archer, not its three best archers, and its plan's power is theirs by this count.
     */
    @GameTest(template = "platform", timeoutTicks = 60, batch = "arrows_party")
    public static void aDryArcherCountsItsSidearm(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        GameTestBases.Handle t = KnowledgeGameTests.base(h, 60);
        FactionState f = t.data.faction(KnowledgeGameTests.SIDE);
        KnowledgeGameTests.keepRaidState(t, f);
        try {
            BaseState b = t.base;
            clearChests(level, b);
            int reserve = FCConfig.ARROW_RESERVE.get();
            int[][] at = KnowledgeGameTests.GARRISON;
            FactionNpc s1 = soldier(t, at[0][0], at[0][1], NpcRole.SWORDSMAN, 1, Items.STONE_SWORD);
            FactionNpc s2 = soldier(t, at[1][0], at[1][1], NpcRole.SWORDSMAN, 1, Items.STONE_SWORD);
            FactionNpc iron = soldier(t, at[2][0], at[2][1], NpcRole.ARCHER, 6, Items.BOW);
            FactionNpc bare = soldier(t, at[3][0], at[3][1], NpcRole.ARCHER, 5, Items.BOW);
            FactionNpc fifteen = soldier(t, at[4][0], at[4][1], NpcRole.ARCHER, 4, Items.BOW);
            FactionNpc sixteen = soldier(t, at[5][0], at[5][1], NpcRole.ARCHER, 3, Items.BOW);
            com.factionclash.work.Crafting.addAll(iron.inventory(), new ItemStack(Items.IRON_SWORD));
            iron.inventory().setChanged();
            GameTestBases.quiver(fifteen, 15);
            GameTestBases.quiver(sixteen, 16);
            java.util.Map<FactionNpc, String> name = java.util.Map.of(s1, "s1", s2, "s2", iron, "iron", bare, "bare",
                    fifteen, "fifteen", sixteen, "sixteen");

            // what anyone sees is unchanged: the bow in its hand, whatever its arrows
            for (FactionNpc a : new FactionNpc[]{iron, bare, fifteen, sixteen}) {
                t.assertTrue(near(KnowledgeGameTests.power(a), 1.25), name.get(a) + "'s power() reads " + KnowledgeGameTests.power(a)
                        + ", not its bow's 1.25 (it must not read its arrows or its sidearm)");
            }
            // in its own party, with nothing from the storehouse
            t.assertTrue(near(com.factionclash.campaign.FactionDirector.partyPower(iron, 0), 1.5),
                    "a dry archer with an iron sword counts " + com.factionclash.campaign.FactionDirector.partyPower(iron, 0) + ", not 1.5");
            t.assertTrue(near(com.factionclash.campaign.FactionDirector.partyPower(bare, 0), 1.0),
                    "a dry archer with no sidearm counts " + com.factionclash.campaign.FactionDirector.partyPower(bare, 0) + ", not its fists' 1.0");
            t.assertTrue(near(com.factionclash.campaign.FactionDirector.partyPower(fifteen, 0), 1.0)
                            && near(com.factionclash.campaign.FactionDirector.partyPower(fifteen, 1), 1.25),
                    "15 arrows count as dry, 15 and a share of 1 as its bow: " + com.factionclash.campaign.FactionDirector.partyPower(fifteen, 0)
                            + " / " + com.factionclash.campaign.FactionDirector.partyPower(fifteen, 1));
            t.assertTrue(near(com.factionclash.campaign.FactionDirector.partyPower(sixteen, 0), 1.25),
                    "16 arrows carried count as its bow: " + com.factionclash.campaign.FactionDirector.partyPower(sixteen, 0));
            t.assertTrue(near(com.factionclash.campaign.FactionDirector.partyPower(s1, 0), KnowledgeGameTests.power(s1)),
                    "a swordsman's party power is its power()");

            // the stock above the reserve, handed out in pick order: 20 to the first archer, none to the second
            FactionStorage.insert(level, b, new ItemStack(Items.ARROW, 64));
            FactionStorage.insert(level, b, new ItemStack(Items.ARROW, reserve + 20 - 64));
            t.assertTrue(Logistics.storedArrows(level, b) == reserve + 20, "precondition: the storehouse holds " + Logistics.storedArrows(level, b));
            var p = com.factionclash.campaign.FactionDirector.party(level, b, java.util.List.of(bare, s1, iron));
            t.assertTrue(p.picks().equals(java.util.List.of(iron, s1)) && java.util.Arrays.equals(p.shares(), new int[]{20, 0}),
                    "the first archer takes the 20 above the reserve and counts its bow, the second gets none and, with no sidearm, "
                            + "stays home: " + names(p.picks(), name) + " " + java.util.Arrays.toString(p.shares()));
            t.assertTrue(near(p.power(2), 1.25 + KnowledgeGameTests.power(s1)), "the party's power: " + p.power(2));

            // with no stock: every archer short of 16 after the others, each group in its order (level, then armour)
            clearChests(level, b);
            p = com.factionclash.campaign.FactionDirector.party(level, b, java.util.List.of(iron, bare, fifteen, sixteen, s1, s2));
            t.assertTrue(p.picks().equals(java.util.List.of(sixteen, s1, s2, iron, fifteen)),
                    "the pick order: " + names(p.picks(), name));

            // the war council and an operator's raid: sixteen's arrows gone, four dry archers above two swordsmen
            sixteen.inventory().clearContent();
            sixteen.inventory().setChanged();
            long now = level.getGameTime();
            int interval = FCConfig.RAID_INTERVAL_TICKS.get();
            t.data.startedAt = now - interval - 1;
            f.lastRaidAt = now - interval - 1;
            BaseState enemy = KnowledgeGameTests.enemyBase(t, KnowledgeGameTests.ENEMY, b.center.offset(0, 0, 200));
            KnowledgeGameTests.deliverRecon(t, f, enemy, KnowledgeGameTests.counted(0, 0, now, java.util.Map.of()), now);
            double expected = KnowledgeGameTests.power(s1) + KnowledgeGameTests.power(s2) + 1.5;
            java.util.Set<java.util.UUID> party = java.util.Set.of(s1.getUUID(), s2.getUUID(), iron.getUUID());
            KnowledgeGameTests.raids(t, f, now + 1);
            var plan = com.factionclash.campaign.FactionDirector.LAST_PLAN.get(f.type);
            t.assertTrue(f.raidTarget == enemy.id && new java.util.HashSet<>(f.raiders).equals(party),
                    "the council should send the swordsmen and the dry archer with a sword (target " + f.raidTarget + ", raiders "
                            + f.raiders.stream().map(u -> u.equals(s1.getUUID()) ? "s1" : u.equals(s2.getUUID()) ? "s2"
                            : u.equals(iron.getUUID()) ? "iron" : u.equals(bare.getUUID()) ? "bare" : u.equals(fifteen.getUUID()) ? "fifteen"
                            : "sixteen").toList() + "): " + com.factionclash.campaign.FactionDirector.LAST_COUNCIL.get(f.type));
            t.assertTrue(plan != null && !plan.byOrder() && near(plan.partyPower(), expected),
                    "the council's party power: " + (plan == null ? null : plan.partyPower()) + ", not " + expected);
            f.raidTarget = -1;
            f.raiders.clear();
            f.lastParty.clear();
            // the operator's raid goes from the faction's first standing settlement: a test base of this side that an
            // earlier test of the run left standing (one that ended without its cleanup) is set aside for the call
            java.util.Map<Integer, BaseState> others = new java.util.LinkedHashMap<>();
            t.data.bases.values().stream().filter(o -> o != b && o.faction == f.type && !o.destroyed && o.isSettlement())
                    .forEach(o -> others.put(o.id, o));
            String done;
            if (!others.isEmpty()) {
                FactionClash.LOGGER.info("GAMETEST aDryArcherCountsItsSidearm: {} settlements left standing set aside: {}", f.type.displayName,
                        others.keySet());
            }
            try {
                others.keySet().forEach(t.data.bases::remove);
                done = com.factionclash.campaign.FactionDirector.forceRaid(level, t.data, f, enemy);
            } finally {
                t.data.bases.putAll(others);
            }
            plan = com.factionclash.campaign.FactionDirector.LAST_PLAN.get(f.type);
            t.assertTrue(f.raidTarget == enemy.id && new java.util.HashSet<>(f.raiders).equals(party),
                    "the operator's raid should pick as the council does: " + done + " (set aside: " + others.keySet() + ")");
            t.assertTrue(plan != null && plan.byOrder() && near(plan.partyPower(), expected),
                    "the operator's raid's party power: " + (plan == null ? null : plan.partyPower()) + ", not " + expected);
            t.succeed();
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    /**
     * {@code noRangedHireWithoutAQuiver} (arrows.md 6.3, 9.2, task T8): with beds, food, a bow and a ranged place free
     * (two swordsmen and one archer), the director wants a ranged soldier only when the storehouse holds a quiver after
     * the recruit's bill, 49 arrows: at 48 it wants a melee one for "garrison growth". The arrows carried by a member at
     * home are the base's but not the storehouse's (48 stored and 48 in the archer's backpack: still melee), and an arrow
     * no archer shoots is no stock (49 Healing arrows: melee).
     */
    @GameTest(template = "platform", timeoutTicks = 60, batch = "arrows_hire")
    public static void noRangedHireWithoutAQuiver(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        GameTestBases.Handle t = GameTestBases.register(h, SIDE, 4, 8, 60);
        try {
            BaseState b = t.base;
            clearChests(level, b);
            int quiver = FCConfig.QUIVER_ARROWS.get();
            t.npc(10, 10, NpcRole.SWORDSMAN).setNoAi(true);
            t.npc(14, 10, NpcRole.SWORDSMAN).setNoAi(true);
            FactionNpc archer = t.npc(12, 12, NpcRole.ARCHER);
            archer.setNoAi(true);
            for (int i = 0; i < 8; i++) {
                b.beds.add(b.center.offset(i - 4, 0, 6));
            }
            FactionStorage.insert(level, b, new ItemStack(Items.BREAD, 64));
            FactionStorage.insert(level, b, new ItemStack(Items.BOW));
            t.assertTrue(com.factionclash.campaign.Recruitment.storedFoodValue(level, b) >= FCConfig.RECRUIT_FOOD_VALUE.get() * 3,
                    "precondition: food for a recruit");
            long members = t.data.faction(SIDE).roster.values().stream().filter(r -> r.baseId == b.id).count();
            t.assertTrue(members == 3, "precondition: the base's roster holds " + members + " members, not its 3");
            long now = level.getGameTime();
            java.util.function.Supplier<String> hire = () -> {
                for (var need : com.factionclash.campaign.FactionDirector.needs(level, t.data, b, now)) {
                    if (need.reason().equals("ranged support") || need.reason().equals("garrison growth")) {
                        return need.reason();
                    }
                }
                return "none";
            };
            FactionStorage.insert(level, b, new ItemStack(Items.ARROW, quiver));
            t.assertTrue(hire.get().equals("garrison growth"), "with " + quiver + " arrows stored the soldier wanted is " + hire.get());
            FactionStorage.insert(level, b, new ItemStack(Items.ARROW, 1));
            t.assertTrue(hire.get().equals("ranged support"), "with " + (quiver + 1) + " arrows stored the soldier wanted is " + hire.get());

            // the arrows a member at home carries are not in the storehouse
            clearChests(level, b);
            FactionStorage.insert(level, b, new ItemStack(Items.BREAD, 64));
            FactionStorage.insert(level, b, new ItemStack(Items.BOW));
            FactionStorage.insert(level, b, new ItemStack(Items.ARROW, quiver));
            GameTestBases.quiver(archer, quiver);
            t.assertTrue(Logistics.carriedArrowsAtHome(level, t.data, b) == quiver, "precondition: the archer at home carries "
                    + Logistics.carriedArrowsAtHome(level, t.data, b));
            t.assertTrue(hire.get().equals("garrison growth"), "with " + quiver + " stored and " + quiver
                    + " carried at home the soldier wanted is " + hire.get());

            // arrows no archer shoots are no stock
            clearChests(level, b);
            archer.inventory().clearContent();
            FactionStorage.insert(level, b, new ItemStack(Items.BREAD, 64));
            FactionStorage.insert(level, b, new ItemStack(Items.BOW));
            FactionStorage.insert(level, b, PotionContents.createItemStack(Items.TIPPED_ARROW, Potions.HEALING).copyWithCount(quiver + 1));
            t.assertTrue(hire.get().equals("garrison growth"), (quiver + 1) + " Healing arrows made the soldier wanted " + hire.get());
            t.succeed();
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    // ---- task T10: feathers, the pen's chickens (arrows.md 5.3) ----

    private static final int PEN_TIMEOUT = 3000;

    /** Raw chicken or feathers anywhere: in the butcher's backpack, in the storehouse, or lying on the field. */
    private static int penHaul(ServerLevel level, BaseState b, FactionNpc butcher, AABB field, net.minecraft.world.item.Item item) {
        int n = countIn(butcher.inventory(), s -> s.is(item)) + stored(level, b, s -> s.is(item));
        for (net.minecraft.world.entity.item.ItemEntity e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, field,
                e -> e.isAlive() && e.getItem().is(item))) {
            n += e.getItem().getCount();
        }
        return n;
    }

    private static java.lang.reflect.Method carerMethod(String name) {
        try {
            var m = com.factionclash.work.AnimalCarerJob.class.getDeclaredMethod(name, com.factionclash.campaign.WorkplaceState.class);
            m.setAccessible(true);
            return m;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Object call(java.lang.reflect.Method m, Object job, com.factionclash.campaign.WorkplaceState pen) {
        try {
            return m.invoke(job, pen);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * {@code theStartingPenHasChickensAndTheButcherCullsThem} (arrows.md 5.3, 9.2, task T10). The starting pen's
     * animals ({@link BaseBuilder#spawnAnimals}) are 2 cows, 2 pigs and 2 chickens. A settlement of an older save (its
     * starter supplies granted, the {@code chickensGranted} key absent from its saved tag) whose pen holds no chicken
     * gets 2 on the director's pass and none at the next pass; the grant survives a save, so a pen emptied since gets no
     * second pair; one whose pen keeps a chicken already gets the flag only, and a destroyed one nothing. The animal
     * carer lures an escaped hen back to a pen with no chicken, and breeds chickens up to 16 (with 8 adult hens and
     * seeds it breeds, with 16 it does not; cows still stop at 8). In a pen of 13 adult hens the butcher culls 9, down
     * to the 4 it keeps: 9 raw chicken, and feathers (none from 9 culls is 3^-9).
     */
    @GameTest(template = "platform", timeoutTicks = PEN_TIMEOUT, batch = "arrows_pen")
    public static void theStartingPenHasChickensAndTheButcherCullsThem(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        GameTestBases.Handle t = GameTestBases.register(h, SIDE, 4, 12, PEN_TIMEOUT);
        AABB field = new AABB(net.minecraft.world.phys.Vec3.atLowerCornerOf(h.absolutePos(new BlockPos(0, 1, 0))),
                net.minecraft.world.phys.Vec3.atLowerCornerOf(h.absolutePos(new BlockPos(24, 8, 24))));
        try {
            // the starting pen: 2 cows, 2 pigs and 2 chickens
            java.util.Set<java.util.UUID> before = new java.util.HashSet<>();
            level.getEntitiesOfClass(net.minecraft.world.entity.animal.Animal.class, field, a -> true).forEach(a -> before.add(a.getUUID()));
            BaseBuilder.spawnAnimals(level, h.absolutePos(new BlockPos(14, 2, 15)));
            java.util.List<net.minecraft.world.entity.animal.Animal> starting = level.getEntitiesOfClass(net.minecraft.world.entity.animal.Animal.class,
                    field, a -> !before.contains(a.getUUID()));
            starting.forEach(t::track);
            java.util.function.Function<EntityType<?>, Long> ofType = type -> starting.stream().filter(a -> a.getType() == type).count();
            t.assertTrue(starting.size() == 6 && ofType.apply(EntityType.CHICKEN) == 2 && ofType.apply(EntityType.COW) == 2
                            && ofType.apply(EntityType.PIG) == 2 && starting.stream().allMatch(net.minecraft.world.entity.Mob::isPersistenceRequired),
                    "the starting pen's animals: " + starting.stream().map(a -> a.getType().toShortString()).toList());
            starting.forEach(net.minecraft.world.entity.Entity::discard);

            // a pen: fences round a 9 x 5 inside, its gate on the north side
            java.util.List<BlockPos> fence = CombatReachGameTests.pen(h, 9, 12, 19, 18, 14);
            t.onCleanup(() -> fence.forEach(p -> h.setBlock(p, net.minecraft.world.level.block.Blocks.AIR)));
            com.factionclash.campaign.WorkplaceState pen = new com.factionclash.campaign.WorkplaceState();
            pen.type = com.factionclash.campaign.WorkplaceState.Type.PEN;
            pen.origin = h.absolutePos(new BlockPos(14, 2, 15));
            pen.extent = h.absolutePos(new BlockPos(14, 2, 12));
            t.addWorkplace(pen);
            AABB inside = com.factionclash.work.PenJob.interior(pen).inflate(0.5);
            java.util.function.Supplier<java.util.List<net.minecraft.world.entity.animal.Chicken>> hensIn = () -> level.getEntitiesOfClass(
                    net.minecraft.world.entity.animal.Chicken.class, inside, LivingEntity::isAlive);
            t.assertTrue(hensIn.get().isEmpty(), "precondition: a chicken is already in the pen");

            // an older save: its starter supplies granted before the pen had chickens, the key absent from its tag
            var registries = level.registryAccess();
            t.base.starterGranted = true;
            CompoundTag tag = t.base.save(registries);
            tag.remove("chickensGranted");
            BaseState old = BaseState.load(tag, registries);
            t.assertTrue(old.starterGranted && !old.chickensGranted, "an older save's settlement loads with chickensGranted " + old.chickensGranted);
            t.data.bases.put(old.id, old);
            BaseBuilder.starterChickens(level, t.data, old);
            java.util.List<net.minecraft.world.entity.animal.Chicken> pair = hensIn.get();
            pair.forEach(t::track);
            t.assertTrue(pair.size() == 2 && old.chickensGranted, "the director's pass put " + pair.size() + " chickens in an older save's empty pen"
                    + " (granted " + old.chickensGranted + "), not 2");
            BaseBuilder.starterChickens(level, t.data, old);
            t.assertTrue(hensIn.get().size() == 2, "the next pass put more chickens in: " + hensIn.get().size());
            BaseState saved = reload(t, old);
            t.assertTrue(saved.chickensGranted, "the grant did not survive a save");
            pair.forEach(net.minecraft.world.entity.Entity::discard);
            BaseBuilder.starterChickens(level, t.data, saved);
            t.assertTrue(hensIn.get().isEmpty(), "a pen emptied since its grant got another pair: " + hensIn.get().size());
            // a pen that keeps a chicken already: the flag only; a destroyed settlement: nothing
            saved.chickensGranted = false;
            net.minecraft.world.entity.animal.Chicken own = t.track(h.spawn(EntityType.CHICKEN, new BlockPos(12, 2, 16)));
            BaseBuilder.starterChickens(level, t.data, saved);
            t.assertTrue(saved.chickensGranted && hensIn.get().size() == 1, "a pen with a chicken: granted " + saved.chickensGranted
                    + ", " + hensIn.get().size() + " chickens in it");
            own.discard();
            saved.chickensGranted = false;
            saved.destroyed = true;
            BaseBuilder.starterChickens(level, t.data, saved);
            t.assertTrue(!saved.chickensGranted && hensIn.get().isEmpty(), "a destroyed settlement got chickens");
            // the jobs below run on the handle's own base (test-sized: a reloaded copy is not), every grant marked done
            t.data.bases.put(t.base.id, t.base);
            t.base.chickensGranted = true;
            t.base.arrowsGranted = true;
            t.base.arrowsOwed = 0;

            // the carer: an escaped hen is lured back to a pen with no chicken; chickens are bred up to 16, cows to 8
            t.assertTrue(com.factionclash.work.AnimalCarerJob.cap(EntityType.CHICKEN) == 16 && com.factionclash.work.AnimalCarerJob.cap(EntityType.COW) == 8,
                    "the carer's caps: chickens " + com.factionclash.work.AnimalCarerJob.cap(EntityType.CHICKEN) + ", cows "
                            + com.factionclash.work.AnimalCarerJob.cap(EntityType.COW));
            FactionNpc carer = t.npc(3, 20, NpcRole.ANIMAL_CARER);
            carer.setNoAi(true);
            carer.inventory().setItem(0, new ItemStack(Items.WHEAT_SEEDS, 16));
            Object job = carer.job();
            t.assertTrue(job instanceof com.factionclash.work.AnimalCarerJob, "the carer's job is " + job);
            var findStray = carerMethod("findStray");
            var chooseTask = carerMethod("chooseTask");
            net.minecraft.world.entity.animal.Chicken stray = t.track(h.spawn(EntityType.CHICKEN, new BlockPos(14, 2, 9)));
            stray.setNoAi(true);
            Object lured = call(findStray, job, pen);
            t.assertTrue(lured == stray, "an escaped hen of a pen with no chicken is not lured back (found " + lured + ")");
            stray.discard();
            java.util.List<net.minecraft.world.entity.animal.Chicken> flock = new java.util.ArrayList<>();
            for (int i = 0; i < 16; i++) {
                net.minecraft.world.entity.animal.Chicken c = t.track(h.spawn(EntityType.CHICKEN, new BlockPos(10 + i % 9, 2, 14 + i / 9)));
                c.setNoAi(true);
                flock.add(c);
                if (flock.size() == 8) {
                    Object task = call(chooseTask, job, pen);
                    t.assertTrue(task instanceof net.minecraft.world.entity.animal.Chicken, "with 8 hens and seeds the carer does not breed them ("
                            + task + ")");
                }
            }
            Object full = call(chooseTask, job, pen);
            t.assertTrue(full == null, "with 16 chickens the carer still has a task: " + full);
            flock.forEach(net.minecraft.world.entity.Entity::discard);
            carer.discard();

            // the butcher: 13 adult hens, 4 kept for breeding, 9 culled
            java.util.List<net.minecraft.world.entity.animal.Chicken> hens = new java.util.ArrayList<>();
            for (int i = 0; i < 13; i++) {
                net.minecraft.world.entity.animal.Chicken c = t.track(h.spawn(EntityType.CHICKEN, new BlockPos(10 + i % 9, 2, 16 + i / 9)));
                c.setNoAi(true); // they stay where they are put, away from the gate
                hens.add(c);
            }
            t.assertTrue(hensIn.get().size() == 13, "precondition: " + hensIn.get().size() + " hens in the pen, not 13");
            FactionNpc butcher = t.npc(6, 8, NpcRole.BUTCHER);
            butcher.equip(new ItemStack(Items.STONE_SWORD));
            int keep = com.factionclash.work.ButcherJob.BREEDING_STOCK;
            int culls = hens.size() - keep;
            long[] doneAt = {-1};
            h.runAtTickTime(PEN_TIMEOUT - 5, () -> t.fail("the butcher culled " + hens.stream().filter(c -> !c.isAlive()).count() + " of "
                    + culls + " hens in time: " + butcher.status() + " at " + h.relativePos(butcher.blockPosition()).toShortString()));
            t.onEachTick(() -> {
                long dead = hens.stream().filter(c -> !c.isAlive()).count();
                t.assertTrue(dead <= culls, "the butcher culled into the breeding stock: " + dead + " of 13 hens dead");
                if (doneAt[0] < 0 && dead == culls) {
                    doneAt[0] = h.getTick();
                }
                if (doneAt[0] >= 0 && h.getTick() >= doneAt[0] + 100) {
                    BaseState home = t.base;
                    int meat = penHaul(level, home, butcher, field, Items.CHICKEN);
                    int feathers = penHaul(level, home, butcher, field, Items.FEATHER);
                    t.assertTrue(hens.stream().filter(LivingEntity::isAlive).count() == keep, "the breeding stock left: "
                            + hens.stream().filter(LivingEntity::isAlive).count());
                    t.assertTrue(meat == culls, "raw chicken from " + culls + " culls: " + meat);
                    t.assertTrue(feathers >= 1, "no feather from " + culls + " culls");
                    FactionClash.LOGGER.info("GAMETEST the butcher culled {} hens by tick {}: {} raw chicken, {} feathers", culls, doneAt[0], meat, feathers);
                    t.succeed();
                }
            });
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    // ---- task T9: the blacksmith fletches and digs flint (arrows.md 5.1) ----

    /** The blacksmith's plan as it stands now ({@code planOrders}, read as the existing blacksmith tests read it). */
    @SuppressWarnings("unchecked")
    private static java.util.List<com.factionclash.work.BlacksmithJob.Order> smithPlan(FactionNpc smith) {
        try {
            java.lang.reflect.Method plan = com.factionclash.work.BlacksmithJob.class.getDeclaredMethod("planOrders");
            plan.setAccessible(true);
            return (java.util.List<com.factionclash.work.BlacksmithJob.Order>) plan.invoke(smith.job());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** The crafts the blacksmith's plan orders now for {@code reason}. */
    private static int ordered(FactionNpc smith, String reason) {
        return smithPlan(smith).stream().filter(o -> o.reason().equals(reason)).mapToInt(com.factionclash.work.BlacksmithJob.Order::times).sum();
    }

    /** The reasons of the plan's orders, in the plan's order. */
    private static java.util.List<String> reasons(FactionNpc smith) {
        return smithPlan(smith).stream().map(com.factionclash.work.BlacksmithJob.Order::reason).toList();
    }

    private static ItemStack enchanted(ServerLevel level, net.minecraft.world.item.Item item,
                                       net.minecraft.resources.ResourceKey<net.minecraft.world.item.enchantment.Enchantment> key, int lvl) {
        ItemStack s = new ItemStack(item);
        s.enchant(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key), lvl);
        return s;
    }

    private static final int FLETCH_TIMEOUT = 1600;

    /**
     * {@code theBlacksmithFletches} (arrows.md 5.1, 6.1, 6.10, 9.2, task T9). The shortage line says "the blacksmith
     * fletches" once the base has a blacksmith. With 10 arrows, 4 flint, 4 feathers and sticks stored the plan holds
     * "arrows for the archers" for 4 crafts (2 with 2 flint). The base's arrows are the storehouse's and the quivers of
     * its members at home: with an archer's 48 at home and the target less 48 stored there is no order, one arrow fewer
     * stored and there is one craft. The order comes after the soldiers' swords, and ahead of them while the base's
     * {@code ARROWS} shortage is on. "Sidearms for the archers" makes a stone sword for an archer at home with none, none
     * while a sword is spare in the storehouse, one again when a swordsman at home with no sword waits for that one, none
     * for an archer that carries an axe. Then the blacksmith works: it forges the 4 crafts and the stone sword from
     * exactly the 5 sticks stored (each order gets its share of an input two orders share) and delivers 16 more arrows
     * and the sword to the storehouse; its faction counts 16 arrows crafted.
     */
    @GameTest(template = "platform", timeoutTicks = FLETCH_TIMEOUT, batch = "arrows_fletch")
    public static void theBlacksmithFletches(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        GameTestBases.Handle t = GameTestBases.register(h, SIDE, 4, 8, FLETCH_TIMEOUT);
        try {
            BaseState b = t.base;
            clearChests(level, b);
            b.points.put(BaseState.WORKSHOP_STAND, h.absolutePos(new BlockPos(10, 2, 5)));
            b.points.put(BaseState.ANVIL, h.absolutePos(new BlockPos(10, 2, 7)));
            int target = Logistics.arrowTarget();
            String arrowsFor = com.factionclash.work.BlacksmithJob.ARROW_ORDER, sidearmsFor = com.factionclash.work.BlacksmithJob.SIDEARM_ORDER;

            // the shortage line: "the blacksmith fletches" with a blacksmith at the base and flint and feathers stored only
            // (what it lacks otherwise: theShortageLineSaysWhatTheBaseCanDo)
            String alone = Logistics.arrowShortage(level, t.data, b);
            t.assertTrue(!alone.contains("the blacksmith"), "the shortage line of a base with no blacksmith: " + alone);
            FactionNpc smith = t.npc(6, 6, NpcRole.BLACKSMITH);
            smith.setNoAi(true);
            String withSmith = Logistics.arrowShortage(level, t.data, b);
            t.assertTrue(withSmith.endsWith(" - the blacksmith has no feathers and no flint or gravel to fletch with"),
                    "the shortage line of a base with a blacksmith and nothing to fletch with: " + withSmith);

            // 10 arrows, 4 flint, 4 feathers and sticks: 4 crafts; with 2 flint, 2
            FactionStorage.insert(level, b, new ItemStack(Items.ARROW, 10));
            FactionStorage.insert(level, b, new ItemStack(Items.FLINT, 4));
            FactionStorage.insert(level, b, new ItemStack(Items.FEATHER, 4));
            FactionStorage.insert(level, b, new ItemStack(Items.STICK, 8));
            withSmith = Logistics.arrowShortage(level, t.data, b);
            t.assertTrue(withSmith.endsWith(" - the blacksmith fletches"), "the shortage line of a base with a blacksmith, flint and feathers: "
                    + withSmith);
            t.assertTrue(ordered(smith, arrowsFor) == 4, "10 arrows stored, 4 flint, 4 feathers: " + ordered(smith, arrowsFor)
                    + " crafts, not 4 (" + reasons(smith) + ")");
            FactionStorage.extract(level, b, s -> s.is(Items.FLINT), 2);
            t.assertTrue(ordered(smith, arrowsFor) == 2, "with 2 flint: " + ordered(smith, arrowsFor) + " crafts");
            FactionStorage.insert(level, b, new ItemStack(Items.FLINT, 2));

            // the base's arrows: the storehouse's and an archer's quiver at home
            FactionNpc archer = t.npc(12, 12, NpcRole.ARCHER);
            archer.setNoAi(true);
            int quiver = FCConfig.QUIVER_ARROWS.get();
            GameTestBases.quiver(archer, quiver);
            for (int left = target - quiver - 10; left > 0; left -= 64) {
                FactionStorage.insert(level, b, new ItemStack(Items.ARROW, Math.min(64, left)));
            }
            int baseArrows = Logistics.measure(level, t.data, b, Logistics.Resource.ARROWS);
            t.assertTrue(baseArrows == target, "precondition: the base's arrows are " + baseArrows + " (stored " + Logistics.storedArrows(level, b)
                    + ", carried at home " + Logistics.carriedArrowsAtHome(level, t.data, b) + "), not the target " + target);
            t.assertTrue(ordered(smith, arrowsFor) == 0, (target - quiver) + " stored and " + quiver + " in a quiver at home (the target "
                    + target + "): " + ordered(smith, arrowsFor) + " crafts");
            FactionStorage.extract(level, b, Logistics::isArrow, 1);
            t.assertTrue(ordered(smith, arrowsFor) == 1, "one arrow short of the target: " + ordered(smith, arrowsFor) + " crafts, not 1");

            // its place: after the soldiers' swords, ahead of them while the ARROWS shortage is on
            clearChests(level, b);
            FactionStorage.insert(level, b, new ItemStack(Items.ARROW, 10));
            FactionStorage.insert(level, b, new ItemStack(Items.FLINT, 4));
            FactionStorage.insert(level, b, new ItemStack(Items.FEATHER, 4));
            FactionStorage.insert(level, b, new ItemStack(Items.STICK, 8));
            FactionStorage.insert(level, b, new ItemStack(Items.IRON_INGOT, 2));
            FactionNpc swordsman = t.npc(14, 10, NpcRole.SWORDSMAN);
            swordsman.setNoAi(true);
            swordsman.equip(new ItemStack(Items.STONE_SWORD));
            java.util.List<String> calm = reasons(smith);
            t.assertTrue(calm.contains("soldier swords") && calm.contains(arrowsFor) && calm.indexOf("soldier swords") < calm.indexOf(arrowsFor),
                    "the plan without a shortage: " + calm);
            b.shortages.add(Logistics.Resource.ARROWS.name());
            java.util.List<String> shortOf = reasons(smith);
            t.assertTrue(shortOf.contains("soldier swords") && shortOf.contains(arrowsFor) && shortOf.indexOf(arrowsFor) < shortOf.indexOf("soldier swords"),
                    "the plan while the base is short of arrows: " + shortOf);
            b.shortages.remove(Logistics.Resource.ARROWS.name());

            // sidearms: a stone sword for an archer at home with none, less the spare ones stored
            FactionStorage.insert(level, b, new ItemStack(Items.COBBLESTONE, 4));
            t.assertTrue(ordered(smith, sidearmsFor) == 1, "an archer at home with no sidearm: " + ordered(smith, sidearmsFor) + " stone swords");
            FactionStorage.insert(level, b, new ItemStack(Items.STONE_SWORD));
            t.assertTrue(ordered(smith, sidearmsFor) == 0, "a spare sword stored: " + ordered(smith, sidearmsFor) + " stone swords");
            swordsman.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            t.assertTrue(ordered(smith, sidearmsFor) == 1, "the stored sword waited for by a swordsman at home with none: "
                    + ordered(smith, sidearmsFor) + " stone swords");
            com.factionclash.work.Crafting.addAll(archer.inventory(), new ItemStack(Items.WOODEN_AXE));
            t.assertTrue(ordered(smith, sidearmsFor) == 0, "an archer with an axe: " + ordered(smith, sidearmsFor) + " stone swords");

            // the blacksmith at work: 4 crafts of arrows and a stone sword from exactly the 5 sticks stored
            swordsman.discard();
            archer.inventory().clearContent();
            archer.inventory().setChanged();
            clearChests(level, b);
            FactionStorage.insert(level, b, new ItemStack(Items.ARROW, 10));
            FactionStorage.insert(level, b, new ItemStack(Items.FLINT, 4));
            FactionStorage.insert(level, b, new ItemStack(Items.FEATHER, 4));
            FactionStorage.insert(level, b, new ItemStack(Items.STICK, 5));
            FactionStorage.insert(level, b, new ItemStack(Items.COBBLESTONE, 2));
            java.util.List<String> plan = reasons(smith);
            t.assertTrue(plan.equals(java.util.List.of(arrowsFor, sidearmsFor)) && ordered(smith, arrowsFor) == 4 && ordered(smith, sidearmsFor) == 1,
                    "precondition: the plan is " + smithPlan(smith).stream().map(o -> o.times() + "x " + o.reason()).toList());
            int craftedBefore = stat(t, FactionState.ArrowStat.CRAFTED);
            smith.setNoAi(false);
            h.runAtTickTime(FLETCH_TIMEOUT - 5, () -> t.fail("the blacksmith delivered " + stored(level, b, s -> s.is(Items.ARROW))
                    + " arrows and " + stored(level, b, s -> s.is(Items.STONE_SWORD)) + " stone swords, not 26 and 1: " + smith.status()));
            t.onEachTick(() -> {
                int arrows = stored(level, b, s -> s.is(Items.ARROW));
                t.assertTrue(arrows <= 26, arrows + " arrows in the storehouse, more than the 26 there should be");
                // one gather takes both orders' sticks (4 for the arrows, 1 for the sword) before it leaves the storehouse
                int sticksLeft = stored(level, b, s -> s.is(Items.STICK));
                t.assertTrue(com.factionclash.work.Inv.count(smith.inventory(), s -> s.is(Items.FLINT)) == 0 || sticksLeft == 0,
                        "the blacksmith left with the flint and " + sticksLeft + " sticks still stored");
                if (arrows == 26 && stored(level, b, s -> s.is(Items.STONE_SWORD)) == 1) {
                    int crafted = stat(t, FactionState.ArrowStat.CRAFTED) - craftedBefore;
                    t.assertTrue(crafted == 16, "16 arrows crafted, counted " + crafted);
                    t.assertTrue(stored(level, b, s -> s.is(Items.FLINT) || s.is(Items.FEATHER) || s.is(Items.STICK) || s.is(Items.COBBLESTONE)) == 0,
                            "inputs left in the storehouse");
                    FactionClash.LOGGER.info("GAMETEST the blacksmith fletched 16 arrows and forged a sidearm by tick {}", h.getTick());
                    t.succeed();
                }
            });
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    private static final int FLINT_TIMEOUT = 1600;

    /** {@code BlacksmithJob.flintSpot} (package-private): where a blacksmith whose body is {@code body} digs flint. */
    private static BlockPos flintSpotOf(ServerLevel level, BlockPos stand, AABB body) {
        try {
            java.lang.reflect.Method m = com.factionclash.work.BlacksmithJob.class.getDeclaredMethod("flintSpot", ServerLevel.class, BlockPos.class, AABB.class);
            m.setAccessible(true);
            return (BlockPos) m.invoke(null, level, stand, body);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Calls a private no-argument method of a blacksmith's job (its AI off), as one tick of that state would. */
    private static Object smithCall(FactionNpc smith, String method) {
        try {
            java.lang.reflect.Method m = com.factionclash.work.BlacksmithJob.class.getDeclaredMethod(method);
            m.setAccessible(true);
            return m.invoke(smith.job());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static long smithLong(FactionNpc smith, String field) {
        try {
            java.lang.reflect.Field f = com.factionclash.work.BlacksmithJob.class.getDeclaredField(field);
            f.setAccessible(true);
            return f.getLong(smith.job());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * {@code theBlacksmithDigsFlintFromGravel} (arrows.md 5.1, 9.2, task T9). The shovel it takes: never a Silk Touch one
     * (gravel dug with it drops itself), the most Fortune first; a builder at home with no shovel takes the best one by
     * its own rule first, so with only a Fortune III shovel stored there is none for flint until the builder has one, and
     * with a Fortune III diamond shovel and a plain iron one the blacksmith gets the plain one. At work: with 6 gravel,
     * 5 feathers and 1 flint stored (no sticks: nothing to craft), a Fortune III iron shovel and a plain diamond one for
     * the builder, and a gravel block left at its spot by a session cut short, it takes 4 gravel (as much as brings the
     * flint up to the feathers) and the Fortune shovel, digs the block left first, then places and digs its 4 at the spot
     * beside the workshop stand: 5 flint (Fortune III: every dig gives one) back in the storehouse with the shovel, 2
     * gravel left there, the spot clear, the diamond shovel untouched.
     */
    @GameTest(template = "platform", timeoutTicks = FLINT_TIMEOUT, batch = "arrows_flint")
    public static void theBlacksmithDigsFlintFromGravel(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        GameTestBases.Handle t = GameTestBases.register(h, SIDE, 4, 8, FLINT_TIMEOUT);
        BlockPos standRel = new BlockPos(14, 2, 14);
        java.util.List<BlockPos> cells = new java.util.ArrayList<>();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                cells.add(standRel.offset(dx, 0, dz));
                cells.add(standRel.offset(dx, 1, dz));
            }
        }
        try {
            cells.forEach(p -> h.setBlock(p, net.minecraft.world.level.block.Blocks.AIR));
            t.onCleanup(() -> cells.forEach(p -> h.setBlock(p, net.minecraft.world.level.block.Blocks.AIR)));
            BaseState b = t.base;
            clearChests(level, b);
            BlockPos stand = h.absolutePos(standRel);
            b.points.put(BaseState.WORKSHOP_STAND, stand);
            b.points.put(BaseState.ANVIL, h.absolutePos(new BlockPos(14, 2, 17)));
            java.util.function.Supplier<ItemStack> pick = () -> com.factionclash.work.BlacksmithJob.flintShovel(level, t.data, b);
            java.util.function.Function<ItemStack, String> name = s -> s.isEmpty() ? "none"
                    : s.getHoverName().getString() + " (Fortune " + com.factionclash.work.BlacksmithJob.fortune(s) + ")";

            // never a Silk Touch shovel
            FactionStorage.insert(level, b, enchanted(level, Items.DIAMOND_SHOVEL, Enchantments.SILK_TOUCH, 1));
            t.assertTrue(pick.get().isEmpty(), "a Silk Touch shovel taken for flint: " + name.apply(pick.get()));
            // the most Fortune first, before a better material
            clearChests(level, b);
            FactionStorage.insert(level, b, new ItemStack(Items.STONE_SHOVEL));
            FactionStorage.insert(level, b, new ItemStack(Items.DIAMOND_SHOVEL));
            FactionStorage.insert(level, b, enchanted(level, Items.IRON_SHOVEL, Enchantments.FORTUNE, 1));
            t.assertTrue(pick.get().is(Items.IRON_SHOVEL) && com.factionclash.work.BlacksmithJob.fortune(pick.get()) == 1,
                    "of a stone, a diamond and a Fortune I iron shovel it takes " + name.apply(pick.get()));
            // a builder at home with no shovel first
            FactionNpc builder = t.npc(10, 10, NpcRole.BUILDER);
            builder.setNoAi(true);
            builder.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            builder.inventory().clearContent();
            builder.inventory().setChanged();
            clearChests(level, b);
            FactionStorage.insert(level, b, enchanted(level, Items.IRON_SHOVEL, Enchantments.FORTUNE, 3));
            t.assertTrue(pick.get().isEmpty(), "the shovel a builder at home with none waits for taken for flint: " + name.apply(pick.get()));
            builder.equip(new ItemStack(Items.STONE_SHOVEL));
            t.assertTrue(com.factionclash.work.BlacksmithJob.fortune(pick.get()) == 3, "with the builder's own shovel in its hand: " + name.apply(pick.get()));
            builder.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            clearChests(level, b);
            FactionStorage.insert(level, b, enchanted(level, Items.DIAMOND_SHOVEL, Enchantments.FORTUNE, 3));
            FactionStorage.insert(level, b, new ItemStack(Items.IRON_SHOVEL));
            t.assertTrue(pick.get().is(Items.IRON_SHOVEL) && com.factionclash.work.BlacksmithJob.fortune(pick.get()) == 0,
                    "the builder takes the Fortune III diamond shovel (the best), the blacksmith gets " + name.apply(pick.get()));

            // the spot: a free floor cell beside the stand (never stone, never in its body), the one with the most solid
            // blocks round it; with none free, the session ends and none starts for 2400 ticks
            BlockPos eastOut = standRel.east(2);
            t.onCleanup(() -> h.setBlock(eastOut, net.minecraft.world.level.block.Blocks.AIR));
            for (BlockPos p : cells) {
                if (p.getY() == standRel.getY() && !p.equals(standRel)) {
                    h.setBlock(p, net.minecraft.world.level.block.Blocks.STONE);
                }
            }
            AABB away = new AABB(stand.offset(10, 0, 10));
            t.assertTrue(flintSpotOf(level, stand, away) == null, "a flint spot with every cell round the stand stone: " + flintSpotOf(level, stand, away));
            h.setBlock(standRel.west(), net.minecraft.world.level.block.Blocks.AIR);
            h.setBlock(standRel.east(), net.minecraft.world.level.block.Blocks.AIR);
            h.setBlock(eastOut, net.minecraft.world.level.block.Blocks.STONE); // the east cell: 3 solid blocks round it, the west 2
            t.assertTrue(stand.east().equals(flintSpotOf(level, stand, away)), "of two free cells the one with fewer solid blocks round it: "
                    + flintSpotOf(level, stand, away) + ", not " + stand.east());
            t.assertTrue(stand.west().equals(flintSpotOf(level, stand, new AABB(stand.east()))), "a flint spot in the blacksmith's body: "
                    + flintSpotOf(level, stand, new AABB(stand.east())));
            h.setBlock(standRel.west(), net.minecraft.world.level.block.Blocks.STONE);
            h.setBlock(standRel.east(), net.minecraft.world.level.block.Blocks.STONE);
            clearChests(level, b);
            FactionStorage.insert(level, b, new ItemStack(Items.GRAVEL, 4));
            FactionStorage.insert(level, b, new ItemStack(Items.FEATHER, 4));
            FactionNpc boxedIn = t.npc(standRel.getX(), standRel.getZ(), NpcRole.BLACKSMITH);
            boxedIn.setNoAi(true);
            long before = level.getGameTime();
            smithCall(boxedIn, "flint");
            long retryAt = smithLong(boxedIn, "noFlintUntil");
            t.assertTrue(retryAt == before + 2400, "with no free floor beside the stand the next session waits until " + retryAt
                    + ", not " + (before + 2400) + ": " + boxedIn.status());
            t.assertTrue(!(Boolean) smithCall(boxedIn, "startFlint") && stored(level, b, s -> s.is(Items.GRAVEL)) == 4
                    && countIn(boxedIn.inventory(), s -> s.is(Items.GRAVEL)) == 0, "a flint session started within the retry wait");
            t.data.faction(SIDE).roster.remove(boxedIn.getUUID());
            boxedIn.discard();
            for (BlockPos p : cells) {
                h.setBlock(p, net.minecraft.world.level.block.Blocks.AIR);
            }
            h.setBlock(eastOut, net.minecraft.world.level.block.Blocks.AIR);

            // at work
            clearChests(level, b);
            FactionStorage.insert(level, b, enchanted(level, Items.IRON_SHOVEL, Enchantments.FORTUNE, 3));
            FactionStorage.insert(level, b, new ItemStack(Items.DIAMOND_SHOVEL));
            FactionStorage.insert(level, b, new ItemStack(Items.GRAVEL, 6));
            FactionStorage.insert(level, b, new ItemStack(Items.FEATHER, 5));
            FactionStorage.insert(level, b, new ItemStack(Items.FLINT, 1));
            t.assertTrue(com.factionclash.work.BlacksmithJob.fortune(pick.get()) == 3, "precondition: the shovel for flint is " + name.apply(pick.get()));
            BlockPos spotRel = standRel.east();
            h.setBlock(spotRel, net.minecraft.world.level.block.Blocks.GRAVEL);
            BlockPos spot = h.absolutePos(spotRel);
            FactionNpc smith = t.npc(6, 6, NpcRole.BLACKSMITH);
            java.util.function.Predicate<ItemStack> fortuneShovel = s -> s.is(Items.IRON_SHOVEL) && com.factionclash.work.BlacksmithJob.fortune(s) == 3;
            boolean[] dugLeftFirst = {false};
            h.runAtTickTime(FLINT_TIMEOUT - 5, () -> t.fail("flint stored " + stored(level, b, s -> s.is(Items.FLINT)) + " (not 6), gravel "
                    + stored(level, b, s -> s.is(Items.GRAVEL)) + " (not 2), the spot holds " + level.getBlockState(spot).getBlock()
                    + ": " + smith.status()));
            t.onEachTick(() -> {
                int flint = stored(level, b, s -> s.is(Items.FLINT));
                t.assertTrue(flint <= 6, flint + " flint stored, more than 6");
                int carriedGravel = countIn(smith.inventory(), s -> s.is(Items.GRAVEL));
                if (!dugLeftFirst[0] && countIn(smith.inventory(), s -> s.is(Items.FLINT)) > 0) {
                    // its first flint: the block left at the spot, dug before it placed any of its own
                    t.assertTrue(carriedGravel == 4, "its first flint came with " + carriedGravel + " gravel still carried, not 4");
                    dugLeftFirst[0] = true;
                }
                if (flint == 6 && stored(level, b, s -> s.is(Items.GRAVEL)) == 2 && stored(level, b, fortuneShovel) == 1) {
                    t.assertTrue(dugLeftFirst[0], "the gravel block left at the spot was not dug first");
                    t.assertTrue(level.getBlockState(spot).isAir(), "the spot holds " + level.getBlockState(spot).getBlock() + " after the session");
                    t.assertTrue(stored(level, b, s -> s.is(Items.DIAMOND_SHOVEL) && s.getDamageValue() == 0) == 1, "the builder's diamond shovel was used");
                    t.assertTrue(smith.getMainHandItem().isEmpty() && countIn(smith.inventory(), s -> s.is(Items.GRAVEL) || s.is(Items.FLINT)
                            || s.is(net.minecraft.tags.ItemTags.SHOVELS)) == 0, "the blacksmith kept " + smith.getMainHandItem()
                            + " in its hand, or gravel, flint or a shovel in its backpack");
                    FactionClash.LOGGER.info("GAMETEST the blacksmith dug 5 flint from gravel by tick {}", h.getTick());
                    t.succeed();
                }
            });
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    // ---- task T11: the trader buys arrows (arrows.md 5.4) ----

    /** A one-price offer, as a vanilla novice's: {@code emeralds} for {@code result}, 12 uses. */
    private static net.minecraft.world.item.trading.MerchantOffer emeraldOffer(int emeralds, ItemStack result) {
        return new net.minecraft.world.item.trading.MerchantOffer(new net.minecraft.world.item.trading.ItemCost(Items.EMERALD, emeralds),
                result, 12, 1, 0.05F);
    }

    /** The trader's trades with this villager until nothing more is traded (at most 20), as its trading loop makes them. */
    private static java.util.List<String> tradeAll(com.factionclash.work.TraderJob job, net.minecraft.world.entity.npc.Villager v) {
        java.util.List<String> done = new java.util.ArrayList<>();
        for (int i = 0; i < 20; i++) {
            com.factionclash.work.TraderJob.Trade d = job.tradeWith(v);
            if (d == null) {
                break;
            }
            done.add(d.text());
        }
        return done;
    }

    /** {@code n} plain arrows into the base's storehouse, a stack of 64 at a time. */
    private static void storeArrows(ServerLevel level, BaseState b, int n) {
        for (int left = n; left > 0; left -= 64) {
            FactionStorage.insert(level, b, new ItemStack(Items.ARROW, Math.min(64, left)));
        }
    }

    /**
     * {@code theTraderBuysArrowsFromAFletcher} (arrows.md 5.4, 6.10, 9.2, task T11), at {@code tradeOnce} level as the
     * existing trader test ({@code FCGameTests.traderTradesWithAVillagerLikeAPlayer}): the trader's own packing at the
     * storehouse ({@code packForTrip}) and its own trades ({@code tradeWith}), with no AI. The shortage line says "the
     * trader buys" only in a base with a trader, after "the blacksmith fletches" when it has both. Setting out with the
     * base's arrows 32 short of the target (the storehouse and an archer's quiver at home), its budget is 32 and it packs
     * no flint or feathers (its wheat and emeralds as before); an older save's trader has no budget, and the budget
     * survives a save. With the storehouse filled above the target after that, it still buys its 32 from a fletcher (two
     * novice offers of 16 for an emerald), and then stops with emeralds and the offer's stock left; it takes no spectral
     * or tipped arrow, one price or two, and its faction counts 32 bought. Above the target it sets out with no budget
     * and packs the flint and feathers above the 32 it keeps; with the storehouse emptied after that it buys none. With
     * no arrows at home the budget is 128 (a trip's cap), not the whole target. A budget of 20 buys two offers of 16: the
     * last may take the base past the target by less than one offer.
     */
    @GameTest(template = "platform", timeoutTicks = 60, batch = "arrows_trade")
    public static void theTraderBuysArrowsFromAFletcher(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        GameTestBases.Handle t = GameTestBases.register(h, SIDE, 4, 8, 60);
        try {
            BaseState b = t.base;
            clearChests(level, b);
            int target = Logistics.arrowTarget();
            int quiver = FCConfig.QUIVER_ARROWS.get();
            t.assertTrue(target > com.factionclash.logic.combat.ArrowRules.TRADE_BUY_MAX && target - quiver - 32 > 0,
                    "precondition: the target " + target + " is above a trip's cap and a quiver plus 32");

            // the shortage line: a clause for the trader with a trader at the base, after the blacksmith's with both (what
            // each says: theShortageLineSaysWhatTheBaseCanDo)
            String neither = Logistics.arrowShortage(level, t.data, b);
            t.assertTrue(!neither.contains("blacksmith") && !neither.contains("trader"), "the shortage line of a base with neither: " + neither);
            FactionNpc trader = t.npc(4, 6, NpcRole.TRADER);
            trader.setNoAi(true);
            String withTrader = Logistics.arrowShortage(level, t.data, b);
            t.assertTrue(withTrader.matches(".*\\) - the trader [^,]*"), "the shortage line of a base with a trader: " + withTrader);
            FactionNpc smith = t.npc(8, 6, NpcRole.BLACKSMITH);
            smith.setNoAi(true);
            String both = Logistics.arrowShortage(level, t.data, b);
            t.assertTrue(both.matches(".*\\) - the blacksmith [^,]*, the trader [^,]*"), "the shortage line with a blacksmith and a trader: " + both);
            com.factionclash.work.TraderJob job = (com.factionclash.work.TraderJob) trader.job();

            // a fletcher: spectral and tipped arrows for one price, the master's tipped arrows for two, the novice's 16 for 1
            net.minecraft.world.entity.npc.Villager fletcher = t.track(h.spawn(EntityType.VILLAGER, new BlockPos(5, 2, 6)));
            fletcher.setNoAi(true);
            fletcher.setVillagerData(fletcher.getVillagerData().setProfession(net.minecraft.world.entity.npc.VillagerProfession.FLETCHER));
            net.minecraft.world.item.trading.MerchantOffers offers = new net.minecraft.world.item.trading.MerchantOffers();
            offers.add(emeraldOffer(1, new ItemStack(Items.SPECTRAL_ARROW, 8)));
            offers.add(emeraldOffer(1, tipped(Potions.POISON, 5)));
            offers.add(new net.minecraft.world.item.trading.MerchantOffer(new net.minecraft.world.item.trading.ItemCost(Items.EMERALD, 2),
                    java.util.Optional.of(new net.minecraft.world.item.trading.ItemCost(Items.ARROW, 5)), tipped(Potions.SLOWNESS, 5), 12, 30, 0.05F));
            net.minecraft.world.item.trading.MerchantOffer plain = emeraldOffer(1, new ItemStack(Items.ARROW, 16));
            offers.add(plain);
            fletcher.setOffers(offers);

            // setting out 32 short of the target: the storehouse and an archer's quiver at home are the base's arrows
            FactionNpc archer = t.npc(12, 12, NpcRole.ARCHER);
            archer.setNoAi(true);
            GameTestBases.quiver(archer, quiver);
            storeArrows(level, b, target - quiver - 32);
            FactionStorage.insert(level, b, new ItemStack(Items.FEATHER, 48));
            FactionStorage.insert(level, b, new ItemStack(Items.FLINT, 48));
            FactionStorage.insert(level, b, new ItemStack(Items.WHEAT, 64));
            FactionStorage.insert(level, b, new ItemStack(Items.WHEAT, 16));
            FactionStorage.insert(level, b, new ItemStack(Items.EMERALD, 6));
            t.assertTrue(Logistics.measure(level, t.data, b, Logistics.Resource.ARROWS) == target - 32, "precondition: the base's arrows are "
                    + Logistics.measure(level, t.data, b, Logistics.Resource.ARROWS) + ", not " + (target - 32));
            job.packForTrip(b);
            t.assertTrue(job.arrowBudget() == 32, "setting out with the base's arrows 32 short of the target the budget is " + job.arrowBudget());
            t.assertTrue(countIn(trader.inventory(), s -> s.is(Items.FEATHER)) == 0 && countIn(trader.inventory(), s -> s.is(Items.FLINT)) == 0
                            && stored(level, b, s -> s.is(Items.FEATHER)) == 48 && stored(level, b, s -> s.is(Items.FLINT)) == 48,
                    "below the target the trader packed " + countIn(trader.inventory(), s -> s.is(Items.FEATHER)) + " feathers and "
                            + countIn(trader.inventory(), s -> s.is(Items.FLINT)) + " flint");
            t.assertTrue(countIn(trader.inventory(), s -> s.is(Items.WHEAT)) == 16 && countIn(trader.inventory(), s -> s.is(Items.EMERALD)) == 6,
                    "the trader packed " + countIn(trader.inventory(), s -> s.is(Items.WHEAT)) + " wheat and "
                            + countIn(trader.inventory(), s -> s.is(Items.EMERALD)) + " emeralds, not its 16 and 6");

            // the budget is saved; an older save's trader (no key) has none until its next plan
            var registries = level.registryAccess();
            CompoundTag saved = new CompoundTag();
            job.save(saved, registries);
            job.load(new CompoundTag(), registries);
            t.assertTrue(job.arrowBudget() == 0, "an older save's trader has a budget of " + job.arrowBudget());
            job.load(saved, registries);
            t.assertTrue(job.arrowBudget() == 32, "the budget across a save: " + job.arrowBudget());

            // the storehouse filled above the target after the budget was set: at the village it buys its 32 all the same
            storeArrows(level, b, target);
            int boughtBefore = stat(t, FactionState.ArrowStat.BOUGHT);
            java.util.List<String> trades = tradeAll(job, fletcher);
            int got = countIn(trader.inventory(), s -> s.is(Items.ARROW));
            t.assertTrue(got == 32 && trades.size() == 2, "with a budget of 32 the trader got " + got + " arrows: " + trades);
            t.assertTrue(job.arrowBudget() == 0 && plain.getUses() == 2 && countIn(trader.inventory(), s -> s.is(Items.EMERALD)) == 4,
                    "after its 32: budget " + job.arrowBudget() + ", the offer used " + plain.getUses() + " times, "
                            + countIn(trader.inventory(), s -> s.is(Items.EMERALD)) + " emeralds left");
            t.assertTrue(countIn(trader.inventory(), s -> s.is(Items.SPECTRAL_ARROW) || s.is(Items.TIPPED_ARROW)) == 0
                            && offers.get(0).getUses() == 0 && offers.get(1).getUses() == 0 && offers.get(2).getUses() == 0,
                    "the trader bought spectral or tipped arrows: " + trades);
            t.assertTrue(stat(t, FactionState.ArrowStat.BOUGHT) - boughtBefore == 32, "arrows bought counted: "
                    + (stat(t, FactionState.ArrowStat.BOUGHT) - boughtBefore) + ", not 32");

            // above the target: no budget, and the flint and feathers above the 32 kept go with it
            FactionStorage.insert(level, b, new ItemStack(Items.EMERALD, 2));
            int storedBefore = FactionStorage.count(level, b, s -> s.is(Items.ARROW));
            job.packForTrip(b);
            // it unloads first: the 32 it bought stay home in the storehouse, not carried off on the next trip
            t.assertTrue(countIn(trader.inventory(), Logistics::isArrow) == 0
                            && FactionStorage.count(level, b, s -> s.is(Items.ARROW)) - storedBefore == 32,
                    "setting out again the trader still carries " + countIn(trader.inventory(), Logistics::isArrow)
                            + " arrows; the storehouse gained " + (FactionStorage.count(level, b, s -> s.is(Items.ARROW)) - storedBefore));
            t.assertTrue(job.arrowBudget() == 0, "above the target (the base's arrows " + Logistics.measure(level, t.data, b, Logistics.Resource.ARROWS)
                    + ") the budget is " + job.arrowBudget());
            t.assertTrue(countIn(trader.inventory(), s -> s.is(Items.FEATHER)) == 16 && countIn(trader.inventory(), s -> s.is(Items.FLINT)) == 16,
                    "above the target the trader packed " + countIn(trader.inventory(), s -> s.is(Items.FEATHER)) + " feathers and "
                            + countIn(trader.inventory(), s -> s.is(Items.FLINT)) + " flint, not 16 of each");
            // the storehouse and the quiver emptied after that: at the village it buys none
            FactionStorage.extract(level, b, Logistics::isArrow, 4096);
            archer.inventory().clearContent();
            archer.inventory().setChanged();
            t.assertTrue(Logistics.measure(level, t.data, b, Logistics.Resource.ARROWS) == 0, "precondition: no arrows at home");
            boughtBefore = stat(t, FactionState.ArrowStat.BOUGHT);
            trades = tradeAll(job, fletcher);
            t.assertTrue(trades.isEmpty() && countIn(trader.inventory(), Logistics::isArrow) == 0 && plain.getUses() == 2
                            && stat(t, FactionState.ArrowStat.BOUGHT) == boughtBefore,
                    "with no budget, the storehouse emptied after it set out, the trader traded " + trades);

            // no arrows at home: a trip's cap of 128, not the whole target; the flint and feathers kept again
            job.packForTrip(b);
            t.assertTrue(job.arrowBudget() == com.factionclash.logic.combat.ArrowRules.TRADE_BUY_MAX,
                    "with no arrows at home the budget is " + job.arrowBudget());
            t.assertTrue(countIn(trader.inventory(), s -> s.is(Items.FEATHER) || s.is(Items.FLINT)) == 0,
                    "below the target the trader packed flint or feathers");

            // a budget of 20: two offers of 16, the second taking the base past the target by 12
            storeArrows(level, b, target - 20);
            job.packForTrip(b);
            t.assertTrue(job.arrowBudget() == 20, "20 short of the target the budget is " + job.arrowBudget());
            trades = tradeAll(job, fletcher);
            got = countIn(trader.inventory(), s -> s.is(Items.ARROW));
            t.assertTrue(got == 32 && job.arrowBudget() == 0 && trades.size() == 2, "with a budget of 20 the trader got " + got
                    + " arrows (budget left " + job.arrowBudget() + "): " + trades);
            t.succeed();
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    // ---------------------------------------------------------------- the review of 2026-12-03 (arrows.md 13)

    private static ItemStack infinityBow(ServerLevel level) {
        return enchanted(level, Items.BOW, Enchantments.INFINITY, 1);
    }

    /**
     * {@code infinityKeepsARealArrowNotATippedOne} (arrows.md 3.1, 13, finding 1). An archer with an Infinity bow, a
     * Water arrow (tipped with no effect: plain by its kind) in its first backpack slot and 16 arrows: vanilla's Infinity
     * spares only {@code minecraft:arrow}, so its quiver counts the 16, its unload would keep 1 arrow and the Water arrow
     * (a paid arrow, kept beside the free one as a special one is), and at a storehouse visit it keeps those and leaves
     * 15. Its arrows gone, with 32 Water arrows first in the storehouse's chests and 10 arrows after them, its next visit
     * takes 1 arrow and no Water arrow.
     */
    @GameTest(template = "platform", timeoutTicks = 800, batch = "arrows_infinitykeep")
    public static void infinityKeepsARealArrowNotATippedOne(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        GameTestBases.Handle t = GameTestBases.register(h, SIDE, 4, 8, 800);
        try {
            BaseState b = t.base;
            clearChests(level, b);
            FactionNpc a = t.npc(12, 12, NpcRole.ARCHER);
            a.equip(infinityBow(level));
            GameTestBases.quiver(a, tipped(Potions.WATER, 1));
            GameTestBases.quiver(a, 16);
            java.util.function.Predicate<ItemStack> water = x -> isPotion(x, Potions.WATER);
            t.assertTrue(Quiver.freePlain(a) && com.factionclash.work.GuardJob.quiverTarget(a, false) == 1
                            && Quiver.isArrow(a.inventory().getItem(0)) && water.test(a.inventory().getItem(0)),
                    "precondition: an Infinity bow keeps 1 arrow, and the Water arrow is in the first slot");
            t.assertTrue(Quiver.cost(a, a.getMainHandItem(), tipped(Potions.WATER, 1)) == 1
                    && Quiver.cost(a, a.getMainHandItem(), new ItemStack(Items.ARROW)) == 0, "vanilla's Infinity rule changed");
            int counted = com.factionclash.work.GuardJob.carriedArrows(a);
            t.assertTrue(counted == 16, "its quiver counts " + counted + ", not its 16 arrows (a Water arrow's shot costs one)");
            // the keep itself, read before the visit: the visit's top-up would take back an arrow a wrong keep left behind
            int[] kept = keptOf(a);
            int keptArrows = 0, keptWaters = 0;
            for (int i = 0; i < kept.length; i++) {
                ItemStack s = a.inventory().getItem(i);
                if (s.is(Items.ARROW)) {
                    keptArrows += kept[i];
                } else if (water.test(s)) {
                    keptWaters += kept[i];
                }
            }
            t.assertTrue(keptArrows == 1 && keptWaters == 1, "its unload would keep " + keptArrows + " arrows and " + keptWaters
                    + " Water arrows, not 1 and 1");
            guardState(a, "STORAGE");
            String[] last = {"STORAGE"};
            int[] phase = {0};
            t.onEachTick(() -> {
                String st = guardState(a);
                boolean backOnPatrol = st.equals("PATROL") && !last[0].equals("PATROL");
                last[0] = st;
                if (!backOnPatrol) {
                    return;
                }
                int arrows = countIn(a.inventory(), x -> x.is(Items.ARROW)), waters = countIn(a.inventory(), water);
                if (phase[0] == 0) {
                    t.assertTrue(arrows == 1 && waters == 1, "at its visit it kept " + arrows + " arrows and " + waters
                            + " Water arrows, not 1 and 1");
                    t.assertTrue(stored(level, b, x -> x.is(Items.ARROW)) == 15, "the storehouse holds "
                            + stored(level, b, x -> x.is(Items.ARROW)) + " arrows, not the 15 it left");
                    // its arrows gone; the storehouse's Water arrows first in its chests
                    clearChests(level, b);
                    stripArrows(level, b, a);
                    FactionStorage.insert(level, b, tipped(Potions.WATER, 32));
                    FactionStorage.insert(level, b, new ItemStack(Items.ARROW, 10));
                    guardState(a, "STORAGE");
                    last[0] = "STORAGE";
                    phase[0] = 1;
                } else {
                    t.assertTrue(arrows == 1 && waters == 0, "with no arrow it took " + arrows + " arrows and " + waters
                            + " Water arrows, not 1 arrow");
                    t.assertTrue(stored(level, b, water) == 32 && stored(level, b, x -> x.is(Items.ARROW)) == 9,
                            "the storehouse holds " + stored(level, b, water) + " Water arrows and " + stored(level, b, x -> x.is(Items.ARROW))
                                    + " arrows, not 32 and 9");
                    t.succeed();
                }
            });
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    /** {@code Job.keptPerSlot} (private): how many of each backpack slot its next unload keeps. */
    private static int[] keptOf(FactionNpc n) {
        try {
            java.lang.reflect.Method m = com.factionclash.work.Job.class.getDeclaredMethod("keptPerSlot");
            m.setAccessible(true);
            return (int[]) m.invoke(n.job());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** The arrow a crossbow is loaded with, or empty. */
    private static ItemStack loadOf(ItemStack crossbow) {
        ChargedProjectiles c = crossbow.get(DataComponents.CHARGED_PROJECTILES);
        return c == null || c.isEmpty() ? ItemStack.EMPTY : c.getItems().get(0);
    }

    /**
     * {@code aCrossbowmanWithALoadItWillNotShootDrawsItsSidearm} (arrows.md 2.2, 3.3, 13, finding 2). A crossbowman whose
     * crossbow is loaded with a Healing arrow, with 10 arrows and a stone sword in its backpack, fights a husk 8 blocks off
     * (no AI, held there, kept alive) with a wall behind it: a player's crossbow is not charged again over its load, so
     * it shoots no bolt (its 10 arrows stay), it holds its sword within 20 ticks, and the Healing load is still in the
     * crossbow, now in its backpack, after 60.
     */
    @GameTest(template = "platform", timeoutTicks = 120, batch = "arrows_jammed")
    public static void aCrossbowmanWithALoadItWillNotShootDrawsItsSidearm(GameTestHelper h) {
        GameTestBases.Handle t = GameTestBases.register(h, SIDE, 2, 3, 120);
        try {
            backstop(h, 15, 12);
            FactionNpc x = t.npc(3, 12, NpcRole.CROSSBOWMAN);
            ItemStack crossbow = new ItemStack(Items.CROSSBOW);
            crossbow.set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.of(tipped(Potions.HEALING, 1)));
            x.equip(crossbow);
            GameTestBases.quiver(x, 10);
            com.factionclash.work.Crafting.addAll(x.inventory(), new ItemStack(Items.STONE_SWORD));
            x.inventory().setChanged();
            Husk z = t.track(husk(h, 11, 12));
            net.minecraft.world.phys.Vec3 at = h.absoluteVec(new net.minecraft.world.phys.Vec3(11.5, 2, 12.5));
            x.setTarget(z);
            long start = h.getTick();
            t.onEachTick(() -> {
                long now = h.getTick() - start;
                hold(z, at, true);
                t.assertTrue(x.getTarget() == z, "precondition: it lost its target");
                t.assertTrue(shotsOf(h, x).isEmpty() && Quiver.count(x) == 10,
                        "it shot over its Healing load: " + Quiver.count(x) + " of its 10 arrows left, " + shotsOf(h, x).size() + " shots");
                if (now >= 20) {
                    t.assertTrue(x.getMainHandItem().is(Items.STONE_SWORD), now + " ticks into the fight it holds " + x.getMainHandItem()
                            + ", not its sword");
                }
                if (now >= 60) {
                    int loaded = countIn(x.inventory(), s -> s.is(Items.CROSSBOW) && isPotion(loadOf(s), Potions.HEALING));
                    t.assertTrue(loaded == 1, "the Healing load is not in the crossbow in its backpack");
                    t.succeed();
                }
            });
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    /**
     * {@code aBowThatBreaksMidFightGivesWayToTheSidearm} (arrows.md 3.3, 13, finding 3). An archer whose bow has 1
     * durability left, with 20 arrows and a stone sword in its backpack, fights a husk (no AI, held, kept alive) with tool
     * wear on: its first shot breaks the bow, and within 20 ticks it holds its sword, as a player picks the sword in its
     * hotbar, though it still has arrows.
     */
    @GameTest(template = "platform", timeoutTicks = 200, batch = "arrows_bowbreak")
    public static void aBowThatBreaksMidFightGivesWayToTheSidearm(GameTestHelper h) {
        GameTestBases.Handle t = GameTestBases.register(h, SIDE, 2, 3, 200);
        try {
            t.assertTrue(FCConfig.TOOL_WEAR.get(), "precondition: tool wear is off");
            backstop(h, 15, 12);
            FactionNpc a = t.npc(3, 12, NpcRole.ARCHER);
            ItemStack bow = new ItemStack(Items.BOW);
            bow.setDamageValue(bow.getMaxDamage() - 1);
            a.equip(bow);
            GameTestBases.quiver(a, 20);
            com.factionclash.work.Crafting.addAll(a.inventory(), new ItemStack(Items.STONE_SWORD));
            a.inventory().setChanged();
            Husk z = t.track(husk(h, 11, 12));
            net.minecraft.world.phys.Vec3 at = h.absoluteVec(new net.minecraft.world.phys.Vec3(11.5, 2, 12.5));
            a.setTarget(z);
            long start = h.getTick();
            long[] brokeAt = {-1};
            t.onEachTick(() -> {
                long now = h.getTick();
                hold(z, at, true);
                boolean bowLeft = a.getMainHandItem().is(Items.BOW) || countIn(a.inventory(), s -> s.is(Items.BOW)) > 0;
                if (brokeAt[0] < 0) {
                    if (!bowLeft) {
                        brokeAt[0] = now;
                    } else {
                        t.assertTrue(now - start < 120, "its bow did not break in 120 ticks: " + a.getMainHandItem() + ", " + a.status());
                    }
                    return;
                }
                t.assertTrue(!bowLeft && Quiver.count(a) >= 18 && a.getTarget() == z, "precondition: a bow came back, its arrows went or it lost its target");
                if (now - brokeAt[0] >= 20) {
                    t.assertTrue(a.getMainHandItem().is(Items.STONE_SWORD), "20 ticks after its bow broke it holds " + a.getMainHandItem()
                            + " with " + Quiver.count(a) + " arrows and a sword in its backpack");
                    t.succeed();
                }
            });
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    /**
     * {@code aBrokenSidearmGivesTheBowBack} (arrows.md 3.3, 13, finding 6). An archer with no arrows and a stone sword
     * fights a husk (no AI, held, kept alive): it draws the sword, its bow going to its backpack. The sword breaks (the test
     * empties its hand): it has no other sidearm, so its bow is back in its hand within 20 ticks while the husk lives.
     * Given 16 arrows, with the husk moved 8 blocks off, it shoots it (an arrow of its own, by UUID, into a wall).
     */
    @GameTest(template = "platform", timeoutTicks = 400, batch = "arrows_swordbreak")
    public static void aBrokenSidearmGivesTheBowBack(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        GameTestBases.Handle t = GameTestBases.register(h, SIDE, 2, 3, 400);
        try {
            clearChests(level, t.base);
            backstop(h, 17, 12);
            FactionNpc a = t.npc(6, 12, NpcRole.ARCHER);
            a.equip(new ItemStack(Items.BOW));
            com.factionclash.work.Crafting.addAll(a.inventory(), new ItemStack(Items.STONE_SWORD));
            a.inventory().setChanged();
            guardSet(a, "arrowsSeen", 0);
            Husk z = t.track(husk(h, 8, 12));
            net.minecraft.world.phys.Vec3 near = h.absoluteVec(new net.minecraft.world.phys.Vec3(8.5, 2, 12.5));
            net.minecraft.world.phys.Vec3 far = h.absoluteVec(new net.minecraft.world.phys.Vec3(14.5, 2, 12.5));
            net.minecraft.world.phys.Vec3[] pin = {near};
            a.setTarget(z);
            int[] phase = {0};
            long[] at = {h.getTick()};
            java.util.Set<java.util.UUID> shots = new java.util.HashSet<>();
            t.onEachTick(() -> {
                long now = h.getTick();
                hold(z, pin[0], true);
                ItemStack hand = a.getMainHandItem();
                t.assertTrue(a.getTarget() == z, "precondition: it lost its target");
                switch (phase[0]) {
                    case 0 -> {
                        if (hand.is(Items.STONE_SWORD)) {
                            t.assertTrue(countIn(a.inventory(), s -> s.is(Items.BOW)) == 1, "precondition: its bow is not in its backpack");
                            a.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, ItemStack.EMPTY); // the sword breaks
                            phase[0] = 1;
                            at[0] = now;
                        } else {
                            t.assertTrue(now - at[0] < 40, "with no arrows it did not draw its sword in 40 ticks: " + hand);
                        }
                    }
                    case 1 -> {
                        if (hand.getItem() instanceof net.minecraft.world.item.BowItem) {
                            GameTestBases.quiver(a, 16);
                            pin[0] = far;
                            shots.addAll(shotsOf(h, a).keySet());
                            phase[0] = 2;
                            at[0] = now;
                        } else {
                            t.assertTrue(now - at[0] < 20, "20 ticks after its sword broke it holds " + hand + ", its bow in its backpack");
                        }
                    }
                    case 2 -> {
                        if (shotsOf(h, a).keySet().stream().anyMatch(u -> !shots.contains(u))) {
                            t.succeed();
                        } else {
                            t.assertTrue(now - at[0] < 200, "with 16 arrows and its bow it did not shoot the husk in 200 ticks: "
                                    + hand + ", " + a.status());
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
     * {@code theArchersOwnBowComesBackNotALootedOne} (arrows.md 3.3, 13, finding 8). An archer holding its sword, a plain
     * bow (one it picked up) in its first backpack slot and its own Power III bow in slot 9, and 16 arrows: when its fight
     * is over the Power bow comes back to its hand, and the plain one stays in the backpack. With nothing in its hand
     * (its sword broke) and the same two bows, the Power bow too; the council's tier and the bow kept at an unload read
     * the same one.
     */
    @GameTest(template = "platform", timeoutTicks = 20, batch = "arrows_ownbow")
    public static void theArchersOwnBowComesBackNotALootedOne(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        FactionNpc a = archer(h, 3, 12);
        a.setNoAi(true);
        try {
            java.util.function.Predicate<ItemStack> power = s -> s.is(Items.BOW) && s.isEnchanted();
            for (boolean emptyHand : new boolean[]{false, true}) {
                a.inventory().clearContent();
                a.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, emptyHand ? ItemStack.EMPTY : new ItemStack(Items.STONE_SWORD));
                a.inventory().setItem(0, new ItemStack(Items.BOW));
                a.inventory().setItem(9, enchanted(level, Items.BOW, Enchantments.POWER, 3));
                a.inventory().setItem(10, new ItemStack(Items.ARROW, 16));
                a.inventory().setChanged();
                a.setTarget(null);
                String with = emptyHand ? "nothing" : "its sword";
                h.assertTrue(Quiver.stowedWeaponSlot(a) == 9, "with " + with + " in hand its bow is read from slot " + Quiver.stowedWeaponSlot(a)
                        + ", not its Power bow's 9");
                Quiver.armForFight(a);
                h.assertTrue(power.test(a.getMainHandItem()), "with " + with + " in hand and its fight over it took " + a.getMainHandItem()
                        + ", not its Power bow");
                h.assertTrue(a.inventory().getItem(0).is(Items.BOW) && !power.test(a.inventory().getItem(0)),
                        "the plain bow left its slot: " + a.inventory().getItem(0));
            }
            h.succeed();
        } finally {
            a.discard();
        }
    }

    /**
     * {@code aDryArcherWithNoSidearmStaysHome} (arrows.md 3.3, 6.2, 13, finding 5). The storehouse holds exactly the
     * reserve (no share for any archer) and no sword or axe. Two swordsmen, two archers with no arrow and no sidearm (the
     * best by level), one with no arrow and an iron sword, one with 15 arrows. Each of the first two would leave the raid
     * on its first march tick (spent), so its council does not send them: against an empty yard it sends the swordsmen and
     * the archer with a sword, its plan's power theirs, and each of them still marches after a tick of its job on the
     * march. An operator's raid picks the same. With one stone sword spare in the storehouse, the best of the two takes it
     * at its stock stop and stays a pick, and the other does not.
     */
    @GameTest(template = "platform", timeoutTicks = 60, batch = "arrows_party2")
    public static void aDryArcherWithNoSidearmStaysHome(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        GameTestBases.Handle t = KnowledgeGameTests.base(h, 60);
        FactionState f = t.data.faction(KnowledgeGameTests.SIDE);
        KnowledgeGameTests.keepRaidState(t, f);
        try {
            BaseState b = t.base;
            clearChests(level, b);
            int reserve = FCConfig.ARROW_RESERVE.get();
            for (int left = reserve; left > 0; left -= 64) {
                FactionStorage.insert(level, b, new ItemStack(Items.ARROW, Math.min(64, left)));
            }
            int[][] at = KnowledgeGameTests.GARRISON;
            FactionNpc s1 = soldier(t, at[0][0], at[0][1], NpcRole.SWORDSMAN, 1, Items.STONE_SWORD);
            FactionNpc s2 = soldier(t, at[1][0], at[1][1], NpcRole.SWORDSMAN, 1, Items.STONE_SWORD);
            FactionNpc bare = soldier(t, at[2][0], at[2][1], NpcRole.ARCHER, 9, Items.BOW);
            FactionNpc bare2 = soldier(t, at[3][0], at[3][1], NpcRole.ARCHER, 8, Items.BOW);
            FactionNpc iron = soldier(t, at[4][0], at[4][1], NpcRole.ARCHER, 6, Items.BOW);
            FactionNpc fifteen = soldier(t, at[5][0], at[5][1], NpcRole.ARCHER, 2, Items.BOW);
            com.factionclash.work.Crafting.addAll(iron.inventory(), new ItemStack(Items.IRON_SWORD));
            iron.inventory().setChanged();
            GameTestBases.quiver(fifteen, 15);
            java.util.Map<FactionNpc, String> name = java.util.Map.of(s1, "s1", s2, "s2", bare, "bare", bare2, "bare2", iron, "iron",
                    fifteen, "fifteen");
            t.assertTrue(Logistics.storedArrows(level, b) == reserve && com.factionclash.work.GuardJob.sidearms(level, t.data, b).spare() == 0,
                    "precondition: the storehouse holds " + Logistics.storedArrows(level, b) + " arrows and spares a sidearm");

            // the war council against an empty yard
            long now = level.getGameTime();
            int interval = FCConfig.RAID_INTERVAL_TICKS.get();
            t.data.startedAt = now - interval - 1;
            f.lastRaidAt = now - interval - 1;
            BaseState enemy = KnowledgeGameTests.enemyBase(t, KnowledgeGameTests.ENEMY, b.center.offset(0, 0, 200));
            KnowledgeGameTests.deliverRecon(t, f, enemy, KnowledgeGameTests.counted(0, 0, now, java.util.Map.of()), now);
            double expected = KnowledgeGameTests.power(s1) + KnowledgeGameTests.power(s2) + 1.5;
            java.util.Set<java.util.UUID> party = java.util.Set.of(s1.getUUID(), s2.getUUID(), iron.getUUID());
            java.util.function.Function<java.util.Collection<java.util.UUID>, String> who = us -> us.stream()
                    .map(u -> name.entrySet().stream().filter(e -> e.getKey().getUUID().equals(u)).map(java.util.Map.Entry::getValue)
                            .findFirst().orElse("?")).toList().toString();
            KnowledgeGameTests.raids(t, f, now + 1);
            var plan = com.factionclash.campaign.FactionDirector.LAST_PLAN.get(f.type);
            t.assertTrue(f.raidTarget == enemy.id && new java.util.HashSet<>(f.raiders).equals(party),
                    "the council should send the swordsmen and the archer with a sword (target " + f.raidTarget + ", raiders "
                            + who.apply(f.raiders) + "): " + com.factionclash.campaign.FactionDirector.LAST_COUNCIL.get(f.type));
            t.assertTrue(plan != null && plan.party() == 3 && near(plan.partyPower(), expected),
                    "the council's party: " + (plan == null ? null : plan.party() + " at " + plan.partyPower()) + ", not 3 at " + expected);
            // the first tick of each raider's march: none of them turns home
            for (FactionNpc r : new FactionNpc[]{s1, s2, iron}) {
                guardState(r, "RAID_TRAVEL");
                guardSet(r, "arrowsSeen", 0);
                jobWait(r, 0);
                r.job().tick();
                t.assertTrue(!guardState(r).equals("RAID_RETURN"), name.get(r) + " turned home on its first march tick");
            }
            t.assertTrue(new java.util.HashSet<>(f.raiders).equals(party), "the party shrank on its first march tick: " + who.apply(f.raiders));

            // an operator's raid picks the same
            f.raidTarget = -1;
            f.raiders.clear();
            f.lastParty.clear();
            java.util.Map<Integer, BaseState> others = new java.util.LinkedHashMap<>();
            t.data.bases.values().stream().filter(o -> o != b && o.faction == f.type && !o.destroyed && o.isSettlement())
                    .forEach(o -> others.put(o.id, o));
            String done;
            try {
                others.keySet().forEach(t.data.bases::remove);
                done = com.factionclash.campaign.FactionDirector.forceRaid(level, t.data, f, enemy);
            } finally {
                t.data.bases.putAll(others);
            }
            t.assertTrue(f.raidTarget == enemy.id && new java.util.HashSet<>(f.raiders).equals(party),
                    "the operator's raid should pick as the council does: " + done + " " + who.apply(f.raiders));
            f.raidTarget = -1;
            f.raiders.clear();
            f.lastParty.clear();

            // one stone sword to spare: the best dry archer with none takes it at its stock stop; the other stays home
            FactionStorage.insert(level, b, new ItemStack(Items.STONE_SWORD));
            var p = com.factionclash.campaign.FactionDirector.party(level, b, java.util.List.of(s1, s2, bare, bare2, iron, fifteen));
            t.assertTrue(p.picks().equals(java.util.List.of(s1, s2, bare, iron, fifteen)),
                    "with one sword to spare the picks are " + names(p.picks(), name));
            t.succeed();
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }

    /**
     * {@code aDryRunIsForgottenOnceItHasArrows} (arrows.md 3.3, 13, finding 7). An archer with no arrows that saw 10 in
     * its storehouse (since taken) fights a husk (no AI, held 10 blocks off, kept alive) 22.6 blocks from the stand: it
     * runs there, finds none, and notes 0. The storehouse then gets 100 arrows and it sees them (as its next regular visit
     * would), and it is given 5 arrows: it has arrows for that husk again, so the dry run is forgotten. Its arrows gone
     * again (taken from it) with the same husk alive, it runs to the storehouse again.
     */
    @GameTest(template = "platform", timeoutTicks = 800, batch = "arrows_resupply2")
    public static void aDryRunIsForgottenOnceItHasArrows(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        GameTestBases.Handle t = GameTestBases.register(h, SIDE, 4, 16, 800);
        try {
            BaseState b = t.base;
            clearChests(level, b);
            backstop(h, 11, 12);
            FactionNpc a = t.npc(20, 20, NpcRole.ARCHER);
            a.equip(new ItemStack(Items.BOW));
            guardState(a, "PATROL");
            guardSet(a, "lastStorage", level.getGameTime());
            guardSet(a, "arrowsSeen", 10);
            Husk z = t.track(husk(h, 14, 12));
            a.setTarget(z);
            net.minecraft.world.phys.Vec3 home = h.absoluteVec(new net.minecraft.world.phys.Vec3(20.5, 2, 20.5));
            net.minecraft.world.phys.Vec3 far = h.absoluteVec(new net.minecraft.world.phys.Vec3(14.5, 2, 12.5));
            int[] phase = {0};
            long[] at = {h.getTick()};
            t.onEachTick(() -> {
                long now = h.getTick();
                hold(z, far, true);
                int runs = resupply(a).runs();
                t.assertTrue(a.getTarget() == z, "precondition: it lost its target");
                switch (phase[0]) {
                    case 0 -> {
                        if (runs == 1 && !resupplying(a)) {
                            t.assertTrue(arrowsSeen(a) == 0 && Quiver.count(a) == 0, "precondition: its run found " + arrowsSeen(a)
                                    + " arrows, it carries " + Quiver.count(a));
                            FactionStorage.insert(level, b, new ItemStack(Items.ARROW, 64));
                            FactionStorage.insert(level, b, new ItemStack(Items.ARROW, 36));
                            guardSet(a, "arrowsSeen", 100);
                            place(a, home);
                            GameTestBases.quiver(a, 5);
                            phase[0] = 1;
                            at[0] = now;
                        } else {
                            t.assertTrue(now - at[0] < 300 && runs <= 1, "its first run: " + runs + " runs in " + (now - at[0]) + " ticks, " + a.status());
                        }
                    }
                    case 1 -> {
                        if (now - at[0] >= 6) {
                            // its arrows gone again, the same husk alive
                            for (int i = 0; i < a.inventory().getContainerSize(); i++) {
                                if (Quiver.isArrow(a.inventory().getItem(i))) {
                                    a.inventory().setItem(i, ItemStack.EMPTY);
                                }
                            }
                            a.inventory().setChanged();
                            place(a, home);
                            phase[0] = 2;
                            at[0] = now;
                        }
                    }
                    case 2 -> {
                        if (runs == 2) {
                            t.succeed();
                        } else {
                            t.assertTrue(runs == 1, "it ran " + runs + " times");
                            t.assertTrue(now - at[0] < 60, "dry again with 100 arrows seen in its storehouse, it did not run there for the husk"
                                    + " its last run came back dry from (" + a.status() + ", saw " + arrowsSeen(a) + ")");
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
     * {@code theShortageLineSaysWhatTheBaseCanDo} (arrows.md 6.10, 13, finding 4). The shortage line names what the
     * blacksmith and the trader can do, not only that they are there. A blacksmith with no feathers, flint or gravel
     * stored: it has none to fletch with; with feathers only, no flint or gravel; with gravel too, it fletches (it digs
     * flint); with flint and no feathers, no feathers. A trader with no trading village reported within its range: it knows
     * none (a village 400 blocks off is not one); with one 100 blocks off and nothing stored to sell or pay with, it has
     * nothing to pay with; with emeralds, it buys.
     */
    @GameTest(template = "platform", timeoutTicks = 40, batch = "arrows_shortage")
    public static void theShortageLineSaysWhatTheBaseCanDo(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        GameTestBases.Handle t = GameTestBases.register(h, SIDE, 4, 8, 40);
        FactionState f = t.data.faction(SIDE);
        java.util.List<com.factionclash.campaign.Report> knew = new java.util.ArrayList<>(f.knowledge);
        t.onCleanup(() -> {
            f.knowledge.clear();
            f.knowledge.addAll(knew);
        });
        try {
            BaseState b = t.base;
            clearChests(level, b);
            f.knowledge.removeIf(r -> r.kind == com.factionclash.campaign.Report.Kind.VILLAGE);
            FactionNpc smith = t.npc(6, 6, NpcRole.BLACKSMITH);
            smith.setNoAi(true);
            String line = Logistics.arrowShortage(level, t.data, b);
            t.assertTrue(line.endsWith(") - the blacksmith has no feathers and no flint or gravel to fletch with"), "with nothing stored: " + line);
            FactionStorage.insert(level, b, new ItemStack(Items.FEATHER, 4));
            line = Logistics.arrowShortage(level, t.data, b);
            t.assertTrue(line.endsWith(") - the blacksmith has no flint or gravel to fletch with"), "with feathers only: " + line);
            FactionStorage.insert(level, b, new ItemStack(Items.GRAVEL, 4));
            line = Logistics.arrowShortage(level, t.data, b);
            t.assertTrue(line.endsWith(") - the blacksmith fletches"), "with feathers and gravel: " + line);
            clearChests(level, b);
            FactionStorage.insert(level, b, new ItemStack(Items.FLINT, 4));
            line = Logistics.arrowShortage(level, t.data, b);
            t.assertTrue(line.endsWith(") - the blacksmith has no feathers to fletch with"), "with flint only: " + line);
            FactionStorage.insert(level, b, new ItemStack(Items.FEATHER, 4));

            FactionNpc trader = t.npc(4, 6, NpcRole.TRADER);
            trader.setNoAi(true);
            line = Logistics.arrowShortage(level, t.data, b);
            t.assertTrue(line.endsWith(") - the blacksmith fletches, the trader knows no village to buy from"), "with no village known: " + line);
            long now = level.getGameTime();
            f.addReport(new com.factionclash.campaign.Report(com.factionclash.campaign.Report.Kind.VILLAGE, b.center.offset(400, 0, 0),
                    now, null, 5, "test village far"));
            line = Logistics.arrowShortage(level, t.data, b);
            t.assertTrue(line.endsWith(", the trader knows no village to buy from"), "with a village 400 blocks off: " + line);
            f.addReport(new com.factionclash.campaign.Report(com.factionclash.campaign.Report.Kind.VILLAGE, b.center.offset(100, 0, 0),
                    now, null, 5, "test village near"));
            line = Logistics.arrowShortage(level, t.data, b);
            t.assertTrue(line.endsWith(", the trader has nothing to pay with"), "with a village and nothing to pay with: " + line);
            FactionStorage.insert(level, b, new ItemStack(Items.EMERALD, 5));
            line = Logistics.arrowShortage(level, t.data, b);
            t.assertTrue(line.endsWith(") - the blacksmith fletches, the trader buys"), "with a village and emeralds: " + line);
            t.succeed();
        } catch (RuntimeException | Error e) {
            t.cleanup();
            throw e;
        }
    }
}
