package br.ternario;

/**
 * XOR ternario (logica de Kleene): max(min(a, 2-b), min(2-a, b)).
 * Com so 0 e 2 se comporta igual ao XOR binario.
 */
public class XorGate extends MultiGate {
  public XorGate() {
    super("Ternary XOR", "XOR ternário (Kleene)", Shape.XOR, false, null, "TX", Trit.COLOR_1);
  }

  @Override
  int combine(int a, int b) {
    return Math.max(Math.min(a, 2 - b), Math.min(2 - a, b));
  }
}
