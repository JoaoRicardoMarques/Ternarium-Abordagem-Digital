package br.ternario;

import com.cburch.logisim.data.Attribute;
import com.cburch.logisim.data.AttributeSet;
import com.cburch.logisim.data.Value;
import com.cburch.logisim.instance.InstanceState;
import com.cburch.logisim.instance.Port;
import java.math.BigInteger;
import java.util.List;

/** Conversor binario → ternario: le um numero binario (sem sinal) e entrega em base 3. */
public class FromBinary extends Arith {
  public FromBinary() {
    super("Binary to Ternary", "Conversor binário → ternário", "2→3",
        new Attribute<?>[] {ToBinary.BITS, Attrs.TRITS}, new Object[] {8, 6});
  }

  @Override
  List<P> eastPorts(AttributeSet a) {
    return list(new P(0, 0, Port.OUTPUT, 2 * n(a)),
        new P(-40, 0, Port.INPUT, a.getValue(ToBinary.BITS)));
  }

  @Override
  public void propagate(InstanceState s) {
    final var n = n(s.getAttributeSet());
    final Value v = s.getPortValue(1);
    if (v.isErrorValue()) {
      outBad(s, 0, Trit.ERROR, n);
    } else if (!v.isFullyDefined()) {
      outBad(s, 0, Trit.UNKNOWN, n);
    } else {
      var x = BigInteger.valueOf(v.toLongValue());
      if (x.signum() < 0) x = x.add(BigInteger.ONE.shiftLeft(64));
      out(s, 0, x, n);
    }
  }
}
