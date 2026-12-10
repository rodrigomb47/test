# Prints caster health, channel break times inside and outside the walls, damage, stacking, yard against base and the
# gate-post share (parts A-F) for big_moves.md B6, 2.1, 5.5 and 10.1. Run: python3 -I numbers.py WALKS_JSON
# numbers.py extended for the revision. Part A is numbers.py unchanged (must print today's lines). Part B redoes B6's
# table for a caster outside the walls (L2) with the walks of leave.py; Part C a raiding party struck from a gate;
# Part D the day cooldown without the per-base lock (L4): odds, stacking, strikes a day; Part E yard against base (L7);
# Part F (the critique): a gateway caster when only some guards stand at that gate's post (GuardJob's five posts).
import json
import math
import sys

# ---------------------------------------------------------------- A. numbers.py, unchanged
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
print("== A. numbers.py (must match big_moves.md B6 and 10.1)")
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

# ---------------------------------------------------------------- B. B6 for a caster outside the walls
W = json.load(open(sys.argv[1] if len(sys.argv) > 1 else "walks.json"))
V, GATE, REACT = 5.6, 0.5, 1.0      # the doc's sprint; PROPOSED 0.5 s to open and pass a gate door; the reaction
def brk2(H, share, a, s, ta, ts):
    t = 0.0
    while a * ARROW * max(0, t - ta) + s * SWORD * max(0, t - ts) < H * share and t < 60:
        t += 0.05
    return t
def verdict(name, t):
    if name == "E1":
        called = sum(1 for c in (7.0, 8.0, 9.0, 10.0) if c <= t + 1e-9)
        return "stopped" if called == 0 else f"{called} volley{'s' if called > 1 else ''}"
    return "stopped" if t < 6.5 else "lands"
print("\n== B. B6 redone: 65% channel; every defender starts at the median yard cell (and, in brackets, at the east gate"
      " post); archers fire from react + walk to an outside cell within 16 + the gate; swords from react + walk to"
      f" melee + the gate; {V} a second (the doc's sprint; the attack goal's own 1.2 x 4.317 = 5.18 is 8% slower)")
cols = ((4, 0), (6, 0), (2, 2), (2, 3), (4, 5))
print("   scenario, caster level | " + " | ".join(f"{a}A+{s}S" for a, s in cols))
for key, w in W.items():
    gate = 0.0 if key.startswith("S2 gate axis R24") or key.startswith("S1") else GATE
    for name, c in (("E1", E1), ("E2", E2)):
        for L in ((1, 10, 30) if key.startswith("S1") else (1, 30)):
            H = hp(*c, L)
            cells = []
            for a, s in cols:
                ta = REACT + gate + w["arch_median"] / V
                ts = REACT + gate + w["melee_median"] / V
                t = brk2(H, 0.65, a, s, ta, ts)
                tb = brk2(H, 0.65, a, s, REACT + gate + w["arch east gate post (22,0)"] / V,
                          REACT + gate + w["melee east gate post (22,0)"] / V)
                cells.append(f"{t:4.1f} {verdict(name, t)} [{tb:4.1f} {verdict(name, tb)}]")
            print(f"   {key:<20} {name} L{L:<2} | " + " | ".join(cells))
w = W["S1 inside, plaza"]
ta, ts = REACT + w["arch_median"] / V, REACT + w["melee_median"] / V
half = []
for name, c in (("E1", E1), ("E2", E2)):
    for a, s in ((4, 0), (2, 3)):
        t = brk2(hp(*c, 1), 0.5, a, s, ta, ts)
        half.append(f"{name} {a}A+{s}S {t:.1f} {verdict(name, t)}")
print("   S1 at a 50% channel, level 1: " + ", ".join(half))
V2 = 1.2 * 4.317                     # NpcMeleeAttackGoal.SPEED 1.2 (NpcMeleeAttackGoal.java:32) x a walk of 4.317
for key in ("S1 inside, plaza", "S2 gate axis R24"):
    w = W[key]
    out = []
    for name, c in (("E1", E1), ("E2", E2)):
        for a, s in ((6, 0), (4, 5)):
            t = brk2(hp(*c, 1), 0.65, a, s, REACT + w["arch_median"] / V2, REACT + w["melee_median"] / V2)
            out.append(f"{name} {a}A+{s}S {t:.1f} {verdict(name, t)}")
    print(f"   at the attack goal's {V2:.2f} a second, {key}, level 1, from the median cell: " + ", ".join(out))
# the most a garrison of nine (4A+5S) has dealt by the first call, as a share of the caster's health, per scenario
print("   share of E2's health (L1, 119) a 4A+5S garrison from the median cell has dealt by 6.5 s"
      " (and of the 65% channel):")
for key, w in W.items():
    gate = 0.0 if key.startswith("S2 gate axis R24") or key.startswith("S1") else GATE
    ta = REACT + gate + w["arch_median"] / V
    ts = REACT + gate + w["melee_median"] / V
    d = 4 * ARROW * max(0, 6.5 - ta) + 5 * SWORD * max(0, 6.5 - ts)
    print(f"     {key:<20} archers fire from {ta:4.1f} s, swords strike from {ts:4.1f} s: {d / hp(*E2, 1):.0%}"
          f" ({d / hp(*E2, 1) / 0.65:.0%} of the channel)")

# ---------------------------------------------------------------- C. a raiding party struck by a defending hero
print("\n== C. a raiding party in the open, the defending hero at its gate aiming R away (the party round the aim point);"
      " raiders go at the hero: archers to within 16, swords to melee (2.5); 40% archers (rangedShare 0.4)")
for R in (24, 32, 48, 64):
    out = []
    for n, (a, s) in ((3, (1, 2)), (5, (2, 3)), (8, (3, 5))):
        ta = REACT + max(0.0, R - 16) / V
        ts = REACT + max(0.0, R - 2.5) / V
        cells = []
        for name, c in (("E1", E1), ("E2", E2)):
            t = brk2(hp(*c, 1), 0.65, a, s, ta, ts)
            cells.append(f"{name} {t:4.1f} {verdict(name, t)}")
        out.append(f"party {n} ({a}A+{s}S): " + ", ".join(cells))
    print(f"   R{R}: " + "; ".join(out))
print(f"   leaving the disc of 35 from its centre at a sprint: {REACT + 35 / V:.1f} s (react + 35 / {V}); from half-way"
      f" {REACT + 17.5 / V:.1f} s; E2's first damage at 8.0 s, E1's at 8.0 s")

# ---------------------------------------------------------------- D. the day cooldown without the per-base lock
def comb(n, k): return math.comb(n, k)
N, K, n = 200, 16, 6      # 200 heroes; at most 2 base heroes a batch of 24 x 8 batches; heroes.maxPerFaction 6
P = [comb(K, k) * comb(N - K, n - k) / comb(N, n) for k in range(n + 1)]
print(f"\n== D. a faction of {n} heroes dealt at random from {N} with {K} base heroes (hypergeometric):"
      f" P(0) {P[0]:.3f}, P(1) {P[1]:.3f}, P(2+) {1 - P[0] - P[1]:.3f}; mean {n * K / N:.2f}")
four = 1 - (1 - (1 - P[0] - P[1])) ** 4
print(f"   among four human factions: P(at least one has 2+) {four:.3f}; base heroes in play on average {4 * n * K / N:.2f}")
print("   E1 then E2 on one body that stays in the open through both (level 1, before poise; a player has 20 health):")
for nm, (a, t) in sets.items():
    b = absorb(12, a, t); e2 = absorb(20, a, t)
    print(f"     {nm:9s} E1 four bolts {4 * b:5.1f} + E2 {e2:5.1f} = {4 * b + e2:5.1f} {'dead' if 4 * b + e2 >= 20 else 'alive'}"
          f" (each alone: {'dead' if 4 * b >= 20 else 'alive'} / {'dead' if e2 >= 20 else 'alive'})")
# strikes a base can meet in a day: each hostile base hero at most once a day; a faction raids at most every 36000
# ticks (FCConfig.java:198-199), so at most 24000/36000 of a raid a day from each of three enemies
for hostile in (1, 2, 3, 6):
    print(f"   {hostile} hostile base heroes that all reach one base each day: lock {min(1, hostile)}, no lock {hostile}"
          f" strikes a day; on raids only (one raid a faction per 1.5 days, all its base heroes along): no lock"
          f" {hostile * 24000 / 36000:.2f} a day on average")

# ---------------------------------------------------------------- E. yard against base, the quarter rule removed
print("\n== E. per receiver per use (level 1, 2.5): yard skill 24, yard ultimate 45, base 60; one hit at most 40")
for name, cap, every in (("yard skill", 24, 30), ("yard ultimate", 45, 45), ("base", 60, 24000 / 20)):
    print(f"   {name:<13} cap {cap:>2}; at most one use every {every:>6.0f} s; uses in one 120 s fight: "
          f"{max(1, int(120 // every)) if every <= 120 else '1 (then a day)'}")
print("   per receiver over one 120 s fight (cap x uses, the caps' upper bound; E3 as written: 3 x 7 = 21 a use,"
      " cooldown 45 s, so 3 uses):")
for name, per, uses in (("yard skill at the 30 s floor", 24, 4), ("E3 Winnowing Hail", 21, 3),
                        ("yard ultimate (energy allowing)", 45, 2), ("base move", 60, 1)):
    print(f"     {name:<32} {per} x {uses} = {per * uses}")
print("   channel: base required 30-80% (65); yard optional 5-30%, and a yard skill's wind-up ends at a knock-back"
      " over 0.5 unless super_armor (big_moves.md 2.4, B3, B6)")

# ---------------------------------------------------------------- F. the gate-post share (the critique)
# GuardJob.choosePost picks one of five posts at random (west gate, east gate, spawn, station stand, staging;
# GuardJob.java:722-733) and picks again after 160 + rand(200) ticks there (:552-560), so about a fifth of a garrison
# stands at any one gate. Model (PROPOSED, the critique's): ka archers and ks swords at the east post, the rest from
# the median yard cell; each guard at that post with odds 1/5, independently (walking between posts ignored).
print("\n== F. a caster on the open east gate's road axis when only some guards stand at that gate's post (B6)")
def p_at(n, k): return math.comb(n, k) * 0.2 ** k * 0.8 ** (n - k)
for key in ("S2 gate axis R24", "S2 gate axis R32"):
    w = W[key]
    gate = 0.0 if key.endswith("R24") else GATE
    tam, tsm = REACT + gate + w["arch_median"] / V, REACT + gate + w["melee_median"] / V
    tap, tsp = REACT + gate + w["arch east gate post (22,0)"] / V, REACT + gate + w["melee east gate post (22,0)"] / V
    for A, S in ((4, 5), (6, 0), (2, 3)):
        for name, c in (("E1", E1), ("E2", E2)):
            for L in (1, 30):
                H = hp(*c, L)
                stops = []
                for ka in range(A + 1):
                    for ks in range(S + 1):
                        t = 0.0
                        while (ka * ARROW * max(0, t - tap) + ks * SWORD * max(0, t - tsp)
                               + (A - ka) * ARROW * max(0, t - tam) + (S - ks) * SWORD * max(0, t - tsm)) < 0.65 * H \
                                and t < 60:
                            t += 0.05
                        if verdict(name, t) == "stopped":
                            stops.append((ka, ks))
                least = min(stops, key=lambda q: (q[0] + q[1], q[1])) if stops else None
                odds = sum(p_at(A, ka) * p_at(S, ks) for ka in range(A + 1) for ks in range(S + 1) if (ka, ks) in stops)
                print(f"   {key:<17} {A}A+{S}S {name} L{L:<2}: "
                      + (f"stopped with as few as {least[0]}A+{least[1]}S at the post; odds the post holds a stopping"
                         f" share {odds:.2f}" if stops else "no share at the post stops it"))
