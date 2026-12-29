package br.ternario;

import com.cburch.logisim.data.BitWidth;
import com.cburch.logisim.data.Value;
import java.awt.Color;

/**
 * Representacao de um trit (digito ternario nao balanceado: 0, 1, 2) em um fio de 2 bits.
 *
 * <pre>
 *   bits  trit
 *   00    0
 *   01    1
 *   10    2
 *   11    invalido (erro)
 * </pre>
 */
public final class Trit {
  public static final BitWidth WIDTH = BitWidth.create(2);

  /** Resultado de decode() para fio flutuante/desconhecido. */
  public static final int UNKNOWN = -1;
  /** Resultado de decode() para valor invalido (11 ou conflito). */
  public static final int ERROR = -2;

  public static final Color COLOR_0 = new Color(140, 140, 140);
  public static final Color COLOR_1 = new Color(0, 190, 0);
  public static final Color COLOR_2 = new Color(20, 90, 255);
  public static final Color COLOR_UNKNOWN = new Color(230, 230, 230);
  public static final Color COLOR_ERROR = new Color(220, 30, 30);

  private Trit() {}

  public static int decode(Value v) {
    if (v == null || v.getWidth() == 0) return UNKNOWN; // nada ligado
    if (v.getWidth() != 2) return ERROR;
    if (v.isErrorValue()) return ERROR;
    if (!v.isFullyDefined()) return UNKNOWN;
    final var x = (int) v.toLongValue();
    return x <= 2 ? x : ERROR;
  }

  public static Value encode(int t) {
    if (t == UNKNOWN) return Value.createUnknown(WIDTH);
    if (t < 0 || t > 2) return Value.createError(WIDTH);
    return Value.createKnown(WIDTH, t);
  }

  public static Color color(int t) {
    return switch (t) {
      case 0 -> COLOR_0;
      case 1 -> COLOR_1;
      case 2 -> COLOR_2;
      case UNKNOWN -> COLOR_UNKNOWN;
      default -> COLOR_ERROR;
    };
  }

  public static String text(int t) {
    return switch (t) {
      case 0, 1, 2 -> Integer.toString(t);
      case UNKNOWN -> "?";
      default -> "E";
    };
  }

  /** Largura em bits para n trits. */
  public static BitWidth width(int trits) {
    return BitWidth.create(2 * trits);
  }

  /** Le o trit i (0 = menos significativo) de um valor com varios trits. */
  public static int get(Value v, int i) {
    if (v == null || v.getWidth() == 0) return UNKNOWN;
    final var w = v.getWidth();
    final var b0 = 2 * i < w ? v.get(2 * i) : Value.UNKNOWN;
    final var b1 = 2 * i + 1 < w ? v.get(2 * i + 1) : Value.UNKNOWN;
    if (b0 == Value.ERROR || b1 == Value.ERROR) return ERROR;
    if (b0 == Value.UNKNOWN || b1 == Value.UNKNOWN) return UNKNOWN;
    final var d = (b1 == Value.TRUE ? 2 : 0) + (b0 == Value.TRUE ? 1 : 0);
    return d == 3 ? ERROR : d;
  }

  /** Le todos os trits (indice 0 = menos significativo). */
  public static int[] getAll(Value v, int n) {
    final var r = new int[n];
    for (var i = 0; i < n; i++) r[i] = get(v, i);
    return r;
  }

  /** Monta um valor de varios trits (indice 0 = menos significativo). */
  public static Value build(int[] trits) {
    final var bits = new Value[2 * trits.length];
    for (var i = 0; i < trits.length; i++) {
      final var t = trits[i];
      if (t == UNKNOWN) {
        bits[2 * i] = bits[2 * i + 1] = Value.UNKNOWN;
      } else if (t < 0 || t > 2) {
        bits[2 * i] = bits[2 * i + 1] = Value.ERROR;
      } else {
        bits[2 * i] = (t & 1) != 0 ? Value.TRUE : Value.FALSE;
        bits[2 * i + 1] = (t & 2) != 0 ? Value.TRUE : Value.FALSE;
      }
    }
    return Value.create(bits);
  }

  /** Converte um numero inteiro (>= 0) em n trits; retorna null se nao couber. */
  public static int[] fromLong(long x, int n) {
    final var r = new int[n];
    for (var i = 0; i < n; i++) {
      r[i] = (int) Math.floorMod(x, 3L);
      x = Math.floorDiv(x, 3L);
    }
    return r;
  }

  /** Valor numerico dos trits, ou -1 se algum for desconhecido/erro. */
  public static long toLong(int[] t) {
    long x = 0;
    for (var i = t.length - 1; i >= 0; i--) {
      if (t[i] < 0) return -1;
      x = x * 3 + t[i];
    }
    return x;
  }

  /** Pior caso entre os trits: ERROR se houver erro, UNKNOWN se houver desconhecido, senao 0. */
  public static int worst(int[] t) {
    var r = 0;
    for (final var x : t) {
      if (x == ERROR) return ERROR;
      if (x == UNKNOWN) r = UNKNOWN;
    }
    return r;
  }

  /** n trits iguais a v. */
  public static int[] fill(int n, int v) {
    final var r = new int[n];
    java.util.Arrays.fill(r, v);
    return r;
  }

  public static long pow3(int n) {
    long r = 1;
    for (var i = 0; i < n; i++) r *= 3;
    return r;
  }
}
