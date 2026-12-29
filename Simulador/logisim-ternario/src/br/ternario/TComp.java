package br.ternario;

import com.cburch.logisim.data.Attribute;
import com.cburch.logisim.data.AttributeSet;
import com.cburch.logisim.data.BitWidth;
import com.cburch.logisim.data.Bounds;
import com.cburch.logisim.data.Direction;
import com.cburch.logisim.instance.Instance;
import com.cburch.logisim.instance.InstanceFactory;
import com.cburch.logisim.instance.InstancePainter;
import com.cburch.logisim.instance.Port;
import com.cburch.logisim.instance.StdAttr;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

/**
 * Base dos componentes ternarios "de caixa": o desenho e as portas sao descritos como se o
 * componente estivesse virado para leste, e a classe gira tudo conforme o atributo Facing.
 */
abstract class TComp extends InstanceFactory {
  /** Porta descrita em coordenadas "leste". bits = largura em bits. */
  record P(int x, int y, String type, int bits) {}

  TComp(String id, String displayName, String icon, Color iconColor,
      Attribute<?>[] attrs, Object[] defaults) {
    super(id, Str.of(displayName));
    final var a = new Attribute<?>[attrs.length + 1];
    final var d = new Object[defaults.length + 1];
    a[0] = StdAttr.FACING;
    d[0] = Direction.EAST;
    System.arraycopy(attrs, 0, a, 1, attrs.length);
    System.arraycopy(defaults, 0, d, 1, defaults.length);
    setAttributes(a, d);
    setFacingAttribute(StdAttr.FACING);
    setIcon(new TextIcon(icon, iconColor));
  }

  abstract Bounds eastBounds(AttributeSet attrs);

  abstract List<P> eastPorts(AttributeSet attrs);

  /** Desenha em coordenadas leste (o Graphics ja esta transladado e girado). */
  abstract void paintEast(Graphics2D g, InstancePainter painter, AttributeSet attrs);

  /** Textos (sempre na horizontal), em coordenadas leste. */
  void paintText(InstancePainter painter, AttributeSet attrs) {}

  static Direction facing(AttributeSet attrs) {
    final var f = attrs.getValue(StdAttr.FACING);
    return f == null ? Direction.EAST : f;
  }

  @Override
  public Bounds getOffsetBounds(AttributeSet attrs) {
    return eastBounds(attrs).rotate(Direction.EAST, facing(attrs), 0, 0);
  }

  Port[] ports(AttributeSet attrs) {
    final var f = facing(attrs);
    final var ps = eastPorts(attrs);
    final var out = new Port[ps.size()];
    for (var i = 0; i < out.length; i++) {
      final var p = ps.get(i);
      final var r = Geometry.rotate(f, p.x(), p.y());
      out[i] = new Port(r[0], r[1], p.type(), BitWidth.create(p.bits()));
    }
    return out;
  }

  @Override
  protected void configureNewInstance(Instance instance) {
    instance.addAttributeListener();
    instance.setPorts(ports(instance.getAttributeSet()));
  }

  @Override
  protected void instanceAttributeChanged(Instance instance, Attribute<?> attr) {
    instance.recomputeBounds();
    instance.setPorts(ports(instance.getAttributeSet()));
    instance.fireInvalidated();
  }

  @Override
  public void paintInstance(InstancePainter painter) {
    final var attrs = painter.getAttributeSet();
    final var loc = painter.getLocation();
    final var g = (Graphics2D) painter.getGraphics().create();
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g.translate(loc.getX(), loc.getY());
    Geometry.applyRotation(g, facing(attrs));
    g.setStroke(new BasicStroke(2f));
    g.setColor(Color.BLACK);
    paintEast(g, painter, attrs);
    g.dispose();
    paintText(painter, attrs);
    painter.drawPorts();
  }

  /** Escreve um texto centralizado no ponto (ex, ey) dado em coordenadas leste. */
  static void text(InstancePainter painter, int ex, int ey, String s, int size, Color color) {
    final var attrs = painter.getAttributeSet();
    final var loc = painter.getLocation();
    final var c = Geometry.rotate(facing(attrs), ex, ey);
    final var g = (Graphics2D) painter.getGraphics().create();
    g.setRenderingHint(
        RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    g.setColor(color);
    g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, size));
    final var fm = g.getFontMetrics();
    g.drawString(s, loc.getX() + c[0] - fm.stringWidth(s) / 2,
        loc.getY() + c[1] + fm.getAscent() / 2 - 1);
    g.dispose();
  }

  static void text(InstancePainter painter, int ex, int ey, String s, int size) {
    text(painter, ex, ey, s, size, Color.BLACK);
  }

  /** Caixa retangular branca com contorno, em coordenadas leste. */
  static void box(Graphics2D g, int x, int y, int w, int h) {
    g.setColor(Color.WHITE);
    g.fillRect(x, y, w, h);
    g.setColor(Color.BLACK);
    g.drawRect(x, y, w, h);
  }

  static List<P> list(P... ps) {
    return new ArrayList<>(List.of(ps));
  }

  /** Converte trits (indice 0 = menos significativo) em texto, mais significativo primeiro. */
  static String str(int[] t) {
    final var sb = new StringBuilder();
    for (var i = t.length - 1; i >= 0; i--) sb.append(Trit.text(t[i]));
    return sb.toString();
  }

  /** Converte texto ternario ("0121") em trits; caracteres invalidos viram 0. */
  static int[] parse(String s, int n) {
    final var r = new int[n];
    if (s == null) return r;
    s = s.trim();
    for (var i = 0; i < n && i < s.length(); i++) {
      final var c = s.charAt(s.length() - 1 - i);
      r[i] = (c >= '0' && c <= '2') ? c - '0' : 0;
    }
    return r;
  }
}
