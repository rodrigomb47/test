package com.factionclash.npc;

import com.factionclash.hero.HeroKit;
import com.factionclash.logic.combat.ArrowRules;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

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
 * <p>Since T3 the read side is switched over: whether an archer can shoot ({@link #has}) and what it shoots
 * ({@link #draw}) come from here. Shots are still free in T3 (a copy, nothing taken from the stack); T4 makes each shot
 * cost what vanilla's {@code EnchantmentHelper.processAmmoUse} says.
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
     * Whether it has an arrow it would shoot at this target (arrows.md 2.2): its kit arrow, or a backpack arrow that
     * would not help the target ({@code null}: any target, so any arrow that is not {@link ArrowRules.Kind#NEVER}).
     */
    public static boolean has(FactionNpc npc, LivingEntity target) {
        if (hasKitArrow(npc)) {
            return true;
        }
        return best(npc, target) >= 0;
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
     * The arrow for one shot at this target, or empty with none to shoot (arrows.md 2.2): a hero's kit arrow, else the
     * first backpack arrow by draw order (special before plain; never one that would help the target). In T3 the shot
     * is still free: this is a copy of one, and the stack keeps its count (T4 makes it cost an arrow).
     */
    public static ItemStack draw(FactionNpc npc, ItemStack weapon, LivingEntity target) {
        if (hasKitArrow(npc)) {
            return npc.ammo().copyWithCount(1);
        }
        int slot = best(npc, target);
        return slot < 0 ? ItemStack.EMPTY : npc.inventory().getItem(slot).copyWithCount(1);
    }

    /**
     * Whether its weapon spares plain arrows: vanilla's {@code processAmmoUse} on a plain arrow gives 0 (Infinity), the
     * rule that decides a player's shot. Such an archer keeps 1 plain arrow, not a quiver (arrows.md 3.1).
     */
    public static boolean freePlain(FactionNpc npc) {
        ItemStack weapon = npc.getMainHandItem();
        if (weapon.isEmpty() || !(npc.level() instanceof ServerLevel level)) {
            return false;
        }
        return EnchantmentHelper.processAmmoUse(level, weapon, new ItemStack(Items.ARROW), 1) == 0;
    }
}
