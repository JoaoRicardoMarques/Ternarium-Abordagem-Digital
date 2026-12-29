package br.ternario;

import com.cburch.logisim.instance.InstanceData;

/** Valor guardado em um pino de entrada ternario (indice 0 = trit menos significativo). */
final class TritState implements InstanceData, Cloneable {
  int[] value;

  TritState(int n) {
    this.value = new int[n];
  }

  @Override
  public TritState clone() {
    try {
      final var c = (TritState) super.clone();
      c.value = value.clone();
      return c;
    } catch (CloneNotSupportedException e) {
      throw new AssertionError(e);
    }
  }
}
