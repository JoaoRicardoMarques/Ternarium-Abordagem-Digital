package br.ternario;

/** NAND ternario: SNOT(minimo) = 2 - min. */
public class NandGate extends MultiGate {
  public NandGate() {
    super("Ternary NAND", "NAND ternário", Shape.AND, true, null, "TNA", Trit.COLOR_0);
  }

  @Override
  int combine(int a, int b) {
    return Math.min(a, b);
  }
}
