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
 * storehouse's plus those its members at home carry, sampled by the logistics ledger with its shortage line. Each test
 * runs on its own registered test base (four single chests: one food, three general, 108 slots in all).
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
     * storehouse's (every arrow item: plain, tipped, spectral) plus the backpacks of the base's members at home; a member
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
            t.assertTrue(Logistics.storedArrows(level, b) == 70, "the storehouse counts " + Logistics.storedArrows(level, b) + " arrows, not 70");

            FactionNpc home = t.npc(12, 12, NpcRole.ARCHER);
            home.inventory().addItem(new ItemStack(Items.ARROW, 20));
            home.setAmmo(new ItemStack(Items.ARROW));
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
}
