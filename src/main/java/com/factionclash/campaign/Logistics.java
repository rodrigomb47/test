package com.factionclash.campaign;

import com.factionclash.config.FCConfig;
import com.factionclash.logic.Ledger;
import com.factionclash.logic.combat.ArrowRules;
import com.factionclash.npc.FactionNpc;
import com.factionclash.npc.NpcRole;
import com.factionclash.storage.FactionStorage;
import com.factionclash.util.Messages;
import com.factionclash.work.Inv;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/**
 * The faction's quartermaster: samples what the storehouse holds of the resources that keep a base going, keeps the
 * trend per day and how long each lasts, warns the faction when one runs short, and decides on rationing (fewer
 * meals carried, only food producers recruited) and the food kept in reserve for the people already there.
 */
public final class Logistics {
    private Logistics() {
    }

    public enum Resource {
        FOOD("Food", "hunger points"),
        WOOD("Wood", "logs"),
        STONE("Stone", "cobblestone"),
        IRON("Iron", "ingots and raw iron"),
        FUEL("Fuel", "coal and charcoal"),
        DIAMOND("Diamonds", "diamonds"),
        /** The base's arrows (docs/design/arrows.md 3.4, 6.10): the storehouse's plus those its members at home carry. */
        ARROWS("Arrows", "arrows in the storehouse and quivers at home");

        public final String label, unit;

        Resource(String label, String unit) {
            this.label = label;
            this.unit = unit;
        }
    }

    /** PROPOSED: sampling interval (one minute of game time). */
    public static final long SAMPLE_TICKS = 1200;
    /** PROPOSED: food a working NPC needs per day, in hunger points (about 1.5 bread, see survival.workExhaustionPerDay). */
    public static final int FOOD_PER_NPC_DAY = 8;

    public static int measure(ServerLevel level, BaseState b, Resource r) {
        return measure(level, CampaignData.get(level.getServer()), b, r);
    }

    /** What the base has of {@code r}; the campaign data finds its members at home for {@link Resource#ARROWS}. */
    public static int measure(ServerLevel level, CampaignData data, BaseState b, Resource r) {
        return switch (r) {
            case FOOD -> Recruitment.storedFoodValue(level, b);
            case WOOD -> FactionStorage.count(level, b, s -> s.is(ItemTags.LOGS)) + FactionStorage.count(level, b, s -> s.is(ItemTags.PLANKS)) / 4;
            case STONE -> FactionStorage.count(level, b, s -> s.is(Items.COBBLESTONE) || s.is(Items.COBBLED_DEEPSLATE));
            case IRON -> FactionStorage.count(level, b, s -> s.is(Items.IRON_INGOT) || s.is(Items.RAW_IRON));
            case FUEL -> FactionStorage.count(level, b, s -> s.is(Items.COAL) || s.is(Items.CHARCOAL))
                    + FactionStorage.count(level, b, s -> s.is(Items.COAL_BLOCK)) * 9;
            case DIAMOND -> FactionStorage.count(level, b, s -> s.is(Items.DIAMOND));
            case ARROWS -> storedArrows(level, b) + carriedArrowsAtHome(level, data, b);
        };
    }

    /**
     * An arrow the base's arrows count (docs/design/arrows.md 3.4): an arrow a soldier would shoot at an enemy, plain,
     * spectral or tipped with harmful or neutral effects ({@link com.factionclash.npc.Quiver#shootable}, since task T3);
     * a tipped arrow with a beneficial effect is no stock for the archers, so it never holds back the blacksmith or the
     * trader. The one predicate for the storehouse, the backpacks and the dump.
     */
    public static boolean isArrow(ItemStack s) {
        return com.factionclash.npc.Quiver.shootable(s);
    }

    /** The arrows in the base's storehouse (the chests alone). */
    public static int storedArrows(ServerLevel level, BaseState b) {
        return FactionStorage.count(level, b, Logistics::isArrow);
    }

    /**
     * The arrows in the backpacks of the base's members at home ({@link FactionDirector#seenAtHome}: the roll call has
     * them here and they stand in a home area), never a member away, whose stock is unknown until it is back, and never
     * a hero's bound kit arrow, which is no stock: it sits in its own slot, not the backpack, and is never used up.
     * Filling a quiver moves arrows, it does not use them, so the base's arrows count both (arrows.md 3.4).
     */
    public static int carriedArrowsAtHome(ServerLevel level, CampaignData data, BaseState b) {
        FactionState f = data.faction(b.faction);
        int n = 0;
        for (NpcRecord r : f.roster.values()) {
            if (r.alive && r.baseId == b.id && FactionDirector.seenAtHome(level, data, f, r)
                    && level.getEntity(r.uuid) instanceof FactionNpc npc) {
                n += Inv.count(npc.inventory(), Logistics::isArrow);
            }
        }
        return n;
    }

    public static Ledger ledger(BaseState b, Resource r) {
        return b.ledgers.computeIfAbsent(r.name(), k -> new Ledger());
    }

    /** Called by the director: one sample a minute, then the shortage check with messages on every change. */
    public static void tick(ServerLevel level, CampaignData data, BaseState b, long t) {
        Ledger food = ledger(b, Resource.FOOD);
        if (food.size() > 0 && t - food.times()[food.size() - 1] < SAMPLE_TICKS) {
            return;
        }
        for (Resource r : Resource.values()) {
            ledger(b, r).record(t, measure(level, data, b, r));
        }
        data.setDirty();
        int pop = population(data, b);
        check(level, b, "FOOD", foodShort(b, pop),
                () -> String.format("food is running low (%d hunger points, %s) - rationing: one meal each, only food producers recruited",
                        ledger(b, Resource.FOOD).latest(), forecast(ledger(b, Resource.FOOD))),
                "food supply recovered - rationing ends");
        Ledger wood = ledger(b, Resource.WOOD);
        // hysteresis: short below 8 logs, recovered only from 16, so a stock hovering at the edge does not flap
        boolean woodShort = b.shortages.contains("WOOD") ? wood.latest() < 16 : wood.latest() < 8 && !(wood.perDay() > 0);
        check(level, b, "WOOD", woodShort,
                () -> "out of wood (" + wood.latest() + " logs) - no sticks for tools until the woodcutter brings more",
                "wood supply recovered");
        Ledger fuel = ledger(b, Resource.FUEL);
        check(level, b, "FUEL", fuel.latest() == 0 && wood.latest() < 24,
                () -> "no coal, charcoal or spare wood - furnaces and the smoker stand cold",
                "fuel available again");
        // the base's arrows (arrows.md 6.10): short below 128, recovered only from 192, as the wood line's hysteresis
        Ledger arrows = ledger(b, Resource.ARROWS);
        check(level, b, Resource.ARROWS.name(), ArrowRules.shortage(b.shortages.contains(Resource.ARROWS.name()), arrows.latest()),
                () -> arrowShortage(level, data, b), "arrow stock recovered");
    }

    /**
     * The base's arrows shortage line (arrows.md 6.10): the count and its trend, and what the base can do about it with
     * what it has ({@link ArrowRules#shortageClauses}; arrows.md 13, finding 4). With a living blacksmith (task T9; ahead
     * of swords and armour while the shortage is on): "the blacksmith fletches" when feathers and flint, or gravel to dig
     * flint from, are stored, else what it lacks. With a living trader (task T11; from the fletchers it meets, and it
     * keeps the flint and feathers): "the trader buys" when its faction knows a trading village within its range
     * ({@code TraderJob.nearestVillage}) and it has something to pay with (emeralds or goods to sell stored,
     * {@code TraderJob.canPay}, or it is away on a trip with its pack), else which of the two it lacks. Both are members
     * of the base whether at home or away.
     */
    public static String arrowShortage(ServerLevel level, CampaignData data, BaseState b) {
        Ledger arrows = ledger(b, Resource.ARROWS);
        String line = String.format("arrows are running low (%d in the storehouse and quivers at home, %s)", arrows.latest(), forecast(arrows));
        boolean smith = hasLiving(data, b, NpcRole.BLACKSMITH), trader = hasLiving(data, b, NpcRole.TRADER);
        int feathers = 0, flint = 0, gravel = 0;
        if (smith) {
            feathers = FactionStorage.count(level, b, s -> s.is(Items.FEATHER));
            flint = FactionStorage.count(level, b, s -> s.is(Items.FLINT));
            gravel = FactionStorage.count(level, b, s -> s.is(Items.GRAVEL));
        }
        boolean village = false, pay = false;
        if (trader) {
            village = com.factionclash.work.TraderJob.nearestVillage(data.faction(b.faction), b) != null;
            pay = village && (traderAway(data, b) || com.factionclash.work.TraderJob.canPay(level, b));
        }
        List<String> doing = ArrowRules.shortageClauses(smith, feathers, flint, gravel, trader, village, pay);
        return doing.isEmpty() ? line : line + " - " + String.join(", ", doing);
    }

    /** A living trader of the base away from home with its pack, by its faction's roster (its trip under way). */
    private static boolean traderAway(CampaignData data, BaseState b) {
        return data.faction(b.faction).roster.values().stream().anyMatch(r -> r.alive && r.baseId == b.id && r.role == NpcRole.TRADER
                && r.where != com.factionclash.logic.campaign.Whereabouts.State.HERE);
    }

    /** A living member of the base in this role, by its faction's roster (at home or away). */
    private static boolean hasLiving(CampaignData data, BaseState b, NpcRole role) {
        return data.faction(b.faction).roster.values().stream().anyMatch(r -> r.alive && r.baseId == b.id && r.role == role);
    }

    /**
     * The base's arrows the blacksmith keeps up (arrows.md 5.1, 7): {@code war.arrowTarget}, but never less than a full
     * ranged garrison's quivers plus one ({@link ArrowRules#effectiveTarget}), so no config can stall the ranged hire.
     */
    public static int arrowTarget() {
        return ArrowRules.effectiveTarget(FCConfig.ARROW_TARGET.get(),
                ArrowRules.rangedCap(FCConfig.RANGED_SHARE.get(), FactionDirector.MAX_SOLDIERS), FCConfig.QUIVER_ARROWS.get());
    }

    /**
     * Short of food: less than a day's meals for everyone in store, or at this rate gone within a day and a half.
     * Rationing then lasts until there is a day and a half of meals in store and the stock is not falling fast, so
     * a stock hovering at the limit does not switch it on and off.
     */
    private static boolean foodShort(BaseState b, int pop) {
        Ledger food = ledger(b, Resource.FOOD);
        if (!FCConfig.HUNGER.get() || pop == 0) {
            return false;
        }
        if (b.shortages.contains("FOOD")) {
            return food.latest() < pop * FOOD_PER_NPC_DAY * 3 / 2 || food.daysLeft() < 1.5;
        }
        return food.latest() < pop * FOOD_PER_NPC_DAY || food.daysLeft() < 1.5;
    }

    private static void check(ServerLevel level, BaseState b, String key, boolean shortNow,
                              java.util.function.Supplier<String> warn, String recovered) {
        boolean was = b.shortages.contains(key);
        if (shortNow == was) {
            return;
        }
        if (shortNow) {
            b.shortages.add(key);
            Messages.toFaction(level.getServer(), b.faction, Component.literal("Logistics: " + warn.get()).withStyle(ChatFormatting.GOLD));
        } else {
            b.shortages.remove(key);
            Messages.toFaction(level.getServer(), b.faction, Component.literal("Logistics: " + recovered).withStyle(ChatFormatting.GREEN));
        }
    }

    public static String forecast(Ledger l) {
        double r = l.perDay();
        if (Double.isNaN(r)) {
            return "trend not known yet";
        }
        String trend = String.format("%+d/day", Math.round(r));
        double days = l.daysLeft();
        if (Double.isInfinite(days)) {
            return trend;
        }
        return trend + (days < 0.1 ? ", gone now" : String.format(", gone in about %.1f days", days));
    }

    /** Rationing is on while the base is short of food. */
    public static boolean rationing(BaseState b) {
        return b != null && b.shortages.contains("FOOD");
    }

    /** Food kept back from recruitment payments: a day's meals for everyone already living at the base. */
    public static int foodReserve(CampaignData data, BaseState b) {
        return FCConfig.HUNGER.get() ? population(data, b) * FOOD_PER_NPC_DAY : 0;
    }

    /** Roles that bring food in: still recruited while rationing. */
    public static boolean producesFood(NpcRole r) {
        return r == NpcRole.FARMER || r == NpcRole.FISHERMAN || r == NpcRole.BUTCHER || r == NpcRole.ANIMAL_CARER || r == NpcRole.CHEF;
    }

    public static int population(CampaignData data, BaseState b) {
        int n = 0;
        for (NpcRecord r : data.faction(b.faction).roster.values()) {
            if (r.alive && r.baseId == b.id) {
                n++;
            }
        }
        return n;
    }

    /** Lines for the reporting station's overview. */
    public static List<String> report(BaseState b) {
        List<String> out = new ArrayList<>();
        for (Resource r : Resource.values()) {
            Ledger l = ledger(b, r);
            if (l.size() == 0) {
                continue;
            }
            out.add((b.shortages.contains(r.name()) ? "! " : "  ") + r.label + ": " + l.latest() + " " + r.unit + " (" + forecast(l) + ")");
        }
        return out;
    }
}
