package com.factionclash.event;

import com.factionclash.campaign.BaseBuilder;
import com.factionclash.campaign.BaseState;
import com.factionclash.campaign.CampaignData;
import com.factionclash.campaign.CampaignManager;
import com.factionclash.combat.CombatRules;
import com.factionclash.command.FCCommands;
import com.factionclash.config.FCConfig;
import com.factionclash.faction.FactionType;
import com.factionclash.npc.FactionNpc;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Game-bus event handlers. */
public final class FCEvents {
    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        CampaignManager.tick(event.getServer());
    }

    /**
     * An explosion's blast pushes an NPC as it pushes a player (it does not go through {@code knockback}): on a pillar or a
     * scaffold nothing holds it still while the push plays out ({@link FactionNpc#pushed}).
     */
    @SubscribeEvent
    public void onExplosionKnockback(net.neoforged.neoforge.event.level.ExplosionKnockbackEvent event) {
        if (event.getAffectedEntity() instanceof FactionNpc n && event.getKnockbackVelocity().horizontalDistanceSqr() > 0) {
            n.pushed();
        }
    }

    @SubscribeEvent
    public void onCommands(RegisterCommandsEvent event) {
        FCCommands.register(event.getDispatcher());
    }

    @SubscribeEvent
    public void onServerStarted(ServerStartedEvent event) {
        CampaignData data = CampaignData.get(event.getServer());
        if (!data.started && FCConfig.AUTO_START.get()) {
            CampaignManager.start(event.getServer(), FCConfig.MAP_RADIUS.get());
        }
        if (data.started) {
            com.factionclash.util.ChunkLoading.restoreTravellers(event.getServer().overworld());
        }
    }

    /** Vanilla hostiles hunt faction NPCs under their normal species behaviour; Hollow mobs keep to their lair. */
    @SubscribeEvent
    public void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) {
            return;
        }
        if (event.getEntity() instanceof FactionNpc npc) {
            // a member of a fallen faction (or of an ended campaign) loading anywhere dies at the next tick, in a chunk
            // that does not tick too
            CampaignManager.memberJoined(npc);
            return;
        }
        if (!(event.getEntity() instanceof Mob mob)) {
            return;
        }
        if (CombatRules.huntsNpcs(mob)) {
            boolean spider = mob instanceof net.minecraft.world.entity.monster.Spider;
            mob.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(mob, FactionNpc.class, 10, true, false,
                    e -> !spider || mob.getLightLevelDependentMagicValue() < 0.5F));
        }
        if (mob.getPersistentData().contains(BaseBuilder.LAIR_TAG) && event.getLevel().getServer() != null) {
            // a monster of the Hollow loading after the Hollow fell (it was away in an unloaded place): it dies with it
            CampaignManager.lairMonsterJoined(mob, CampaignData.get(event.getLevel().getServer()));
        }
        if (mob.getPersistentData().contains(BaseBuilder.LAIR_TAG) && mob instanceof PathfinderMob pm) {
            pm.goalSelector.addGoal(4, new MoveTowardsRestrictionGoal(pm, 1.0));
            if (event.getLevel().getServer() != null) {
                CampaignData data = CampaignData.get(event.getLevel().getServer());
                BaseState lair = data.base(mob.getPersistentData().getInt(BaseBuilder.LAIR_TAG));
                if (lair != null && !lair.destroyed) {
                    // re-adopt on load so a reload never leaves a live monster untracked
                    if (lair.lairMobs.add(mob.getUUID())) {
                        data.setDirty();
                    }
                    if (!pm.hasRestriction()) {
                        pm.restrictTo(lair.center, 10);
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public void onIncomingDamage(LivingIncomingDamageEvent event) {
        Entity attacker = event.getSource().getEntity();
        if (attacker == null || event.getEntity().level().isClientSide()) {
            return;
        }
        if (attacker != event.getEntity() && CombatRules.sameSide(attacker, event.getEntity())
                && (attacker instanceof FactionNpc || event.getEntity() instanceof FactionNpc
                || com.factionclash.hero.HeroSummons.isSummon(attacker) || com.factionclash.hero.HeroSummons.isSummon(event.getEntity()))) {
            event.setCanceled(true); // no friendly fire between faction members, their NPCs and their heroes' summons
            return;
        }
        if (event.getEntity() instanceof FactionNpc && CombatRules.isUndeadHalfDamageSource(attacker)) {
            event.setAmount(event.getAmount() * 0.5F);
        }
    }

    @SubscribeEvent
    public void onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof net.minecraft.world.entity.animal.Animal a && a.level() instanceof ServerLevel lv
                && baseAt(CampaignData.get(lv.getServer()), a.blockPosition()) != null) {
            // livestock losses are worth a line in the log (who or what killed the base's animals)
            net.minecraft.world.entity.Entity killer = event.getSource().getEntity();
            com.factionclash.FactionClash.LOGGER.info("Livestock death: {} at {} by {} ({})", a.getType().getDescription().getString(),
                    a.blockPosition().toShortString(), event.getSource().getMsgId(),
                    killer == null ? "-" : killer.getName().getString());
        }
        if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer p && !event.isCanceled()) {
            // a dead witness carries nothing: a player's news of deaths it saw dies with it (docs/design/missing_npcs.md 5)
            com.factionclash.campaign.RollCall.forget(p.server, p.getUUID());
        }
        if (event.getEntity().level() instanceof ServerLevel level && event.getEntity().getPersistentData().contains(BaseBuilder.LAIR_TAG)) {
            if (event.getEntity() instanceof Mob m && !event.isCanceled()) {
                // a monster away from its lair held a ticking area (the lair's step, LairRuntime); it gives it up at its death,
                // wherever and however it dies (on a raid, or with the Hollow at its fall), as a faction NPC does
                com.factionclash.util.ChunkLoading.releaseTraveler(m);
            }
            CampaignData data = CampaignData.get(level.getServer());
            BaseState lair = data.base(event.getEntity().getPersistentData().getInt(BaseBuilder.LAIR_TAG));
            // the Hollow follows the roll call too (knowledge review of 2026-11-19, equal treatment): a monster that falls
            // at its lair is missed at once; one that falls far off (on a raid) is missed only when it stays away
            // (the lair's step, LairRuntime, keeps it for its absence first), so the lair does not replace it at once
            boolean counted = lair != null && lair.lairMobs.contains(event.getEntity().getUUID());
            if (lair != null && com.factionclash.campaign.FactionDirector.atLair(lair, event.getEntity().blockPosition())
                    && lair.lairMobs.remove(event.getEntity().getUUID())) {
                data.setDirty();
            }
            if (lair != null && !event.isCanceled()) {
                // the operators' record of each lair monster's death, its place and its killer (lair_energy.md 7.4, task T7)
                com.factionclash.campaign.LairLog.write(com.factionclash.campaign.LairLog.death(lair, event.getEntity(),
                        event.getSource(), counted, level.getGameTime()));
                // a monster's death on its lair's ground threatens the lair (docs/design/lair_energy.md 4.2)
                com.factionclash.campaign.LairRuntime.monsterDied(level, data, lair, event.getEntity(), event.getSource());
            }
        }
        if (event.getEntity().level() instanceof ServerLevel level && !event.isCanceled()) {
            // the Hollow's kill energy (docs/design/lair_energy.md 2.2): a person's death on a lair's ground feeds it at
            // once; one its monster killed away is carried home by that monster
            com.factionclash.campaign.LairEnergy.onDeath(level, event.getEntity(), event.getSource());
        }
    }

    private static BaseState baseAt(CampaignData data, BlockPos pos) {
        for (BaseState b : data.bases.values()) {
            if (!b.destroyed && b.contains(pos, 0)) {
                return b;
            }
        }
        return null;
    }

    /** Players' deliberate edits inside their own faction's base are preserved by repairs (spec 11). */
    @SubscribeEvent
    public void onBreak(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer p) || !(event.getLevel() instanceof ServerLevel)) {
            return;
        }
        CampaignData data = CampaignData.get(p.server);
        BaseState b = baseAt(data, event.getPos());
        if (b != null && b.intruderBlocks.remove(event.getPos().asLong())) {
            data.setDirty();
        }
        if (b != null && data.players.get(p.getUUID()) == b.faction && b.planIndex().containsKey(event.getPos().asLong())) {
            b.playerEdits.add(event.getPos().asLong());
            b.pendingRepairs.remove(event.getPos().asLong());
            data.setDirty();
        }
    }

    /**
     * Whether a player of faction {@code player} (null: none) is an outsider to a base of {@code base}: not of its
     * faction. A player of no faction counts: it is neutral until it fights, but a block it puts in a base (a pillar to
     * hit soldiers from) is no more the base's than an enemy's is (live check: the soldiers could not touch a factionless
     * player's pillar in their yard).
     */
    public static boolean outsider(com.factionclash.faction.FactionType player, com.factionclash.faction.FactionType base) {
        return !com.factionclash.campaign.Diplomacy.allied(player, base);
    }

    @SubscribeEvent
    public void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) {
            return;
        }
        CampaignData data = CampaignData.get(p.server);
        BaseState b = baseAt(data, event.getPos());
        if (b != null && data.players.get(p.getUUID()) == b.faction) {
            b.pendingRepairs.remove(event.getPos().asLong());
            b.intruderBlocks.remove(event.getPos().asLong());
            if (b.planIndex().containsKey(event.getPos().asLong())) {
                b.playerEdits.add(event.getPos().asLong());
            }
            data.setDirty();
        } else if (b != null && !p.isCreative() && outsider(data.players.get(p.getUUID()), b.faction)
                && b.intruderBlocks.size() < BaseState.MAX_INTRUDER_BLOCKS) {
            // an enemy or a player of no faction building in the base (a block in a doorway, a pillar to stand on):
            // its soldiers may break it when it is in their way to someone they fight
            b.intruderBlocks.add(event.getPos().asLong());
            data.setDirty();
        }
    }

    /** Explosion damage to planned blocks is queued for repair immediately. */
    @SubscribeEvent
    public void onExplosion(ExplosionEvent.Detonate event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        CampaignData data = CampaignData.get(level.getServer());
        if (!data.started) {
            return;
        }
        for (BlockPos p : event.getAffectedBlocks()) {
            BaseState b = blastRepairBase(data, p);
            if (b != null) {
                b.pendingRepairs.add(p.asLong());
                data.setDirty();
            }
        }
    }

    /**
     * The settlement whose builders a planned block blown up at {@code p} is queued for, or null. A lair has no builders:
     * it grows its own plan back (docs/design/lair_energy.md 3.2.4 and 3.2.5), so its cells are never queued (the queue
     * would only grow).
     */
    public static BaseState blastRepairBase(CampaignData data, BlockPos p) {
        BaseState b = baseAt(data, p);
        return b != null && b.isSettlement() && b.planIndex().containsKey(p.asLong()) && !b.playerEdits.contains(p.asLong()) ? b : null;
    }

    /**
     * A member player whose faction fell while it was offline dies as it logs in (single-player: as the world loads),
     * as every member of a fallen faction does, and is factionless from then on.
     */
    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) {
            com.factionclash.campaign.CampaignManager.loggedIn(p);
        }
    }

    /** Respawn at the nearest surviving base of its faction when the player has no bed (spec 1). */
    @SubscribeEvent
    public void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.isEndConquered() || !(event.getEntity() instanceof ServerPlayer p)) {
            return;
        }
        if (p.getRespawnPosition() != null) {
            return;
        }
        CampaignData data = CampaignData.get(p.server);
        FactionType f = data.players.get(p.getUUID());
        if (f == null) {
            return;
        }
        BaseState best = null;
        double bestD = Double.MAX_VALUE;
        for (BaseState b : data.livingBasesOf(f)) {
            double d = b.center.distSqr(p.blockPosition());
            if (d < bestD) {
                bestD = d;
                best = b;
            }
        }
        if (best != null) {
            BlockPos s = best.point(BaseState.SPAWN);
            p.teleportTo(p.server.overworld(), s.getX() + 0.5, s.getY(), s.getZ() + 0.5, p.getYRot(), p.getXRot());
        }
    }
}
