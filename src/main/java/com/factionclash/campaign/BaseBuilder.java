package com.factionclash.campaign;

import com.factionclash.FactionClash;
import com.factionclash.config.FCConfig;
import com.factionclash.faction.FactionType;
import com.factionclash.logic.FishingWater;
import com.factionclash.npc.FactionNpc;
import com.factionclash.npc.NpcRole;
import com.factionclash.storage.FactionStorage;
import com.factionclash.storage.StorageCategory;
import com.factionclash.structure.BaseLayout;
import com.factionclash.structure.Blueprint;
import com.factionclash.structure.LairLayout;
import com.factionclash.structure.Terrain;
import com.factionclash.structure.TreePlotLayout;
import com.factionclash.util.ChunkLoading;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Builds starting settlements and lairs (spec 3). Starter supplies are granted exactly once per base. */
public final class BaseBuilder {
    private BaseBuilder() {
    }

    public static BaseState buildSettlement(ServerLevel level, CampaignData data, FactionType faction, BlockPos center) {
        int y0 = center.getY();
        int cx = center.getX(), cz = center.getZ();
        int h = BaseLayout.HALF;
        BlockState grass = Blocks.GRASS_BLOCK.defaultBlockState();
        Terrain.level(level, cx - h - 1, cz - h - 1, cx + h + 1, cz + h + 1, y0, 26, grass);
        // the levelled west pad (the old tree plot's size): grass grove ground in every biome, beside the west path
        int plotFar = BaseLayout.PLOT_ORIGIN_X - TreePlotLayout.depth(1) - 2;
        int plotHalf = TreePlotLayout.half(1) + 2;
        Terrain.level(level, cx + plotFar, cz - plotHalf, cx - h - 2, cz + plotHalf, y0, 24, grass);
        // a levelled landing outside the east gate, so that gate never opens onto a drop, a cut or a lake
        int apron = h + BaseLayout.EAST_APRON;
        Terrain.level(level, cx + h + 2, cz - 4, cx + apron, cz + 4, y0, 20, grass);
        // slope the surroundings into the pads so nobody gets trapped in a cut or below a fill
        Terrain.skirt(level, java.util.List.of(
                new int[]{cx - h - 1, cz - h - 1, cx + h + 1, cz + h + 1},
                new int[]{cx + h + 2, cz - 4, cx + apron, cz + 4},
                new int[]{cx + plotFar, cz - plotHalf, cx - h - 2, cz + plotHalf}), y0 - 1, 5, grass);

        BaseState base = new BaseState();
        base.faction = faction;
        base.kind = BaseState.Kind.SETTLEMENT;
        base.center = center.immutable();
        base.name = faction.displayName + " Keep";
        data.addBase(base);

        Blueprint bp = BaseLayout.generate(faction, center, level.random);
        // no mine is built with the base: each miner chooses its own place and digs its own shaft

        // the woodland has no fence: its woodcutter fells the trees around the base and replants them
        WorkplaceState woodland = newWoodland(base);
        data.addWorkplace(base, woodland);

        WorkplaceState farm = new WorkplaceState();
        farm.type = WorkplaceState.Type.FARM;
        farm.origin = bp.markers.get("farm_min");
        farm.extent = bp.markers.get("farm_max");
        data.addWorkplace(base, farm);

        bp.placeAll(level);
        // four starter oak saplings on the grove lattice of the levelled west pad, beside the path; two of them are
        // already grown so the woodcutter can start at once. They count as the woodland's planted saplings.
        // (all within the smallest forest radius the config allows, so the woodcutter's tree search finds them)
        List<BlockPos> starters = com.factionclash.logic.ForestRules.STARTER_OFFSETS.stream().map(o -> center.offset(o[0], 0, o[1])).toList();
        for (BlockPos p : starters) {
            if (!level.getBlockState(p.below()).is(BlockTags.DIRT)) {
                level.setBlock(p.below(), Blocks.DIRT.defaultBlockState(), Block.UPDATE_ALL);
            }
            level.setBlock(p, Blocks.OAK_SAPLING.defaultBlockState(), Block.UPDATE_ALL);
            woodland.addPlanted(p);
        }
        for (int i = 0; i < 2; i++) {
            BlockPos p = starters.get(i);
            for (int k = 0; k < 6 && level.getBlockState(p).getBlock() instanceof SaplingBlock sb; k++) {
                sb.advanceTree(level, p, level.getBlockState(p), level.random);
            }
        }

        base.points.putAll(bp.markers);
        ensureWorkplaces(data, base);
        bp.chests.forEach((cat, list) -> base.storage(cat).addAll(list));
        base.beds.addAll(bp.beds);
        base.expansionLots.addAll(bp.lots);
        base.storageExpansionSlots.addAll(bp.storageSlots);
        // forced, randomly ticking work belt: groves and nearby mines keep ticking (the same box older bases have)
        BlockPos max = base.point(BaseState.MAX);
        base.points.put(BaseState.MAX, new BlockPos(cx + BaseLayout.WORK_AREA_EAST, max.getY(), max.getZ()));
        BlockPos min = base.point(BaseState.MIN);
        base.points.put(BaseState.MIN, new BlockPos(cx - BaseLayout.WORK_AREA_WEST,
                min.getY(), Math.min(min.getZ(), cz - TreePlotLayout.half(3) - 3)));

        Map<BlockPos, BlockState> plan = repairablePart(bp);
        base.structures.add(StructureRecord.of("Settlement", plan));

        spawnAnimals(level, bp.markers.get("pen"));
        base.chickensGranted = true; // its pen has its pair of chickens (a new base is never an older save)
        grantStarterSupplies(level, data, base);
        spawnStartingRoster(level, data, base);
        ChunkLoading.forceBase(level, base, true);
        data.setDirty();
        FactionClash.LOGGER.info("Built {} at {} (y0={})", base.name, center.toShortString(), y0);
        return base;
    }

    /**
     * The settlement's standing workplaces, kept up every director period (it also brings bases from older saves up
     * to date): the pen (centre + gate), one fishing spot and one woodland. A missing fishing spot is created as not
     * searched yet; while a fishing spot has no known water its bobber and stand wait at the base centre, as a
     * placeholder, until the director or a fisherman finds real water outside the walls. It is never put on the farm's
     * irrigation. A missing woodland is created without a fence.
     */
    public static void ensureWorkplaces(CampaignData data, BaseState base) {
        boolean hasPen = false, hasFishery = false, hasWoodland = false;
        for (int id : base.workplaces) {
            WorkplaceState w = data.workplace(id);
            if (w != null && w.type == WorkplaceState.Type.PEN) {
                hasPen = true;
            }
            if (w != null && w.type == WorkplaceState.Type.TREE_PLOT) {
                hasWoodland = true;
            }
            if (w != null && w.type == WorkplaceState.Type.FISHERY) {
                hasFishery = true;
                if (w.spot != FishingWater.VALID && (!base.center.equals(w.origin) || !base.center.equals(w.extent))) {
                    w.origin = base.center; // an old save's farm channel, or a spot found unfit
                    w.extent = base.center;
                    data.setDirty();
                }
            }
        }
        BlockPos penCentre = base.point("pen");
        if (!hasPen && penCentre != null) {
            WorkplaceState pen = new WorkplaceState();
            pen.type = WorkplaceState.Type.PEN;
            pen.origin = penCentre;
            pen.extent = penCentre.offset(0, 0, -3); // the fence gate on the pen's north side
            data.addWorkplace(base, pen);
        }
        if (!hasFishery) {
            WorkplaceState fish = new WorkplaceState();
            fish.type = WorkplaceState.Type.FISHERY;
            fish.spot = FishingWater.UNSEARCHED;
            fish.origin = base.center;
            fish.extent = base.center;
            data.addWorkplace(base, fish);
        }
        if (!hasWoodland) {
            data.addWorkplace(base, newWoodland(base));
        }
    }

    /**
     * A new, fenceless woodland: origin and facing only matter for an old plot's fence, so it sits where the plot used
     * to be, west of the walls, facing west.
     */
    private static WorkplaceState newWoodland(BaseState base) {
        WorkplaceState w = new WorkplaceState();
        w.type = WorkplaceState.Type.TREE_PLOT;
        w.origin = base.center.offset(BaseLayout.PLOT_ORIGIN_X, 0, 0);
        w.extent = w.origin;
        w.facing = Direction.WEST;
        w.legacyFence = false;
        return w;
    }

    /** Plan blocks that builders keep repaired: buildings, walls, paths. Crops, soil and water are excluded. */
    private static Map<BlockPos, BlockState> repairablePart(Blueprint bp) {
        Map<BlockPos, BlockState> out = new LinkedHashMap<>();
        bp.blocks.forEach((p, s) -> {
            if (s.isAir() || s.is(Blocks.WATER) || s.is(Blocks.FARMLAND) || s.is(BlockTags.CROPS) || s.is(Blocks.GRASS_BLOCK)
                    || s.is(BlockTags.BEDS) || s.is(Blocks.OAK_WALL_SIGN)) {
                return;
            }
            out.put(p, s);
        });
        return out;
    }

    /**
     * The starting pen's animals round its centre {@code pen}: 2 cows, 2 pigs and a breeding pair of chickens, the
     * feather source for the blacksmith's arrows (docs/design/arrows.md 5.3, task T10). Public for the GameTests.
     */
    public static void spawnAnimals(ServerLevel level, BlockPos pen) {
        if (pen == null) {
            return;
        }
        for (EntityType<? extends Animal> type : List.of(EntityType.COW, EntityType.COW, EntityType.PIG, EntityType.PIG,
                EntityType.CHICKEN, EntityType.CHICKEN)) {
            spawnPenAnimal(level, type, pen);
        }
    }

    private static void spawnPenAnimal(ServerLevel level, EntityType<? extends Animal> type, BlockPos pen) {
        Animal a = type.create(level);
        if (a != null) {
            a.moveTo(pen.getX() + 0.5 + level.random.nextInt(5) - 2, pen.getY(), pen.getZ() + 0.5 + level.random.nextInt(3) - 1,
                    level.random.nextFloat() * 360F, 0F);
            a.setPersistenceRequired();
            level.addFreshEntity(a);
        }
    }

    /**
     * The pen's breeding pair of chickens for a settlement of an older save (docs/design/arrows.md 5.3, task T10), on
     * the director's pass: a standing settlement without {@link BaseState#chickensGranted} whose pen holds no chicken
     * gets 2 once (the carer lures only species its pen keeps, so without them it would never get a feather); a pen
     * that keeps one already only gets the flag. It waits while the pen's chunks or their entities are not loaded (it
     * cannot see the pen yet), and does nothing for a base with no pen.
     */
    public static void starterChickens(ServerLevel level, CampaignData data, BaseState base) {
        if (!base.isSettlement() || base.destroyed || !base.starterGranted || base.chickensGranted) {
            return;
        }
        WorkplaceState pen = null;
        for (int id : base.workplaces) {
            WorkplaceState w = data.workplace(id);
            if (w != null && w.type == WorkplaceState.Type.PEN) {
                pen = w;
                break;
            }
        }
        if (pen == null) {
            return;
        }
        net.minecraft.world.phys.AABB inside = com.factionclash.work.PenJob.interior(pen).inflate(0.5); // as the carer counts them
        for (BlockPos corner : List.of(BlockPos.containing(inside.minX, inside.minY, inside.minZ), BlockPos.containing(inside.maxX, inside.minY, inside.maxZ))) {
            if (!level.isLoaded(corner) || !level.areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(corner))) {
                return;
            }
        }
        boolean keeps = !level.getEntities(EntityType.CHICKEN, inside, Animal::isAlive).isEmpty();
        if (!keeps) {
            spawnPenAnimal(level, EntityType.CHICKEN, pen.origin);
            spawnPenAnimal(level, EntityType.CHICKEN, pen.origin);
        }
        base.chickensGranted = true;
        FactionClash.LOGGER.info(keeps ? "{}: its pen already keeps chickens" : "{}: 2 chickens put in the pen of a settlement of an older save",
                base.name);
        data.setDirty();
    }

    /**
     * Finite, one-time starter supplies (PROPOSED amounts). The flag is saved, so reloads never duplicate them. The
     * starting arrows ({@code campaign.starterArrows}, 512 by default: docs/design/arrows.md 4.3) go in after the rest;
     * what of them does not fit is owed ({@link BaseState#arrowsOwed}) and delivered by the director's pass as room is
     * made ({@link #starterArrows}), where any other supply that does not fit is logged and lost.
     */
    public static void grantStarterSupplies(ServerLevel level, CampaignData data, BaseState base) {
        if (base.starterGranted) {
            return;
        }
        List<ItemStack> supplies = List.of(
                new ItemStack(Items.BREAD, 24), new ItemStack(Items.COOKED_BEEF, 8), new ItemStack(Items.BEEF, 6),
                new ItemStack(Items.PORKCHOP, 6), new ItemStack(Items.POTATO, 16), new ItemStack(Items.CARROT, 8),
                new ItemStack(Items.OAK_LOG, 32), new ItemStack(Items.COAL, 16), new ItemStack(Items.STICK, 16),
                new ItemStack(Items.WHEAT_SEEDS, 24), new ItemStack(Items.OAK_SAPLING, 8), new ItemStack(Items.STRING, 6),
                new ItemStack(Items.FLINT, 2), new ItemStack(Items.FEATHER, 2), new ItemStack(Items.RAW_IRON, 4),
                new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.COBBLESTONE, 32), new ItemStack(Items.OAK_PLANKS, 48),
                new ItemStack(Items.TORCH, 16), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.STONE_AXE),
                new ItemStack(Items.BOW), new ItemStack(Items.LAPIS_LAZULI, 6));
        for (ItemStack s : supplies) {
            ItemStack rest = FactionStorage.insert(level, base, s);
            if (!rest.isEmpty()) {
                FactionClash.LOGGER.warn("Starter supply did not fit: {}", rest);
            }
        }
        base.arrowsGranted = true;
        base.arrowsOwed = FCConfig.STARTER_ARROWS.get();
        deliverOwedArrows(level, base);
        if (base.arrowsOwed > 0) {
            FactionClash.LOGGER.warn("{}: {} starting arrows did not fit and are owed until room is made", base.name, base.arrowsOwed);
        }
        base.starterGranted = true;
        data.setDirty();
    }

    /**
     * The starting arrows on the director's pass for a settlement (docs/design/arrows.md 4.3, task T2). A standing
     * settlement of an older save, whose starter supplies were granted before the arrows were ({@code starterGranted}
     * and no {@code arrowsGranted}), is granted {@code campaign.starterArrows} once; then whatever of a grant is still
     * owed goes into the storehouse as room is made. The grant waits for this pass, never the campaign data's load:
     * the storehouse's chests count only in loaded chunks. Lairs, ruins and a base whose starter supplies were never
     * granted (one founded later) get none.
     */
    public static void starterArrows(ServerLevel level, CampaignData data, BaseState base) {
        if (!base.isSettlement() || base.destroyed || !base.starterGranted) {
            return;
        }
        if (!base.arrowsGranted) {
            base.arrowsGranted = true;
            base.arrowsOwed = FCConfig.STARTER_ARROWS.get();
            FactionClash.LOGGER.info("{}: {} starting arrows granted to a settlement of an older save", base.name, base.arrowsOwed);
            data.setDirty();
        }
        if (base.arrowsOwed > 0 && deliverOwedArrows(level, base) > 0) {
            data.setDirty();
        }
    }

    /**
     * Puts what fits of the owed starting arrows into the storehouse, a stack at a time (a container slot holds one
     * stack: a bigger one would be cut down to it), and lowers {@link BaseState#arrowsOwed} by what went in; stops at
     * the first stack that does not fit whole. Returns how many went in.
     */
    static int deliverOwedArrows(ServerLevel level, BaseState base) {
        int delivered = 0;
        while (base.arrowsOwed > 0) {
            ItemStack stack = new ItemStack(Items.ARROW);
            stack.setCount(Math.min(base.arrowsOwed, stack.getMaxStackSize()));
            int offered = stack.getCount();
            int in = offered - FactionStorage.insert(level, base, stack).getCount();
            base.arrowsOwed -= in;
            delivered += in;
            if (in < offered) {
                break;
            }
        }
        return delivered;
    }

    private static void spawnStartingRoster(ServerLevel level, CampaignData data, BaseState base) {
        BlockPos spawn = base.point(BaseState.SPAWN);
        for (NpcRole role : NpcRole.startingRoster()) {
            FactionNpc npc = FactionNpc.create(level, base.faction, role, base, spawn.offset(level.random.nextInt(5) - 2, 0, level.random.nextInt(3) - 1));
            switch (role) {
                case BUILDER -> npc.equip(new ItemStack(Items.STONE_SHOVEL));
                case MINER -> npc.equip(new ItemStack(Items.STONE_PICKAXE));
                case FARMER -> npc.equip(new ItemStack(Items.STONE_HOE));
                case WOODCUTTER -> npc.equip(new ItemStack(Items.STONE_AXE));
                case SCOUT -> {
                    npc.equip(new ItemStack(Items.STONE_SWORD));
                    npc.equip(new ItemStack(Items.LEATHER_BOOTS));
                }
                case SWORDSMAN -> {
                    npc.equip(new ItemStack(Items.STONE_SWORD));
                    npc.equip(new ItemStack(Items.LEATHER_CHESTPLATE));
                    npc.equip(new ItemStack(Items.LEATHER_HELMET));
                }
                default -> {
                }
            }
            level.addFreshEntity(npc);
            Recruitment.register(data, npc, base);
        }
    }

    public static BaseState buildLair(ServerLevel level, CampaignData data, BlockPos center) {
        int h = LairLayout.HALF + 1;
        Terrain.level(level, center.getX() - h, center.getZ() - h, center.getX() + h, center.getZ() + h, center.getY(), 16,
                Blocks.COARSE_DIRT.defaultBlockState());
        Blueprint bp = LairLayout.generate(center, level.random);
        bp.placeAll(level);
        BaseState lair = new BaseState();
        lair.faction = FactionType.HOLLOW;
        lair.kind = BaseState.Kind.LAIR;
        lair.center = center.immutable();
        lair.name = "Hollow Lair";
        data.addBase(lair);
        lair.points.putAll(bp.markers);
        lair.lairCap = FCConfig.LAIR_BASE_CAP.get();
        lair.lastLairGrowth = level.getGameTime();
        lair.lastLairRaid = level.getGameTime();
        ChunkLoading.forceBase(level, lair, true);
        int zombies = 0, skeletons = 0;
        for (int i = 0; i < lair.lairCap; i++) {
            if (LairEnergy.enabled()) {
                // the starting monsters are free, as before; under the energy rules their kinds follow the lair's mix
                // (zombie, skeleton, zombie, skeleton, zombie: lair_energy.md 3.3)
                com.factionclash.logic.campaign.LairRules.Kind k = com.factionclash.logic.campaign.LairRules.nextKind(zombies, skeletons);
                if (spawnLairMob(level, data, lair, LairRuntime.type(k), lair.point(BaseState.SPAWN)) != null) {
                    if (k == com.factionclash.logic.campaign.LairRules.Kind.ZOMBIE) {
                        zombies++;
                    } else {
                        skeletons++;
                    }
                }
            } else {
                spawnLairMob(level, data, lair);
            }
        }
        data.faction(FactionType.HOLLOW);
        data.setDirty();
        FactionClash.LOGGER.info("Built Hollow lair at {}", center.toShortString());
        return lair;
    }

    public static final String LAIR_TAG = "factionclash_lair";
    /** A lair monster's leash: it stays within this many blocks of the lair's centre (a focused recon watches that ground). */
    public static final int LAIR_LEASH = 10;

    /**
     * Hollow monsters are ordinary vanilla mobs with their usual behaviour, tied to a lair: a zombie (60%) or a skeleton
     * at the hall's spawn point (the lairs of before, and {@code war.lairEnergy} false). As before, the monster is
     * recorded whatever {@code addFreshEntity} answers, so the lair with the energy rules off is exactly the old one.
     */
    public static Mob spawnLairMob(ServerLevel level, CampaignData data, BaseState lair) {
        EntityType<? extends Mob> type = level.random.nextFloat() < 0.6F ? EntityType.ZOMBIE : EntityType.SKELETON;
        return spawnLairMob(level, data, lair, type, lair.point(BaseState.SPAWN), false);
    }

    /**
     * A monster of {@code type} for the lair, standing at {@code at}: vanilla's own spawn ({@code finalizeSpawn(EVENT)}),
     * a leather helmet that never drops when it came with none (so it does not burn by day), persistent, the lair's mark
     * and its 10-block leash. It is the lair's only once it is in the level: a join that is refused (null) leaves the lair
     * as it was, though {@code FCEvents.onJoin} may have adopted it first (the energy rules pay only for a monster that
     * is there, lair_energy.md 3.1).
     */
    public static Mob spawnLairMob(ServerLevel level, CampaignData data, BaseState lair, EntityType<? extends Mob> type, BlockPos at) {
        return spawnLairMob(level, data, lair, type, at, true);
    }

    private static Mob spawnLairMob(ServerLevel level, CampaignData data, BaseState lair, EntityType<? extends Mob> type, BlockPos at,
                                    boolean onlyOnceIn) {
        Mob mob = type.create(level);
        if (mob == null) {
            return null;
        }
        mob.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, level.random.nextFloat() * 360F, 0F);
        DifficultyInstance diff = level.getCurrentDifficultyAt(at);
        mob.finalizeSpawn(level, diff, MobSpawnType.EVENT, null);
        if (mob.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
            mob.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET));
            mob.setDropChance(EquipmentSlot.HEAD, 0.0F);
        }
        mob.setPersistenceRequired();
        CompoundTag tag = mob.getPersistentData();
        tag.putInt(LAIR_TAG, lair.id);
        if (mob instanceof net.minecraft.world.entity.PathfinderMob pm) {
            pm.restrictTo(lair.center, LAIR_LEASH);
        }
        if (!level.addFreshEntity(mob) && onlyOnceIn) {
            if (lair.lairMobs.remove(mob.getUUID())) {
                data.setDirty();
            }
            return null;
        }
        lair.lairMobs.add(mob.getUUID());
        data.setDirty();
        return mob;
    }
}
