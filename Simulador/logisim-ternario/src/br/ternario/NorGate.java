package br.ternario;

/** NOR ternario: SNOT(maximo) = 2 - max. */
public class NorGate extends MultiGate {
  public NorGate() {
    super("Ternary NOR", "NOR ternário", Shape.OR, true, null, "TNO", Trit.COLOR_2);
  }

  @Override
  int combine(int a, int b) {
    return Math.max(a, b);
  }
}
