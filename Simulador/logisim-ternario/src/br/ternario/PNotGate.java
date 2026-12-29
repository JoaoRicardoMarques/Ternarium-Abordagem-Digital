package br.ternario;

/** PNOT (inversor positivo, PTI): 0 -> 2, 1 -> 2, 2 -> 0. */
public class PNotGate extends UnaryGate {
  public PNotGate() {
    super("Ternary PNOT", "PNOT (inversor positivo)", "P", new int[] {2, 2, 0}, Trit.COLOR_2);
  }
}
