# Prints the walks to cover and out of the gates, the defenders' walks to a caster outside, the pillar times and the
# walk out of the disc (parts A-D) for big_moves.md 2.4, B5, B6 and 5.4. Run: python3 -I leave.py OUT_DIR (walks.json)
# leave.py extended for the revision. Part A is leave.py unchanged (must print today's two lines). Part B walks the
# defenders out of the gates to a caster outside the walls (L2, B6 redone); Part C is the ground-origin climb (L3);
# Part D (the critique) walks every open yard cell out of the disc of 35, through the gates.
# Writes walks.json (Part B's distances) for numbers.py.
import heapq
import json
import math
import sys

OUT = sys.argv[1] if len(sys.argv) > 1 else "."
# ---------------------------------------------------------------- A. leave.py, unchanged
H = 23
blocked = set()
def rect(x1, z1, x2, z2):
    for x in range(x1, x2 + 1):
        for z in range(z1, z2 + 1):
            blocked.add((x, z))
for b in [(-6, -21, 6, -13), (-21, -21, -12, -13), (12, -21, 21, -13), (-21, 12, -13, 20), (13, 12, 21, 20)]:
    rect(*b)
for x in range(-20, -9):
    blocked.add((x, 3)); blocked.add((x, 9))
for z in range(3, 10):
    blocked.add((-20, z)); blocked.add((-10, z))
blocked.discard((-15, 3))
def bfs(starts):
    dist = {s: 0.0 for s in starts}
    pq = [(0.0, s) for s in starts]
    while pq:
        c, (x, z) = heapq.heappop(pq)
        if c > dist.get((x, z), 1e9):
            continue
        for dx in (-1, 0, 1):
            for dz in (-1, 0, 1):
                if dx == dz == 0:
                    continue
                n = (x + dx, z + dz)
                if abs(n[0]) > H or abs(n[1]) > H or n in blocked:
                    continue
                if dx and dz and ((x + dx, z) in blocked or (x, z + dz) in blocked):
                    continue
                nc = c + (1.4142 if dx and dz else 1.0)
                if nc < dist.get(n, 1e9):
                    dist[n] = nc
                    heapq.heappush(pq, (nc, n))
    return dist
open_cells = [(x, z) for x in range(-H, H + 1) for z in range(-H, H + 1) if (x, z) not in blocked]
gates = [(23, -1), (23, 0), (-23, -1), (-23, 0)]     # the yard cell just inside each gate door
doors = [(0, -12), (-16, -12), (16, -12), (-17, 11), (17, 11)]
print("== A. leave.py (must match big_moves.md 2.4, B5)")
for name, starts, extra in (("leave by a gate", gates, 1.0), ("nearest cover (doors or gate cells)", doors + gates, 0.0)):
    d = bfs(starts)
    ds = sorted(d[c] + extra for c in open_cells)
    n = len(ds)
    worst = max(open_cells, key=lambda c: d[c])
    print(f"{name}: median {ds[n//2]:.1f}, q90 {ds[int(.9*n)]:.1f}, worst {d[worst]+extra:.1f} at {worst};"
          f" walk 4.3 b/s worst {(d[worst]+extra)/4.3:.1f} s")

# ---------------------------------------------------------------- B. out of the gates (B6 redone for L2)
W = 100                                              # the field round the walls, flat and open (the levelled pads,
wall = {(x, z) for x in range(-24, 25) for z in range(-24, 25) if max(abs(x), abs(z)) == 24}   # then natural ground)
wall -= {(24, -1), (24, 0), (-24, -1), (-24, 0)}     # the gate doors (BaseLayout.java:74-91): z -1..0, 2 wide
big_blocked = blocked | wall
def dijkstra(starts):
    dist = {s: 0.0 for s in starts}
    pq = [(0.0, s) for s in starts]
    while pq:
        c, (x, z) = heapq.heappop(pq)
        if c > dist.get((x, z), 1e9):
            continue
        for dx in (-1, 0, 1):
            for dz in (-1, 0, 1):
                if dx == dz == 0:
                    continue
                n = (x + dx, z + dz)
                if abs(n[0]) > W or abs(n[1]) > W or n in big_blocked:
                    continue
                if dx and dz and ((x + dx, z) in big_blocked or (x, z + dz) in big_blocked):
                    continue
                nc = c + (1.4142 if dx and dz else 1.0)
                if nc < dist.get(n, 1e9):
                    dist[n] = nc
                    heapq.heappush(pq, (nc, n))
    return dist
def near(c, r, outside_only=False):
    k = int(r) + 2
    return [(x, z) for x in range(c[0] - k, c[0] + k + 1) for z in range(c[1] - k, c[1] + k + 1)
            if (x - c[0]) ** 2 + (z - c[1]) ** 2 <= r * r and (x, z) not in big_blocked
            and abs(x) <= W and abs(z) <= W and (not outside_only or max(abs(x), abs(z)) >= 25)]
posts = {"east gate post (22,0)": (22, 0), "west gate post (-22,0)": (-22, 0), "plaza (0,2)": (0, 2),
         "staging (7,-5)": (7, -5)}             # GuardJob.choosePost, GuardJob.java:722-733 (the station stand is indoors)
# caster spots: S2 through an open east gate on the road axis (aims at the centre); S3 the north wall foot aim (0,-25)
# with the caster R farther north (the farthest walk from both gates); S5 a sky point over the centre, the caster R north
spots = {"S1 inside, plaza": (0, 0)}   # the doc's B6 case: a caster inside the walls
for R in (24, 32, 48, 64):
    spots[f"S2 gate axis R{R}"] = (max(24, R), 0)
    spots[f"S3 wall foot R{R}"] = (0, -25 - R)
    if R > 24:
        spots[f"S5 sky point R{R}"] = (0, -R)
print("\n== B. walks (blocks) from the defenders to a caster: melee = to within 2.5 of it; archer = to an outside cell"
      " within 16 of it (shut gates: nobody inside sees a caster outside, sight.py)")
res = {}
for name, c in spots.items():
    melee = dijkstra(near(c, 2.5)) if c not in big_blocked else {}
    arch = dijkstra(near(c, 16, outside_only=max(abs(c[0]), abs(c[1])) >= 25))
    yard_m = sorted(melee[q] for q in open_cells)
    yard_a = sorted(arch[q] for q in open_cells)
    n = len(yard_m)
    row = {"melee_median": yard_m[n // 2], "melee_q10": yard_m[n // 10], "melee_q90": yard_m[int(.9 * n)],
           "arch_median": yard_a[n // 2], "arch_q10": yard_a[n // 10], "arch_q90": yard_a[int(.9 * n)]}
    for p, q in posts.items():
        row["melee " + p] = melee[q]
        row["arch " + p] = arch[q]
    res[name] = row
    print(f"  {name:<22} caster {str(c):<10} melee: median {row['melee_median']:5.1f} (q10 {row['melee_q10']:5.1f}, q90"
          f" {row['melee_q90']:5.1f}), east post {row['melee east gate post (22,0)']:5.1f}; archer: median"
          f" {row['arch_median']:5.1f} (q10 {row['arch_q10']:5.1f}), east post {row['arch east gate post (22,0)']:5.1f}")
# the leash: a soldier chases within 56 of its base centre (FactionNpc.java:315-317, NpcMeleeAttackGoal.java:57-71)
print("  leash 56 from the centre: " + "; ".join(f"{k} caster at {math.hypot(*c):.0f}" for k, c in spots.items()
                                                  if math.hypot(*c) > 56) + " (beyond the leash)")
json.dump(res, open(f"{OUT}/walks.json", "w"), indent=1)

# ---------------------------------------------------------------- C. the ground-origin climb (L3)
# vanilla jump: v = 0.42, then each tick y += v, v = (v - 0.08) * 0.98 (LivingEntity.jumpFromGround / travel)
y, v, t, up = 0.0, 0.42, 0, None
apex = 0.0
while True:
    t += 1
    y += v
    v = (v - 0.08) * 0.98
    apex = max(apex, y)
    if up is None and y >= 1.0:
        up = t
    if y < 1.0 and up is not None and t > up:
        land = t
        break
print(f"\n== C. ground origin. A jump: feet pass +1.0 at tick {up}, apex +{apex:.4f}, back on a block placed under it"
      f" at tick {land}: a pillar block every {land} to {land + 1} ticks ({land / 20:.2f}-{(land + 1) / 20:.2f} s)")
air = [i for i in range(1, land + 1)]
ys, yy, vv = [], 0.0, 0.42
for i in range(1, 12):
    yy += vv; vv = (vv - 0.08) * 0.98; ys.append(round(yy, 3))
print(f"   feet heights tick 1-11: {ys}; feet at or above +1.0 for {sum(1 for q in ys if q >= 1.0)} ticks of a hop")
# today's standing tops in a starting settlement (BaseLayout.java): which a body reaches by walking and jumping
# (a step of at most 1.125, WalkNodeEvaluator.java:33, :230, :266-267; a player's jump apex 1.25)
print("   standing tops in a starting settlement, feet height: beds 0.5625 (:310), chests 0.875 (:158-165, :208, :313),"
      " crafting table, furnaces, smoker, anvil 1.0 (:186-190), enchanting table 0.75 (:196), bookshelves 2.0 in a"
      " 2-high row with nothing at 0.875-1.0 beside it (:198-201: unreachable), staging frame column 2.0 beside the"
      " staging chest 0.875 (:208-210: reachable, one body), fences 1.5 (not stood on), roofs 5.0 (:290), wall top 5.0"
      " and crenels 6.0 (:59-73): no stairs, ladders or wall walk anywhere (ProjectLayouts.java:19-24: a watchtower is"
      " built as a house)")
SPRINT, REACT = 5.6, 1.0
stage = bfs([(7, -5)])
ds = sorted(stage[c] for c in open_cells)
worst = max(open_cells, key=lambda c: stage[c])
print(f"   rise 2, today: the staging column only: walk median {ds[len(ds)//2]:.1f}, worst {stage[worst]:.1f} at {worst};"
      f" worst time {REACT + stage[worst] / SPRINT + 2 * land / 20:.1f} s (react + sprint + two jumps), room for 1 body")
print("   rise 3 and 4, today: nothing a body reaches without placing blocks")
for r in (2, 3, 4):
    t_out = REACT + r * (land + 1) / 20
    # indoors (ceiling at y4: a pillar inside reaches feet 2 at most) it walks out of its door first: the farthest
    # inside cell is the station's (5,-20), 5 across and 7 along from its door (0,-13): octile 5 x 1.414 + 2 = 9.1
    print(f"   rise {r}, pillar where it stands (needs {r} blocks and leave to place them): {t_out:.1f} s in the yard;"
          f" from the farthest indoor cell (9.1 to its door) {t_out + 9.1 / SPRINT:.1f} s")
for r, h in ((2, 5),):
    dd = bfs(doors)
    w = max(dd[c] for c in open_cells)
    print(f"   any rise up to 5, a ladder at each of the five doors up to its roof (feet 5): worst {REACT + w / SPRINT + h / 2.35:.1f} s"
          f" (walk {w:.1f} at {SPRINT}, climb {h} at 2.35 a second, MobilityRules.java:97-98); roofs hold 459 cells")

# ---------------------------------------------------------------- D. out of the disc of 35 (the critique)
# A body is out of the disc when no part of its box is in it: its centre more than 35 + 0.3 from the aim column's
# centre (0.5; half-width 0.3). Same grid, buildings, pen, walls and gates as part B, out to 60 from the centre.
print("\n== D. out of the disc of 35 from every open yard cell, through the gates (sprint 5.6, reaction 1.0)")
for label, aim in (("aimed at the centre (0,0)", (0, 0)), ("aimed at the north wall's foot (0,-25)", (0, -25)),
                   ("aimed at the east wall's foot (25,0)", (25, 0))):
    outside = [(x, z) for x in range(-60, 61) for z in range(-60, 61)
               if math.hypot(x - aim[0], z - aim[1]) > 35.3 and (x, z) not in big_blocked]
    d = dijkstra(outside)
    ds = sorted(d[c] for c in open_cells)
    n = len(ds)
    worst = max(open_cells, key=lambda c: d[c])
    late = sum(1 for q in ds if REACT + q / SPRINT > 8.0)
    print(f"   {label}: median {ds[n // 2]:.1f}, q90 {ds[int(.9 * n)]:.1f}, worst {d[worst]:.1f} at {worst};"
          f" at a sprint with the reaction median {REACT + ds[n // 2] / SPRINT:.1f} s, worst"
          f" {REACT + d[worst] / SPRINT:.1f} s; not out by 8.0 s: {late} of {n} cells ({late / n:.0%})")
