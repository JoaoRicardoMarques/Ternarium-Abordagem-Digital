package br.ternario;

/** XNOR ternario: SNOT do XOR de Kleene. */
public class XnorGate extends MultiGate {
  public XnorGate() {
    super("Ternary XNOR", "XNOR ternário (Kleene)", Shape.XOR, true, null, "TXN", Trit.COLOR_1);
  }

  @Override
  int combine(int a, int b) {
    return Math.max(Math.min(a, 2 - b), Math.min(2 - a, b));
  }
}
