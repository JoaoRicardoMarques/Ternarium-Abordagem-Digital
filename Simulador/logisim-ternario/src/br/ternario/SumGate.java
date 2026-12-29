package br.ternario;

/**
 * Soma modulo 3 (o "XOR" usado em aritmetica ternaria): (a + b) mod 3.
 * E o equivalente ternario da paridade impar.
 */
public class SumGate extends MultiGate {
  public SumGate() {
    super("Ternary SUM", "Soma mod 3 (paridade ternária)", Shape.XOR, false, "+", "T+", Trit.COLOR_2);
  }

  @Override
  int combine(int a, int b) {
    return (a + b) % 3;
  }
}
