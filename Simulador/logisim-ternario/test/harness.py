"""Testa componentes ternarios pela tabela verdade do modo -tty do Logisim.

Uso: python3 harness.py   (roda todos os testes definidos em tests.py)
"""
import itertools, os, subprocess, sys, tempfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
LOGISIM = os.path.join(ROOT, "dist", "logisim-evolution-5.1.0-ternario.jar")
LIB = os.path.join(ROOT, "dist", "Ternaria.jar")
E, U = "E", "?"

def bits_to_trits(s):
    s = s.replace(" ", "")
    out = []
    for i in range(0, len(s), 2):
        p = s[i:i+2]
        if "E" in p: out.append(E)
        elif any(c in p for c in "xXuU-"): out.append(U)
        else:
            d = int(p, 2)
            out.append(E if d == 3 else d)
    return out[::-1]  # indice 0 = menos significativo

def run(comp, attrs, inputs, outputs, extra_comps=""):
    """inputs/outputs: lista de (nome, x, y, bits). Componente em (400,400)."""
    a = "".join(f'<a name="{k}" val="{v}"/>' for k, v in attrs.items())
    pins = []
    for n, x, y, b in inputs:
        pins.append(f'<comp lib="0" loc="({x},{y})" name="Pin"><a name="width" val="{b}"/><a name="radix" val="2"/><a name="label" val="{n}"/></comp>')
    for n, x, y, b in outputs:
        pins.append(f'<comp lib="0" loc="({x},{y})" name="Pin"><a name="facing" val="west"/><a name="type" val="output"/><a name="output" val="true"/><a name="width" val="{b}"/><a name="radix" val="2"/><a name="label" val="{n}"/></comp>')
    xml = f'''<?xml version="1.0" encoding="UTF-8" standalone="no"?>
<project source="5.1.0" version="1.0">
  <lib desc="#Wiring" name="0"/>
  <lib desc="jar#{LIB}#br.ternario.TernariaLibrary" name="7"/>
  <main name="main"/>
  <circuit name="main">
    <comp lib="7" loc="(400,400)" name="{comp}">{a}</comp>
    {"".join(pins)}
    {extra_comps}
  </circuit>
</project>'''
    with tempfile.NamedTemporaryFile("w", suffix=".circ", delete=False) as f:
        f.write(xml)
        path = f.name
    r = subprocess.run(["java", "-Djava.awt.headless=true", "-jar", LOGISIM, "-tty", "table,binary", path],
                       capture_output=True, text=True, timeout=300)
    os.unlink(path)
    lines = [l for l in r.stdout.splitlines() if l.strip()]
    hdr = None
    rows = []
    for l in lines:
        if hdr is None:
            if "[" in l:
                hdr = [h.split("[")[0] for h in l.split()]
            continue
        # cada coluna pode ter espacos internos; separa por largura do cabecalho
        rows.append(l)
    if hdr is None:
        raise RuntimeError("sem saida:\n" + r.stdout + r.stderr)
    # reparse usando tabs/espacos multiplos
    parsed = []
    for l in rows:
        cols = [c for c in l.split("\t")] if "\t" in l else None
        if cols is None or len(cols) != len(hdr):
            cols = l.split()
        if len(cols) != len(hdr):
            # colunas com espacos internos (larguras > 8): junta por largura em bits
            widths = {n: b for n, x, y, b in inputs + outputs}
            toks = l.split()
            cols = []
            for h in hdr:
                need = widths[h]
                acc = ""
                while len(acc.replace(" ", "")) < need:
                    acc += toks.pop(0)
                cols.append(acc)
        parsed.append(dict(zip(hdr, [bits_to_trits(c) for c in cols])))
    return parsed

def valid(row, names):
    return all(all(t not in (E, U) for t in row[n]) for n in names)

def tbits(trits):
    """trits (indice 0 = menos significativo) -> string binaria para vetor de teste."""
    return "".join(format(t, "02b") for t in reversed(trits))

def run_seq(comp, attrs, inputs, outputs, steps):
    """Roda uma sequencia (vetor de teste com <set>/<seq>).
    steps: lista de dicts {nome: valor}, valores = lista de trits ou int (bit) ou 'x'.
    Retorna (ok, saida)."""
    a = "".join(f'<a name="{k}" val="{v}"/>' for k, v in attrs.items())
    pins = []
    for n, x, y, b in inputs:
        pins.append(f'<comp lib="0" loc="({x},{y})" name="Pin"><a name="width" val="{b}"/><a name="label" val="{n}"/></comp>')
    for n, x, y, b in outputs:
        pins.append(f'<comp lib="0" loc="({x},{y})" name="Pin"><a name="facing" val="west"/><a name="type" val="output"/><a name="output" val="true"/><a name="width" val="{b}"/><a name="label" val="{n}"/></comp>')
    xml = f'''<?xml version="1.0" encoding="UTF-8" standalone="no"?>
<project source="5.1.0" version="1.0">
  <lib desc="#Wiring" name="0"/>
  <lib desc="jar#{LIB}#br.ternario.TernariaLibrary" name="7"/>
  <main name="main"/>
  <circuit name="main">
    <comp lib="7" loc="(400,400)" name="{comp}">{a}</comp>
    {"".join(pins)}
  </circuit>
</project>'''
    cols = inputs + outputs
    lines = [" ".join(f"{n}[{b}]" if b > 1 else n for n, x, y, b in cols) + " <set> <seq>"]
    for i, st in enumerate(steps):
        vals = []
        for n, x, y, b in cols:
            v = st.get(n, "x")
            if v == "x": vals.append("x" * b)
            elif isinstance(v, list): vals.append(tbits(v))
            else: vals.append(format(v, f"0{b}b"))
        lines.append(" ".join(vals) + f" 1 {i+1}")
    d = tempfile.mkdtemp()
    cp = os.path.join(d, "t.circ"); vp = os.path.join(d, "v.txt")
    open(cp, "w").write(xml); open(vp, "w").write("\n".join(lines) + "\n")
    r = subprocess.run(["xvfb-run", "-a", "java", "-jar", LOGISIM, "-test-vector", "main", vp, cp],
                       capture_output=True, text=True, timeout=300)
    out = r.stdout + r.stderr
    ok = "Failed: 0" in out
    return ok, out
