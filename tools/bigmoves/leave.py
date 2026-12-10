# Walking distance from every open yard cell to (a) the nearest gate door (leaving the walls box) and
# (b) the nearest covered cell (a building door step or a gate door cell). The yard model of big_moves.md 2.4.
import heapq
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
for name, starts, extra in (("leave by a gate", gates, 1.0), ("nearest cover (doors or gate cells)", doors + gates, 0.0)):
    d = bfs(starts)
    ds = sorted(d[c] + extra for c in open_cells)
    n = len(ds)
    worst = max(open_cells, key=lambda c: d[c])
    print(f"{name}: median {ds[n//2]:.1f}, q90 {ds[int(.9*n)]:.1f}, worst {d[worst]+extra:.1f} at {worst};"
          f" walk 4.3 b/s worst {(d[worst]+extra)/4.3:.1f} s")
