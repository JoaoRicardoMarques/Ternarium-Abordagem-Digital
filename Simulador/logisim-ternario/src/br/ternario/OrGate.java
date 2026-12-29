package br.ternario;

/** OR ternario: maximo das entradas. */
public class OrGate extends MultiGate {
  public OrGate() {
    super("Ternary OR", "OR ternário (máximo)", Shape.OR, false, null, "TO", Trit.COLOR_2);
  }

  @Override
  int combine(int a, int b) {
    return Math.max(a, b);
  }
}
