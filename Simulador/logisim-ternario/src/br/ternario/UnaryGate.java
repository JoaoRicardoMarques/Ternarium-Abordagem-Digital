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
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;

/**
 * Porta ternaria de uma entrada definida por uma tabela verdade de 3 linhas.
 * Entrada na esquerda (x = -40), saida na ponta (x = 0), quando virada para leste.
 */
abstract class UnaryGate extends InstanceFactory {
  private final int[] table;
  private final String symbol;

  private final boolean bubble;

  UnaryGate(String id, String displayName, String symbol, int[] table, Color iconColor) {
    this(id, displayName, symbol, table, iconColor, true);
  }

  UnaryGate(
      String id, String displayName, String symbol, int[] table, Color iconColor, boolean bubble) {
    super(id, Str.of(displayName));
    this.bubble = bubble;
    this.table = table.clone();
    this.symbol = symbol;
    setAttributes(
        new Attribute[] {StdAttr.FACING, Attrs.TRITS}, new Object[] {Direction.EAST, 1});
    setFacingAttribute(StdAttr.FACING);
    setIcon(new TextIcon("T" + symbol, iconColor));
    setPorts(ports(Direction.EAST, 1));
  }

  private static Port[] ports(Direction facing, int trits) {
    return new Port[] {
      Geometry.port(facing, 0, 0, Port.OUTPUT, trits),
      Geometry.port(facing, -40, 0, Port.INPUT, trits)
    };
  }

  private static Port[] ports(Instance instance) {
    return ports(
        instance.getAttributeValue(StdAttr.FACING), instance.getAttributeValue(Attrs.TRITS));
  }

  /** Aplica a tabela verdade (util tambem para testes). */
  int apply(int in) {
    if (in < 0) return in; // desconhecido ou erro se propagam
    return table[in];
  }

  @Override
  public Bounds getOffsetBounds(AttributeSet attrs) {
    return Bounds.create(-40, -15, 40, 30).rotate(Direction.EAST, attrs.getValue(StdAttr.FACING), 0, 0);
  }

  @Override
  protected void configureNewInstance(Instance instance) {
    instance.addAttributeListener();
    instance.setPorts(ports(instance));
  }

  @Override
  protected void instanceAttributeChanged(Instance instance, Attribute<?> attr) {
    if (attr == StdAttr.FACING || attr == Attrs.TRITS) {
      instance.recomputeBounds();
      instance.setPorts(ports(instance));
    }
  }

  @Override
  public void propagate(InstanceState state) {
    final var n = state.getAttributeValue(Attrs.TRITS);
    final var in = Trit.getAll(state.getPortValue(1), n);
    final var out = new int[n];
    for (var i = 0; i < n; i++) out[i] = apply(in[i]);
    state.setPort(0, Trit.build(out), 1);
  }

  @Override
  public void paintInstance(InstancePainter painter) {
    final var facing = painter.getAttributeValue(StdAttr.FACING);
    final var loc = painter.getLocation();
    final var g = (Graphics2D) painter.getGraphics().create();
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g.translate(loc.getX(), loc.getY());
    Geometry.applyRotation(g, facing);

    final var body = new Path2D.Double();
    body.moveTo(-40, -15);
    body.lineTo(bubble ? -10 : 0, 0);
    body.lineTo(-40, 15);
    body.closePath();
    g.setColor(Color.WHITE);
    g.fill(body);
    g.setColor(Color.BLACK);
    g.setStroke(new BasicStroke(2f));
    g.draw(body);
    if (bubble) {
      final var circle = new Ellipse2D.Double(-10, -5, 10, 10);
      g.setColor(Color.WHITE);
      g.fill(circle);
      g.setColor(Color.BLACK);
      g.draw(circle);
    }
    g.dispose();

    // "T" (ternaria) + letra do tipo, sempre na horizontal
    final var c = Geometry.rotate(facing, -30, 0);
    TernaryText.draw(painter, loc.getX() + c[0], loc.getY() + c[1], symbol);
    painter.drawPorts();
  }
}
