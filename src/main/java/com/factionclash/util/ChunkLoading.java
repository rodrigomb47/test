package com.factionclash.util;

import com.factionclash.FactionClash;
import com.factionclash.campaign.BaseState;
import com.factionclash.campaign.CampaignData;
import com.factionclash.campaign.NpcRecord;
import com.factionclash.config.FCConfig;
import com.factionclash.npc.FactionNpc;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.neoforge.common.world.chunk.TicketController;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Bounded background simulation (spec 20): base areas keep ticking chunk tickets, and NPCs travelling away from
 * home carry a ticking 3x3 chunk ticket with them (a hero in flight a 5x5 one, MOBILITY_AND_WORK 3.5). Nothing else is force-loaded, so the map is not kept loaded as a
 * whole.
 */
public final class ChunkLoading {
    public static final TicketController CONTROLLER = new TicketController(
            ResourceLocation.fromNamespaceAndPath(FactionClash.MODID, "faction_areas"),
            (level, helper) -> {
                CampaignData data = CampaignData.get(level.getServer());
                // Drop block tickets no standing base holds (a base's are held by its heart point): those of bases a
                // new campaign forgot, or left by a crash (review finding 8)
                for (BlockPos owner : java.util.List.copyOf(helper.getBlockTickets().keySet())) {
                    if (staleBlockOwner(data, owner)) {
                        helper.removeAllTickets(owner);
                    }
                }
                // Drop traveller tickets of NPCs that are truly gone (dead or lost; not merely presumed dead by their
                // faction, who may be alive far away and walking home), and old non-ticking ones
                // (they kept chunks loaded without updating the NPCs in them); living NPCs away from home get a
                // ticking area again when the server has started (see restoreTravellers).
                for (Map.Entry<UUID, net.neoforged.neoforge.common.world.chunk.TicketSet> e : Map.copyOf(helper.getEntityTickets()).entrySet()) {
                    UUID owner = e.getKey();
                    NpcRecord r = data.record(owner);
                    boolean lairMob = data.bases.values().stream().anyMatch(b -> b.lairMobs.contains(owner));
                    if ((r == null || r.gone()) && !lairMob) {
                        helper.removeAllTickets(owner);
                    } else {
                        for (long chunk : e.getValue().nonTicking().toLongArray()) {
                            helper.removeTicket(owner, chunk, false);
                        }
                    }
                }
            });

    private static final Map<UUID, Long> TRAVELLER_CHUNK = new HashMap<>();
    /** The radius of each traveller's area when it is not 1 (a hero in flight: 2, a 5x5 area). */
    private static final Map<UUID, Integer> TRAVELLER_RADIUS = new HashMap<>();

    private ChunkLoading() {
    }

    public static boolean enabled() {
        return FCConfig.KEEP_FACTION_AREAS_LOADED.get();
    }

    /** The half-size of the square a Hollow lair forces round its centre: its ground's radius (lair_energy.md 3.2.4). */
    public static final int LAIR_GROUND = com.factionclash.logic.campaign.LairRules.GROUND;

    /** What this server last forced for each base, by the base's id (empty after a restart until it is forced again). */
    private static final Map<Integer, java.util.Set<Long>> BASE_CHUNKS = new HashMap<>();

    /**
     * Forces a base's chunks, ticking ({@code add}), or releases them. A settlement forces the chunks of its MIN/MAX box. A
     * Hollow lair forces its hall's box and, under the energy rules ({@code war.lairEnergy}), its whole ground: the square
     * of {@link #LAIR_GROUND} round its centre, which holds every building it can grow, so a monster that comes out of a
     * nest there ticks with no player near (docs/design/lair_energy.md 3.2.4: vanilla ticks entities only in a forced
     * chunk, not in the loaded ones beside it). A release frees everything the base may have forced: its box, a lair's
     * ground square and whatever this server recorded forcing for it ({@link #forcedChunks}).
     */
    public static void forceBase(ServerLevel level, BaseState base, boolean add) {
        forceBase(level, base, add, base.kind == BaseState.Kind.LAIR && com.factionclash.campaign.LairEnergy.enabled());
    }

    /**
     * Forces ({@code add}) a base's chunks, a lair's whole ground with {@code ground} (else only its hall's box, and the
     * rest of its ground square released: the tickets are saved with the world, so turning the energy rules off must undo
     * them), or releases them all. Forcing is idempotent: a chunk already held is neither held twice nor loaded again.
     * The tickets are held by the base's heart point, so each base's are its own.
     */
    public static void forceBase(ServerLevel level, BaseState base, boolean add, boolean ground) {
        BlockPos owner = base.point(BaseState.HEART);
        BlockPos min = base.point(BaseState.MIN);
        BlockPos max = base.point(BaseState.MAX);
        if (owner == null || min == null || max == null) {
            return;
        }
        boolean lair = base.kind == BaseState.Kind.LAIR && base.center != null;
        java.util.Set<Long> box = boxChunks(base);
        java.util.Set<Long> want = new java.util.LinkedHashSet<>();
        if (add && enabled()) {
            want.addAll(box);
            if (lair && ground) {
                want.addAll(lairGround(base.center));
            }
        }
        // every chunk the base may hold: its box, a lair's ground square, and what this server recorded forcing for it
        // (a GameTest moves a lair's centre)
        java.util.Set<Long> all = new java.util.LinkedHashSet<>(box);
        if (lair) {
            all.addAll(lairGround(base.center));
        }
        all.addAll(BASE_CHUNKS.getOrDefault(base.id, java.util.Set.of()));
        all.addAll(want);
        for (long c : all) {
            CONTROLLER.forceChunk(level, owner, ChunkPos.getX(c), ChunkPos.getZ(c), want.contains(c), true);
        }
        if (want.isEmpty()) {
            BASE_CHUNKS.remove(base.id);
        } else {
            BASE_CHUNKS.put(base.id, want);
        }
    }

    /**
     * Releases every chunk the {@code bases} force (review finding 8): a new campaign runs this on the old one's bases before
     * it forgets them, else their tickets, saved with the world, would keep their chunks ticking for good.
     */
    public static void releaseAll(ServerLevel level, java.util.Collection<BaseState> bases) {
        for (BaseState b : java.util.List.copyOf(bases)) {
            forceBase(level, b, false);
        }
    }

    /**
     * Whether a block ticket of this controller held by {@code owner} belongs to no standing base: {@code owner} is the heart
     * point of no base of the campaign that has not fallen ({@link #forceBase} holds a base's tickets by its heart). The
     * world's load drops such a ticket (review finding 8): one left by a base a new campaign forgot, or by a crash.
     */
    public static boolean staleBlockOwner(CampaignData data, BlockPos owner) {
        for (BaseState b : data.bases.values()) {
            if (!b.destroyed && owner.equals(b.point(BaseState.HEART))) {
                return false;
            }
        }
        return true;
    }

    /** The chunks of a base's MIN/MAX box (a lair's hall), or none when it has no box. */
    public static java.util.Set<Long> boxChunks(BaseState base) {
        BlockPos min = base.point(BaseState.MIN);
        BlockPos max = base.point(BaseState.MAX);
        return min == null || max == null ? java.util.Set.of() : chunks(min.getX(), min.getZ(), max.getX(), max.getZ());
    }

    /** The chunks of a lair's ground: the square of {@link #LAIR_GROUND} round {@code centre} (16 to 25 chunks). */
    public static java.util.Set<Long> lairGround(BlockPos centre) {
        return chunks(centre.getX() - LAIR_GROUND, centre.getZ() - LAIR_GROUND, centre.getX() + LAIR_GROUND, centre.getZ() + LAIR_GROUND);
    }

    /** The chunks that hold the blocks from (x0, z0) to (x1, z1). */
    private static java.util.Set<Long> chunks(int x0, int z0, int x1, int z1) {
        java.util.Set<Long> out = new java.util.LinkedHashSet<>();
        for (int cx = x0 >> 4; cx <= x1 >> 4; cx++) {
            for (int cz = z0 >> 4; cz <= z1 >> 4; cz++) {
                out.add(ChunkPos.asLong(cx, cz));
            }
        }
        return out;
    }

    /**
     * The chunks this server last forced for the base (as {@link ChunkPos#asLong} values), empty when it forces none: a
     * test's view of {@link #forceBase}, as {@link #travellerRadius} is of a traveller's area.
     */
    public static java.util.Set<Long> forcedChunks(BaseState base) {
        return java.util.Set.copyOf(BASE_CHUNKS.getOrDefault(base.id, java.util.Set.of()));
    }

    /** Keeps the 3x3 chunks around an NPC (or Hollow mob) ticking while it is away from its base area. */
    public static void updateTraveler(Mob mob) {
        boolean away = true;
        if (mob instanceof FactionNpc npc) {
            BaseState base = npc.base();
            // NPCs without a home base (e.g. spawned by tests or admins) never hold chunk tickets
            away = base != null && !base.destroyed && !base.deepInside(npc.blockPosition());
        }
        updateTraveler(mob, away);
    }

    public static void updateTraveler(Mob mob, boolean away) {
        if (!(mob.level() instanceof ServerLevel level)) {
            return;
        }
        long chunk = ChunkPos.asLong(mob.blockPosition());
        UUID id = mob.getUUID();
        Long prev = TRAVELLER_CHUNK.get(id);
        int prevRadius = TRAVELLER_RADIUS.getOrDefault(id, 1);
        int radius = mob instanceof FactionNpc npc ? Math.max(1, npc.travelTicketRadius()) : 1;
        if (!away || !enabled()) {
            if (prev != null) {
                setArea(level, id, prev, prevRadius, false);
                TRAVELLER_CHUNK.remove(id);
                TRAVELLER_RADIUS.remove(id);
            }
            return;
        }
        if (prev != null && prev == chunk && prevRadius == radius) {
            return;
        }
        setArea(level, id, chunk, radius, true);
        if (prev != null) {
            // release the old area after the new one is held, keeping overlap loaded
            ChunkPos o = new ChunkPos(prev), n = new ChunkPos(chunk);
            for (int dx = -prevRadius; dx <= prevRadius; dx++) {
                for (int dz = -prevRadius; dz <= prevRadius; dz++) {
                    int x = o.x + dx, z = o.z + dz;
                    if (Math.abs(x - n.x) > radius || Math.abs(z - n.z) > radius) {
                        CONTROLLER.forceChunk(level, id, x, z, false, true);
                    }
                }
            }
        }
        TRAVELLER_CHUNK.put(id, chunk);
        if (radius == 1) {
            TRAVELLER_RADIUS.remove(id);
        } else {
            TRAVELLER_RADIUS.put(id, radius);
        }
    }

    /** The chunk radius of a traveller's ticking area now (0: it holds none; tests). */
    public static int travellerRadius(UUID id) {
        return TRAVELLER_CHUNK.containsKey(id) ? TRAVELLER_RADIUS.getOrDefault(id, 1) : 0;
    }

    public static void releaseTraveler(Mob mob) {
        if (mob.level() instanceof ServerLevel level) {
            Long prev = TRAVELLER_CHUNK.remove(mob.getUUID());
            int r = TRAVELLER_RADIUS.getOrDefault(mob.getUUID(), 1);
            TRAVELLER_RADIUS.remove(mob.getUUID());
            if (prev != null) {
                setArea(level, mob.getUUID(), prev, r, false);
            }
        }
    }

    private static void setArea(ServerLevel level, UUID owner, long chunk, boolean add) {
        setArea(level, owner, chunk, 1, add);
    }

    private static void setArea(ServerLevel level, UUID owner, long chunk, int radius, boolean add) {
        ChunkPos c = new ChunkPos(chunk);
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                // ticking: the NPC (and what it works on) must actually be updated, not just kept in memory
                CONTROLLER.forceChunk(level, owner, c.x + dx, c.z + dz, add, true);
            }
        }
    }

    /**
     * After a restart, living NPCs whose last known position is away from their base get their 3x3 ticking area
     * back, so they wake up and carry on (an unloaded or frozen NPC could never re-register it itself).
     */
    public static void restoreTravellers(ServerLevel level) {
        if (!enabled()) {
            return;
        }
        CampaignData data = CampaignData.get(level.getServer());
        for (com.factionclash.campaign.FactionState f : data.factions.values()) {
            for (NpcRecord r : f.roster.values()) {
                if (r.gone() || r.lastPos == null) { // (a member presumed dead but alive away keeps its area)
                    continue;
                }
                BaseState home = data.base(r.baseId);
                if (home != null && !home.destroyed && home.deepInside(r.lastPos)) {
                    continue;
                }
                long chunk = ChunkPos.asLong(r.lastPos);
                setArea(level, r.uuid, chunk, true);
                TRAVELLER_CHUNK.put(r.uuid, chunk);
            }
        }
    }

    public static int travellerCount() {
        return TRAVELLER_CHUNK.size();
    }
}
