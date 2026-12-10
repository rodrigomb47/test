# Share of a settlement's walls box (Chebyshev <= 24, 49 x 49 cells) covered by a yard circle of radius r centred at
# (x, z) from the base centre; finds how far out a yard caster must stand for the share to be at most a quarter.
H = 24
cells = [(x, z) for x in range(-H, H + 1) for z in range(-H, H + 1)]
def share(cx, cz, r):
    return sum(1 for x, z in cells if (x - cx) ** 2 + (z - cz) ** 2 <= r * r) / len(cells)
for r in (17, 20, 24):
    out = [f"r={r} plaza {share(0, 0, r):.0%}"]
    for label, f in (("along an axis", lambda d: (d, 0)), ("toward a corner", lambda d: (d, d))):
        d = 0
        while share(*f(d), r) > 0.25:
            d += 1
        out.append(f"{label}: <=25% from {d} out (Chebyshev {max(abs(v) for v in f(d))})")
    out.append(f"at the gate x=24: {share(24, 0, r):.0%}; 4 inside x=20: {share(20, 0, r):.0%}")
    print("; ".join(out))
