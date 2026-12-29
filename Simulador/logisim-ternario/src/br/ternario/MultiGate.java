package br.ternario;

import com.cburch.logisim.data.Attribute;
import com.cburch.logisim.data.AttributeSet;
import com.cburch.logisim.data.Bounds;
import com.cburch.logisim.data.Direction;
import com.cburch.logisim.instance.Instance;
import com.cburch.logisim.instance.InstanceFactory;
import com.cburch.logisim.instance.InstancePainter;
import com.cburch.logisim.instance.InstanceState;
import com.cburch.logisim.instance.Port;
import com.cburch.logisim.instance.StdAttr;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.util.ArrayList;

/**
 * Porta ternaria de N entradas, trit a trit. Entradas nao conectadas sao ignoradas.
 * Um trit desconhecido so deixa a saida desconhecida se ele puder mudar o resultado.
 */
abstract class MultiGate extends InstanceFactory {
  enum Shape { AND, OR, XOR }

  private final Shape shape;
  private final boolean negate;
  private final String subscript;

  MultiGate(String id, String displayName, Shape shape, boolean negate, String subscript,
      String icon, Color iconColor) {
    super(id, Str.of(displayName));
    this.shape = shape;
    this.negate = negate;
    this.subscript = subscript;
    setAttributes(
        new Attribute[] {StdAttr.FACING, Attrs.TRITS, Attrs.INPUTS},
        new Object[] {Direction.EAST, 1, 2});
    setFacingAttribute(StdAttr.FACING);
    setIcon(new TextIcon(icon, iconColor));
    setPorts(ports(Direction.EAST, 1, 2));
  }

  /** Funcao da porta (sem a negacao final) sobre trits validos 0..2. */
  abstract int combine(int a, int b);

  /** Posicoes y das entradas (sem passar pelo centro quando n e par, como no Logisim). */
  static int[] inputYs(int n) {
    final var ys = new int[n];
    final var half = n / 2;
    var k = 0;
    for (var i = -half; i <= half; i++) {
      if (i == 0 && n % 2 == 0) continue;
      ys[k++] = i * 10;
    }
    return ys;
  }

  static int halfHeight(int n) {
    return Math.max(15, (n / 2) * 10 + 5);
  }

  private int bodyEnd() {
    return negate ? -10 : 0;
  }

  private static Port[] ports(Direction facing, int trits, int n) {
    final var ys = inputYs(n);
    final var ps = new Port[n + 1];
    ps[0] = Geometry.port(facing, 0, 0, Port.OUTPUT, trits);
    for (var i = 0; i < n; i++) ps[i + 1] = Geometry.port(facing, -50, ys[i], Port.INPUT, trits);
    return ps;
  }

  private static Port[] ports(Instance instance) {
    return ports(
        instance.getAttributeValue(StdAttr.FACING),
        instance.getAttributeValue(Attrs.TRITS),
        instance.getAttributeValue(Attrs.INPUTS));
  }

  /** Combina um trit de cada entrada conectada (null = nao conectada). */
  int evaluate(ArrayList<Integer> ins) {
    final var known = new ArrayList<Integer>();
    var unknowns = 0;
    for (final var t : ins) {
      if (t == Trit.ERROR) return Trit.ERROR;
      if (t == Trit.UNKNOWN) unknowns++;
      else known.add(t);
    }
    if (known.isEmpty()) return Trit.UNKNOWN;
    if (unknowns > 0) {
      // testa todas as possibilidades para os desconhecidos (ate 3^k, limitado)
      if (unknowns > 6) return Trit.UNKNOWN;
      Integer result = null;
      final var total = (int) Trit.pow3(unknowns);
      for (var m = 0; m < total; m++) {
        var x = m;
        var acc = fold(known);
        for (var k = 0; k < unknowns; k++) {
          acc = combine(acc, x % 3);
          x /= 3;
        }
        if (result == null) result = acc;
        else if (result != acc) return Trit.UNKNOWN;
      }
      return finish(result);
    }
    return finish(fold(known));
  }

  private int fold(ArrayList<Integer> known) {
    var acc = known.get(0);
    for (var i = 1; i < known.size(); i++) acc = combine(acc, known.get(i));
    return acc;
  }

  private int finish(int v) {
    return negate ? 2 - v : v;
  }

  @Override
  public Bounds getOffsetBounds(AttributeSet attrs) {
    final var h = halfHeight(attrs.getValue(Attrs.INPUTS));
    return Bounds.create(-50, -h, 50, 2 * h)
        .rotate(Direction.EAST, attrs.getValue(StdAttr.FACING), 0, 0);
  }

  @Override
  protected void configureNewInstance(Instance instance) {
    instance.addAttributeListener();
    instance.setPorts(ports(instance));
  }

  @Override
  protected void instanceAttributeChanged(Instance instance, Attribute<?> attr) {
    if (attr == StdAttr.FACING || attr == Attrs.INPUTS || attr == Attrs.TRITS) {
      instance.recomputeBounds();
      instance.setPorts(ports(instance));
    }
  }

  @Override
  public void propagate(InstanceState state) {
    final var n = state.getAttributeValue(Attrs.INPUTS);
    final var trits = state.getAttributeValue(Attrs.TRITS);
    final var vals = new int[n][];
    for (var i = 0; i < n; i++) {
      vals[i] = state.isPortConnected(i + 1) ? Trit.getAll(state.getPortValue(i + 1), trits) : null;
    }
    final var out = new int[trits];
    for (var t = 0; t < trits; t++) {
      final var ins = new ArrayList<Integer>();
      for (var i = 0; i < n; i++) if (vals[i] != null) ins.add(vals[i][t]);
      out[t] = evaluate(ins);
    }
    state.setPort(0, Trit.build(out), 1);
  }

  @Override
  public void paintInstance(InstancePainter painter) {
    final var facing = painter.getAttributeValue(StdAttr.FACING);
    final var n = painter.getAttributeValue(Attrs.INPUTS);
    final var h = halfHeight(n);
    final var loc = painter.getLocation();
    final var g = (Graphics2D) painter.getGraphics().create();
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g.translate(loc.getX(), loc.getY());
    Geometry.applyRotation(g, facing);

    final var end = bodyEnd();
    final var left = end - 40; // corpo com 40 de largura
    final var body = new Path2D.Double();
    if (shape == Shape.AND) {
      body.moveTo(left, -h);
      body.lineTo(end - 20, -h);
      body.append(new Arc2D.Double(end - 40, -h, 40, 2 * h, 90, -180, Arc2D.OPEN), true);
      body.lineTo(left, h);
      body.closePath();
    } else {
      body.moveTo(left, -h);
      body.quadTo(end - 25, -h, end, 0);
      body.quadTo(end - 25, h, left, h);
      body.quadTo(left + 12, 0, left, -h);
    }
    g.setColor(Color.WHITE);
    g.fill(body);
    g.setColor(Color.BLACK);
    g.setStroke(new BasicStroke(2f));
    g.draw(body);
    if (shape == Shape.XOR) {
      final var back = new Path2D.Double();
      back.moveTo(left - 6, -h);
      back.quadTo(left + 6, 0, left - 6, h);
      g.draw(back);
    }
    if (negate) {
      final var circle = new Ellipse2D.Double(-10, -5, 10, 10);
      g.setColor(Color.WHITE);
      g.fill(circle);
      g.setColor(Color.BLACK);
      g.draw(circle);
    }
    // fios de entrada ate o corpo
    g.setStroke(new BasicStroke(1f));
    for (final var y : inputYs(n)) {
      double xEdge = left;
      if (shape != Shape.AND) {
        final var t = 0.5 - y / (2.0 * h);
        xEdge = (1 - t) * (1 - t) * left + 2 * (1 - t) * t * (left + 12) + t * t * left;
      }
      g.drawLine(-50, y, (int) Math.round(xEdge), y);
    }
    g.dispose();

    final var c = Geometry.rotate(facing, left + (shape == Shape.AND ? 18 : 22), 0);
    TernaryText.draw(painter, loc.getX() + c[0], loc.getY() + c[1], subscript);
    painter.drawPorts();
  }
}
