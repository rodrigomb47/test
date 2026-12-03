package com.factionclash.npc;

import com.factionclash.FactionClash;
import com.factionclash.campaign.BaseState;
import com.factionclash.campaign.CampaignData;
import com.factionclash.campaign.FactionState;
import com.factionclash.campaign.NpcRecord;
import com.factionclash.combat.CivilianFleeGoal;
import com.factionclash.combat.CombatRules;
import com.factionclash.combat.CreeperEvadeGoal;
import com.factionclash.combat.FactionHurtByTargetGoal;
import com.factionclash.combat.NpcMeleeAttackGoal;
import com.factionclash.combat.NpcRangedAttackGoal;
import com.factionclash.faction.FactionType;
import com.factionclash.logic.Affix;
import com.factionclash.logic.AffixRoller;
import com.factionclash.registry.ModEntities;
import com.factionclash.util.ChunkLoading;
import com.factionclash.util.Messages;
import com.factionclash.work.Job;
import com.factionclash.work.Jobs;
import com.factionclash.work.WorkGoal;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.level.Level;

import java.util.EnumMap;
import java.util.Map;

/**
 * An ordinary faction NPC. NPCs have no hunger (spec 2), their equipment never loses durability, ranged NPCs
 * carry their arrows in the backpack ({@link Quiver}, docs/design/arrows.md), and movement uses player-equivalent physics.
 */
public class FactionNpc extends PathfinderMob implements RangedAttackMob {
    private static final EntityDataAccessor<Byte> DATA_FACTION = SynchedEntityData.defineId(FactionNpc.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> DATA_ROLE = SynchedEntityData.defineId(FactionNpc.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> DATA_VARIANT = SynchedEntityData.defineId(FactionNpc.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Boolean> DATA_AIMING = SynchedEntityData.defineId(FactionNpc.class, EntityDataSerializers.BOOLEAN);

    /** Input magnitude a player holding "forward" produces; see {@link #setSpeed(float)}. */
    private static final float PLAYER_INPUT = 0.98F;
    public static final int VARIANTS = 4;

    private final SimpleContainer inventory = new SimpleContainer(18);
    /** A hero's bound kit arrow, never used up (arrows.md 6.7); every other arrow lives in the backpack ({@link Quiver}). */
    private ItemStack ammo = ItemStack.EMPTY;
    /**
     * An arrow that came out of the old one-arrow slot (an older save's {@code FcAmmo}, or {@link #setAmmo} with a
     * plain arrow) and found no room in the backpack: dropped at its feet on its first tick, never while it joins the
     * world with its chunk (HANDOFF 5), and written back as {@code FcAmmo} if it is saved before then.
     */
    private ItemStack ammoOverflow = ItemStack.EMPTY;
    private int baseId = -1;
    private String npcName = "";
    private int npcLevel;
    private int xp;
    private final EnumMap<Affix, Integer> affixes = new EnumMap<>(Affix.class);
    private Job job;
    private CompoundTag pendingJobTag;
    private String status = "Idle";
    private String activity = "";
    private final NpcNavigator navigator = new NpcNavigator(this);
    private int regenTimer;
    private final com.factionclash.logic.NpcHunger hunger = new com.factionclash.logic.NpcHunger();
    /** Ticks left of the meal being eaten (-1 none), and what is being eaten. */
    private int eatingFood = -1;
    private ItemStack meal = ItemStack.EMPTY;
    private net.minecraft.world.phys.Vec3 lastSwimPos;
    private int recordTimer;
    /**
     * Experience it picked up away from home, carried until it is home (knowledge review of 2026-11-19: orbs picked up
     * anywhere went straight into the faction's bank). Dropped as orbs where it dies, as a player's would be.
     */
    private int carriedXp;
    /**
     * The id of the campaign it joined ({@code CampaignData.campaignId}, stamped by {@code Recruitment.register}): a member
     * of an ended campaign that loads in a new one is told apart by it ({@code CampaignManager.diesWithFaction}). 0: none
     * (an NPC saved before 2026-11-25, a test's or an operator's NPC that joined no roster), never checked.
     */
    private long campaignId;
    private long lastHurtTime;
    /**
     * Its last landed blow or shot, a {@code tickCount} (not saved). {@link #NEVER_ATTACKED} until its first since it was
     * spawned or loaded: not 0, so a freshly spawned NPC has not "just landed a blow" in its first 40 ticks, and far below
     * any tick, so it never reads as a fight a while ago either ({@link #sinceAttack}).
     */
    private long lastAttackTime = NEVER_ATTACKED;
    private static final long NEVER_ATTACKED = Long.MIN_VALUE / 4;

    public FactionNpc(EntityType<? extends FactionNpc> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
        this.setCanPickUpLoot(false);
        if (this.getNavigation() instanceof GroundPathNavigation g) {
            g.setCanOpenDoors(true);
            g.setCanFloat(true);
        }
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            this.setDropChance(slot, 2.0F);
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.1)
                .add(Attributes.ATTACK_DAMAGE, 1.0)
                // the player's attack speed (4.0 bare-handed): held weapons change it exactly as for players
                .add(Attributes.ATTACK_SPEED, 4.0)
                .add(Attributes.FOLLOW_RANGE, 48.0)
                .add(Attributes.SWEEPING_DAMAGE_RATIO) // Sweeping Edge on a sword works for NPCs as for players
                .add(Attributes.ARMOR, 0.0)
                // player mining attributes, so tools, Efficiency and Haste behave exactly as for players
                .add(Attributes.BLOCK_BREAK_SPEED)
                .add(Attributes.MINING_EFFICIENCY)
                .add(Attributes.SUBMERGED_MINING_SPEED);
    }

    public static FactionNpc create(ServerLevel level, FactionType faction, NpcRole role, BaseState base, BlockPos at) {
        FactionNpc npc = new FactionNpc(ModEntities.FACTION_NPC.get(), level);
        npc.faction(faction);
        npc.role(role);
        npc.baseId = base == null ? -1 : base.id;
        npc.npcName = NpcNames.random(level.random);
        npc.entityData.set(DATA_VARIANT, (byte) level.random.nextInt(VARIANTS));
        npc.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, level.random.nextFloat() * 360F, 0F);
        npc.refreshName();
        return npc;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_FACTION, (byte) 0);
        builder.define(DATA_ROLE, (byte) NpcRole.SWORDSMAN.ordinal());
        builder.define(DATA_VARIANT, (byte) 0);
        builder.define(DATA_AIMING, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        // out of lava at once, then into water while it burns (breaching.md 8.2, HEROES_V2 6.17; task T3)
        lavaEscape = new com.factionclash.combat.LavaEscapeGoal(this);
        this.goalSelector.addGoal(0, lavaEscape);
        this.goalSelector.addGoal(1, new CreeperEvadeGoal(this));
        this.goalSelector.addGoal(2, new CivilianFleeGoal(this));
        if (withdrawsToRecover()) {
            this.goalSelector.addGoal(2, new com.factionclash.combat.WithdrawGoal(this));
        }
        // an archer out of arrows near its storehouse runs there for more (docs/design/arrows.md 3.3, task T7)
        this.goalSelector.addGoal(2, new com.factionclash.combat.ResupplyGoal(this));
        this.goalSelector.addGoal(3, new NpcRangedAttackGoal(this));
        this.goalSelector.addGoal(3, new NpcMeleeAttackGoal(this));
        this.goalSelector.addGoal(4, new OpenDoorGoal(this, true));
        gateGoal = new com.factionclash.combat.OpenGateGoal(this); // (registerGoals runs before field initialisers)
        this.goalSelector.addGoal(4, gateGoal);
        this.goalSelector.addGoal(5, new WorkGoal(this));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));

        // A12 (MOBILITY_AND_WORK 5.2): an archer or a crossbowman takes an airborne enemy hero first
        this.targetSelector.addGoal(0, new com.factionclash.combat.AirborneHeroTargetGoal(this));
        this.targetSelector.addGoal(1, new FactionHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Monster.class, 10, true, false,
                e -> isGuardDuty() && CombatRules.isHostileMonster(e) && !pursuit.ignores(e) && senses(e)));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, FactionNpc.class, 10, true, false,
                e -> isGuardDuty() && e instanceof FactionNpc o && com.factionclash.campaign.Diplomacy.hostile(getFaction(), o.getFaction())
                        && !pursuit.ignores(e) && senses(e)));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                e -> isGuardDuty() && e instanceof ServerPlayer p && CombatRules.isEnemyPlayer(this, p) && !pursuit.ignores(e) && senses(e)));
    }

    /** What it does about a target it cannot walk up to and hit (break, build, or wait out of reach). */
    private final com.factionclash.combat.Pursuit pursuit = new com.factionclash.combat.Pursuit(this);

    public com.factionclash.combat.Pursuit pursuit() {
        return pursuit;
    }

    /** Its lava escape (registered in {@link #registerGoals}, which runs before the field initialisers). */
    private com.factionclash.combat.LavaEscapeGoal lavaEscape;

    public com.factionclash.combat.LavaEscapeGoal lavaEscape() {
        return lavaEscape;
    }

    /** Fire Resistance and the water landing (task T3, {@code docs/design/breaching.md} 8.3-8.4). */
    private final com.factionclash.combat.TerrainSurvival terrainSurvival = new com.factionclash.combat.TerrainSurvival(this);

    public com.factionclash.combat.TerrainSurvival terrainSurvival() {
        return terrainSurvival;
    }

    /** Its edge sense (task T3, {@code docs/design/breaching.md} 8.1): lethal edges behind it while a pusher is near. */
    private final com.factionclash.combat.EdgeSense edgeSense = new com.factionclash.combat.EdgeSense(this);

    public com.factionclash.combat.EdgeSense edgeSense() {
        return edgeSense;
    }

    /** The tick of its last landed blow or shot. */
    public long lastAttackTick() {
        return lastAttackTime;
    }

    /**
     * Ticks since its last landed blow or shot, or -1 when it has landed none since it was spawned or loaded: the sweep
     * after a fight ({@code docs/design/arrows.md} 2.4, task T6) reads it, and a reload forgets the fight, as it ends a
     * sweep.
     */
    public long sinceAttack() {
        return lastAttackTime == NEVER_ATTACKED ? -1 : tickCount - lastAttackTime;
    }

    /** It just attacked (a hero's throw or move; blows and arrows mark it themselves): it is trading blows. */
    public void markAttacked() {
        lastAttackTime = tickCount;
    }

    /** Opens a fence gate on a fighting NPC's path and closes it behind it. */
    private com.factionclash.combat.OpenGateGoal gateGoal;
    /**
     * Until this tick its paths may still lead through closed fence gates after a fight: one that went through a
     * gate after its target (into an animal pen) walks out the same way when the fight is over, instead of standing
     * at the fence until the stuck recovery hops it over.
     */
    public int gatesUntil;

    /** Whether paths searched now may lead through closed fence gates (it opens them on the way): while fighting, and a while after going through one. */
    public boolean opensGates() {
        LivingEntity t = getTarget();
        return t != null && t.isAlive() || tickCount < gatesUntil;
    }

    public com.factionclash.combat.OpenGateGoal gateGoal() {
        return gateGoal;
    }

    /** Vanilla ground navigation that, while fighting, also counts closed fence gates as gates it can open. */
    @Override
    protected net.minecraft.world.entity.ai.navigation.PathNavigation createNavigation(Level level) {
        return new NpcPathNavigation(this, level);
    }

    /** Combatants actively look for enemies; civilians only defend themselves. */
    public boolean isGuardDuty() {
        return getRole().combatant;
    }

    /**
     * Whether it fights like a soldier whatever its role (HERO_FORMAT.md 29.3, task A4): a combatant, or a hero of any
     * duty (a miner-duty hero still fights, answers alarms and never flees as civilians do). The civilian rules (flee
     * under half health, defend only close by) read this, not the role.
     */
    public boolean fightsLikeSoldier() {
        return getRole().combatant;
    }

    /** Whether its job keeps it from a fight now (a scout on retreat, a woodcutter on its pillar). */
    public boolean jobIgnoresCombat() {
        return job != null && job.ignoresCombat();
    }

    /** Whether it fights with a bow or crossbow: its role's (a hero: its basic attack's style). */
    public boolean rangedFighter() {
        return getRole().ranged;
    }

    /** An archer backs away from an enemy closer than this (6 blocks; a hero half its keep distance, v1 8). */
    public double kiteDistance() {
        return 6.0;
    }

    /** How far from its base it chases an enemy when defending (soldiers 56; a hero by its aggression, v1 8). */
    public double meleeLeash() {
        return 56;
    }

    /**
     * Where its melee leash is measured from: its base's centre (null: no base, no leash). A hero overrides it: a fight
     * it is caught in far from home is leashed to where that fight began.
     */
    public BlockPos leashCentre() {
        BaseState b = base();
        return b == null ? null : b.center;
    }

    /**
     * Whether its basic-attack goals wait now (task A12): a hero whose fight mobility holds it in the air (an aerial
     * window, a reach flight, a dive) strikes only through that (MOBILITY_AND_WORK 5.1.5: melee on the ground). Never
     * for soldiers and workers.
     */
    public boolean holdsBasicAttack() {
        return false;
    }

    /** A skirmisher steps back after each melee hit until its next swing is ready (v1 5.2); soldiers never do. */
    public boolean skirmishes() {
        return false;
    }

    /**
     * Where its fight's spacing walks it now to aim a push at an edge (HEROES_V2 6.17's walk round, task T1): a hero
     * with a push ready walking round to its target's far side; null for soldiers and workers.
     */
    public net.minecraft.world.phys.Vec3 edgeApproachSpot() {
        return null;
    }

    /** A fall that does not hurt it whatever the drop (a hero that glides or flies, HEROES_V2 6.17); soldiers never. */
    public boolean softLanding() {
        return false;
    }

    /** Water is a weak point of its (a hero's {@code water} weak point, 6.9): water counts as a harmful edge for it. */
    public boolean waterWeakPoint() {
        return false;
    }

    /**
     * The distance it keeps from its target in melee instead of closing (a melee hero with a keep distance and a move
     * ready, v1 8; task A4), 0 to close in as soldiers do.
     */
    public double holdsDistance() {
        return 0;
    }

    /** Blindness or darkness: an NPC's search and follow range is cut to 5 blocks (HEROES_V2 6.15). */
    private boolean blindCut;

    /**
     * Whether it can take up {@code e} by its own senses or an alarm: always, except under Blindness or Darkness beyond
     * 5 blocks (HEROES_V2 6.15).
     */
    public boolean senses(LivingEntity e) {
        boolean blind = hasEffect(net.minecraft.world.effect.MobEffects.BLINDNESS) || hasEffect(net.minecraft.world.effect.MobEffects.DARKNESS);
        return !blind || distanceTo(e) <= com.factionclash.hero.HeroControlEvents.BLIND_RANGE;
    }
    private static final net.minecraft.resources.ResourceLocation BLIND_ID =
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("factionclash", "blind_range");

    private void blindRange() {
        boolean blind = hasEffect(net.minecraft.world.effect.MobEffects.BLINDNESS) || hasEffect(net.minecraft.world.effect.MobEffects.DARKNESS);
        if (!blind && !blindCut) {
            return; // the usual case: two effect lookups a tick, nothing else
        }
        var inst = getAttribute(Attributes.FOLLOW_RANGE);
        if (inst == null) {
            return;
        }
        var old = inst.getModifier(BLIND_ID);
        blindCut = blind;
        if (!blind) {
            if (old != null) {
                inst.removeModifier(BLIND_ID);
            }
            return;
        }
        double without = inst.getValue() - (old == null ? 0 : old.amount());
        double cut = Math.min(0, com.factionclash.hero.HeroControlEvents.BLIND_RANGE - without);
        if (old == null || Math.abs(old.amount() - cut) > 1e-6) {
            inst.removeModifier(BLIND_ID);
            if (cut < 0) {
                inst.addTransientModifier(new AttributeModifier(BLIND_ID, cut, AttributeModifier.Operation.ADD_VALUE));
            }
        }
        LivingEntity t = getTarget();
        if (blind && t != null && distanceTo(t) > com.factionclash.hero.HeroControlEvents.BLIND_RANGE + 1) {
            setTarget(null); // it cannot follow what it cannot see
        }
    }

    // ---------------------------------------------------------------- movement

    /**
     * Vanilla mobs feed their speed in as both the input vector and the acceleration scale, so their real speed
     * is roughly speed squared. Players feed a constant input of 0.98. Using the same input makes an NPC with the
     * player's 0.1 movement-speed attribute walk at player speed (about 4.3 blocks/s, sprinting 5.6 at 1.3x).
     */
    @Override
    public void setSpeed(float speed) {
        super.setSpeed(speed);
        this.setZza(speed > 1.0E-4F ? PLAYER_INPUT : 0.0F);
    }

    /**
     * A hit's knock-back, as a player takes it: on a 1 x 1 pillar it can throw the NPC off (the review of the focused
     * reconnaissance round, finding 7: the recon scout on its lookout pillar took none, which a player there never has).
     * No job resists it: the woodcutter on its scaffold kept the old guard until the owner's answer of 2026-11-26
     * ("remove"), so a woodcutter up a tree is knocked off as a player up there is. While the push plays out nothing holds
     * it still ({@link #reelingFromKnockback}).
     */
    @Override
    public void knockback(double strength, double x, double z) {
        super.knockback(strength, x, z);
        pushed();
    }

    /** A push that does not go through {@link #knockback} (a Punch arrow's, a wind charge's, another body's): as a player's. */
    @Override
    public void push(double x, double y, double z) {
        super.push(x, y, z);
        if (x != 0 || z != 0) {
            pushed();
        }
    }

    /** When it last took a knock-back or another push (game time; long ago at first). Not saved: a push does not outlive a reload. */
    private long knockedAt = -10_000;

    /**
     * Something pushed it just now (a knock-back, or a push that does not go through {@link #knockback}: an explosion's
     * blast, a Punch arrow's, seen by {@code Scaffold.holdStill} as a sideways speed it did not make): the push plays out
     * as a player's would ({@link #reelingFromKnockback}).
     */
    public void pushed() {
        knockedAt = level().getGameTime();
    }

    /**
     * Thrown by a knock-back or a push it took a moment ago and not landed yet: nothing that holds a climber still over its
     * column ({@code Scaffold.holdStill}) undoes the push meanwhile, as nothing undoes a player's.
     */
    public boolean reelingFromKnockback() {
        long since = level().getGameTime() - knockedAt;
        return since >= 0 && (since <= 2 || !onGround() && since < 60);
    }

    /** Allies pass through each other so narrow doors and stairs do not become permanent jams. */
    @Override
    protected void doPush(Entity other) {
        if (other instanceof FactionNpc o && o.getFaction() == this.getFaction()) {
            return;
        }
        super.doPush(other);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    // ---------------------------------------------------------------- equipment

    /**
     * Armour wears when the NPC is hit, as a player's does (a mob's armour does not in vanilla). With tool wear off
     * in the config, gear never wears (the original rule).
     */
    @Override
    protected void hurtArmor(DamageSource source, float amount) {
        if (com.factionclash.config.FCConfig.TOOL_WEAR.get()) {
            doHurtEquipment(source, amount, EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD);
        }
    }

    @Override
    protected void doHurtEquipment(DamageSource source, float amount, EquipmentSlot... slots) {
        if (com.factionclash.config.FCConfig.TOOL_WEAR.get() && !sparesGear()) {
            super.doHurtEquipment(source, amount, slots);
        }
    }

    /** The Thrifty affix: this time the gear takes no wear (rolled once per wearing event). */
    public boolean sparesGear() {
        double c = affix(Affix.THRIFTY);
        return c > 0 && random.nextDouble() < c;
    }

    /** One durability for a bow or crossbow shot, as for a player. */
    private void wearWeapon(int amount) {
        if (com.factionclash.config.FCConfig.TOOL_WEAR.get() && !getMainHandItem().isEmpty() && !sparesGear()) {
            getMainHandItem().hurtAndBreak(amount, this, EquipmentSlot.MAINHAND);
        }
    }

    public SimpleContainer inventory() {
        return inventory;
    }

    public ItemStack ammo() {
        return ammo;
    }

    /**
     * The one-arrow slot holds only a hero's bound kit arrow ({@code HeroKit.isKit}; arrows.md 2.1): a kit arrow replaces
     * it, an empty stack clears it, and any other arrow goes into the backpack with the rest of its arrows (what finds
     * no room is dropped at its feet on its next tick).
     */
    public void setAmmo(ItemStack arrow) {
        if (arrow.isEmpty() || com.factionclash.hero.HeroKit.isKit(arrow)) {
            this.ammo = arrow.isEmpty() ? ItemStack.EMPTY : arrow.copyWithCount(1);
            return;
        }
        stowArrow(arrow.copyWithCount(1));
    }

    /** An arrow from the old slot into the backpack; what finds no room waits for the first tick ({@link #ammoOverflow}). */
    private void stowArrow(ItemStack arrow) {
        ItemStack rest = com.factionclash.work.Crafting.addAll(inventory, arrow);
        if (rest.isEmpty()) {
            return;
        }
        if (ammoOverflow.isEmpty()) {
            ammoOverflow = rest;
        } else if (ItemStack.isSameItemSameComponents(ammoOverflow, rest)) {
            ammoOverflow.grow(rest.getCount());
        } else if (tickCount > 0 && !level().isClientSide) {
            spawnAtLocation(rest); // a second kind while one waits: it has ticked, so it is not joining with its chunk
        } else {
            ammoOverflow = rest;
        }
    }

    /** Equips an item into its slot; what it replaces goes into the backpack (and from there to the storehouse). */
    public void equip(ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        EquipmentSlot slot = stack.getItem() instanceof ArmorItem armor ? armor.getEquipmentSlot()
                : stack.getItem() instanceof net.minecraft.world.item.ShieldItem ? EquipmentSlot.OFFHAND : EquipmentSlot.MAINHAND;
        ItemStack old = getItemBySlot(slot);
        if (!old.isEmpty() && !level().isClientSide) {
            ItemStack rest = com.factionclash.work.Crafting.addAll(inventory, old.copy());
            if (!rest.isEmpty()) {
                spawnAtLocation(rest);
            }
        }
        this.setItemSlot(slot, stack.copyWithCount(1));
        this.setDropChance(slot, 2.0F);
    }

    public ItemStack tool() {
        return getMainHandItem();
    }

    /**
     * Whether a badly wounded fighter steps back to eat and returns at 60% ({@link com.factionclash.combat.WithdrawGoal}),
     * as soldiers do. Read once in {@link #registerGoals}, which runs in the constructor, so an override returns a
     * constant and reads no field. A hero never withdraws (HEROES_V2 3.5 and 6.1): it escapes for good or fights to
     * the death.
     */
    protected boolean withdrawsToRecover() {
        return true;
    }

    /**
     * Whether its food bar heals it (vanilla's natural regeneration, or the slow healing without hunger). A hero's
     * healing is its boss reset instead (HEROES_V2 6.2: no regeneration while fighting; 6.10: 1% of its base health a
     * second once 30 s out of a fight and unhurt), so a hero with a definition says no.
     */
    protected boolean regeneratesNaturally() {
        return true;
    }

    /** Fights with its bare hands and never fetches a weapon (a fists-style hero, HEROES_V2 3.2); never an NPC. */
    public boolean fightsBareHanded() {
        return false;
    }

    /**
     * Whether its basic attack is a melee blow ({@link com.factionclash.combat.NpcMeleeAttackGoal}); a hero that throws
     * (HERO_FORMAT.md 9, {@code thrown}) fights with its own ranged goal instead. Every NPC does.
     */
    public boolean fightsInMelee() {
        return true;
    }

    /** An arrow it shot, just before it flies (a hero tags its own, so the hit counts as its basic hit). */
    protected void onArrowShot(AbstractArrow arrow) {
    }

    /** Whether it goes to the storehouse for its role's tool when it has none in hand (a hero with its kit weapon does not). */
    public boolean needsRoleTool() {
        return true;
    }

    /** Whether a better tool or weapon of its role's kind from the storehouse replaces the one it holds. */
    public boolean takesStoreWeapons() {
        return true;
    }

    /** Whether it takes a shield from the storehouse (swordsmen fight sword and board). */
    public boolean takesShield() {
        return getRole() == NpcRole.SWORDSMAN;
    }

    @Override
    public boolean canFireProjectileWeapon(ProjectileWeaponItem weapon) {
        return weapon instanceof BowItem || weapon instanceof net.minecraft.world.item.CrossbowItem;
    }

    @Override
    public void performRangedAttack(LivingEntity target, float velocity) {
        ItemStack bow = getMainHandItem();
        boolean crossbow = bow.getItem() instanceof net.minecraft.world.item.CrossbowItem;
        if (!(bow.getItem() instanceof BowItem) && !crossbow) {
            return;
        }
        // the arrow comes from a loaded crossbow, else its backpack, special before plain, never one that would help the
        // target, and the shot uses it up as a player's does (arrows.md 2.2, task T4)
        int before = Quiver.count(this);
        ItemStack shot = Quiver.draw(this, bow, target);
        if (shot.isEmpty()) {
            return;
        }
        AbstractArrow arrow = ProjectileUtil.getMobArrow(this, shot, velocity, bow);
        if (bow.getItem() instanceof ProjectileWeaponItem w) {
            arrow = w.customArrow(arrow, shot, bow);
        }
        if (arrow.pickup == AbstractArrow.Pickup.DISALLOWED) {
            // anyone may pick up a shot that used an arrow, as vanilla makes a player's (AbstractArrow.setOwner(Player));
            // a free shot (Infinity, a hero's kit arrow) stays CREATIVE_ONLY, as the arrow's constructor marked it (2.3)
            arrow.pickup = AbstractArrow.Pickup.ALLOWED;
        }
        arrow.setBaseDamage(arrow.getBaseDamage() * (1.0 + AffixRoller.total(affixes, Affix.MARKSMAN)));
        double dx = target.getX() - getX();
        double dy = target.getY(0.3333333333333333) - arrow.getY();
        double dz = target.getZ() - getZ();
        double d = Math.sqrt(dx * dx + dz * dz);
        if (crossbow) {
            com.factionclash.achieve.FactionAchievements.criterion(getServer(), getFaction(), "adventure/ol_betsy", "shot_crossbow", npcName);
            // a crossbow bolt flies faster and straighter, so it hits harder (arrow damage scales with speed)
            arrow.shoot(dx, dy + d * 0.15F, dz, 2.2F, 2.0F);
            playSound(SoundEvents.CROSSBOW_SHOOT, 1.0F, 1.0F / (getRandom().nextFloat() * 0.4F + 0.8F));
        } else {
            arrow.shoot(dx, dy + d * 0.2F, dz, 1.6F, 4.0F);
            playSound(SoundEvents.SKELETON_SHOOT, 1.0F, 1.0F / (getRandom().nextFloat() * 0.4F + 0.8F));
        }
        onArrowShot(arrow);
        level().addFreshEntity(arrow);
        lastAttackTime = tickCount;
        wearWeapon(1);
        countShot(before);
    }

    /**
     * The faction's arrow counters for the operators ({@code FactionState.arrowStats}, arrows.md 6.10): the arrows this
     * shot took from its backpack (none for a free shot or a crossbow's load), and a time out of arrows when it took the
     * last one it would shoot. A faction the campaign does not know is not counted.
     */
    private void countShot(int before) {
        int after = Quiver.count(this);
        if (before <= after || level().getServer() == null) {
            return;
        }
        CampaignData data = CampaignData.get(level().getServer());
        FactionState f = data.factions.get(getFaction());
        if (f == null) {
            return;
        }
        f.countArrows(FactionState.ArrowStat.FIRED, before - after);
        if (after == 0) {
            f.countArrows(FactionState.ArrowStat.RAN_DRY, 1);
        }
        data.setDirty();
    }

    public boolean isAiming() {
        return entityData.get(DATA_AIMING);
    }

    public void setAiming(boolean aiming) {
        entityData.set(DATA_AIMING, aiming);
    }

    // ---------------------------------------------------------------- identity

    public FactionType getFaction() {
        byte b = entityData.get(DATA_FACTION);
        FactionType[] v = FactionType.values();
        return v[Math.floorMod(b, v.length)];
    }

    public void faction(FactionType type) {
        entityData.set(DATA_FACTION, (byte) type.ordinal());
    }

    public NpcRole getRole() {
        byte b = entityData.get(DATA_ROLE);
        NpcRole[] v = NpcRole.values();
        return v[Math.floorMod(b, v.length)];
    }

    /**
     * Gives the NPC a role (a new recruit, or retraining). A real change hands back every workplace it held, so the
     * mine, woodland or fishing spot of its old job is free for the next worker. Loading a saved NPC sets the role
     * directly and keeps its workplaces.
     */
    public void role(NpcRole role) {
        boolean changed = role != getRole();
        entityData.set(DATA_ROLE, (byte) role.ordinal());
        if (changed || job == null) {
            job = null;
        }
        if (changed && level() instanceof ServerLevel sl) {
            com.factionclash.work.Workplaces.releaseAll(CampaignData.get(sl.getServer()), getUUID());
        }
        reapplyAffixes();
    }

    public int variant() {
        return entityData.get(DATA_VARIANT);
    }

    public String npcName() {
        return npcName;
    }

    /** Names the NPC (a hero takes its hero's name) and refreshes its name tag. */
    public void setNpcName(String name) {
        this.npcName = name;
        refreshName();
    }

    public int baseId() {
        return baseId;
    }

    public void setBaseId(int id) {
        this.baseId = id;
    }

    /** The id of the campaign it joined (0: none; see the field). */
    public long campaignId() {
        return campaignId;
    }

    public void setCampaignId(long id) {
        this.campaignId = id;
    }

    public BaseState base() {
        if (level().getServer() == null) {
            return null;
        }
        return CampaignData.get(level().getServer()).base(baseId);
    }

    /**
     * What a hero adds to its trips (its links and its flight, task A11); null for every worker and soldier, whose trips
     * run exactly as before.
     */
    public TravelHelper travelHelper() {
        return null;
    }

    /**
     * Whether its own mobility owns its movement now (a hero's link or travel flight: the trip waits for it, and nothing
     * counts it as stuck meanwhile); always false for workers and soldiers.
     */
    public boolean travelBusy() {
        return false;
    }

    /** Ticks since it was last hurt (the risky-gap rule of a hero's links counts 5 s, MOBILITY_AND_WORK 3.3). */
    public long ticksSinceHurt() {
        return lastHurtTime <= 0 ? Long.MAX_VALUE : tickCount - lastHurtTime; // never hurt: not "in the last 5 s"
    }

    /**
     * The chunk radius of its traveller ticket away from home ({@code ChunkLoading}): 1 (3x3) for everyone, 2 (5x5)
     * for a hero in flight (MOBILITY_AND_WORK 3.5).
     */
    public int travelTicketRadius() {
        return 1;
    }

    public NpcNavigator navigator() {
        return navigator;
    }

    public Job job() {
        if (job == null && !level().isClientSide) {
            job = Jobs.create(getRole(), this);
            if (pendingJobTag != null) {
                job.load(pendingJobTag, registryAccess());
                pendingJobTag = null;
            }
        }
        return job;
    }

    public String status() {
        return status;
    }

    /** Sets the readable status; the short activity word is shown on the name tag. */
    public void setStatus(String status, String activity) {
        this.status = status;
        if (!activity.equals(this.activity)) {
            this.activity = activity;
            refreshName();
        }
    }

    public void refreshName() {
        Component name = Component.literal(npcName).withStyle(getFaction().color)
                .append(Component.literal(" · " + getRole().displayName + (activity.isEmpty() ? "" : " [" + activity + "]"))
                        .withStyle(net.minecraft.ChatFormatting.GRAY));
        setCustomName(name);
    }

    // ---------------------------------------------------------------- experience

    public int npcLevel() {
        return npcLevel;
    }

    public int xp() {
        return xp;
    }

    public Map<Affix, Integer> affixes() {
        return affixes;
    }

    /** Its stacks of an affix, with a hero's {@code aura} at its base (v1 21; the affix's own cap still holds). */
    public double affix(Affix a) {
        int aura = com.factionclash.hero.HeroTalents.auraStacks(this, a);
        if (aura <= 0) {
            return AffixRoller.total(affixes, a);
        }
        return Math.min(affixes.getOrDefault(a, 0) + aura, a.maxStacks) * a.perStack;
    }

    /** Awards experience to this NPC for completed work and rolls one affix per level gained (spec 18). */
    public void awardXp(int amount) {
        if (amount <= 0 || level().isClientSide) {
            return;
        }
        AffixRoller.LevelResult r = AffixRoller.addXp(npcLevel, xp, amount);
        npcLevel = r.level();
        xp = r.xp();
        for (int i = 0; i < r.levelsGained(); i++) {
            Affix a = AffixRoller.roll(getRole().affixJob, affixes, java.util.concurrent.ThreadLocalRandom.current());
            if (a != null) {
                Map<Affix, Integer> next = AffixRoller.apply(affixes, a);
                affixes.clear();
                affixes.putAll(next);
            }
            // its faction hears it at once at home, else when it comes home (docs/design/missing_npcs.md 5)
            com.factionclash.campaign.RollCall.ownLine(this, npcName + " reached level " + npcLevel
                    + (a == null ? "" : " and gained " + a.displayName + " (" + a.description + ")"));
        }
        if (r.levelsGained() > 0) {
            reapplyAffixes();
            NpcRecord rec = record();
            if (rec != null) {
                rec.level = npcLevel;
            }
        }
    }

    /**
     * Sets level, experience and traits at once (a hero coming back from death, or joining a new faction, keeps the
     * progress its campaign record holds).
     */
    public void restoreProgress(int level, int xp, Map<Affix, Integer> traits) {
        this.npcLevel = Math.max(0, level);
        this.xp = Math.max(0, xp);
        affixes.clear();
        affixes.putAll(traits);
        reapplyAffixes();
    }

    /** Applies affix attribute bonuses with fixed ids, so reloads or role changes never stack them. */
    public void reapplyAffixes() {
        applyModifier(Attributes.MAX_HEALTH, "affix_vitality", affix(Affix.VITALITY), AttributeModifier.Operation.ADD_VALUE);
        applyModifier(Attributes.MOVEMENT_SPEED, "affix_swiftness", affix(Affix.SWIFTNESS), AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        applyModifier(Attributes.ATTACK_DAMAGE, "affix_might", affix(Affix.MIGHT), AttributeModifier.Operation.ADD_VALUE);
        applyModifier(Attributes.ARMOR, "affix_toughness", affix(Affix.TOUGHNESS), AttributeModifier.Operation.ADD_VALUE);
    }

    private void applyModifier(net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attr, String id,
                               double amount, AttributeModifier.Operation op) {
        AttributeInstance inst = getAttribute(attr);
        if (inst == null) {
            return;
        }
        ResourceLocation rl = ResourceLocation.fromNamespaceAndPath(FactionClash.MODID, id);
        inst.removeModifier(rl);
        if (amount != 0) {
            inst.addTransientModifier(new AttributeModifier(rl, amount, op));
        }
    }

    public NpcRecord record() {
        if (level().getServer() == null) {
            return null;
        }
        FactionState f = CampaignData.get(level().getServer()).factions.get(getFaction());
        return f == null ? null : f.roster.get(getUUID());
    }

    // ---------------------------------------------------------------- ticking

    /** Ticks left of eating a golden apple (-1: not eating). */
    private int eatingApple = -1;
    private int appleCooldown;

    /**
     * Golden apples (spec 9): badly hurt in a fight, an NPC carrying one eats it like a player - 32 ticks of
     * eating, then the apple's own effects (regeneration, absorption) - and the apple is used up.
     */
    private void goldenApple() {
        if (appleCooldown > 0) {
            appleCooldown--;
        }
        if (eatingApple > 0) {
            if (--eatingApple % 4 == 0) {
                playSound(SoundEvents.GENERIC_EAT, 0.5F, 1.0F + (getRandom().nextFloat() - getRandom().nextFloat()) * 0.4F);
            }
            if (eatingApple == 0) {
                eatingApple = -1;
                ItemStack apple = com.factionclash.work.Inv.first(inventory, x -> x.is(net.minecraft.world.item.Items.GOLDEN_APPLE));
                if (!apple.isEmpty()) {
                    eat(level(), apple.split(1), apple.getItem().getFoodProperties(new ItemStack(net.minecraft.world.item.Items.GOLDEN_APPLE), this));
                    inventory.setChanged();
                    playSound(SoundEvents.PLAYER_BURP, 0.5F, 1.0F);
                }
                appleCooldown = 200;
            }
            return;
        }
        if (appleCooldown == 0 && getTarget() != null && getHealth() < getMaxHealth() * 0.4F
                && com.factionclash.work.Inv.count(inventory, x -> x.is(net.minecraft.world.item.Items.GOLDEN_APPLE)) > 0) {
            eatingApple = 32;
            setStatus("Eating a golden apple", "Eating");
        }
    }

    public boolean eatingGoldenApple() {
        return eatingApple > 0;
    }

    @Override
    public void aiStep() {
        this.updateSwingTime();
        super.aiStep();
    }

    /**
     * A display copy (a hero's preview for screenshots, HEROES_V2 15.2 A2): it stands where an operator put it, has no
     * hunger, job or roster entry, and the director and alarms never count it.
     */
    public boolean isDisplayOnly() {
        return false;
    }

    /** Whether its faction's fall has been checked since it was loaded (the first tick does it at once). */
    private boolean fateChecked;

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide || !isAlive() || isDisplayOnly()) {
            return;
        }
        // a member whose faction fell while it was away in an unloaded place dies on its first tick here (the owner's
        // rule of 2026-11-25: every member dies with its faction), if the tick after it joined has not already killed it
        // (CampaignManager.memberJoined, in a chunk that does not tick too); once a second after, for a straggler anywhere
        if ((!fateChecked || tickCount % 20 == 0) && com.factionclash.campaign.CampaignManager.diesWithFaction(this)) {
            return;
        }
        fateChecked = true;
        if (!ammoOverflow.isEmpty()) {
            spawnAtLocation(ammoOverflow); // an older save's arrow that found no room in a full backpack (arrows.md 6.11)
            ammoOverflow = ItemStack.EMPTY;
        }
        goldenApple();
        terrainSurvival.tick();
        shieldTick();
        if (tickCount % 10 == 0) {
            pickUpExperience();
            pickUpArrows();
        }
        blindRange();
        if (tickCount % 200 == 0) {
            // Adventuring Time: every biome the faction's NPCs set foot in
            level().getBiome(blockPosition()).unwrapKey().ifPresent(k ->
                    com.factionclash.achieve.FactionAchievements.criterion(getServer(), getFaction(), "adventure/adventuring_time", k.location().toString(), npcName));
        }
        hungerTick();
        // Stale targets must not freeze work: civilians only defend at close range, and anyone gives up on a
        // target after 10 s without trading blows - unless it is working its way to it, or waiting out of its reach
        // with the target in sight (a player in a pen it cannot get into stays watched)
        LivingEntity t = getTarget();
        if (t != null) {
            long busy = Math.max(Math.max(lastHurtTime, lastAttackTime), pursuit.engagedAt);
            boolean stale = tickCount - busy > 200 && tickCount - targetSetAt > 200;
            boolean farForCivilian = getRole().isCivilian() && !fightsLikeSoldier() && distanceToSqr(t) > 100;
            if (!t.isAlive() || stale || farForCivilian) {
                if (stale) {
                    pursuit.staleTarget(t);
                }
                setTarget(null);
            } else if (tickCount < gatesUntil || level().getBlockState(blockPosition()).getBlock()
                    instanceof net.minecraft.world.level.block.FenceGateBlock) {
                // went through a gate after this target (or through one another fighter opened): its paths may use
                // gates until a while after the fight, however long the fight in the pen lasts, so it walks back out
                gatesUntil = tickCount + com.factionclash.combat.OpenGateGoal.GATE_MEMORY;
            }
        }
        // out of arrows it draws its sidearm, and takes its bow back when it has arrows again or the fight is over
        // (docs/design/arrows.md 3.3, task T7): here, not in its job, which is paused while it fights
        if (Quiver.armForFight(this) && Quiver.sidearmDrawn(this)) {
            setStatus("Out of arrows - fighting with its " + getMainHandItem().getHoverName().getString(), "Fighting");
        }
        if (++recordTimer >= 40) {
            recordTimer = 0;
            NpcRecord rec = record();
            if (rec != null) {
                rec.lastPos = blockPosition();
                rec.lastSeen = level().getGameTime();
                // what its faction sees of it: at home, leaving, back (docs/design/missing_npcs.md)
                com.factionclash.campaign.RollCall.sighting(this, rec);
            }
            if (carriedXp > 0) {
                bankCarriedXp();
            }
            ChunkLoading.updateTraveler(this);
        }
    }

    private long targetSetAt;

    /** Experience it carries home (picked up away from home), for the GameTests and the dump. */
    public int carriedXp() {
        return carriedXp;
    }

    /** Home with experience picked up away: it goes into the faction's experience now. */
    private void bankCarriedXp() {
        if (level().getServer() == null || isDisplayOnly()) {
            return;
        }
        CampaignData data = CampaignData.get(level().getServer());
        if (com.factionclash.campaign.RollCall.inHomeArea(data, getFaction(), level(), blockPosition())) {
            data.faction(getFaction()).xpBank += carriedXp;
            carriedXp = 0;
            data.setDirty();
        }
    }

    /**
     * Experience orbs within reach drift to an NPC as they would to a player (ores it mined, a furnace it emptied,
     * animals it bred). What it picks up at home goes to its faction's experience, which the enchanter spends; what it
     * picks up away it carries home (knowledge review of 2026-11-19), and loses where it dies.
     */
    private void pickUpExperience() {
        java.util.List<net.minecraft.world.entity.ExperienceOrb> orbs = level().getEntitiesOfClass(net.minecraft.world.entity.ExperienceOrb.class,
                getBoundingBox().inflate(4.0, 2.0, 4.0), net.minecraft.world.entity.Entity::isAlive);
        if (orbs.isEmpty() || level().getServer() == null) {
            return;
        }
        com.factionclash.campaign.CampaignData data = CampaignData.get(level().getServer());
        com.factionclash.campaign.FactionState f = data.faction(getFaction());
        int total = 0;
        for (net.minecraft.world.entity.ExperienceOrb orb : orbs) {
            CompoundTag t = orb.saveWithoutId(new CompoundTag()); // merged orbs carry a count
            total += orb.getValue() * Math.max(1, t.getInt("Count"));
            orb.discard();
        }
        if (!isDisplayOnly() && !com.factionclash.campaign.RollCall.inHomeArea(data, getFaction(), level(), blockPosition())) {
            carriedXp += total; // away from home: carried there
        } else {
            f.xpBank += total;
            data.setDirty();
        }
        level().playSound(null, blockPosition(), net.minecraft.sounds.SoundEvents.EXPERIENCE_ORB_PICKUP,
                net.minecraft.sounds.SoundSource.NEUTRAL, 0.1F, 0.55F + random.nextFloat() * 0.7F);
    }

    /**
     * Arrows it touches go into its backpack, as a player's go into its inventory ({@link Quiver#touch},
     * {@code docs/design/arrows.md} 2.4, task T5): its own shots and anyone's that anyone may pick up. Here in its tick,
     * not in a job, which is paused while it fights. Its faction counts them ({@code arrowStats} picked up); a faction the
     * campaign does not know is not counted.
     */
    private void pickUpArrows() {
        int n = Quiver.touch(this);
        if (n <= 0 || level().getServer() == null) {
            return;
        }
        CampaignData data = CampaignData.get(level().getServer());
        FactionState f = data.factions.get(getFaction());
        if (f == null) {
            return;
        }
        f.countArrows(FactionState.ArrowStat.PICKED_UP, n);
        data.setDirty();
    }

    @Override
    public void setTarget(LivingEntity target) {
        if (target != getTarget()) {
            targetSetAt = tickCount;
        }
        super.setTarget(target);
    }

    private static final net.minecraft.resources.ResourceLocation CRIT_ID = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("factionclash", "critical_hit");

    /** A player's critical hit: attacking while falling (not on the ground, a ladder or in water). */
    public boolean critical() {
        return fallDistance > 0.0F && !onGround() && !onClimbable() && !isInWater() && !isPassenger();
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        ItemStack weapon = getMainHandItem();
        if (isUsingItem() && getUsedItemHand() == InteractionHand.OFF_HAND) {
            stopUsingItem(); // the shield comes down for the swing
        }
        boolean crit = critical() && target instanceof LivingEntity;
        var dmg = getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        if (crit && dmg != null) {
            dmg.removeModifier(CRIT_ID);
            dmg.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(CRIT_ID, 0.5 + affix(Affix.DUELIST),
                    net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
        boolean r;
        try {
            r = super.doHurtTarget(target);
        } finally {
            if (dmg != null) {
                dmg.removeModifier(CRIT_ID);
            }
        }
        if (r && crit) {
            // a hero's crit_above weak point counts an NPC's jump critical as a player's (HEROES_V2 6.9, task A6b)
            com.factionclash.hero.HeroBossEvents.npcCritical(this, target);
        }
        if (r && crit && level() instanceof ServerLevel sl) {
            level().playSound(null, getX(), getY(), getZ(), SoundEvents.PLAYER_ATTACK_CRIT, getSoundSource(), 1.0F, 1.0F);
            sl.getChunkSource().broadcastAndSend(this, new net.minecraft.network.protocol.game.ClientboundAnimatePacket(target,
                    net.minecraft.network.protocol.game.ClientboundAnimatePacket.CRITICAL_HIT));
        } else if (r && !crit && onGround() && weapon.is(net.minecraft.tags.ItemTags.SWORDS) && target instanceof LivingEntity victim) {
            sweep(victim);
        }
        if (r) {
            lastAttackTime = tickCount;
            pursuit.landed(target);
            exhaust(0.1F); // a player's attack costs 0.1 exhaustion
            // the weapon wears like a player's: a sword 1 per hit, a tool used as a weapon 2
            if (com.factionclash.config.FCConfig.TOOL_WEAR.get() && target instanceof LivingEntity victim && !weapon.isEmpty()
                    && weapon == getMainHandItem() && weapon.getItem().hurtEnemy(weapon, victim, this) && !sparesGear()) {
                weapon.getItem().postHurtEnemy(weapon, victim, this);
            }
        }
        return r;
    }

    /**
     * A player's sword sweep: a hit on the ground also catches enemies right next to the target for 1 damage plus the
     * Sweeping Edge share of the hit. Only enemies: never allies, animals or bystanders.
     */
    private void sweep(LivingEntity target) {
        float dmg = (float) getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        float sweep = 1.0F + (float) getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.SWEEPING_DAMAGE_RATIO) * dmg;
        boolean any = false;
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(1.0, 0.25, 1.0))) {
            if (e == this || e == target || !e.isAlive() || distanceToSqr(e) >= 9.0 || !isEnemy(e)) {
                continue;
            }
            e.knockback(0.4, Mth.sin(getYRot() * Mth.DEG_TO_RAD), -Mth.cos(getYRot() * Mth.DEG_TO_RAD));
            e.hurt(damageSources().mobAttack(this), sweep);
            any = true;
        }
        level().playSound(null, getX(), getY(), getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, getSoundSource(), 1.0F, 1.0F);
        if (any && level() instanceof ServerLevel sl) {
            double dx = -Mth.sin(getYRot() * Mth.DEG_TO_RAD), dz = Mth.cos(getYRot() * Mth.DEG_TO_RAD);
            sl.sendParticles(net.minecraft.core.particles.ParticleTypes.SWEEP_ATTACK, getX() + dx, getY(0.5), getZ() + dz, 0, dx, 0.0, dz, 0.0);
        }
    }

    /** Hostile monsters, other factions' NPCs and enemy players: what a sweep may hit. */
    public boolean isEnemy(LivingEntity e) {
        if (e instanceof FactionNpc o) {
            return com.factionclash.campaign.Diplomacy.hostile(getFaction(), o.getFaction());
        }
        if (e instanceof net.minecraft.server.level.ServerPlayer p) {
            return com.factionclash.combat.CombatRules.isEnemyPlayer(this, p);
        }
        return e instanceof net.minecraft.world.entity.monster.Enemy || e == getTarget();
    }

    // ---------------------------------------------------------------- shield

    private int shieldCooldown;

    public boolean hasShield() {
        return getOffhandItem().getItem() instanceof net.minecraft.world.item.ShieldItem;
    }

    /** Shields wear when they stop a hit of 3 or more, as a player's do. */
    @Override
    protected void hurtCurrentlyUsedShield(float amount) {
        if (!com.factionclash.config.FCConfig.TOOL_WEAR.get() || !getUseItem().canPerformAction(net.neoforged.neoforge.common.ItemAbilities.SHIELD_BLOCK)
                || amount < 3.0F || sparesGear()) {
            return;
        }
        InteractionHand hand = getUsedItemHand();
        getUseItem().hurtAndBreak(1 + Mth.floor(amount), this, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
        if (getUseItem().isEmpty()) {
            stopUsingItem();
        }
    }

    /** An axe knocks the shield aside for 5 seconds, as it does a player's. */
    @Override
    protected void blockUsingShield(LivingEntity attacker) {
        super.blockUsingShield(attacker);
        if (attacker.canDisableShield()) {
            shieldCooldown = 100;
            stopUsingItem();
            playSound(SoundEvents.SHIELD_BREAK, 0.8F, 0.8F + level().random.nextFloat() * 0.4F);
        }
    }

    /**
     * Shield work for a soldier: up while closing on an archer or between its own swings, down to strike, to shoot
     * or when there is no fight.
     */
    private void shieldTick() {
        if (shieldCooldown > 0) {
            shieldCooldown--;
        }
        if (!hasShield() || isEatingMeal() || eatingApple > 0) {
            return;
        }
        LivingEntity t = getTarget();
        boolean raise = false;
        if (shieldCooldown == 0 && t != null && t.isAlive() && fightsLikeSoldier() && !rangedFighter()) {
            double d = distanceTo(t);
            boolean shooter = t instanceof net.minecraft.world.entity.monster.RangedAttackMob
                    || t instanceof FactionNpc o && o.getRole().ranged;
            raise = shooter && d > 3.5 || d < 3.5 && tickCount - lastAttackTime < 8;
        }
        boolean up = isUsingItem() && getUsedItemHand() == InteractionHand.OFF_HAND;
        if (raise && !up && !isUsingItem()) {
            startUsingItem(InteractionHand.OFF_HAND);
        } else if (!raise && up) {
            stopUsingItem();
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean r = super.hurt(source, amount);
        if (r) {
            lastHurtTime = tickCount;
            exhaust(source.getFoodExhaustion());
            if (isAlive()) {
                pursuit.onHurt(source);
            }
        }
        return r;
    }

    @Override
    public void jumpFromGround() {
        super.jumpFromGround();
        exhaust(0.05F); // a player's jump
    }

    // ---------------------------------------------------------------- hunger

    public com.factionclash.logic.NpcHunger hunger() {
        return hunger;
    }

    public void exhaust(float amount) {
        if (!level().isClientSide && com.factionclash.config.FCConfig.HUNGER.get()) {
            hunger.exhaust(amount * hardy());
        }
    }

    /** The Hardy affix: a share of all exhaustion is never felt. */
    private float hardy() {
        return (float) Math.max(0.0, 1.0 - affix(Affix.HARDY));
    }

    /** Eating anything (a meal, a golden apple) fills the food bar as for a player. */
    @Override
    public ItemStack eat(net.minecraft.world.level.Level level, ItemStack stack, net.minecraft.world.food.FoodProperties food) {
        hunger.eat(food.nutrition(), food.saturation());
        if (!level.isClientSide) {
            com.factionclash.achieve.FactionAchievements.ate(getServer(), getFaction(), stack, npcName); // Husbandry, A Balanced Diet
        }
        return super.eat(level, stack, food);
    }

    public boolean isEatingMeal() {
        return eatingFood > 0;
    }

    /** Food a worker eats from its backpack: anything edible except golden apples (kept for fights). */
    public static boolean isMeal(ItemStack s, LivingEntity eater) {
        return !s.isEmpty() && s.getFoodProperties(eater) != null && !s.is(net.minecraft.world.item.Items.GOLDEN_APPLE)
                && !s.is(net.minecraft.world.item.Items.ENCHANTED_GOLDEN_APPLE);
    }

    /** Food with a harmful effect (rotten flesh, spider eye, poisonous potato, raw chicken, pufferfish...). */
    public static boolean isHarmfulFood(ItemStack s, LivingEntity eater) {
        net.minecraft.world.food.FoodProperties f = s.getFoodProperties(eater);
        return f == null || f.effects().stream().anyMatch(e -> !e.effect().getEffect().value().isBeneficial())
                || s.is(net.minecraft.world.item.Items.SUSPICIOUS_STEW);
    }

    /**
     * Eats like a player: when the food bar has dropped below 18 (where healing stops) and there is room for the
     * meal, or any time it is low; the best-fitting safe food first, harmful food only when starving. A meal takes
     * 1.6 s, shown in the off hand; work goes on meanwhile.
     */
    private void hungerTick() {
        if (!com.factionclash.config.FCConfig.HUNGER.get()) {
            if (regeneratesNaturally() && getHealth() < getMaxHealth() && tickCount - lastHurtTime > 200 && ++regenTimer >= 80) {
                regenTimer = 0;
                heal(1.0F); // without hunger: the original slow regeneration
            }
            return;
        }
        hunger.exhaust((float) (com.factionclash.config.FCConfig.WORK_EXHAUSTION_PER_DAY.get() / 24000.0) * hardy());
        if (isInWater()) {
            if (lastSwimPos != null) {
                hunger.exhaust((float) (0.01 * position().distanceTo(lastSwimPos)) * hardy()); // swimming: 0.01 per metre
            }
            lastSwimPos = position();
        } else {
            lastSwimPos = null;
        }
        float change = hunger.tick(getHealth(), getMaxHealth(), level().getDifficulty().getId(),
                level().getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_NATURAL_REGENERATION)
                        && regeneratesNaturally());
        if (change > 0) {
            heal(change);
        } else if (change < 0) {
            hurt(damageSources().starve(), -change);
        }
        if (eatingFood > 0) {
            if (--eatingFood % 4 == 0 && level() instanceof ServerLevel sl) {
                playSound(SoundEvents.GENERIC_EAT, 0.5F, 1.0F + (getRandom().nextFloat() - getRandom().nextFloat()) * 0.4F);
                sl.sendParticles(new net.minecraft.core.particles.ItemParticleOption(net.minecraft.core.particles.ParticleTypes.ITEM, meal),
                        getX(), getEyeY() - 0.2, getZ(), 4, 0.15, 0.1, 0.15, 0.05);
            }
            if (eatingFood == 0) {
                eatingFood = -1;
                ItemStack food = com.factionclash.work.Inv.first(inventory, x -> ItemStack.isSameItemSameComponents(x, meal));
                if (!food.isEmpty()) {
                    net.minecraft.world.food.FoodProperties props = food.getFoodProperties(this);
                    ItemStack one = food.split(1);
                    inventory.setChanged();
                    if (props != null) {
                        eat(level(), one, props);
                    }
                }
                if (ItemStack.isSameItemSameComponents(getOffhandItem(), meal)) {
                    setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY); // the meal shown in hand (never a shield)
                }
                meal = ItemStack.EMPTY;
            }
            return;
        }
        if (tickCount % 20 != 0 || eatingApple > 0) {
            return;
        }
        int food = hunger.foodLevel();
        boolean starving = food <= 6;
        // badly hurt below 18 food: no natural healing, so it eats even if part of the meal is wasted, as a player would
        boolean hurt = getHealth() <= getMaxHealth() * 0.75F;
        if (food >= 18 || getTarget() != null && !starving) {
            return;
        }
        ItemStack best = ItemStack.EMPTY;
        double bestScore = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack s = inventory.getItem(i);
            if (!isMeal(s, this)) {
                continue;
            }
            net.minecraft.world.food.FoodProperties f = s.getFoodProperties(this);
            boolean harmful = isHarmfulFood(s, this);
            if (harmful && !starving) {
                continue;
            }
            boolean fits = hunger.hasRoomFor(f.nutrition());
            if (!fits && food > 12 && !hurt) {
                continue; // would waste most of it: wait a little
            }
            // fitting food first, then the most filling; harmful food last
            double score = (fits ? 100 : 0) + f.saturation() + f.nutrition() - (harmful ? 1000 : 0);
            if (score > bestScore) {
                bestScore = score;
                best = s;
            }
        }
        if (!best.isEmpty()) {
            meal = best.copyWithCount(1);
            eatingFood = best.getUseDuration(this) > 0 ? best.getUseDuration(this) : 32;
            if (getOffhandItem().isEmpty()) {
                setItemSlot(EquipmentSlot.OFFHAND, meal.copy());
            }
        }
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (level() instanceof ServerLevel && !isDisplayOnly()) { // (a display copy's end is no faction news)
            // its faction knows only what its people saw: at once near home or seen from home, later through a witness
            // away who carries the news home, else by waiting (missing, then presumed dead; docs/design/missing_npcs.md)
            com.factionclash.campaign.RollCall.onDeath(this);
            // an enemy soldier seen falling at a rival's home lowers that rival's estimate of its garrison (BaseWatch)
            com.factionclash.campaign.BaseWatch.enemyFell((ServerLevel) level(), CampaignData.get(level().getServer()), this);
            ChunkLoading.releaseTraveler(this);
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide && reason.shouldDestroy()) {
            ChunkLoading.releaseTraveler(this);
        }
        super.remove(reason);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack s = inventory.removeItemNoUpdate(i);
            if (!s.isEmpty()) {
                spawnAtLocation(s);
            }
        }
        if (!ammo.isEmpty()) {
            spawnAtLocation(ammo);
            ammo = ItemStack.EMPTY;
        }
        if (!ammoOverflow.isEmpty()) {
            spawnAtLocation(ammoOverflow);
            ammoOverflow = ItemStack.EMPTY;
        }
        if (carriedXp > 0) {
            // the experience it carried home dies with it, as orbs where it fell (a player's would too)
            net.minecraft.world.entity.ExperienceOrb.award(level, position(), carriedXp);
            carriedXp = 0;
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        if (!level().isClientSide && player instanceof ServerPlayer sp) {
            ItemStack held = player.getItemInHand(hand);
            if (player.isShiftKeyDown() && !held.isEmpty() && CombatRules.isMember(sp, getFaction())) {
                if (NpcInspector.tryGiveEquipment(this, sp, held)) {
                    return InteractionResult.SUCCESS;
                }
            }
            NpcInspector.inspect(this, sp);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    // ---------------------------------------------------------------- persistence

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("FcFaction", getFaction().id);
        tag.putString("FcRole", getRole().id);
        tag.putByte("FcVariant", (byte) variant());
        tag.putString("FcName", npcName);
        tag.putInt("FcBase", baseId);
        tag.put("FcInventory", inventory.createTag(registryAccess()));
        if (!ammo.isEmpty()) {
            tag.put("FcAmmo", ammo.save(registryAccess())); // a hero's kit arrow
        } else if (!ammoOverflow.isEmpty()) {
            tag.put("FcAmmo", ammoOverflow.save(registryAccess())); // not dropped yet: moved again at the next load
        }
        tag.putInt("FcLevel", npcLevel);
        tag.putInt("FcXp", xp);
        if (carriedXp > 0) {
            tag.putInt("FcCarriedXp", carriedXp);
        }
        if (campaignId != 0) {
            tag.putLong("FcCampaign", campaignId);
        }
        CompoundTag af = new CompoundTag();
        affixes.forEach((k, v) -> af.putInt(k.name(), v));
        tag.put("FcAffixes", af);
        CompoundTag jt = new CompoundTag();
        if (job != null) {
            job.save(jt, registryAccess());
        } else if (pendingJobTag != null) {
            jt = pendingJobTag;
        }
        tag.put("FcJob", jt);
        tag.putString("FcStatus", status);
        CompoundTag hg = new CompoundTag();
        hg.putInt("food", hunger.foodLevel());
        hg.putFloat("saturation", hunger.saturation());
        hg.putFloat("exhaustion", hunger.exhaustion());
        tag.put("FcHunger", hg);
        terrainSurvival.save(tag);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        FactionType f = FactionType.byId(tag.getString("FcFaction"));
        if (f != null) {
            faction(f);
        }
        NpcRole r = NpcRole.byId(tag.getString("FcRole"));
        if (r != null) {
            entityData.set(DATA_ROLE, (byte) r.ordinal());
        }
        entityData.set(DATA_VARIANT, tag.getByte("FcVariant"));
        npcName = tag.getString("FcName");
        baseId = tag.contains("FcBase") ? tag.getInt("FcBase") : -1;
        inventory.fromTag(tag.getList("FcInventory", Tag.TAG_COMPOUND), registryAccess());
        // the one-arrow slot keeps a hero's kit arrow; an older save's arrow there (from before arrows.md, task T3) moves
        // into the backpack just read from the same tag, so loading a tag twice still gives one arrow
        ItemStack slot = tag.contains("FcAmmo") ? ItemStack.parseOptional(registryAccess(), tag.getCompound("FcAmmo")) : ItemStack.EMPTY;
        ammo = ItemStack.EMPTY;
        ammoOverflow = ItemStack.EMPTY;
        if (com.factionclash.hero.HeroKit.isKit(slot)) {
            ammo = slot.copyWithCount(1);
        } else if (!slot.isEmpty()) {
            stowArrow(slot);
        }
        npcLevel = tag.getInt("FcLevel");
        xp = tag.getInt("FcXp");
        carriedXp = tag.getInt("FcCarriedXp"); // absent before 2026-11-19: nothing carried
        campaignId = tag.getLong("FcCampaign"); // absent before 2026-11-25: none, never checked
        affixes.clear();
        CompoundTag af = tag.getCompound("FcAffixes");
        for (String k : af.getAllKeys()) {
            try {
                Affix a = Affix.valueOf(k);
                affixes.put(a, Math.min(a.maxStacks, af.getInt(k)));
            } catch (IllegalArgumentException ignored) {
            }
        }
        job = null;
        pendingJobTag = tag.getCompound("FcJob");
        status = tag.getString("FcStatus");
        if (tag.contains("FcHunger")) {
            CompoundTag hg = tag.getCompound("FcHunger");
            hunger.set(hg.getInt("food"), hg.getFloat("saturation"), hg.getFloat("exhaustion"));
        }
        terrainSurvival.load(tag);
        reapplyAffixes();
    }
}
