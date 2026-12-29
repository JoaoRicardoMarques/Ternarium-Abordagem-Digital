package br.ternario;

import com.cburch.logisim.data.Attribute;
import com.cburch.logisim.data.AttributeSet;
import com.cburch.logisim.data.Attributes;
import com.cburch.logisim.data.Value;
import com.cburch.logisim.instance.InstanceState;
import com.cburch.logisim.instance.Port;
import java.util.List;

/**
 * Conversor ternario → binario: le o numero em base 3 e entrega o mesmo valor em binario
 * (para usar com os componentes binarios do Logisim, como display hexadecimal e teclado).
 */
public class ToBinary extends Arith {
  static final Attribute<Integer> BITS =
      Attributes.forIntegerRange("bits", Str.of("Bits de saída"), 1, 64);

  public ToBinary() {
    super("Ternary to Binary", "Conversor ternário → binário", "3→2",
        new Attribute<?>[] {Attrs.TRITS, BITS}, new Object[] {4, 7});
  }

  @Override
  List<P> eastPorts(AttributeSet a) {
    return list(new P(0, 0, Port.OUTPUT, a.getValue(BITS)),
        new P(-40, 0, Port.INPUT, 2 * n(a)));
  }

  @Override
  public void propagate(InstanceState s) {
    final var n = n(s.getAttributeSet());
    final var bits = s.getAttributeValue(BITS);
    final var x = read(s, 1, n);
    if (x == null) {
      final var w = bad(s, n, 1);
      final var bw = com.cburch.logisim.data.BitWidth.create(bits);
      s.setPort(0, w == Trit.ERROR ? Value.createError(bw) : Value.createUnknown(bw), n + 2);
      return;
    }
    s.setPort(0, Value.createKnown(bits, x.longValue()), n + 2);
  }
}
