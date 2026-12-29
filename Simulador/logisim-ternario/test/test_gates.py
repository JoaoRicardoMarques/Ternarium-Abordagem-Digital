import sys
from harness import run, valid, E

fails = 0
def check(name, got, exp, row):
    global fails
    if got != exp:
        fails += 1
        if fails < 10: print("FALHA", name, row, "esperado", exp, "obtido", got)

def kxor(a, b): return max(min(a, 2-b), min(2-a, b))
ops = {
  "Ternary AND": min, "Ternary OR": max,
  "Ternary NAND": lambda a,b: 2-min(a,b), "Ternary NOR": lambda a,b: 2-max(a,b),
  "Ternary XOR": kxor, "Ternary XNOR": lambda a,b: 2-kxor(a,b),
  "Ternary SUM": lambda a,b: (a+b)%3,
}
for trits in (1, 2):
    for comp, f in ops.items():
        rows = run(comp, {"trits": trits}, [("A",350,390,2*trits),("B",350,410,2*trits)], [("Y",400,400,2*trits)])
        n = 0
        for r in rows:
            if not valid(r, "AB"): continue
            n += 1
            exp = [f(a, b) for a, b in zip(r["A"], r["B"])]
            check(comp, r["Y"], exp, r)
        print(f"{comp} trits={trits}: {n} combinacoes")
un = {"Ternary PNOT": [2,2,0], "Ternary NNOT": [2,0,0], "Ternary SNOT": [2,1,0], "Ternary Buffer": [0,1,2]}
for comp, t in un.items():
    rows = run(comp, {"trits": 2}, [("A",360,400,4)], [("Y",400,400,4)])
    n = 0
    for r in rows:
        if not valid(r, "A"): continue
        n += 1
        check(comp, r["Y"], [t[a] for a in r["A"]], r)
    print(f"{comp} trits=2: {n} combinacoes")
# 3 entradas
rows = run("Ternary AND", {"inputs": 3}, [("A",350,390,2),("B",350,400,2),("C",350,410,2)], [("Y",400,400,2)])
for r in rows:
    if valid(r, "ABC"): check("AND3", r["Y"], [min(r["A"][0], r["B"][0], r["C"][0])], r)
print("FALHAS:", fails)
sys.exit(1 if fails else 0)
