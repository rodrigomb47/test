# Prints a warning pulse's gain by distance under vanilla's linear falloff, for big_moves.md 2.4 and 7.4 (the
# sound ranges 64 and 96). Run: python3 -I falloff.py
# Gain of a warning pulse played at the circle's nearest point to the listener (client side), with vanilla's linear
# falloff: gain = 1 - d / A, zero beyond A (OpenAL AL_LINEAR_DISTANCE_CLAMPED, reference 0, rolloff 1, max distance A:
# com/mojang/blaze3d/audio/Channel.java:113-118; A = max(volume, 1) x the sounds.json attenuation_distance,
# client/sounds/SoundEngine.java:348-349). The sky circle's source is 24 above the ground (eye 1.62: 22.4 above the ear).
import math

for name, H in (("sky (source overhead at 24)", 22.4), ("ground (source on the ground)", 0.0)):
    for where, dh in (("inside", 0.0), ("edge + 16", 16), ("edge + 32", 32), ("edge + 64", 64)):
        d = math.hypot(dh, H)
        row = []
        for A in (64, 96):
            g = max(0.0, 1 - d / A)
            row.append(f"att {A}: gain {g:.2f} ({20 * math.log10(g):.1f} dB)" if g > 0 else f"att {A}: silent")
        print(f"{name:30s} {where:10s} d={d:5.1f}  " + "   ".join(row))
