from harness import run, valid
fails = 0
def check(name, got, exp, row):
    global fails
    if got != exp:
        fails += 1
        if fails < 10: print("FALHA", name, row, "esperado", exp, "obtido", got)
# separar 3 trits em 2 bracos automaticos (2 + 1)
rows = run("Ternary Distributor", {"trits": 3, "fanout": 2}, [("A",400,400,6)], [("Y0",420,410,4),("Y1",420,420,2)])
k = 0
for r in rows:
    if not valid(r, ["A"]): continue
    k += 1; check("sep", (r["Y0"], r["Y1"]), (r["A"][0:2], r["A"][2:3]), r)
print("separar 2+1:", k)
# separar com bracos "1 2"
rows = run("Ternary Distributor", {"trits": 3, "fanout": 2, "arms": "1 2"}, [("A",400,400,6)], [("Y0",420,410,2),("Y1",420,420,4)])
k = 0
for r in rows:
    if not valid(r, ["A"]): continue
    k += 1; check("sep12", (r["Y0"], r["Y1"]), (r["A"][0:1], r["A"][1:3]), r)
print("separar 1+2:", k)
# juntar 3 bracos de 1
rows = run("Ternary Distributor", {"trits": 3, "fanout": 3, "direction": "juntar"}, [("A0",420,410,2),("A1",420,420,2),("A2",420,430,2)], [("Y",400,400,6)])
k = 0
for r in rows:
    if not valid(r, ["A0","A1","A2"]): continue
    k += 1; check("jun", r["Y"], r["A0"] + r["A1"] + r["A2"], r)
print("juntar:", k)
print("FALHAS:", fails)
