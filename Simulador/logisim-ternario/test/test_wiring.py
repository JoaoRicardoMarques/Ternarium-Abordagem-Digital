from harness import run
rows = run("Ternary Constant", {"trits": 4, "trit": "2101"}, [], [("Y",400,400,8)])
ok = rows[0]["Y"] == [1, 0, 1, 2]
print("Constante", "ok" if ok else "FALHOU", rows[0])
print("FALHAS:", 0 if ok else 1)
