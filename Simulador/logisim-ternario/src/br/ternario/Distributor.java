package br.ternario;

import com.cburch.logisim.data.Attribute;
import com.cburch.logisim.data.AttributeSet;
import com.cburch.logisim.data.Attributes;
import com.cburch.logisim.data.Bounds;
import com.cburch.logisim.instance.InstancePainter;
import com.cburch.logisim.instance.InstanceState;
import com.cburch.logisim.instance.Port;
import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.util.List;

/**
 * Distribuidor de trits (o "Splitter" ternario). A ponta unica fica em (0,0) e os bracos saem
 * para baixo, como no Splitter do Logisim. O braco de cima leva os trits mais baixos.
 *
 * <p>No modo "separar" o barramento entra pela ponta unica e sai dividido nos bracos; no modo
 * "juntar" os bracos entram e o barramento sai pela ponta unica.
 */
public class Distributor extends TComp {
  static final Attribute<Integer> FANOUT =
      Attributes.forIntegerRange("fanout", Str.of("Número de braços"), 1, 32);
  static final String[] MODES = {"separar", "juntar"};
  static final Attribute<String> MODE = Attributes.forOption("direction", Str.of("Direção"), MODES);
  static final Attribute<String> ARMS =
      Attributes.forString("arms", Str.of("Trits por braço (vazio = automático, ex.: 2 1 1)"));

  public Distributor() {
    super("Ternary Distributor", "Distribuidor de trits", "<", Trit.COLOR_1,
        new Attribute<?>[] {Attrs.TRITS, FANOUT, MODE, ARMS}, new Object[] {4, 4, "separar", ""});
  }

  /** Quantos trits vai em cada braco (soma = trits do barramento). */
  static int[] arms(AttributeSet a) {
    final var n = a.getValue(Attrs.TRITS);
    final var spec = a.getValue(ARMS);
    if (spec != null && !spec.isBlank()) {
      try {
        final var parts = spec.trim().split("[\\s,;]+");
        final var r = new int[parts.length];
        var sum = 0;
        for (var i = 0; i < parts.length; i++) {
          r[i] = Integer.parseInt(parts[i]);
          if (r[i] < 1) throw new NumberFormatException();
          sum += r[i];
        }
        if (sum == n && r.length <= 32) return r;
      } catch (NumberFormatException e) {
        // texto invalido: usa a divisao automatica
      }
    }
    final var f = Math.min(a.getValue(FANOUT), n);
    final var r = new int[f];
    for (var i = 0; i < f; i++) r[i] = n / f + (i < n % f ? 1 : 0);
    return r;
  }

  static int armY(int count, int i) {
    return count == 1 ? 0 : 10 * (i + 1);
  }

  private static boolean split(AttributeSet a) {
    return !"juntar".equals(a.getValue(MODE));
  }

  @Override
  Bounds eastBounds(AttributeSet a) {
    final var f = arms(a).length;
    return Bounds.create(0, -5, 20, (f == 1 ? 0 : 10 * f) + 10);
  }

  @Override
  List<P> eastPorts(AttributeSet a) {
    final var r = arms(a);
    final var s = split(a);
    final var ps = list(new P(0, 0, s ? Port.INPUT : Port.OUTPUT, 2 * a.getValue(Attrs.TRITS)));
    for (var i = 0; i < r.length; i++) {
      ps.add(new P(20, armY(r.length, i), s ? Port.OUTPUT : Port.INPUT, 2 * r[i]));
    }
    return ps;
  }

  @Override
  void paintEast(Graphics2D g, InstancePainter painter, AttributeSet a) {
    final var f = arms(a).length;
    g.setStroke(new BasicStroke(3f));
    if (f == 1) {
      g.drawLine(0, 0, 20, 0);
      return;
    }
    g.drawLine(0, 0, 10, 10);
    g.drawLine(10, 10, 10, 10 * f);
    g.setStroke(new BasicStroke(1f));
    for (var i = 0; i < f; i++) g.drawLine(10, armY(f, i), 20, armY(f, i));
  }

  @Override
  void paintText(InstancePainter painter, AttributeSet a) {
    final var r = arms(a);
    if (r.length == 1) return;
    var lo = 0;
    for (var i = 0; i < r.length; i++) {
      final var hi = lo + r[i] - 1;
      text(painter, 16, armY(r.length, i) - 4, lo == hi ? "" + lo : lo + "-" + hi, 6);
      lo = hi + 1;
    }
  }

  @Override
  public void propagate(InstanceState state) {
    final var a = state.getAttributeSet();
    final var n = a.getValue(Attrs.TRITS);
    final var r = arms(a);
    if (split(a)) {
      final var in = Trit.getAll(state.getPortValue(0), n);
      var lo = 0;
      for (var i = 0; i < r.length; i++) {
        final var part = new int[r[i]];
        System.arraycopy(in, lo, part, 0, r[i]);
        state.setPort(i + 1, Trit.build(part), 1);
        lo += r[i];
      }
    } else {
      final var out = new int[n];
      var lo = 0;
      for (var i = 0; i < r.length; i++) {
        final var part = Trit.getAll(state.getPortValue(i + 1), r[i]);
        System.arraycopy(part, 0, out, lo, r[i]);
        lo += r[i];
      }
      state.setPort(0, Trit.build(out), 1);
    }
  }
}
