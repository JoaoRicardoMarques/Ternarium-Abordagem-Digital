package br.ternario;

/** NNOT (inversor negativo, NTI): 0 -> 2, 1 -> 0, 2 -> 0. */
public class NNotGate extends UnaryGate {
  public NNotGate() {
    super("Ternary NNOT", "NNOT (inversor negativo)", "N", new int[] {2, 0, 0}, Trit.COLOR_0);
  }
}
