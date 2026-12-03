package com.factionclash.npc;

import com.factionclash.hero.HeroKit;
import com.factionclash.logic.combat.ArrowRules;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Unit;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;

/**
 * An NPC's arrows ({@code docs/design/arrows.md} 2.1, task T3): the arrow stacks in its backpack, as a player's arrows
 * are the arrows in its inventory. There is no quiver item and no slot of its own; the old one-arrow slot
 * ({@link FactionNpc#ammo}) holds only a hero's bound kit arrow, which is never used up.
 *
 * <p>Arrows are classed by {@link ArrowRules#kind} from the effects their shot applies: special (spectral, or tipped
 * with harmful or neutral effects) before plain, as a player loads its best arrows, and never one that would help its
 * target (a tipped arrow with a beneficial effect, or Harming at the undead, whom it heals).
 *
 * <p>Whether an archer can shoot ({@link #has}) and what it shoots ({@link #draw}) come from here (task T3), and since
 * task T4 each shot costs what it costs a player ({@link #cost}, vanilla's {@code ProjectileWeaponItem.useAmmo} rule):
 * one arrow taken from the stack, or nothing for a shot vanilla makes free (Infinity with a plain arrow), whose arrow
 * is then marked intangible, as vanilla marks it. A hero's bound kit arrow is never used up and its shots are free.
 *
 * <p>Since task T5 every faction NPC picks up the arrows it touches ({@link #touch}), by a survival player's rule.
 *
 * <p>Since task T7 a ranged soldier whose arrows run out draws its sidearm, a sword or an axe from its backpack, and
 * takes its bow back when it has arrows again ({@link #armForFight}).
 */
public final class Quiver {
    private Quiver() {
    }

    /** Whether this stack is an arrow at all (any arrow item, plain, tipped or spectral). */
    public static boolean isArrow(ItemStack s) {
        return !s.isEmpty() && s.getItem() instanceof ArrowItem;
    }

    /** An arrow's class (arrows.md 2.1) from the effects of its {@code PotionContents}; a spectral arrow is special. */
    public static ArrowRules.Kind kind(ItemStack s) {
        List<ArrowRules.Category> cats = new ArrayList<>();
        for (MobEffectInstance e : s.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).getAllEffects()) {
            cats.add(ArrowRules.Category.valueOf(e.getEffect().value().getCategory().name()));
        }
        return ArrowRules.kind(s.is(Items.SPECTRAL_ARROW), cats);
    }

    /** Whether its shot carries Instant Damage (it heals the undead). */
    private static boolean harming(ItemStack s) {
        for (MobEffectInstance e : s.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).getAllEffects()) {
            if (e.is(MobEffects.HARM)) {
                return true;
            }
        }
        return false;
    }

    /** Whether Poison is the only effect its shot carries (the undead ignore it). */
    private static boolean poisonOnly(ItemStack s) {
        boolean any = false;
        for (MobEffectInstance e : s.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).getAllEffects()) {
            if (!e.is(MobEffects.POISON)) {
                return false;
            }
            any = true;
        }
        return any;
    }

    /**
     * An arrow a soldier shoots at an enemy at all (not {@link ArrowRules.Kind#NEVER}): the arrows it takes, keeps and
     * counts. A tipped arrow with a beneficial effect stays in the storehouse, and the base's arrows do not count it.
     */
    public static boolean shootable(ItemStack s) {
        return isArrow(s) && !HeroKit.isKit(s) && kind(s) != ArrowRules.Kind.NEVER;
    }

    /** A plain arrow ({@link ArrowRules.Kind#PLAIN}), the one an Infinity bow does not use up. */
    public static boolean plain(ItemStack s) {
        return isArrow(s) && !HeroKit.isKit(s) && kind(s) == ArrowRules.Kind.PLAIN;
    }

    /** A special arrow ({@link ArrowRules.Kind#SPECIAL}), drawn and taken before plain ones. */
    public static boolean special(ItemStack s) {
        return isArrow(s) && !HeroKit.isKit(s) && kind(s) == ArrowRules.Kind.SPECIAL;
    }

    /** Whether the target is undead ({@code inverted_healing_and_harm}; vanilla's poison-immune tag holds the same). */
    private static boolean undead(LivingEntity target) {
        return target != null && target.isInvertedHealAndHarm();
    }

    /** Its draw order at this target ({@link ArrowRules#drawOrder}), {@link ArrowRules#NOT_SHOT} for one it never shoots. */
    public static int drawOrder(ItemStack s, LivingEntity target) {
        if (!isArrow(s) || HeroKit.isKit(s)) {
            return ArrowRules.NOT_SHOT;
        }
        return ArrowRules.drawOrder(kind(s), harming(s), poisonOnly(s), undead(target));
    }

    /** Whether it holds a hero's bound kit arrow (never used up, its shots free: arrows.md 6.7). */
    public static boolean hasKitArrow(FactionNpc npc) {
        return HeroKit.isKit(npc.ammo());
    }

    /** The backpack's arrows it would shoot at an enemy ({@link #shootable}), every kind together. */
    public static int count(FactionNpc npc) {
        int n = 0;
        for (int i = 0; i < npc.inventory().getContainerSize(); i++) {
            ItemStack s = npc.inventory().getItem(i);
            if (shootable(s)) {
                n += s.getCount();
            }
        }
        return n;
    }

    /** The backpack's plain arrows. */
    public static int plainCount(FactionNpc npc) {
        int n = 0;
        for (int i = 0; i < npc.inventory().getContainerSize(); i++) {
            ItemStack s = npc.inventory().getItem(i);
            if (plain(s)) {
                n += s.getCount();
            }
        }
        return n;
    }

    /**
     * An arrow its ranged weapon ({@link #rangedWeapon}) shoots for nothing: a shot of it costs 0 by vanilla's rule
     * ({@link #cost}). Vanilla's Infinity spares only the item {@code minecraft:arrow} ({@code infinity.json} matches that
     * item), so a tipped arrow with no effect (Water, Mundane: {@link ArrowRules.Kind#PLAIN}) is paid for like any other,
     * and a player with the same bow keeps a real arrow, not that one (the review of 2026-12-03, finding 1).
     */
    public static boolean free(FactionNpc npc, ItemStack s) {
        if (!shootable(s) || !(npc.level() instanceof ServerLevel)) {
            return false;
        }
        ItemStack weapon = rangedWeapon(npc);
        return !weapon.isEmpty() && cost(npc, weapon, s) == 0;
    }

    /** The backpack's arrows its ranged weapon shoots for nothing ({@link #free}): what an Infinity bow's quiver counts. */
    public static int freeCount(FactionNpc npc) {
        int n = 0;
        for (int i = 0; i < npc.inventory().getContainerSize(); i++) {
            ItemStack s = npc.inventory().getItem(i);
            if (free(npc, s)) {
                n += s.getCount();
            }
        }
        return n;
    }

    /**
     * Whether it has an arrow it would shoot at this target (arrows.md 2.2): its kit arrow, or a backpack arrow that
     * would not help the target ({@code null}: any target, so any arrow that is not {@link ArrowRules.Kind#NEVER}). A
     * crossbow already loaded ({@code CHARGED_PROJECTILES}) shoots its load and nothing else, as a player's does (it
     * cannot be charged again over a load): it has an arrow when it would shoot that load at this target, and none with a
     * load it would not ({@link #loadBlocks}: a Healing arrow, a firework), whatever its backpack holds (the review of
     * 2026-12-03, finding 2). The crossbow read is its ranged weapon in its hand or waiting in its backpack
     * ({@link #rangedWeapon}). Whether it has a bow or crossbow to shoot with is {@link #canShoot}.
     */
    public static boolean has(FactionNpc npc, LivingEntity target) {
        ItemStack weapon = rangedWeapon(npc);
        if (charged(weapon)) {
            return !load(weapon, target).isEmpty();
        }
        return hasKitArrow(npc) || best(npc, target) >= 0;
    }

    /**
     * Whether it can shoot this target now or once its bow is back in its hand: a hero's kit arrow, or a bow or crossbow
     * of its role in its hand or its backpack ({@link #rangedWeapon}) and an arrow for it ({@link #has}). A ranged soldier
     * whose bow broke has arrows and nothing to shoot them with (the review of 2026-12-03, findings 3 and 6).
     */
    public static boolean canShoot(FactionNpc npc, LivingEntity target) {
        return hasKitArrow(npc) || !rangedWeapon(npc).isEmpty() && has(npc, target);
    }

    /** Whether this is a crossbow already loaded ({@code CHARGED_PROJECTILES} not empty). */
    private static boolean charged(ItemStack weapon) {
        if (!(weapon.getItem() instanceof CrossbowItem)) {
            return false;
        }
        ChargedProjectiles charged = weapon.get(DataComponents.CHARGED_PROJECTILES);
        return charged != null && !charged.isEmpty();
    }

    /**
     * Whether this crossbow holds a load it would not shoot at this target (a firework, a tipped arrow that would help
     * it): a player's crossbow fires what it holds when used and cannot be charged over it, so until that load goes the
     * crossbow shoots nothing at this target (the review of 2026-12-03, finding 2).
     */
    public static boolean loadBlocks(ItemStack weapon, LivingEntity target) {
        return charged(weapon) && load(weapon, target).isEmpty();
    }

    /**
     * The arrow a crossbow is already loaded with ({@code CHARGED_PROJECTILES}: a crossbow stored charged, say), as one
     * shot, when it would shoot it at this target; empty otherwise. A load it would not shoot at this target (a
     * firework, a tipped arrow that would help it) stays in the crossbow, and nothing is shot over it
     * ({@link #loadBlocks}).
     */
    private static ItemStack load(ItemStack weapon, LivingEntity target) {
        if (!(weapon.getItem() instanceof CrossbowItem)) {
            return ItemStack.EMPTY;
        }
        ChargedProjectiles charged = weapon.get(DataComponents.CHARGED_PROJECTILES);
        if (charged == null || charged.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack first = charged.getItems().get(0); // the loaded arrow (a multishot load's other two are its free copies)
        return isArrow(first) && drawOrder(first, target) != ArrowRules.NOT_SHOT ? first.copyWithCount(1) : ItemStack.EMPTY;
    }

    /** Whether the crossbow in its hand is already loaded with an arrow it would shoot at this target (2.2). */
    public static boolean loaded(FactionNpc npc, LivingEntity target) {
        return !load(npc.getMainHandItem(), target).isEmpty();
    }

    /** The backpack slot of the arrow it draws first at this target, or -1 with none it would shoot. */
    private static int best(FactionNpc npc, LivingEntity target) {
        int bestSlot = -1, bestOrder = Integer.MAX_VALUE;
        for (int i = 0; i < npc.inventory().getContainerSize(); i++) {
            int o = drawOrder(npc.inventory().getItem(i), target);
            if (o != ArrowRules.NOT_SHOT && o < bestOrder) {
                bestOrder = o;
                bestSlot = i;
            }
        }
        return bestSlot;
    }

    /**
     * The arrow for one shot at this target, or empty with none to shoot (arrows.md 2.2), used up as a player's would be:
     * <ol>
     *   <li>a crossbow already loaded fires its load first and takes nothing from the backpack, as vanilla does; the
     *       crossbow is then empty. With a load it would not shoot at this target it shoots nothing: a player's crossbow
     *       is not charged over its load ({@link #loadBlocks});</li>
     *   <li>a hero's bound kit arrow is never used up: the shot is a copy without the kit mark, marked intangible (its
     *       arrow cannot be picked up, so a kit is no source of arrows);</li>
     *   <li>else the first backpack arrow by draw order (special before plain; never one that would help the target),
     *       at vanilla's cost ({@link #cost}): with 0 (Infinity with a plain arrow) the shot is an intangible copy and
     *       the stack keeps its count, as vanilla's {@code useAmmo} does; otherwise that many arrows are taken.</li>
     * </ol>
     */
    public static ItemStack draw(FactionNpc npc, ItemStack weapon, LivingEntity target) {
        ItemStack loaded = load(weapon, target);
        if (!loaded.isEmpty()) {
            weapon.set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY);
            return loaded;
        }
        if (charged(weapon)) {
            return ItemStack.EMPTY;
        }
        if (hasKitArrow(npc)) {
            return intangible(HeroKit.unmark(npc.ammo().copyWithCount(1)));
        }
        int slot = best(npc, target);
        if (slot < 0) {
            return ItemStack.EMPTY;
        }
        ItemStack arrows = npc.inventory().getItem(slot);
        int cost = cost(npc, weapon, arrows);
        if (cost > arrows.getCount()) {
            return ItemStack.EMPTY;
        }
        if (cost == 0) {
            return intangible(arrows.copyWithCount(1));
        }
        ItemStack shot = arrows.split(cost);
        if (arrows.isEmpty()) {
            npc.inventory().setItem(slot, ItemStack.EMPTY);
        }
        npc.inventory().setChanged();
        return shot;
    }

    /** A free shot's arrow: marked as vanilla marks one, so the arrow made from it cannot be picked up. */
    private static ItemStack intangible(ItemStack shot) {
        shot.set(DataComponents.INTANGIBLE_PROJECTILE, Unit.INSTANCE);
        return shot;
    }

    /**
     * What one shot of this weapon costs from this arrow stack, by vanilla's rule for every shooter
     * ({@code ProjectileWeaponItem.useAmmo}): nothing for a shooter with infinite materials (a creative player) or an
     * arrow NeoForge's {@code ArrowItem.isInfinite} spares, else {@code EnchantmentHelper.processAmmoUse} (Infinity
     * gives 0 for a plain arrow, 1 for any other).
     */
    public static int cost(FactionNpc npc, ItemStack weapon, ItemStack arrow) {
        if (!(npc.level() instanceof ServerLevel level) || npc.hasInfiniteMaterials()
                || (arrow.getItem() instanceof ArrowItem ai && ai.isInfinite(arrow, weapon, npc))) {
            return 0;
        }
        return EnchantmentHelper.processAmmoUse(level, weapon, arrow, 1);
    }

    /**
     * Whether its weapon spares plain arrows: a shot of a plain {@code minecraft:arrow} costs nothing ({@link #cost},
     * vanilla's rule for a player's shot: Infinity). Such an archer keeps 1 arrow its weapon shoots for nothing
     * ({@link #free}), not a quiver (arrows.md 3.1). Its weapon is its ranged weapon ({@link #rangedWeapon}): the one in
     * its hand, or its bow waiting in its backpack while it fights with its sidearm (task T7).
     */
    public static boolean freePlain(FactionNpc npc) {
        ItemStack weapon = rangedWeapon(npc);
        if (weapon.isEmpty() || !(npc.level() instanceof ServerLevel)) {
            return false;
        }
        return cost(npc, weapon, new ItemStack(Items.ARROW)) == 0;
    }

    // ---------------------------------------------------------------- sidearms (arrows.md 3.3, task T7)

    /**
     * A sidearm: a sword or an axe (vanilla's {@code swords} and {@code axes} tags), the melee weapon a ranged soldier
     * carries for when its arrows run out. Never a hero's kit item.
     */
    public static boolean isSidearm(ItemStack s) {
        return !s.isEmpty() && (s.is(ItemTags.SWORDS) || s.is(ItemTags.AXES)) && !HeroKit.isKit(s);
    }

    /** Its best sidearm in its backpack (material, then enchantments: {@code Job.gearScore}), its slot, or -1 with none. */
    public static int sidearmSlot(FactionNpc npc) {
        int best = -1, bestScore = Integer.MIN_VALUE;
        for (int i = 0; i < npc.inventory().getContainerSize(); i++) {
            ItemStack s = npc.inventory().getItem(i);
            if (isSidearm(s)) {
                int score = com.factionclash.work.Job.gearScore(s, ToolKind.tierOf(s));
                if (score > bestScore) {
                    best = i;
                    bestScore = score;
                }
            }
        }
        return best;
    }

    /** Whether it has a sidearm, in its hand or in its backpack. */
    public static boolean hasSidearm(FactionNpc npc) {
        return isSidearm(npc.getMainHandItem()) || sidearmSlot(npc) >= 0;
    }

    /**
     * The backpack slot of its role's weapon (an archer's bow, a crossbowman's crossbow) waiting there, or -1: the best
     * one ({@code Job.gearScore}: material, then enchantments; a worn one counts less), the first of equals. Its own bow
     * comes back to its hand, not a worse one it picked up on a raid (the review of 2026-12-03, finding 8).
     */
    public static int stowedWeaponSlot(FactionNpc npc) {
        ToolKind kind = npc.getRole().tool;
        if (kind != ToolKind.BOW && kind != ToolKind.CROSSBOW) {
            return -1;
        }
        int best = -1, bestScore = Integer.MIN_VALUE;
        for (int i = 0; i < npc.inventory().getContainerSize(); i++) {
            ItemStack s = npc.inventory().getItem(i);
            if (kind.matches(s)) {
                int score = com.factionclash.work.Job.gearScore(s, ToolKind.tierOf(s));
                if (score > bestScore) {
                    best = i;
                    bestScore = score;
                }
            }
        }
        return best;
    }

    /**
     * Its role's bow or crossbow: the one in its hand, else the best one waiting in its backpack
     * ({@link #stowedWeaponSlot}); empty with none (its bow broke, or it is not a ranged role). The stack itself.
     */
    public static ItemStack rangedWeapon(FactionNpc npc) {
        ToolKind kind = npc.getRole().tool;
        if (kind != ToolKind.BOW && kind != ToolKind.CROSSBOW) {
            return ItemStack.EMPTY;
        }
        if (kind.matches(npc.getMainHandItem())) {
            return npc.getMainHandItem();
        }
        int slot = stowedWeaponSlot(npc);
        return slot < 0 ? ItemStack.EMPTY : npc.inventory().getItem(slot);
    }

    /**
     * The tier ({@link ToolKind#tierOf}: a bow or crossbow is 1) of its role's weapon in its hand or waiting in its
     * backpack, or -1 with none (the council's party, arrows.md 6.2, task T8).
     */
    public static int rangedWeaponTier(FactionNpc npc) {
        ToolKind kind = npc.getRole().tool;
        if (kind != ToolKind.BOW && kind != ToolKind.CROSSBOW) {
            return -1;
        }
        if (kind.matches(npc.getMainHandItem())) {
            return ToolKind.tierOf(npc.getMainHandItem());
        }
        int slot = stowedWeaponSlot(npc);
        return slot < 0 ? -1 : ToolKind.tierOf(npc.inventory().getItem(slot));
    }

    /** The tier of its best sidearm, in its hand or in its backpack, or -1 with none (the council's party, task T8). */
    public static int sidearmTier(FactionNpc npc) {
        int tier = isSidearm(npc.getMainHandItem()) ? ToolKind.tierOf(npc.getMainHandItem()) : -1;
        int slot = sidearmSlot(npc);
        return slot < 0 ? tier : Math.max(tier, ToolKind.tierOf(npc.inventory().getItem(slot)));
    }

    /** Whether it holds its sidearm while its bow or crossbow waits in its backpack: it drew it when its arrows ran out. */
    public static boolean sidearmDrawn(FactionNpc npc) {
        return isSidearm(npc.getMainHandItem()) && stowedWeaponSlot(npc) >= 0;
    }

    /**
     * Its sidearm and its bow change hands as its arrows run out and come back (arrows.md 3.3, task T7), as a player
     * switches hotbar slots. Run from {@code FactionNpc}'s tick, since its job is paused while it fights. A ranged
     * soldier (not a hero with its bound kit arrow, which never runs out) with a live target, its bow or crossbow in hand
     * and no arrow it can shoot at that target ({@link #has}) takes its best sidearm from its backpack into its hand, the
     * bow going into that slot; the melee goal then fights. It takes its best bow back ({@link #stowedWeaponSlot}) when
     * the fight is over (no live target), or when it has an arrow it can shoot at its target again and no enemy stands
     * within its kite distance. With no sidearm it keeps its bow in hand and fights with its fists, as before. With
     * nothing in its hand (its bow or its sidearm broke: tool wear) it takes up what it would fight with, as a player
     * picks another hotbar slot: its bow when it has an arrow for it and no enemy within its kite distance (or no sidearm),
     * else its sidearm, else its bow; with no fight, its bow (the review of 2026-12-03, findings 3 and 6). Returns whether
     * it swapped.
     */
    public static boolean armForFight(FactionNpc npc) {
        if (!npc.rangedFighter() || hasKitArrow(npc)) {
            return false;
        }
        LivingEntity t = npc.getTarget();
        boolean fighting = t != null && t.isAlive();
        ItemStack hand = npc.getMainHandItem();
        int bow = stowedWeaponSlot(npc);
        if (hand.isEmpty()) {
            int side = sidearmSlot(npc);
            int slot;
            if (!fighting) {
                slot = bow;
            } else if (bow >= 0 && has(npc, t) && (side < 0 || !enemyWithin(npc, npc.kiteDistance()))) {
                slot = bow;
            } else {
                slot = side >= 0 ? side : bow;
            }
            if (slot < 0) {
                return false;
            }
            swapHand(npc, slot);
            return true;
        }
        if (fighting && npc.getRole().tool.matches(hand) && !has(npc, t)) {
            int slot = sidearmSlot(npc);
            if (slot < 0) {
                return false;
            }
            swapHand(npc, slot);
            return true;
        }
        if (isSidearm(hand) && bow >= 0 && (!fighting || has(npc, t) && !enemyWithin(npc, npc.kiteDistance()))) {
            swapHand(npc, bow);
            return true;
        }
        return false;
    }

    /** Whether an enemy ({@code FactionNpc.isEnemy}) stands within {@code dist} of it. */
    private static boolean enemyWithin(FactionNpc npc, double dist) {
        for (LivingEntity e : npc.level().getEntitiesOfClass(LivingEntity.class, npc.getBoundingBox().inflate(dist))) {
            if (e != npc && e.isAlive() && !e.isSpectator() && npc.isEnemy(e) && npc.distanceTo(e) <= dist) {
                return true;
            }
        }
        return false;
    }

    /** Its hand and this backpack slot change places (nothing is made or lost); a draw under way is let go. */
    private static void swapHand(FactionNpc npc, int slot) {
        ItemStack hand = npc.getMainHandItem().copy();
        ItemStack from = npc.inventory().getItem(slot).copy();
        if (npc.isUsingItem()) {
            npc.stopUsingItem();
        }
        npc.setAiming(false);
        npc.inventory().setItem(slot, hand);
        npc.setItemSlot(EquipmentSlot.MAINHAND, from);
        npc.setDropChance(EquipmentSlot.MAINHAND, 2.0F);
        npc.inventory().setChanged();
    }

    /**
     * Whether a shooter without infinite materials may pick this arrow up by touch now (arrows.md 2.4, task T5), by
     * vanilla's rule for a survival player ({@code AbstractArrow.playerTouch} and {@code tryPickup}): in the ground (or
     * without physics), done shaking, and {@code ALLOWED}. A {@code CREATIVE_ONLY} arrow (a free shot: Infinity, a hero's
     * kit arrow) needs infinite materials, which no NPC has, and nobody takes a {@code DISALLOWED} one (a skeleton's). Only
     * arrows: a thrown trident's pickup item is no arrow, and vanilla lets only its thrower take it.
     */
    public static boolean pickable(AbstractArrow a) {
        return a.isAlive() && (a.inGround || a.isNoPhysics()) && a.shakeTime <= 0
                && a.pickup == AbstractArrow.Pickup.ALLOWED && isArrow(a.getPickupItemStackOrigin());
    }

    /**
     * Picks up the arrows it touches (arrows.md 2.4, task T5), as {@code Player.aiStep} touches them: every
     * {@link #pickable} arrow in its box grown by 1 x 0.5 x 1 (riding, its box and its mount's together grown by 1 x 0 x
     * 1) goes into its backpack, the arrow it was (a tipped arrow keeps its potion), with the pickup animation, when it
     * fits there; with no room it stays where it is, as for a player whose inventory is full. Returns the arrows taken.
     */
    public static int touch(FactionNpc npc) {
        AABB box = npc.isPassenger() && !npc.getVehicle().isRemoved()
                ? npc.getBoundingBox().minmax(npc.getVehicle().getBoundingBox()).inflate(1.0, 0.0, 1.0)
                : npc.getBoundingBox().inflate(1.0, 0.5, 1.0);
        int taken = 0;
        for (AbstractArrow a : npc.level().getEntitiesOfClass(AbstractArrow.class, box, Quiver::pickable)) {
            ItemStack item = a.getPickupItemStackOrigin().copy();
            if (!com.factionclash.work.Inv.fits(npc.inventory(), item)) {
                continue;
            }
            taken += item.getCount();
            com.factionclash.work.Crafting.addAll(npc.inventory(), item);
            npc.take(a, 1);
            a.discard();
        }
        if (taken > 0) {
            npc.inventory().setChanged();
        }
        return taken;
    }
}
