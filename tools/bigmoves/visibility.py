# Prints how a sky circle of radius 35 reads at each height (elevations, rim in view) for big_moves.md 7.3: the
# circle hangs 24 over the plane. Run: python3 -I visibility.py
# How a sky circle of radius R reads at height H: elevation angles and how much is in view.
#
# Sketch study for the magic circle (big_moves.md L5). A viewer's eye is 1.62 above the ground the circle's height is
# measured from; looking level (pitch 0) with Minecraft's default field of view of 70 degrees (vertical; GameRenderer
# builds its projection from options.fov(), MC client/renderer/GameRenderer.java:981-986) on a 16:9 window, the view
# spans +-35 degrees up and down and +-51 degrees sideways. For each height and viewer it prints: the elevation of the
# circle's centre and of its near and far rim, the share of the rim's length inside the level view when facing the
# centre, and the share when facing away (a viewer inside who looks outward). Run: python3 -I visibility.py
import math
import os
import sys

# numbers.py beside this script would shadow the standard library's numbers module, which numpy imports
sys.path[:] = [p for p in sys.path if os.path.abspath(p or ".") != os.path.dirname(os.path.abspath(__file__))]

import numpy as np  # noqa: E402

R = 35.0            # the base-tier disc (L1)
EYE = 1.62
VFOV = 70.0
ASPECT = 16 / 9
HFOV = math.degrees(2 * math.atan(math.tan(math.radians(VFOV / 2)) * ASPECT))
HEIGHTS = (12, 16, 24, 32, 40, 48)
VIEWERS = (("centre", 0.0), ("half radius", R / 2), ("edge", R), ("edge + 16", R + 16), ("edge + 32", R + 32),
           ("edge + 64", R + 64))
N = 720
TH = np.linspace(0, 2 * math.pi, N, endpoint=False)
RIM = np.stack([R * np.cos(TH), R * np.sin(TH)], axis=1)


def in_view(points, h, viewer_x, facing):
    """Share of points (x, z on the circle's plane at height h) inside the level view of a viewer at (viewer_x, 0)."""
    dx = points[:, 0] - viewer_x
    dz = points[:, 1]
    yaw = np.degrees(np.arctan2(dz, dx)) - facing
    yaw = (yaw + 180) % 360 - 180
    dist = np.hypot(dx, dz)
    elev = np.degrees(np.arctan2(h - EYE, dist))
    ok = (np.abs(yaw) <= HFOV / 2) & (elev <= VFOV / 2)
    return ok.mean()


def elev(h, d):
    return math.degrees(math.atan2(h - EYE, d))


def main():
    print(f"disc radius {R}, eye {EYE}, view +-{VFOV / 2:.0f} up/down, +-{HFOV / 2:.0f} sideways (16:9), pitch 0")
    print("columns: elevation of centre / near rim / far rim (degrees); rim share in level view facing the centre;"
          " facing away from it")
    for h in HEIGHTS:
        print(f"\nheight {h} above the ground")
        for name, d in VIEWERS:
            near = abs(R - d) if d <= R else d - R
            far = R + d
            ec = 90.0 if d == 0 else elev(h, d)
            en = elev(h, near) if d != R else 90.0
            if d < R:
                en = elev(h, R - d)  # the nearest rim point, straight ahead when facing away
            ef = elev(h, far)
            face_in = in_view(RIM, h, d, 180.0) if d > 0 else max(in_view(RIM, h, 0.0, a) for a in (0, 90, 180, 270))
            face_out = in_view(RIM, h, d, 0.0)
            print(f"  {name:12s} centre {ec:5.1f}  near rim {en:5.1f}  far rim {ef:5.1f}   facing centre {face_in:4.0%}"
                  f"   facing out {face_out:4.0%}")


if __name__ == "__main__":
    main()
