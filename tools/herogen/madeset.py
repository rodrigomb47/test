"""The made set of the art pass A-E (docs/heroes-v2/notes/artpass-ae.md 1.5 and 4): the 18 hero and style fixture ids
that had a source when the art pass was planned (commit c4f62b1). They keep their art byte for byte (owner,
2026-12-02: "no need to rework the heroes already made").

A leaf module: it imports nothing, so `artpass` (which `build` imports) and `frozen` (which imports `build`) can both
read the list without an import cycle. The list is never extended: a new hero is not a made hero. Only the lead, on a
decision of the owner or the lead, changes it, together with the golden (frozen.py --record --force) and the pin in
tests/test_artpass_frozen.py.
"""

MADE_IDS = (
    "_fallback", "ambrose_nettlewick", "benika_akagane", "hinae_shirasuzu", "ilsabet_frostmere",
    "kagenori_tsurumine", "natsuho_komezaki", "style_garrick", "style_maren", "style_rowan", "style_tansy",
    "style_tobin", "style_wren", "test_rig", "the_ender_dragon", "the_wither", "tobimaru_usugumo", "yugen_kagaribi")

# sha256 of the sorted ids joined by newlines
MADE_IDS_SHA256 = "eac688d6c6889cb187b6cf546f3d092fd2500917c13cf3f38dc3035c942a47a1"
