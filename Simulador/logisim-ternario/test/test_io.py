"""Testa os conversores binario <-> ternario."""
import harness
orig = harness.bits_to_trits
harness.bits_to_trits = lambda s: s.replace(" ", "")
def num(t): return sum(d * 3**i for i, d in enumerate(t))
fails = 0
rows = harness.run("Ternary to Binary", {"trits": 3, "bits": 5}, [("A",360,400,6)], [("Y",400,400,5)])
k = 0
for r in rows:
    t = orig(r["A"])
    if any(x in ("E", "?") for x in t): continue
    k += 1
    if int(r["Y"], 2) != num(t) % 32: fails += 1; print("FALHA", r)
print("ternario->binario", k)
rows = harness.run("Binary to Ternary", {"bits": 5, "trits": 4}, [("A",360,400,5)], [("Y",400,400,8)])
for r in rows:
    if num(orig(r["Y"])) != int(r["A"], 2): fails += 1; print("FALHA", r)
print("binario->ternario", len(rows))
print("FALHAS:", fails)
