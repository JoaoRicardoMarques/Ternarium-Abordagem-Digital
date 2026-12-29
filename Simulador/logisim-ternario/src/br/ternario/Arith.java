package br.ternario;

import com.cburch.logisim.data.Attribute;
import com.cburch.logisim.data.AttributeSet;
import com.cburch.logisim.data.Bounds;
import com.cburch.logisim.instance.InstancePainter;
import com.cburch.logisim.instance.InstanceState;
import com.cburch.logisim.instance.Port;
import java.awt.Graphics2D;
import java.math.BigInteger;
import java.util.List;

/**
 * Base dos componentes aritmeticos ternarios (numeros sem sinal em base 3).
 * Desenho no estilo do Logisim: caixa 40x40, saida em (0,0), A em (-40,-10), B em (-40,10),
 * entrada extra em cima (-20,-20) e saida extra embaixo (-20,20).
 */
abstract class Arith extends TComp {
  static final BigInteger THREE = BigInteger.valueOf(3);

  private final String symbol;

  Arith(String id, String name, String symbol, Attribute<?>[] attrs, Object[] defaults) {
    super(id, name, symbol, Trit.COLOR_1, attrs, defaults);
    this.symbol = symbol;
  }

  Arith(String id, String name, String symbol) {
    this(id, name, symbol, new Attribute<?>[] {Attrs.TRITS}, new Object[] {4});
  }

  static int n(AttributeSet a) {
    return a.getValue(Attrs.TRITS);
  }

  static BigInteger mod(int n) {
    return THREE.pow(n);
  }

  /** Le um numero de n trits; null se tiver trit desconhecido/erro (ver bad()). */
  static BigInteger read(InstanceState s, int port, int n) {
    final var t = Trit.getAll(s.getPortValue(port), n);
    if (Trit.worst(t) < 0) return null;
    var x = BigInteger.ZERO;
    for (var i = n - 1; i >= 0; i--) x = x.multiply(THREE).add(BigInteger.valueOf(t[i]));
    return x;
  }

  /** Pior estado (UNKNOWN ou ERROR) entre as portas dadas. */
  static int bad(InstanceState s, int n, int... ports) {
    var r = 0;
    for (final var p : ports) {
      final var w = Trit.worst(Trit.getAll(s.getPortValue(p), n));
      if (w == Trit.ERROR) return Trit.ERROR;
      if (w == Trit.UNKNOWN) r = Trit.UNKNOWN;
    }
    return r;
  }

  static int[] trits(BigInteger x, int n) {
    final var r = new int[n];
    x = x.mod(mod(n));
    for (var i = 0; i < n; i++) {
      final var qr = x.divideAndRemainder(THREE);
      r[i] = qr[1].intValue();
      x = qr[0];
    }
    return r;
  }

  static void out(InstanceState s, int port, BigInteger x, int n) {
    s.setPort(port, Trit.build(trits(x, n)), n + 2);
  }

  static void outBad(InstanceState s, int port, int bad, int n) {
    s.setPort(port, Trit.build(Trit.fill(n, bad)), n + 2);
  }

  /** Entrada opcional de 1 trit (ex.: vem-um); desligada conta como 0. */
  static Integer optTrit(InstanceState s, int port) {
    if (!s.isPortConnected(port)) return 0;
    final var t = Trit.get(s.getPortValue(port), 0);
    return t < 0 ? null : t;
  }

  @Override
  Bounds eastBounds(AttributeSet a) {
    return Bounds.create(-40, -20, 40, 40);
  }

  @Override
  void paintEast(Graphics2D g, InstancePainter painter, AttributeSet a) {
    box(g, -40, -20, 40, 40);
  }

  @Override
  void paintText(InstancePainter painter, AttributeSet a) {
    text(painter, -20, -2, symbol, 14);
    text(painter, -8, 12, "T", 8);
  }

  static List<P> stdPorts(int n, boolean extraIn, int extraInTrits, boolean extraOut,
      int extraOutTrits) {
    final var ps = list(new P(0, 0, Port.OUTPUT, 2 * n), new P(-40, -10, Port.INPUT, 2 * n),
        new P(-40, 10, Port.INPUT, 2 * n));
    if (extraIn) ps.add(new P(-20, -20, Port.INPUT, 2 * extraInTrits));
    if (extraOut) ps.add(new P(-20, 20, Port.OUTPUT, 2 * extraOutTrits));
    return ps;
  }
}
