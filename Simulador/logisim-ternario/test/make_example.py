"""Gera exemplo/exemplo-ternario.circ."""
import sys
out = sys.argv[1]
C, W = [], []
def pin(x, y, label, out=False, bits=2):
    extra = '<a name="facing" val="west"/><a name="type" val="output"/><a name="output" val="true"/>' if out else ''
    C.append(f'    <comp lib="0" loc="({x},{y})" name="Pin">{extra}<a name="width" val="{bits}"/><a name="radix" val="3"/><a name="label" val="{label}"/></comp>')
def comp(name, x, y, lib="7", attrs=""):
    l = f' lib="{lib}"' if lib else ""
    C.append(f'    <comp{l} loc="({x},{y})" name="{name}">{attrs}</comp>')
def w(a, b): W.append(f'    <wire from="({a[0]},{a[1]})" to="({b[0]},{b[1]})"/>')
gates = ["Ternary AND", "Ternary OR", "Ternary NAND", "Ternary NOR", "Ternary XOR", "Ternary SUM"]
for k, g in enumerate(gates):
    y = 100 + 70 * k
    pin(100, y - 10, f"A{k}"); pin(100, y + 10, f"B{k}")
    w((100, y - 10), (160, y - 10)); w((100, y + 10), (160, y + 10))
    comp(g, 210, y); w((210, y), (260, y)); pin(260, y, f"Y{k}", out=True)
for k, g in enumerate(["Ternary PNOT", "Ternary NNOT", "Ternary SNOT"]):
    y = 100 + 70 * k
    pin(400, y, f"X{k}"); w((400, y), (450, y)); comp(g, 490, y); w((490, y), (540, y)); pin(540, y, f"Z{k}", out=True)
# subcircuito
pin(400, 330, "S"); w((400, 330), (450, 330)); comp("meio_inversor", 480, 330, lib=None); w((480, 330), (540, 330)); pin(540, 330, "T", out=True)
# 3 trits
pin(400, 420, "N", bits=6); w((400, 420), (450, 420)); comp("Ternary SNOT", 490, 420, attrs='<a name="trits" val="3"/>'); w((490, 420), (540, 420)); pin(540, 420, "M", out=True, bits=6)
sub = '''  <circuit name="meio_inversor">
    <a name="circuit" val="meio_inversor"/>
    <comp lib="0" loc="(100,100)" name="Pin"><a name="width" val="2"/><a name="radix" val="3"/><a name="label" val="x"/></comp>
    <wire from="(100,100)" to="(150,100)"/>
    <comp lib="7" loc="(190,100)" name="Ternary SNOT"/>
    <wire from="(190,100)" to="(250,100)"/>
    <comp lib="0" loc="(250,100)" name="Pin"><a name="facing" val="west"/><a name="type" val="output"/><a name="output" val="true"/><a name="width" val="2"/><a name="radix" val="3"/><a name="label" val="y"/></comp>
  </circuit>
'''
pinos = '''  <circuit name="pinos">
    <a name="circuit" val="pinos"/>
    <comp lib="7" loc="(100,100)" name="Ternary Input"><a name="trits" val="4"/><a name="label" val="A"/></comp>
    <comp lib="7" loc="(100,100)" name="Ternary Distributor"><a name="trits" val="4"/><a name="fanout" val="2"/></comp>
    <wire from="(120,110)" to="(200,110)"/>
    <comp lib="7" loc="(200,110)" name="Ternary Output"><a name="trits" val="2"/></comp>
    <wire from="(120,120)" to="(140,120)"/>
    <wire from="(140,120)" to="(140,150)"/>
    <wire from="(140,150)" to="(200,150)"/>
    <comp lib="7" loc="(200,150)" name="Ternary Output"><a name="trits" val="2"/></comp>
    <comp lib="7" loc="(100,250)" name="Ternary Input"><a name="trits" val="3"/><a name="label" val="B"/></comp>
    <wire from="(100,250)" to="(150,250)"/>
    <comp lib="7" loc="(190,250)" name="Ternary SNOT"><a name="trits" val="3"/></comp>
    <wire from="(190,250)" to="(230,250)"/>
    <comp lib="7" loc="(230,250)" name="Ternary Output"><a name="trits" val="3"/></comp>
    <comp lib="7" loc="(300,120)" name="Ternary Input"><a name="trits" val="3"/><a name="facing" val="south"/></comp>
    <wire from="(300,120)" to="(300,160)"/>
    <comp lib="7" loc="(300,160)" name="Ternary Output"><a name="trits" val="3"/><a name="facing" val="north"/></comp>
  </circuit>
'''
xml = f'''<?xml version="1.0" encoding="UTF-8" standalone="no"?>
<project source="5.1.0" version="1.0">
  <lib desc="#Wiring" name="0"/>
  <lib desc="#Gates" name="1"/>
  <lib desc="#Plexers" name="2"/>
  <lib desc="#Arithmetic" name="3"/>
  <lib desc="#Memory" name="4"/>
  <lib desc="#I/O" name="5"/>
  <lib desc="#Base" name="6"/>
  <lib desc="jar#Ternaria.jar#br.ternario.TernariaLibrary" name="7"/>
  <main name="main"/>
  <toolbar>
    <tool lib="6" name="Poke Tool"/>
    <tool lib="6" name="Edit Tool"/>
    <tool lib="6" name="Wiring Tool"/>
    <tool lib="6" name="Text Tool"/>
    <sep/>
    <tool lib="0" name="Pin"/>
  </toolbar>
  <circuit name="main">
    <a name="circuit" val="main"/>
{chr(10).join(C)}
{chr(10).join(W)}
  </circuit>
{sub}{pinos}</project>
'''
open(out, "w").write(xml)
