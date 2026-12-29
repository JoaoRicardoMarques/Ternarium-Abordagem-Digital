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

/** Pino de saida ternario de 1 a 32 trits: mostra cada trit com a cor do valor. */
public class OutputPin extends InstanceFactory {
  public OutputPin() {
    super("Ternary Output", Str.of("Pino de saída ternário"));
    setAttributes(
        new Attribute[] {
          StdAttr.FACING, Attrs.TRITS, StdAttr.LABEL, StdAttr.LABEL_LOC, StdAttr.LABEL_FONT
        },
        new Object[] {Direction.WEST, 1, "", Direction.EAST, StdAttr.DEFAULT_LABEL_FONT});
    setFacingAttribute(StdAttr.FACING);
    setIcon(new TextIcon("2", Trit.COLOR_2));
    setPorts(new Port[] {new Port(0, 0, Port.INPUT, Trit.width(1))});
  }

  @Override
  public Bounds getOffsetBounds(AttributeSet attrs) {
    // virado para oeste = entrada no lado esquerdo
    final var len = TritCell.length(attrs.getValue(Attrs.TRITS));
    return Bounds.create(-len, -10, len, 20)
        .rotate(Direction.EAST, attrs.getValue(StdAttr.FACING), 0, 0);
  }

  private static void configure(Instance instance) {
    instance.setPorts(new Port[] {
      new Port(0, 0, Port.INPUT, Trit.width(instance.getAttributeValue(Attrs.TRITS)))
    });
    instance.computeLabelTextField(Instance.AVOID_RIGHT);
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
    // so exibe; o desenho le o valor da porta
  }

  @Override
  public void paintInstance(InstancePainter painter) {
    final var n = painter.getAttributeValue(Attrs.TRITS);
    final var v = painter.getShowState() ? Trit.getAll(painter.getPortValue(0), n) : new int[n];
    TritCell.paint(painter, painter.getBounds(), v, true);
    painter.drawLabel();
    painter.drawPorts();
  }
}
