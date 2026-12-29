package br.ternario;

/** SNOT (inversor padrao, STI): 0 -> 2, 1 -> 1, 2 -> 0 (ou seja, 2 - x). */
public class SNotGate extends UnaryGate {
  public SNotGate() {
    super("Ternary SNOT", "SNOT (inversor padrão)", "S", new int[] {2, 1, 0}, Trit.COLOR_1);
  }
}
