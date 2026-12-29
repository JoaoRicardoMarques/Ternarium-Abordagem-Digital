package br.ternario;

import com.cburch.logisim.data.Attribute;
import com.cburch.logisim.data.AttributeSet;
import com.cburch.logisim.data.Bounds;
import com.cburch.logisim.data.Direction;
import com.cburch.logisim.instance.Instance;
import com.cburch.logisim.instance.InstanceFactory;
import com.cburch.logisim.instance.InstancePainter;
import com.cburch.logisim.instance.InstancePoker;
import com.cburch.logisim.instance.InstanceState;
import com.cburch.logisim.instance.Port;
import com.cburch.logisim.instance.StdAttr;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;

/**
 * Pino de entrada ternario de 1 a 32 trits. Com a maozinha, clicar num digito faz
 * 0 -> 1 -> 2 -> 0. Digitar 0, 1 ou 2 empurra o digito pela direita (como numa calculadora).
 */
public class InputPin extends InstanceFactory {
  public static class Poker extends InstancePoker {
    @Override
    public void mouseReleased(InstanceState state, MouseEvent e) {
      final var n = state.getAttributeValue(Attrs.TRITS);
      final var k = TritCell.digitAt(state.getInstance().getBounds(), n, e.getX(), e.getY());
      if (k < 0) return;
      final var v = get(state).clone();
      final var i = n - 1 - k;
      v[i] = (v[i] + 1) % 3;
      set(state, v);
    }

    @Override
    public void keyTyped(InstanceState state, KeyEvent e) {
      final var c = e.getKeyChar();
      if (c < '0' || c > '2') return;
      final var old = get(state);
      final var v = new int[old.length];
      for (var i = v.length - 1; i > 0; i--) v[i] = old[i - 1];
      v[0] = c - '0';
      set(state, v);
    }
  }

  static int[] get(InstanceState state) {
    final var n = state.getAttributeValue(Attrs.TRITS);
    var d = (TritState) state.getData();
    if (d == null || d.value.length != n) {
      final var nd = new TritState(n);
      if (d != null) System.arraycopy(d.value, 0, nd.value, 0, Math.min(n, d.value.length));
      d = nd;
      state.setData(d);
    }
    return d.value;
  }

  static void set(InstanceState state, int[] v) {
    get(state);
    ((TritState) state.getData()).value = v;
    state.fireInvalidated();
  }

  public InputPin() {
    super("Ternary Input", Str.of("Pino de entrada ternário"));
    setAttributes(
        new Attribute[] {
          StdAttr.FACING, Attrs.TRITS, StdAttr.LABEL, StdAttr.LABEL_LOC, StdAttr.LABEL_FONT
        },
        new Object[] {Direction.EAST, 1, "", Direction.WEST, StdAttr.DEFAULT_LABEL_FONT});
    setFacingAttribute(StdAttr.FACING);
    setIcon(new TextIcon("2", Trit.COLOR_1));
    setPorts(new Port[] {new Port(0, 0, Port.OUTPUT, Trit.width(1))});
    setInstancePoker(Poker.class);
  }

  @Override
  public Bounds getOffsetBounds(AttributeSet attrs) {
    final var len = TritCell.length(attrs.getValue(Attrs.TRITS));
    return Bounds.create(-len, -10, len, 20)
        .rotate(Direction.EAST, attrs.getValue(StdAttr.FACING), 0, 0);
  }

  private static void configure(Instance instance) {
    instance.setPorts(new Port[] {
      new Port(0, 0, Port.OUTPUT, Trit.width(instance.getAttributeValue(Attrs.TRITS)))
    });
    instance.computeLabelTextField(Instance.AVOID_LEFT);
  }

  @Override
  protected void configureNewInstance(Instance instance) {
    instance.addAttributeListener();
    configure(instance);
  }

  @Override
  protected void instanceAttributeChanged(Instance instance, Attribute<?> attr) {
    if (attr == StdAttr.FACING || attr == StdAttr.LABEL_LOC || attr == Attrs.TRITS) {
      instance.recomputeBounds();
      configure(instance);
      instance.fireInvalidated();
    }
  }

  @Override
  public void propagate(InstanceState state) {
    state.setPort(0, Trit.build(get(state)), 1);
  }

  @Override
  public void paintInstance(InstancePainter painter) {
    final var n = painter.getAttributeValue(Attrs.TRITS);
    final var v = painter.getShowState() ? get(painter) : new int[n];
    TritCell.paint(painter, painter.getBounds(), v, false);
    painter.drawLabel();
    painter.drawPorts();
  }
}
