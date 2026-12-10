# Prints the client cost of one magic circle (quads, vertices and overdraw a pass) for big_moves.md 7.7.
# Run: python3 -I cost.py (it imports magic_circle.py beside it for the layout)
# Client cost of one magic circle as the build would draw it (PROPOSED estimate; BM5's effect line measures it).
#
# Counts quads per pass from the layout magic_circle.py uses (8 glyph bands, rim, star layer, orbit, seal), with ring
# lines cut into segments short enough that a chord never strays more than 0.02 blocks from the true circle, and the
# share of the disc each pass covers (the overdraw when a player inside looks straight up and the disc fills the view).
import math
import os
import sys

# numbers.py beside this script would shadow the standard library's numbers module, which numpy imports
sys.path[:] = [p for p in sys.path if os.path.abspath(p or ".") != os.path.dirname(os.path.abspath(__file__))]
import importlib.util  # noqa: E402

_spec = importlib.util.spec_from_file_location("magic_circle", os.path.join(os.path.dirname(os.path.abspath(__file__)),
                                                                         "magic_circle.py"))
mc = importlib.util.module_from_spec(_spec)
_spec.loader.exec_module(mc)

R = mc.R_BLOCKS


def segs(r_units, tol=0.02):
    r = r_units * R
    return max(12, math.ceil(math.pi / math.acos(1 - tol / r)))


def main():
    n_out = 4
    outer = [0.93 - i * (0.93 - 0.735) / 3 for i in range(4)]
    inner = [0.31 - i * (0.31 - 0.13) / 3 for i in range(4)]
    cells = [max(8, int(round(2 * math.pi * rm / 0.05))) for rm in outer] + \
            [max(8, int(round(2 * math.pi * rm / 0.04))) for rm in inner]
    star_n, seal_n = 9, 11
    parts = {
        "glyph cells (8 bands, borders baked in)": sum(cells),
        "rim (144 tick cells)": 144,
        "star lines + inner polygon": 2 * star_n,
        "star rings (0.69, 0.676, 0.345)": segs(0.69) + segs(0.676) + segs(0.345),
        "star nodes (ring + dot each)": 2 * star_n,
        "orbit (36 dots + ring)": 36 + segs(0.52),
        "seal (11 lines, 2 rings, dot)": seal_n + segs(0.095) + segs(0.083) + 1,
        "caster's small circle (2 rings, 8 cells)": 2 * segs(1.6 / R) + 8,
        "thread (camera-facing ribbon)": 24,
    }
    line_quads = sum(parts.values())
    sky_extra = {"ground rim (edge)": segs(1.0), "dark disc fill": 1}
    ground_extra = {"safe-height ring": segs(1.0), "rising threads": 48}
    area = (sum(2 * math.pi * rm * 0.05 for rm in outer) + sum(2 * math.pi * rm * 0.04 for rm in inner)
            + 2 * math.pi * 0.98 * 0.045 + 3 * 2 * math.pi * 0.6 * 0.012 + 2 * star_n * 1.2 * 0.014) / math.pi
    print("quads per pass:")
    for k, v in parts.items():
        print(f"  {k:44s} {v:5d}")
    print(f"  {'total line quads':44s} {line_quads:5d}")
    for name, extra in (("sky", sky_extra), ("ground", ground_extra)):
        q = 3 * (line_quads + sum(v for k, v in extra.items() if k != "dark disc fill")) + extra.get("dark disc fill", 0)
        print(f"{name} origin: 3 passes (underlay, core, glow) -> {q} quads, {4 * q} vertices a frame; "
              f"extras {extra}")
    print(f"share of the disc covered by one pass's quads: {area:.0%}; looking straight up from inside, about "
          f"{3 * area + 1:.1f} layers of blended pixels over the disc (3 passes + the fill), against "
          f"{3 * 12 + 1} if each of the 12 layers were a full-disc quad")
    print(f"glyph texels: a 64 px cell on a {0.05 * R:.2f}-block band = {64 / (0.05 * R):.0f} texels a block; at 1080p "
          f"and 70 degrees a block is {1080 / (2 * math.tan(math.radians(35))):.0f}/d pixels, so one texel a pixel at "
          f"d = {1080 / (2 * math.tan(math.radians(35))) / (64 / (0.05 * R)):.0f} blocks (mipmaps beyond)")


if __name__ == "__main__":
    main()
