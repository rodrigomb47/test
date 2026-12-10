# Prints the shares of a settlement's walls box under yard circles and base discs, a lair's ground, the loaded
# edges and the body slack (parts A-F) for big_moves.md 2.1 and 2.2. Run: python3 -I overlap.py
import math

# overlap.py extended for the revision (answers 1-3; lead's L1, L4, L7). Part A is overlap.py unchanged and must
# print today's three lines. Parts B-E are new. Cells are block indices; a disc centred at (cx, cz) is centred on that
# block's centre, as in overlap.py. "centres": a cell counts when its centre is inside; "whole": all four corners.


H = 24
cells = [(x, z) for x in range(-H, H + 1) for z in range(-H, H + 1)]
def share(cx, cz, r):
    return sum(1 for x, z in cells if (x - cx) ** 2 + (z - cz) ** 2 <= r * r) / len(cells)
print("== A. overlap.py (must match big_moves.md 2.1)")
for r in (17, 20, 24):
    out = [f"r={r} plaza {share(0, 0, r):.0%}"]
    for label, f in (("along an axis", lambda d: (d, 0)), ("toward a corner", lambda d: (d, d))):
        d = 0
        while share(*f(d), r) > 0.25:
            d += 1
        out.append(f"{label}: <=25% from {d} out (Chebyshev {max(abs(v) for v in f(d))})")
    out.append(f"at the gate x=24: {share(24, 0, r):.0%}; 4 inside x=20: {share(20, 0, r):.0%}")
    print("; ".join(out))

def whole(cx, cz, r, pts):
    rr = r * r
    return sum(1 for x, z in pts if all((x + a - cx) ** 2 + (z + b - cz) ** 2 <= rr
                                        for a in (-.5, .5) for b in (-.5, .5))) / len(pts)
def cen(cx, cz, r, pts):
    return sum(1 for x, z in pts if (x - cx) ** 2 + (z - cz) ** 2 <= r * r) / len(pts)

print("\n== B. L1: share of the walls box (49 x 49 = 2401 cells) under a disc, by aim offset from the centre")
print("   (centres / whole cells; axis = offset along x, diag = offset at 45 degrees)")
for r in (28, 30, 35):
    row = []
    for d in (0, 5, 10, 15, 24, 25):
        a = (d, 0)
        g = (d / math.sqrt(2), d / math.sqrt(2))
        row.append(f"{d:>2}: axis {cen(*a, r, cells):.0%}/{whole(*a, r, cells):.0%} diag {cen(*g, r, cells):.0%}/{whole(*g, r, cells):.0%}")
    print(f"r={r}  " + " | ".join(row))
print(f"   disc of equal area to the box: r = sqrt(2401/pi) = {math.sqrt(2401 / math.pi):.2f}; corners at 24.5*sqrt2 ="
      f" {24.5 * math.sqrt(2):.2f} (whole cells), 24*sqrt2 = {24 * math.sqrt(2):.2f} (centres)")
for r in (28, 30):
    left = [c for c in cells if c[0] ** 2 + c[1] ** 2 > r * r]
    print(f"   r={r} at the centre leaves {len(left)} cells ({len(left) / len(cells):.1%}) out, all in the four corners;"
          f" the corner cell (24,24) is {math.hypot(24, 24) - r:.1f} past its edge")
# how far off the centre the aim may be before r=35 misses a cell
for mode, f in (("centres", cen), ("whole", whole)):
    for label, v in (("axis", (1, 0)), ("diag", (1 / math.sqrt(2), 1 / math.sqrt(2)))):
        d = 0.0
        while f(v[0] * (d + .05), v[1] * (d + .05), 35, cells) >= 1.0:
            d += .05
        print(f"   r=35 holds every cell ({mode}) while the aim is within {d:.2f} of the centre ({label})")

print("\n== C. A lair's ground (cells within 28 of the centre, LairRules.GROUND)")
lair = [(x, z) for x in range(-28, 29) for z in range(-28, 29) if x * x + z * z <= 28 * 28]
for r in (28, 30, 35):
    row = [f"{d:>2}: {cen(d, 0, r, lair):.0%}" for d in (0, 5, 7, 8, 10, 15)]
    print(f"r={r} ({len(lair)} cells) " + " | ".join(row))
print("   closed form: a disc of R holds a circle of 28 for any aim within R - 28 (7 for R = 35, 2 for R = 30)")

print("\n== D. How far the disc of 35 at the centre reaches past the walls, and what is loaded there")
disc = [(x, z) for x in range(-40, 41) for z in range(-40, 41) if x * x + z * z <= 35 * 35]
out = [c for c in disc if max(abs(c[0]), abs(c[1])) > 24]
belt = [c for c in out if abs(c[1]) <= 25 and -58 <= c[0] <= 78]
print(f"   disc cells {len(disc)}; outside the walls box {len(out)} ({len(out) / len(disc):.0%}); of those inside the"
      f" forced MIN/MAX box (x -58..78, z +-25) {len(belt)}, beyond it (|z| > 25) {len(out) - len(belt)}")
print(f"   along an axis it reaches block 35: 11 blocks past the wall line (x or z = 24); at 45 degrees 35 - 34.65 = 0.35")
landing = [(x, z) for x in range(26, 35) for z in range(-4, 5)]
pad = [(x, z) for x in range(-45, -25) for z in range(-7, 8)]
print(f"   east landing (x 26..34, z -4..4, BaseBuilder.java:56-57): {cen(0, 0, 35, landing):.0%} under the disc;"
      f" west grove pad (x -45..-26, z -7..7, :52-54): {cen(0, 0, 35, pad):.0%}")
# chunks: forced box [cx-58, cx+78] x [cz-25, cz+25] at level 31; FULL (isLoaded) to 2 chunks further (level 33)
def loaded_reach(off, lo, hi, margin):
    # off = centre mod 16; lo/hi = box offsets; returns blocks from the centre to the last loaded block each way
    c0, c1 = (off + lo) // 16, (off + hi) // 16
    return off - (c0 - margin) * 16, (c1 + margin + 1) * 16 - 1 - off
worst = {}
for m, name in ((0, "entity-ticking (forced)"), (2, "loaded (FULL)")):
    zlo = min(loaded_reach(o, -25, 25, m)[0] for o in range(16))
    zhi = min(loaded_reach(o, -25, 25, m)[1] for o in range(16))
    xlo = min(loaded_reach(o, -58, 78, m)[0] for o in range(16))
    xhi = min(loaded_reach(o, -58, 78, m)[1] for o in range(16))
    worst[m] = (zlo, zhi, xlo, xhi)
    print(f"   {name}: at least z -{zlo}..+{zhi}, x -{xlo}..+{xhi} from a settlement's centre, whatever its alignment")
# a traveller's 3x3 ticking area (radius 1), a hero in flight radius 2
for rad in (1, 2):
    tick = min(min(o + 16 * rad, 16 * (rad + 1) - 1 - o) for o in range(16))
    full = min(min(o + 16 * (rad + 2), 16 * (rad + 3) - 1 - o) for o in range(16))
    print(f"   a traveller ticket of radius {rad}: entity-ticking within {tick}, loaded within {full} (Chebyshev) of it")

print("\n== E. The quarter rule removed (L7): what a yard circle round its caster covers of the box, by where it stands")
spots = (("plaza (0,0)", 0, 0), ("mid-yard (12,0)", 12, 0), ("mid-yard (12,12)", 12, 12), ("gate post (22,0)", 22, 0),
         ("in the gate (24,0)", 24, 0), ("against the wall outside (25,0)", 25, 0), ("outside (26,0)", 26, 0),
         ("outside (28,0)", 28, 0), ("outside (34,0)", 34, 0))
for r in (17, 20, 24):
    print(f"   yard r={r}: " + "; ".join(f"{n} {cen(x, z, r, cells):.0%}" for n, x, z in spots))
print("   base r=35: aimed at the centre 100% from anywhere it sees the centre within the cast range;"
      f" aimed at the wall foot outside (25,0) {cen(25, 0, 35, cells):.0%}, (26,0) {cen(26, 0, 35, cells):.0%},"
      f" outside a corner (25,25) {cen(25, 25, 35, cells):.0%}")
# the smallest yard radius that still reaches half / three quarters of the box from the plaza
for target in (.25, .5, .75):
    r = 1
    while cen(0, 0, r, cells) < target:
        r += 1
    print(f"   a yard circle from the plaza first covers {target:.0%} at r={r}")

print("\n== F. Slack for bodies: the inside test takes any part of a body's box (8.4). A body in the yard's far corner"
      " cell stands with its centre at most at offset 23.2 (the wall at 23.5, half-width 0.3)")
for name, p in (("yard corner body", 22.9), ("a body on the wall top's corner", 23.5)):
    nearest = math.hypot(p, p)
    print(f"   {name}: its nearest point {nearest:.1f} from the centre: the disc of 35 still holds it with the aim"
          f" {35 - nearest:.1f} off toward the opposite corner; a disc of 28 misses it at the centre already"
          f" ({nearest - 28:.1f} short)" if nearest > 28 else "")
