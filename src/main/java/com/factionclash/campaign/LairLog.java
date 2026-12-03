package com.factionclash.campaign;

import com.factionclash.FactionClash;
import com.factionclash.logic.campaign.LairPolicy;
import com.factionclash.npc.FactionNpc;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

import java.util.List;

/**
 * The operators' record of the Hollow's lairs ({@code docs/design/lair_energy.md} 4.5 and 7.4, task T7): one
 * {@code FC_LAIR {json}} line in the server log per event, for {@code tools/rolltrack.py} (lair.jsonl, lair.log) and
 * {@code tools/warcheck.py}'s "lairs" section. Each line has {@code ev} (what happened), {@code t} (the game time) and
 * {@code lair} (the lair's base id):
 * <ul>
 *   <li>{@code decision}: the lair's choice, written with the prose line "Hollow lair N: ..." when its reason changes
 *   ({@link LairPolicy#logDue}): action, rule, reason, the building or kind, and the energy the choice read;</li>
 *   <li>{@code raid}: a raid launched, with its target and every raider by UUID and kind;</li>
 *   <li>{@code raid_end}: the raid over, why ({@code fell}: its target fell to the raiders; {@code target_gone}: fallen to
 *   someone else, or no longer a base; {@code no_raiders}: none of the raiders is loaded and alive; {@code timeout}: 24000
 *   ticks), and the survivors leashed home again by UUID;</li>
 *   <li>{@code death}: each of its monsters' deaths (one not cancelled), with its place, whether that was on the lair's
 *   ground, the raid it was on (-1: none), the damage's kind and the killer.</li>
 * </ul>
 * Never said in chat, and no faction reads it. Server thread only.
 */
public final class LairLog {
    private LairLog() {
    }

    /** The line's prefix in the server log. */
    public static final String PREFIX = "FC_LAIR";

    /** Writes {@code j} as one {@code FC_LAIR} line. */
    public static void write(JsonObject j) {
        FactionClash.LOGGER.info(PREFIX + " {}", j);
    }

    private static JsonObject line(String ev, long t, BaseState lair) {
        JsonObject j = new JsonObject();
        j.addProperty("ev", ev);
        j.addProperty("t", t);
        j.addProperty("lair", lair.id);
        return j;
    }

    /** The lair's choice at {@code t}, with the energy it read ({@code energy}). */
    public static JsonObject decision(BaseState lair, LairPolicy.Decision d, int energy, long t) {
        JsonObject j = line("decision", t, lair);
        j.addProperty("action", d.action().name());
        j.addProperty("rule", d.rule());
        j.addProperty("reason", d.reason());
        if (d.building() != null) {
            j.addProperty("building", d.building().name());
            j.addProperty("standing", d.building().standing());
            j.addProperty("planned", d.building().planned());
        }
        if (d.kind() != null) {
            j.addProperty("mob", d.kind().name().toLowerCase());
        }
        j.addProperty("energy", energy);
        j.addProperty("text", LairPolicy.describe(d, energy));
        return j;
    }

    /** A raid launched at {@code t} on {@code target} with {@code party}. */
    public static JsonObject raid(BaseState lair, BaseState target, List<Mob> party, long t) {
        JsonObject j = line("raid", t, lair);
        j.addProperty("target", target.id);
        j.addProperty("subject", target.faction.id);
        j.addProperty("targetCenter", target.center.toShortString());
        j.add("party", mobs(party));
        return j;
    }

    /** The raid on {@code targetId} ({@code target}: null when it is no longer a base) over at {@code t}, and why. */
    public static JsonObject raidEnd(BaseState lair, int targetId, BaseState target, List<Mob> survivors, long since, long t, String why) {
        JsonObject j = line("raid_end", t, lair);
        j.addProperty("target", targetId);
        j.addProperty("subject", target == null ? "" : target.faction.id);
        j.addProperty("why", why);
        j.addProperty("launchedAt", since);
        j.add("survivors", mobs(survivors));
        return j;
    }

    /**
     * The death of {@code dead}, a monster of {@code lair}, by {@code source} at {@code t}: its UUID and kind, its place,
     * whether that was on the lair's ground ({@link FactionDirector#atLair}), the raid it was on (its target's base id, -1
     * for none), whether it is one the lair still counted, the damage's kind ({@code cause}, vanilla's message id: "player",
     * "mob", "arrow", "lava", "genericKill" for an operator's {@code /kill}), and the killer ({@link #killer}).
     */
    public static JsonObject death(BaseState lair, LivingEntity dead, DamageSource source, boolean counted, long t) {
        JsonObject j = line("death", t, lair);
        j.addProperty("uuid", dead.getUUID().toString());
        j.addProperty("mob", BuiltInRegistries.ENTITY_TYPE.getKey(dead.getType()).getPath());
        j.addProperty("pos", dead.blockPosition().toShortString());
        j.addProperty("onGround", FactionDirector.atLair(lair, dead.blockPosition()));
        j.addProperty("raid", dead.getPersistentData().getInt("factionclash_raid") - 1);
        j.addProperty("counted", counted);
        j.addProperty("cause", source.getMsgId());
        j.addProperty("generic", source.is(DamageTypes.GENERIC_KILL));
        j.add("killer", killer(source));
        return j;
    }

    /**
     * Who killed: the entity the damage is credited to (an arrow's shooter, not the arrow), as {@code type} ("player",
     * "npc", "hero", "mob" or "none"), {@code name}, {@code faction} (a faction member's or hero's, else absent) and
     * {@code entity} (its vanilla or mod type id).
     */
    public static JsonObject killer(DamageSource source) {
        JsonObject k = new JsonObject();
        Entity e = source.getEntity();
        if (e == null) {
            k.addProperty("type", "none");
            return k;
        }
        String type = e instanceof ServerPlayer ? "player" : e instanceof com.factionclash.hero.HeroEntity ? "hero"
                : e instanceof FactionNpc ? "npc" : "mob";
        k.addProperty("type", type);
        k.addProperty("name", e.getName().getString());
        if (e instanceof FactionNpc n && n.getFaction() != null) {
            k.addProperty("faction", n.getFaction().id);
        }
        k.addProperty("entity", BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString());
        return k;
    }

    private static JsonArray mobs(List<Mob> list) {
        JsonArray a = new JsonArray();
        for (Mob m : list) {
            JsonObject o = new JsonObject();
            o.addProperty("uuid", m.getUUID().toString());
            o.addProperty("mob", BuiltInRegistries.ENTITY_TYPE.getKey(m.getType()).getPath());
            o.addProperty("pos", m.blockPosition().toShortString());
            a.add(o);
        }
        return a;
    }
}
