package br.ternario;

import com.cburch.logisim.util.StringGetter;

/** StringGetter fixo (texto em portugues). */
final class Str implements StringGetter {
  private final String text;

  private Str(String text) {
    this.text = text;
  }

  static StringGetter of(String text) {
    return new Str(text);
  }

  @Override
  public String toString() {
    return text;
  }
}
