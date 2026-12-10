# Revision numbers for big_moves.md: caster health by level, channel break times, damage by level.
# Health = (base + (L-1) x growth) x scale/100 x role factor (HeroCatalogue.java:714-741, :1095-1105; H2 6.2 :934-936)
def hp(base, g, scale, f, L): return (base + (L - 1) * g) * scale / 100 * f
E1 = (26, 0.4, 400, 1.25)   # legendary controller (MYSTIC: health +0.4, ability power +2% a level)
E2 = (34, 0.8, 350, 1.0)    # epic vanguard (TOUGH: health +0.8, ability power +0.5% a level)
ARROW = 8.5 * 0.75 * 0.8 / 2   # B6's study rates: 2.55 a second an archer
SWORD = 3.7
def dmg(t, a, s, react=1.0, walk=2.0):
    # archers hit from react, swords from react + walk
    return a * ARROW * max(0, t - react) + s * SWORD * max(0, t - react - walk)
def brk(H, share, a, s):
    t = 0.0
    while dmg(t, a, s) < H * share and t < 60: t += 0.05
    return t
for name, c, first in (("E1", E1, 7.0), ("E2", E2, 6.5)):
    for L in (1, 10, 30):
        H = hp(*c, L)
        row = [f"{name} L{L} H={H:.0f} first call {first}"]
        for share in (0.5, 0.65):
            cells = []
            for a, s in ((4, 0), (6, 0), (2, 2), (2, 3), (4, 5)):
                cells.append(f"{a}A{s}S {brk(H, share, a, s):.1f}")
            row.append(f"{int(share*100)}%: " + ", ".join(cells))
        print(" | ".join(row))
def absorb(d, armor, tough):
    f = 2.0 + tough / 4.0
    a = min(max(armor - d / f, armor * 0.2), 20.0)
    return d * (1.0 - a / 25.0)
sets = {"none": (0, 0), "leather": (7, 0), "iron": (15, 0), "diamond": (20, 8), "netherite": (20, 12)}
for L in (1, 10, 30):
    p1 = 1 + 0.02 * (L - 1); p2 = 1 + 0.005 * (L - 1)
    for n, (a, t) in sets.items():
        b = absorb(12 * p1, a, t); e2 = absorb(20 * p2, a, t)
        k = next((k for k in range(1, 5) if b * k >= 20), None)
        print(f"L{L} {n:9s} E1 bolt {b:5.1f} four {4*b:5.1f} dead at {k}; E2 x{p2:.3f} {e2:5.1f} {'dead' if e2 >= 20 else ''}")
