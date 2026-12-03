package com.factionclash.combat;

import com.factionclash.npc.FactionNpc;
import com.factionclash.npc.NpcNavigator;
import com.factionclash.npc.Quiver;
import com.factionclash.work.GuardJob;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;
import java.util.UUID;

/**
 * An archer or a crossbowman out of arrows near its storehouse runs there for more mid-fight, as a player archer would
 * ({@code docs/design/arrows.md} 3.3, task T7), at the {@link WithdrawGoal}'s priority (2), so it takes over from the
 * fight goals (3). It starts when its {@link GuardJob} says so ({@link GuardJob#wantsResupply},
 * {@code ArrowRules.resupplyRun}): no arrow it can shoot at its target, fewer than its quiver, within 32 blocks of its
 * storehouse stand in its home area, the storehouse had arrows when it last looked, and no enemy within 4 blocks (it
 * would be cut down turning its back). It walks to the stand, takes its quiver there ({@link GuardJob#resupplyAtStand})
 * and goes back to its target; {@code Quiver.armForFight} hands it its bow again.
 *
 * <p>Its target stays its target while it runs (the run counts as engaging it, so the stale-target check does not drop
 * it). A run that finds nothing it can shoot at this target (its storehouse empty, or only arrows that would heal it)
 * is not made again for that target. A run that does not reach the stand in {@link #MAX_TICKS}, or finds no way there,
 * is not tried again for {@link #RETRY_TICKS}.
 */
public class ResupplyGoal extends Goal {
    /** PROPOSED: a run that has not reached the stand by then is given up (32 blocks take well under 200 ticks at its pace). */
    static final int MAX_TICKS = 600;
    /** PROPOSED: after a run it gave up, it does not start another for this long. */
    static final int RETRY_TICKS = 200;
    /** Its pace on the run: the {@link WithdrawGoal}'s. */
    static final double SPEED = 1.25;
    /** How close to the stand it walks: the job's storehouse reach. */
    static final double REACH = 2.0;

    private final FactionNpc npc;
    private long started, nextTry;
    private boolean done;
    /**
     * The target its last run came back from still unable to shoot: it does not run again for it while it has nothing to
     * shoot at it. Forgotten once it has an arrow for that target again (arrows.md 13, finding 7), so a later fight with
     * the same player, after the storehouse is refilled, gets its runs.
     */
    private UUID dryAt;
    /** The runs it has started since it was loaded (the GameTests count them). */
    private int runs;

    public ResupplyGoal(FactionNpc npc) {
        this.npc = npc;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private long now() {
        return npc.level().getGameTime();
    }

    @Override
    public boolean canUse() {
        if (!npc.rangedFighter() || now() < nextTry || !(npc.job() instanceof GuardJob g)) {
            return false;
        }
        LivingEntity t = npc.getTarget();
        if (t == null || !t.isAlive()) {
            return false;
        }
        if (dryAt != null && Quiver.has(npc, t)) {
            dryAt = null; // arrows for it again: a later run may find the storehouse refilled
        }
        if (t.getUUID().equals(dryAt)) {
            return false;
        }
        return g.wantsResupply(t);
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity t = npc.getTarget();
        return !done && npc.isAlive() && t != null && t.isAlive() && now() - started < MAX_TICKS;
    }

    /** The runs it has started since it was loaded. */
    public int runs() {
        return runs;
    }

    @Override
    public void start() {
        runs++;
        started = now();
        done = false;
        npc.navigator().reset();
        npc.setStatus("Out of arrows - running to the storehouse", "Resupplying");
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity t = npc.getTarget();
        if (!(npc.job() instanceof GuardJob g) || t == null) {
            done = true;
            return;
        }
        npc.pursuit().engagedAt = npc.tickCount; // still its fight: the stale-target check keeps its target
        BlockPos stand = g.resupplyStand();
        NpcNavigator.Result r = stand == null ? NpcNavigator.Result.FAILED : npc.navigator().travel(stand, REACH, SPEED);
        if (r == NpcNavigator.Result.ARRIVED) {
            int took = g.resupplyAtStand();
            done = true;
            if (!Quiver.has(npc, t)) {
                dryAt = t.getUUID(); // nothing there it can shoot at this one: it fights on without arrows
                npc.setStatus("No arrows in the storehouse - fighting on", "Fighting");
            } else {
                npc.setStatus("Took " + took + " arrows at the storehouse - back to the fight", "Fighting");
            }
        } else if (r == NpcNavigator.Result.FAILED) {
            done = true;
            nextTry = now() + RETRY_TICKS;
        }
    }

    @Override
    public void stop() {
        if (!done && now() - started >= MAX_TICKS) {
            nextTry = now() + RETRY_TICKS; // gave up on the way
        }
        npc.navigator().reset();
    }
}
