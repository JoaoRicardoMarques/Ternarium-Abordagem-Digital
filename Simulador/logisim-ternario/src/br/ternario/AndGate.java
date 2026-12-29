package br.ternario;

/** AND ternario: minimo das entradas. */
public class AndGate extends MultiGate {
  public AndGate() {
    super("Ternary AND", "AND ternário (mínimo)", Shape.AND, false, null, "TA", Trit.COLOR_0);
  }

  @Override
  int combine(int a, int b) {
    return Math.min(a, b);
  }
}
