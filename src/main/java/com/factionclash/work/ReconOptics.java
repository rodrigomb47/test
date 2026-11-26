package com.factionclash.work;

import com.factionclash.logic.campaign.ReconOptic;
import com.factionclash.npc.FactionNpc;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.HashSet;
import java.util.Set;

/**
 * The game side of the recon scout's instruments ({@code docs/design/recon.md} 5.6, task R12): which row of
 * {@link ReconOptic} an item is (by its registry id, so a later instrument of the mod's own is a row there and nothing
 * here), the one an NPC has raised to its eye now ({@link #inUse}: what every look reads), and the best one it carries, in
 * its hands or its backpack (what a trip's planning reads). No faction has a tech level yet, so only rows that need none
 * count ({@link ReconOptic#NO_TECH}): the vanilla spyglass, never behind one.
 */
public final class ReconOptics {
    private ReconOptics() {
    }

    /** The instrument {@code s} is, or null (not one: dirt, a sword, an empty slot). */
    public static ReconOptic of(ItemStack s) {
        if (s == null || s.isEmpty()) {
            return null;
        }
        return ReconOptic.byItem(BuiltInRegistries.ITEM.getKey(s.getItem()).toString());
    }

    /** Whether {@code s} is an instrument a recon scout watches through (one a faction with no tech level can use). */
    public static boolean isOptic(ItemStack s) {
        ReconOptic o = of(s);
        return o != null && o.usable(ReconOptic.NO_TECH);
    }

    /**
     * The instrument {@code e} has raised to its eye this moment (the owner's rule of 2026-11-26: "spyglass shouldnt be a
     * passive increase in vision, only when using it"): the item in the hand it is using ({@code LivingEntity.isUsingItem},
     * the spyglass's vanilla use and pose), when that item is an instrument a faction with no tech level can use; the
     * eyes otherwise, whatever it carries or holds lowered. Every look that reaches past the eyes' 72 blocks reads this
     * ({@code BaseWatch.reconSample}); only the planning of a trip ({@link #carried}) reads what it carries.
     */
    public static ReconOptic inUse(LivingEntity e) {
        if (e == null || !e.isUsingItem()) {
            return ReconOptic.NONE;
        }
        ItemStack s = e.getItemInHand(e.getUsedItemHand());
        return isOptic(s) ? of(s) : ReconOptic.NONE;
    }

    /**
     * The best instrument {@code n} carries (its hands, then its backpack): the eyes when it carries none. For planning
     * only (the band of a trip's columns: a scout that carries one may choose a column out to 96, because it will raise it
     * there); a look reaches only as far as the instrument in use at that moment ({@link #inUse}).
     */
    public static ReconOptic carried(FactionNpc n) {
        Set<String> ids = new HashSet<>();
        add(ids, n.getMainHandItem());
        add(ids, n.getOffhandItem());
        for (int i = 0; i < n.inventory().getContainerSize(); i++) {
            add(ids, n.inventory().getItem(i));
        }
        return ReconOptic.best(ids, ReconOptic.NO_TECH);
    }

    private static void add(Set<String> ids, ItemStack s) {
        if (!s.isEmpty()) {
            ids.add(BuiltInRegistries.ITEM.getKey(s.getItem()).toString());
        }
    }
}
