#!/usr/bin/env python3
"""Drives a Faction Clash dedicated-server simulation over RCON and summarises the campaign state.

  python3 tools/sim.py <server_dir> summary          # dump + print summary
  python3 tools/sim.py <server_dir> sprint <ticks>    # /tick sprint and wait for completion, then summary
"""
import json
import os
import re
import sys
import time
from collections import Counter

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import rcon  # noqa: E402


def log_path(sv):
    return os.path.join(sv, "logs", "latest.log")


def wait_for(sv, pattern, start_size, timeout=3600):
    rx = re.compile(pattern)
    t0 = time.time()
    while time.time() - t0 < timeout:
        with open(log_path(sv), "r", errors="replace") as f:
            f.seek(start_size)
            data = f.read()
        m = rx.search(data)
        if m:
            return m.group(0)
        time.sleep(2)
    raise TimeoutError(pattern)


def dump(sv):
    rcon.run(["fc admin dump"])
    with open(os.path.join(sv, "world", "factionclash_dump.json")) as f:
        return json.load(f)


SETTLEMENT_HALF = 24  # BaseLayout.HALF: the walls' half-size


def chebyshev(a, b):
    """Horizontal Chebyshev distance between two "x, y, z" strings."""
    ax, _, az = (int(v) for v in a.split(","))
    bx, _, bz = (int(v) for v in b.split(","))
    return max(abs(ax - bx), abs(az - bz))


def summary(d):
    print(f"== gameTime {d['gameTime']} (day {d['gameTime'] / 24000:.2f}) travellers {d['travellers']} winner {d.get('winner')}")
    for f in d["factions"]:
        alive = sum(1 for r in f["roster"] if r["alive"])
        dead = sum(1 for r in f["roster"] if not r["alive"])
        roles = Counter(r["role"] for r in f["roster"] if r["alive"])
        print(f"  {f['faction']:15s} alive={f['alive']} npcs={alive} dead={dead} reports={f['reportsDelivered']} map={f['knowledge']} "
              f"explored={f['explored']} raids={f['raidsLaunched']} raidTarget={f['raidTarget']} destroyed={f['basesDestroyed']} {dict(roles)}")
        # the roll call (docs/design/missing_npcs.md): what the faction believes, and the deaths it does not know yet
        where = Counter(r.get("where", "HERE") for r in f["roster"])
        if f["roster"] and (len(where) > 1 or "HERE" not in where):
            unknown = sum(1 for r in f["roster"] if r.get("dead") and r.get("where") in ("HERE", "AWAY", "MISSING"))
            print(f"  {'':15s} roll here={where.get('HERE', 0)} away={where.get('AWAY', 0)} missing={where.get('MISSING', 0)} "
                  f"presumed={where.get('PRESUMED_DEAD', 0)} known_dead={where.get('KNOWN_DEAD', 0)} "
                  f"deaths_not_known={unknown} news={len(f.get('news', []))}")
    for b in d["bases"]:
        line = f"  base {b['id']} {b['faction']:15s} {b['kind']:10s} {b['center']:>16s} destroyed={b['destroyed']}"
        if b["kind"] == "SETTLEMENT":
            st = b["stock"]
            keys = ["cobblestone", "cobbled_deepslate", "coal", "raw_iron", "raw_copper", "raw_gold", "redstone", "lapis_lazuli",
                    "diamond", "iron_ingot", "gold_ingot", "apple", "wheat", "bread", "beef", "porkchop",
                    "cooked_beef", "cod", "salmon", "torch", "iron_pickaxe"]
            line += f" station={b['stationPresent']} beds={b['beds']} repairs={b['pendingRepairs']} food={b['foodValue']} projects={b['projects']}"
            print(line)
            # every species counts: logs and saplings are summed over all *_log and *_sapling keys
            logs = {k[:-4]: v for k, v in st.items() if k.endswith("_log")}
            saplings = {k[:-8]: v for k, v in st.items() if k.endswith("_sapling")}
            wood = (f"logs={sum(logs.values())} {dict(sorted(logs.items()))} "
                    f"saplings={sum(saplings.values())} {dict(sorted(saplings.items()))}")
            print("      stock " + ", ".join(f"{k}={st.get(k, 0)}" for k in keys) + ", " + wood)
            for w in b["workplaces"]:
                extra = ""
                if w["type"] == "MINE":
                    extra = (f" origin={w.get('origin')} facing={w.get('facing')} hut={w.get('hut')} bottom={w.get('bottom')}"
                             f" shaftLimit={w.get('shaftLimit')} maxRounds={w.get('maxRounds')} cur={w.get('cur')}")
                    if w.get("helper"):
                        extra += f" helper={w.get('helper')[:8]}@y={w.get('helperY')}" + ("" if w.get("helperValid") else "(stale)")
                    if w.get("restTier"):
                        extra += f" resting(tier {w.get('restTier')})"
                    if w.get("workedOut"):
                        extra += (" GIVEN-UP" if w.get("givenUp") else " WORKED-OUT") + f"({w.get('note')})"
                if w["type"] == "TREE_PLOT":
                    extra = (f" origin={w.get('origin')} felled={w.get('felled')} planted={w.get('planted')}"
                             f" replant={w.get('replant')}" + (" OLD-FENCE" if w.get("legacyFence") else ""))
                if w["type"] == "FISHERY":
                    extra = f" spot={w.get('spot')} origin={w.get('origin')} stand={w.get('extent')} open={w.get('open')}"
                    if w.get("spot") == "NONE":
                        extra += f" searched={w.get('searched')}"
                print(f"      {w['type']:9s} tier={w['tier']} output={w['output']} upgradeStep={w['upgradeStep']}{extra}")
                if w["type"] == "MINE":
                    for i, lv in enumerate(w.get("levels", [])):
                        mark = ">" if i == w.get("cur") else "h" if w.get("helper") and lv["y"] == w.get("helperY") else " "
                        print(f"        {mark} y={lv['y']:4d} {lv['band']:5s} {lv['progress']}/{lv['size']} rounds={lv['rounds']}"
                              + (" cut" if lv.get("cut") else ""))
                if w["type"] == "MINE" and not w.get("hut") and w.get("origin"):
                    # a self-chosen mine's mouth lies more than 8 beyond every settlement's walls
                    for o in d["bases"]:
                        cheb = chebyshev(o["center"], w["origin"])
                        if o["kind"] == "SETTLEMENT" and not o["destroyed"] and cheb <= SETTLEMENT_HALF + 8:
                            print(f"      ERROR: mine #{w['id']} at {w['origin']} is only {cheb} from the centre of base {o['id']}")
                if w["type"] == "FISHERY" and w.get("spot") == "VALID" and w.get("origin"):
                    # a fishing spot lies 4 or more beyond every settlement's walls: never the farm's irrigation
                    for o in d["bases"]:
                        cheb = chebyshev(o["center"], w["origin"])
                        if o["kind"] == "SETTLEMENT" and not o["destroyed"] and cheb < SETTLEMENT_HALF + 4:
                            print(f"      ERROR: fishing spot #{w['id']} at {w['origin']} is only {cheb} from the centre of base {o['id']}")
            print(f"      recruit: {b['recruitNote'][:160]}")
            arrows_line(d, b)
            if b.get("pen"):
                print(f"      pen: {b['pen']}")
        else:
            # the Hollow's energy (docs/design/lair_energy.md 4.5); a dump from before it has none
            energy = f" energy={b['lairEnergy']}" if "lairEnergy" in b else ""
            print(line + f" mobs={b['lairMobs']}/{b['lairCap']}{energy}")
            if "lairRange" in b:
                print("      " + lair_line(b))
    for f in d["factions"]:
        if f.get("council"):
            print(f"  council {f['faction']:15s} {f['council']}")
    recon_lines(d)
    for h in d.get("heroes", []):
        life = "alive" if h["alive"] else (f"returns in {h['returnsIn'] // 60}:{h['returnsIn'] % 60:02d}" if h["returnsIn"] else "fallen")
        fights = ",".join(f"{k}={v}" for k, v in sorted(h.get("fights", {}).items())) or "-"
        casts = ",".join(f"{k}={v}" for k, v in sorted(h.get("casts", {}).items())) or "-"
        line = (f"  hero {h['id']:20s} {str(h.get('owner')):15s} {life:16s} L{h['level']:<2d} war={h['warPower']:.1f}"
                f" fights[{fights}] kills={h['kills']} deaths={h['deaths']} revivals={h['revivals']}"
                f" casts[{casts}] phase={h['phaseReached']} staggers={h['staggers']} escapes={h['escapes']} laststands={h['lastStands']}")
        if "health" in h:
            line += f" hp={h['health']:.0f}/{h['maxHealth']:.0f} energy={h['energy']} {h['role']} holding={h['holding']} [{h['status'][:40]}]"
        if h.get("dormant"):
            line += " DORMANT"
        print(line)
        if "recoveries" in h:
            # its navigation (A11): links taken and failed, flights and how they ended, stuck recoveries against workers'
            links = ",".join(f"{k}={v}" for k, v in sorted(h.get("links", {}).items())) or "-"
            workers = [n for n in d["npcs"] if not n.get("hero") and n["role"] not in ("swordsman", "archer", "crossbowman", "axe_fighter")]
            rate = sum(n["recoveries"] for n in workers) / len(workers) if workers else 0
            print(f"      moves links[{links}] failed={h.get('linksFailed', 0)} flights={h['flights']} landed={h['flightsLanded']}"
                  f" stuck={h['flightsStuck']} edge={h['flightsAtEdge']} downs={h['downs']}"
                  f" recoveries={h['recoveries']} (workers' mean {rate:.2f})")
    st = Counter()
    for n in d["npcs"]:
        st[(n["faction"][:6], n["role"], re.sub(r"[-\d,() ]+%?", " ", n["status"])[:55].strip())] += 1
    for k, v in sorted(st.items()):
        print(f"    {v} x {k}")
    worn = [n for n in d["npcs"] if n["toolDamage"] > 0]
    print(f"  npcs loaded={len(d['npcs'])} with damaged tools={len(worn)} max level={max([n['level'] for n in d['npcs']] or [0])} "
          f"recoveries={sum(n['recoveries'] for n in d['npcs'])}")


def lair_line(b):
    """A lair's line (docs/design/lair_energy.md 4.5, task T7), from a dump with the lair's fields:
    "lair 5: mobs=8/9 energy=42 range=136 spire=8/32 nests=53/53,14/53 decide=brood", then the sensed settlement, the
    threat, the raid under way and the monsters not loaded. The spire is its column's bone blocks of 32 ("-": not begun);
    each nest its blocks standing of 53, "!" when it does not work; the decision is its reason ("-": none since the
    server started, or the energy rules off), spaces as "_"."""
    spire = [x for x in b.get("lairBuildings", []) if x["kind"] == "SPIRE"]
    nests = [x for x in b.get("lairBuildings", []) if x["kind"] == "NEST"]
    d = b.get("lairDecision")
    out = (f"lair {b['id']}: mobs={b['lairMobs']}/{b['lairCap']} energy={b.get('lairEnergy', 0)} range={b['lairRange']}"
           f" spire={str(spire[0]['column']) + '/32' if spire else '-'}"
           f" nests={','.join(str(x['standing']) + '/' + str(x['planned']) + ('' if x.get('works') else '!') for x in nests) or '-'}"
           f" decide={d['reason'].replace(' ', '_') if d else '-'}")
    away = [m for m in b.get("lairMonsters", []) if m.get("loaded") is not False and not m.get("onGround")]
    unloaded = sum(1 for m in b.get("lairMonsters", []) if m.get("loaded") is False)
    out += (f" sensed={b['lairSensed'] if b.get('lairSensed', -1) >= 0 else '-'}"
            f" threatened={'yes' if b.get('lairThreatened') else 'no'}"
            f" raid={b['lairRaidTarget'] if b.get('lairRaidTarget', -1) >= 0 else '-'}"
            f" away={len(away)} unloaded={unloaded}" + ("" if b.get("lairEnergyOn", True) else " (energy rules off)"))
    return out


def arrows_line(d, b):
    """The base's arrows (docs/design/arrows.md 6.10): its storehouse, the backpacks of its members at home, the starting
    arrows still owed for want of room, and its faction's counters (fired, picked up, crafted, bought, ran dry). A dump
    from before the arrows (no "arrows" key) prints nothing."""
    a = b.get("arrows")
    if not a:
        return
    stats = next((f.get("arrowStats") or {} for f in d["factions"] if f["faction"] == b["faction"]), {})
    owed = f" owed={a['owed']}" if a.get("owed") else ""
    if not a.get("granted", True):
        owed += " not-granted-yet"
    print(f"      arrows store={a.get('store', 0)} carried={a.get('carried', 0)}{owed}"
          f" fired={stats.get('fired', 0)} pickedUp={stats.get('pickedUp', 0)} crafted={stats.get('crafted', 0)}"
          f" bought={stats.get('bought', 0)} ranDry={stats.get('ranDry', 0)}")


def recon_lines(d):
    """Focused reconnaissance (docs/design/recon.md, task R6): per faction its recon orders, the strikes it saw, each
    known base's kept recon (or none yet, failures and back-off), its sightings by source and the last plan it judged;
    per scout on a recon trip, where the trip stands."""
    t = d["gameTime"]
    for f in d["factions"]:
        orders = [f"{'urgent ' if o['urgent'] else ''}{o['subject']}@{o['target']} "
                  + (f"{o['scoutName']} {'reported ' + o['reported'].lower() if o['reported'] != 'NONE' else 'on the way'}"
                     if o['takenAt'] else "not taken")
                  for o in f.get("reconOrders") or []]
        struck = ",".join(f"{k}@{v / 24000:.2f}" for k, v in (f.get("struckBy") or {}).items() if v > f.get("lastRaidAt", 0))
        known = []
        for r in f.get("enemyBasesKnown") or []:
            if r.get("fallen"):
                continue
            c = r.get("recon")
            k = (f"{r['subject'][:6]}#{r.get('base')}: " + (f"{c['soldiers']} ({int(round(c['coverage'] * 100))}%, day {c['at'] / 24000:.2f}"
                                                            f"{', ' + c['optic'] if c.get('optic') else ''}, {'usable' if c.get('usable') else 'stale'})"
                                                            if c else "none"))
            if r.get("reconFailures"):
                k += f" {r['reconFailures']} failed{' backing off' if r.get('backingOff') else ''}"
            known.append(k)
        src = Counter(x["source"] for x in f.get("sightings") or [])
        if orders or struck or known or src:
            print(f"  recon   {f['faction']:15s} orders [{'; '.join(orders)}] struck [{struck}] known [{'; '.join(known)}]"
                  f" sightings {dict(src)}")
        p = f.get("plan")
        if p:
            print(f"  plan    {f['faction']:15s} day {p['at'] / 24000:.2f} base {p['base']} ({p['subject']}): {p['counted']} counted + reserve"
                  f" {p['reserve']} (share {p['shareSoldiers']}, seen away {len(p.get('seenAway', []))}), heroes {sorted(p.get('heroes', {}))}"
                  f" -> {p['verdict']} (party {p['party']}, needed {p['needed']}){' by order' if p.get('byOrder') else ''}")
    for n in d["npcs"]:
        r = n.get("recon")
        if r:
            w = f" watch {r.get('counted')} counted {r.get('points')}/25 middle {r.get('middle')}" if "counted" in r else ""
            print(f"  scout   {n['name'][:16]:16s} {n['faction']:15s} recon {r['phase']}/{r['step']} side {r['side'] or '-'} of {r['subject']}"
                  f" at {r['target']} height {r['height']} {r['vantage']}{' with ' + r['optic'] if r['optic'] else ''}{w}"
                  f" holds {r['holds']}{' HOLDING' if r.get('holding') else ''} carries {r.get('carries') or '-'}"
                  f" ({(t - r['departedAt']) / 20:.0f} s out)")


if __name__ == "__main__":
    sv = sys.argv[1]
    cmd = sys.argv[2]
    if cmd == "sprint":
        size = os.path.getsize(log_path(sv))
        rcon.run([f"tick sprint {sys.argv[3]}"])
        print(wait_for(sv, r"Sprint completed[^\n]*", size))
    summary(dump(sv))
