# Prints what a hero sees over a starting settlement (a voxel model of BaseLayout): aims inside and outside the
# walls, heights to see over them, sky points and the standoff, for big_moves.md 2.2, B3, B6 and B9.
# Run: python3 -I sight.py
# Line of sight over a starting settlement (job 2, the lead's L2: the hero aims only at a block surface it sees).
# Voxel model of BaseLayout.java at 0.5-block vertical resolution: walls y0-4 (:59-67), crenels at y5 on even i
# (:68-73), the 2 x 2 gate openings at x = +-24, z -1..0 with doors (:74-91), the five roofed buildings (walls y0-3,
# roof y4, :280-291; doors :136, :157, :185, :308), the pen fences 1.5 high (:215-224). Ground: the top of y = -1.
# A ray is blocked by any solid sample (vanilla clip with ClipContext.Block.COLLIDER, LivingEntity.java:2969-2977:
# doors and panes count as solid cells here, a small over-estimate of what blocks). Eyes 1.62 (ModEntities.java:18).
import math
import os
import sys

# numbers.py beside this script would shadow the standard library's numbers module, which numpy imports
sys.path[:] = [p for p in sys.path if os.path.abspath(p or ".") != os.path.dirname(os.path.abspath(__file__))]

import numpy as np  # noqa: E402

X0, X1, Z0, Z1, Y0, Y1 = -110, 110, -110, 110, -2, 24     # model box (blocks); y in half blocks below
nx, nz, ny = X1 - X0 + 1, Z1 - Z0 + 1, (Y1 - Y0) * 2
G = np.zeros((nx, nz, ny), dtype=bool)
def fill(x1, z1, x2, z2, ylo, yhi):          # blocks x1..x2, z1..z2; solid for ylo <= y < yhi (blocks)
    G[x1 - X0:x2 - X0 + 1, z1 - Z0:z2 - Z0 + 1, int((ylo - Y0) * 2):int((yhi - Y0) * 2)] = True
def clear(x1, z1, x2, z2, ylo, yhi):
    G[x1 - X0:x2 - X0 + 1, z1 - Z0:z2 - Z0 + 1, int((ylo - Y0) * 2):int((yhi - Y0) * 2)] = False
fill(X0, Z0, X1, Z1, -2, 0)                  # flat ground, top at y = 0
HALF = 24
def build(gates_open):
    G[:, :, int((0 - Y0) * 2):] = False
    for i in range(-HALF, HALF + 1):
        for x, z in ((i, -HALF), (i, HALF), (-HALF, i), (HALF, i)):
            fill(x, z, x, z, 0, 5)
            if i % 2 == 0:
                fill(x, z, x, z, 5, 6)
    for s in (-1, 1):
        clear(s * HALF, -1, s * HALF, 0, 0, 2)
        if not gates_open:
            fill(s * HALF, -1, s * HALF, 0, 0, 2)     # closed doors (y 0-1)
    for x1, z1, x2, z2 in ((-6, -21, 6, -13), (-21, -21, -12, -13), (12, -21, 21, -13), (-21, 12, -13, 20), (13, 12, 21, 20)):
        fill(x1, z1, x2, z2, 0, 5)           # walls and roof: the inside does not matter for these sights
    for x in range(-20, -9):
        fill(x, 3, x, 3, 0, 1.5); fill(x, 9, x, 9, 0, 1.5)
    for z in range(3, 10):
        fill(-20, z, -20, z, 0, 1.5); fill(-10, z, -10, z, 0, 1.5)
    clear(-15, 3, -15, 3, 0, 1.5)            # the pen's gate, assumed open (a fence gate is solid when shut)

def visible(eye, pts, step=0.1):
    """eye: (3,), pts: (n,3) -> bool (n,): segment free of solid samples (the last 0.15 block before the point is
    not tested, so a point on a surface counts as seen when nothing else is in the way)."""
    eye = np.asarray(eye, float)
    d = pts - eye
    L = np.linalg.norm(d, axis=1)
    n = int(L.max() / step) + 2
    t = np.linspace(0, 1, n)[None, :]
    keep = (t * L[:, None]) <= (L[:, None] - 0.15)
    P = eye[None, None, :] + t[:, :, None] * d[:, None, :]
    ix = np.floor(P[..., 0]).astype(int) - X0
    iz = np.floor(P[..., 2]).astype(int) - Z0
    iy = np.floor((P[..., 1] - Y0) * 2).astype(int)
    ok = (ix >= 0) & (ix < nx) & (iz >= 0) & (iz < nz) & (iy >= 0) & (iy < ny)
    hit = np.zeros_like(ok)
    hit[ok] = G[ix[ok], iz[ok], iy[ok]]
    return ~(hit & keep).any(axis=1)

yard = np.array([(x, z) for x in range(-23, 24) for z in range(-23, 24)
                 if not G[x - X0, z - Z0, int((0 - Y0) * 2)]] if False else [], float)
def yard_cells():
    out = []
    for x in range(-23, 24):
        for z in range(-23, 24):
            if not G[x - X0, z - Z0, int((0 - Y0) * 2)]:
                out.append((x + .5, 0.0, z + .5))
    return np.array(out)

E = 1.62
for gates_open in (False, True):
    build(gates_open)
    Y = yard_cells()
    centre = np.array([[0.5, 0.0, 0.5]])
    print(f"== gates {'open' if gates_open else 'shut'}: {len(Y)} open yard ground cells")
    for label, (hx, hz) in (("east, on the road axis", (1, 0)), ("north, no gate", (0, -1)), ("north-east corner", (1, -1))):
        row = []
        for b in (2, 8, 16, 24, 40):
            if hz == 0:
                p = (HALF + b + .5, 0.5)
            elif hx == 0:
                p = (0.5, -HALF - b + .5)
            else:
                p = (HALF + b + .5, -HALF - b + .5)
            v = visible((p[0], E, p[1]), Y)
            c = visible((p[0], E, p[1]), centre)[0]
            row.append(f"{b:>2} out: {v.sum():>4} cells ({v.mean():.0%}), centre {'seen' if c else 'not seen'}")
        print(f"  hero {label}: " + "; ".join(row))
    for label, p in (("plaza (0,2)", (0.5, 2.5)), ("yard corner (-22,22)", (-21.5, 22.5)), ("gate post (22,0)", (22.5, 0.5))):
        v = visible((p[0], E, p[1]), Y)
        print(f"  hero inside at {label}: sees {v.mean():.0%} of the yard ground cells")

# what ground height outside lets a hero see the plaza centre over the wall (closed gates): eye at 1.62 + h
build(False)
print("== ground height a hero outside needs to see the centre's ground over a closed wall (model, north side)")
for b in (4, 8, 16, 24, 40, 56):
    h = 0.0
    while not visible((0.5, E + h, -HALF - b + .5), np.array([[0.5, 0.0, 0.5]]))[0] and h < 40:
        h += 0.25
    rule = 6 * (HALF + b) / HALF.__float__() - E      # crenel top 6 at the wall line, straight line to the centre
    print(f"  {b:>2} out ({HALF + b} from the centre): ground +{h:.2f} (straight-line rule over the crenels: {rule:.1f})")

# defenders who see a caster outside: eye to eye, within 16 (bow) / 20 (crossbow), NpcRangedAttackGoal.java:18-20
for gates_open in (False, True):
    build(gates_open)
    Y = yard_cells()
    eyes = Y + np.array([0, E, 0])
    print(f"== yard cells (eyes) that see a caster outside, gates {'open' if gates_open else 'shut'}")
    for b in (2, 8, 16, 24, 40):
        cast = (HALF + b + .5, E, 0.5)
        seen = np.array([visible(cast, e[None, :])[0] for e in eyes])
        dist = np.linalg.norm(eyes - np.array(cast), axis=1)
        print(f"  caster on the road axis {b:>2} out: seen from {seen.sum():>4} cells; within 16 and seen {(seen & (dist <= 16)).sum():>3};"
              f" within 20 and seen {(seen & (dist <= 20)).sum():>3}; within 24 and seen {(seen & (dist <= 24)).sum():>3}")
    cast = (0.5, E, -HALF - 8 + .5)
    seen = np.array([visible(cast, e[None, :])[0] for e in eyes])
    print(f"  caster 8 north of the north wall: seen from {seen.sum()} cells")

# a defending hero at its gate: what open ground outside it sees (gates open), within each cast range
build(True)
field = np.array([(x + .5, 0.0, z + .5) for x in range(25, 25 + 70) for z in range(-60, 61)])
for label, p in (("in the gateway (24,0)", (24.5, 0.5)), ("gate post (22,0)", (22.5, 0.5)), ("plaza (0,0)", (0.5, 0.5))):
    v = visible((p[0], E, p[1]), field)
    d = np.linalg.norm(field[:, [0, 2]] - np.array(p), axis=1)
    print(f"  defending hero {label}: field cells east of the wall seen within 24/32/48/64: "
          + ", ".join(f"{(v & (d <= R)).sum()}" for R in (24, 32, 48, 64))
          + f" of {', '.join(str((d <= R).sum()) for R in (24, 32, 48, 64))}")

# the same over the east wall (no building between it and the centre), and a sky aim point over the centre
build(False)
print("== ground height a hero outside needs to see the centre's ground over a closed wall (model, east side, z = 4)")
for b in (4, 8, 16, 24, 40):
    h = 0.0
    while not visible((HALF + b + .5, E + h, 4.5), np.array([[0.5, 0.0, 0.5]]))[0] and h < 40:
        h += 0.25
    print(f"  {b:>2} out ({HALF + b} from the centre): ground +{h:.2f}")
print("== a point in the air over the centre (a sky circle's centre at ground + H): seen from flat ground outside?")
for H in (10, 20, 30, 40):
    row = []
    for label, f in (("north", lambda b: (0.5, -HALF - b + .5)), ("east z=4", lambda b: (HALF + b + .5, 4.5)),
                     ("NE corner", lambda b: (HALF + b + .5, -HALF - b + .5))):
        first = next((b for b in range(1, 80) if visible((f(b)[0], E, f(b)[1]), np.array([[0.5, H, 0.5]]))[0]), None)
        row.append(f"{label}: from {first} out" if first else f"{label}: never")
    print(f"  H = {H}: " + "; ".join(row))

# where a caster inside the walls can stand to aim at the centre: yard cells within R (horizontal) whose eyes see the
# centre block's top (gates shut)
build(False)
Y = yard_cells()
eyes = Y + np.array([0, E, 0])
cen = np.array([[0.5, 0.0, 0.5]])
seen = np.array([visible(e, cen)[0] for e in eyes])
dist = np.linalg.norm(Y[:, [0, 2]] - np.array([0.5, 0.5]), axis=1)
print("== yard cells that can aim at the centre (see its top, within R)")
for R in (24, 32):
    print(f"  R {R}: {(seen & (dist <= R)).sum()} of {len(Y)} open yard cells ({(seen & (dist <= R)).mean():.0%});"
          f" within R but not seeing it {((~seen) & (dist <= R)).sum()}")

# the standoff (the critique): a caster out on the open east gate's road axis, cast range 24 measured flat from its
# feet to the aim column; its best seen aim by the share of the walls box's 2401 cell centres within 35 of the aim
build(True)
box = np.array([(x + .5, z + .5) for x in range(-HALF, HALF + 1) for z in range(-HALF, HALF + 1)])
print("== a caster on the open east gate's road axis, range 24: the best aim it sees (share of the walls box)")
for out in (0, 4, 8, 12, 16, 24):
    cx = HALF + out
    cands = [(x, z) for x in range(cx - 24, cx + 1) for z in range(-24, 25) if math.hypot(x - cx, z) <= 24
             and not G[x - X0, z - Z0, int((0 - Y0) * 2)]]
    vis = visible((cx + .5, E, 0.5), np.array([(x + .5, 0.0, z + .5) for x, z in cands]))
    best = max(((float(np.mean(np.hypot(box[:, 0] - x - .5, box[:, 1] - z - .5) <= 35)), (x, z))
                for (x, z), v in zip(cands, vis) if v), default=(0.0, None))
    print(f"  {out:>2} out, at ({cx},0): best seen aim {best[1]}: {best[0]:.1%} of the walls box")
