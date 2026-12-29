package br.ternario;

import com.cburch.logisim.data.Attribute;
import com.cburch.logisim.data.Attributes;

/** Atributos comuns dos componentes ternarios. */
final class Attrs {
  private Attrs() {}

  /** Numero de trits por fio (cada trit usa 2 bits). Limite de 32 trits = 64 bits. */
  static final Attribute<Integer> TRITS =
      Attributes.forIntegerRange("trits", Str.of("Trits (largura)"), 1, 32);

  static final Attribute<Integer> INPUTS =
      Attributes.forIntegerRange("inputs", Str.of("Número de entradas"), 2, 32);
}
