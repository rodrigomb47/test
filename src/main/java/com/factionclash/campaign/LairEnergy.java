package com.factionclash.campaign;

import com.factionclash.config.FCConfig;
import com.factionclash.faction.FactionType;
import com.factionclash.logic.campaign.LairRules;
import com.factionclash.npc.FactionNpc;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * The Hollow's energy in the game ({@code docs/design/lair_energy.md} 2, task T2): each lair's own, gathered by the pulse
 * (1 every 400 ticks by day, 3 at night), by a person's death on its ground (10 at once, whoever killed them) and by a
 * kill one of its monsters made away (10, carried in the monster's data and given only once it is back on the ground; a
 * carrier that dies first loses it). It is spent on monsters ({@link LairRuntime}). The rules are the pure
 * {@link LairRules}; this class reads the world and writes {@link BaseState#lairEnergy}.
 *
 * <p>With {@code war.lairEnergy} false nothing here runs: no lair gathers, and a monster carries nothing home.</p>
 */
public final class LairEnergy {
    /** A lair monster's data: the energy it carries home from kills it made away from its lair's ground. */
    public static final String CARRIED_TAG = "factionclash_carried";

    private LairEnergy() {
    }

    /** Whether the energy rules are on ({@code war.lairEnergy}). */
    public static boolean enabled() {
        return FCConfig.LAIR_ENERGY.get();
    }

    /** Adds {@code n} to the lair's energy, held to 0..{@link LairRules#ENERGY_MAX}; returns what it gained. */
    public static int add(CampaignData data, BaseState lair, int n) {
        int before = lair.lairEnergy;
        lair.lairEnergy = LairRules.add(before, n);
        if (lair.lairEnergy != before && data != null) {
            data.setDirty();
        }
        return lair.lairEnergy - before;
    }

    /**
     * One pulse of gathering at the level's {@code dayTime}: {@link LairRules#GAIN_NIGHT} at night (13000 to 22999 of the
     * day), else {@link LairRules#GAIN_DAY}, held to the cap. Returns what it gained. The lair's step calls it once every
     * {@link LairRules#PULSE} ticks ({@link LairRules#onPulse}).
     */
    public static int pulse(CampaignData data, BaseState lair, long dayTime) {
        return add(data, lair, LairRules.gain(LairRules.night(dayTime)));
    }

    /** {@link #pulse(CampaignData, BaseState, long)} with no campaign data to mark (a GameTest's own lair record). */
    public static int pulse(BaseState lair, long dayTime) {
        return pulse(null, lair, dayTime);
    }

    /**
     * Each of the lair's monsters that is back on its ground gives what it carries ({@link #CARRIED_TAG}). Runs every
     * director period with the lair's living monsters. Returns the energy given.
     */
    public static int carryHome(CampaignData data, BaseState lair, List<Mob> mobs) {
        int given = 0;
        for (Mob m : mobs) {
            CompoundTag tag = m.getPersistentData();
            int carried = tag.getInt(CARRIED_TAG);
            if (carried > 0 && m.isAlive() && FactionDirector.atLair(lair, m.blockPosition())) {
                tag.remove(CARRIED_TAG);
                given += add(data, lair, carried);
            }
        }
        return given;
    }

    /** What a monster carries home now (0: nothing). */
    public static int carried(Entity e) {
        return e.getPersistentData().getInt(CARRIED_TAG);
    }

    /**
     * A person as the kill energy counts one (lair_energy.md 2.2): a faction NPC or hero (not a display copy) or a player
     * (not a spectator). Never an animal, a wild monster, a hero's summon or one of the Hollow's own.
     */
    public static boolean person(Entity e) {
        if (e instanceof FactionNpc n) {
            return !n.isDisplayOnly();
        }
        return e instanceof ServerPlayer p && !p.isSpectator();
    }

    /**
     * A death in the world feeds a lair ({@code FCEvents.onDeath}). A person who dies on a standing lair's ground gives
     * that lair {@link LairRules#KILL_ENERGY} at once, whoever killed them, and nothing more is carried for that death. A
     * person who dies elsewhere, killed by a living monster of a standing lair, has that monster carry the energy home.
     * A generic kill (a faction's fall killing its members, an operator's {@code /kill}) is no death in the world and gives
     * nothing.
     *
     * <p>The killer is the death's source entity ({@link DamageSource#getEntity}): the one who struck, or the shooter of
     * an arrow (its owner), never the arrow itself. Since the arrows round (arrows.md 2.3 and 2.4) an NPC's arrow may be
     * picked up by anyone and shot again; a shot made with it is a new arrow owned by its new shooter, so it is that
     * shooter's kill. A skeleton's arrow can be picked up by nobody, and the Hollow's monsters pick up no arrows. A shooter
     * that is itself dying (vanilla keeps a dead mob for its death animation) can carry nothing home: it must be alive.
     * Deaths outside the overworld count for no lair (lairs stand in the overworld; the ground is measured on x and z).</p>
     *
     * <p>Returns the lair credited, or null.</p>
     */
    public static BaseState onDeath(ServerLevel level, LivingEntity dead, DamageSource source) {
        if (!enabled() || level.dimension() != Level.OVERWORLD || level.getServer() == null) {
            return null;
        }
        CampaignData data = CampaignData.get(level.getServer());
        if (CampaignManager.fallen(data, FactionType.HOLLOW)) { // (reads the Hollow's state, never creates it)
            return null;
        }
        boolean person = person(dead);
        boolean generic = source.is(DamageTypes.GENERIC_KILL);
        if (!person || generic) {
            return null;
        }
        BaseState ground = standingLairAt(data, dead);
        BaseState own = killersLair(data, source.getEntity());
        if (ground != null) {
            // on a lair's ground: at once, whoever killed it (lairs stand 100 blocks apart, so one ground at most), and
            // nothing more is carried for it
            if (LairRules.credit(true, false, true, own == ground) == LairRules.Credit.AT_ONCE) {
                add(data, ground, LairRules.KILL_ENERGY);
            }
            return ground;
        }
        if (own != null && LairRules.credit(true, false, false, true) == LairRules.Credit.CARRIED) {
            CompoundTag tag = source.getEntity().getPersistentData();
            tag.putInt(CARRIED_TAG, LairRules.add(tag.getInt(CARRIED_TAG), LairRules.KILL_ENERGY));
            return own;
        }
        return null;
    }

    /** The standing lair on whose ground {@code e} is, or null. */
    private static BaseState standingLairAt(CampaignData data, Entity e) {
        for (BaseState b : data.bases.values()) {
            if (b.kind == BaseState.Kind.LAIR && !b.destroyed && b.center != null && FactionDirector.atLair(b, e.blockPosition())) {
                return b;
            }
        }
        return null;
    }

    /** The standing lair whose living monster {@code killer} is, or null (not a lair monster, dying, or of a fallen lair). */
    private static BaseState killersLair(CampaignData data, Entity killer) {
        if (!(killer instanceof Mob m) || !CampaignManager.lairMonster(m) || !m.isAlive()) {
            return null;
        }
        BaseState own = data.base(m.getPersistentData().getInt(BaseBuilder.LAIR_TAG));
        return own != null && own.kind == BaseState.Kind.LAIR && !own.destroyed ? own : null;
    }
}
