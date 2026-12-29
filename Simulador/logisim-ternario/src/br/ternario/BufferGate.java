package br.ternario;

/** Buffer ternario: repete a entrada (0 -> 0, 1 -> 1, 2 -> 2). */
public class BufferGate extends UnaryGate {
  public BufferGate() {
    super("Ternary Buffer", "Buffer ternário", "", new int[] {0, 1, 2}, Trit.COLOR_1, false);
  }
}
