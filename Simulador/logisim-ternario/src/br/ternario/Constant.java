package br.ternario;

import com.cburch.logisim.data.Attribute;
import com.cburch.logisim.data.AttributeSet;
import com.cburch.logisim.data.Attributes;
import com.cburch.logisim.data.Bounds;
import com.cburch.logisim.instance.InstancePainter;
import com.cburch.logisim.instance.InstanceState;
import com.cburch.logisim.instance.Port;
import java.awt.Graphics2D;
import java.util.List;

/** Constante ternaria com varios trits. Valor escrito em base 3, ex.: "2101". */
public class Constant extends TComp {
  static final Attribute<String> VALUE =
      Attributes.forString("trit", Str.of("Valor (base 3, ex.: 2101)"));

  public Constant() {
    super("Ternary Constant", "Constante ternária", "K", Trit.COLOR_0,
        new Attribute<?>[] {Attrs.TRITS, VALUE}, new Object[] {1, "2"});
  }

  static int[] value(AttributeSet a) {
    return parse(a.getValue(VALUE), a.getValue(Attrs.TRITS));
  }

  @Override
  Bounds eastBounds(AttributeSet a) {
    final var w = 6 + 8 * a.getValue(Attrs.TRITS);
    return Bounds.create(-w, -8, w, 16);
  }

  @Override
  List<P> eastPorts(AttributeSet a) {
    return list(new P(0, 0, Port.OUTPUT, 2 * a.getValue(Attrs.TRITS)));
  }

  @Override
  void paintEast(Graphics2D g, InstancePainter painter, AttributeSet a) {
    final var v = value(a);
    final var w = 6 + 8 * v.length;
    g.setColor(v.length == 1 ? Trit.color(v[0]) : java.awt.Color.WHITE);
    g.fillRect(-w, -8, w, 16);
    g.setColor(java.awt.Color.BLACK);
    g.drawRect(-w, -8, w, 16);
  }

  @Override
  void paintText(InstancePainter painter, AttributeSet a) {
    final var v = value(a);
    final var w = 6 + 8 * v.length;
    text(painter, -w / 2, 0, str(v), 12,
        v.length == 1 && v[0] == 2 ? java.awt.Color.WHITE : java.awt.Color.BLACK);
  }

  @Override
  public void propagate(InstanceState state) {
    state.setPort(0, Trit.build(value(state.getAttributeSet())), 1);
  }
}
