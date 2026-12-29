package br.ternario;

import com.cburch.logisim.data.Bounds;
import com.cburch.logisim.instance.InstancePainter;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Desenha os pinos ternarios: uma "casinha" colorida por trit, com o simbolo 0, 1, 2, ? ou E. */
final class TritCell {
  private TritCell() {}

  /** Largura do corpo do pino, ao longo da fileira de digitos, para n trits. */
  static int length(int n) {
    return n == 1 ? 20 : 10 * n + 10;
  }

  /** Indice (0 = digito da esquerda/de cima) do digito sob o ponto, ou -1. */
  static int digitAt(Bounds b, int n, int x, int y) {
    if (n == 1) return 0;
    final var horizontal = b.getWidth() >= b.getHeight();
    final var pos = horizontal ? x - b.getX() - 5 : y - b.getY() - 5;
    final var k = pos / 10;
    return pos < 0 || k >= n ? -1 : k;
  }

  /** v: trits com indice 0 = menos significativo; o mais significativo fica a esquerda/em cima. */
  static void paint(InstancePainter painter, Bounds b, int[] v, boolean round) {
    final var g = (Graphics2D) painter.getGraphics().create();
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g.setRenderingHint(
        RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    final var n = v.length;
    final int x = b.getX();
    final int y = b.getY();
    final int w = b.getWidth();
    final int h = b.getHeight();
    final var arc = round ? 12 : 0;
    if (n == 1) {
      g.setColor(Trit.color(v[0]));
      g.fillRoundRect(x, y, w, h, arc, arc);
    } else {
      g.setColor(Color.WHITE);
      g.fillRoundRect(x, y, w, h, arc, arc);
    }
    g.setColor(Color.BLACK);
    g.setStroke(new BasicStroke(2f));
    g.drawRoundRect(x, y, w, h, arc, arc);
    if (n == 1) {
      digit(g, x, y, w, h, v[0], 14);
    } else {
      final var horizontal = w >= h;
      g.setStroke(new BasicStroke(1f));
      for (var k = 0; k < n; k++) {
        final var t = v[n - 1 - k];
        final int cx = horizontal ? x + 5 + 10 * k : x + 3;
        final int cy = horizontal ? y + 3 : y + 5 + 10 * k;
        final int cw = horizontal ? 10 : w - 6;
        final int ch = horizontal ? h - 6 : 10;
        g.setColor(Trit.color(t));
        g.fillRect(cx, cy, cw, ch);
        g.setColor(Color.DARK_GRAY);
        g.drawRect(cx, cy, cw, ch);
        digit(g, cx, cy, cw, ch, t, horizontal ? 11 : 9);
      }
    }
    g.dispose();
  }

  private static void digit(Graphics2D g, int x, int y, int w, int h, int t, int size) {
    final var text = Trit.text(t);
    g.setFont(new Font(Font.MONOSPACED, Font.BOLD, size));
    g.setColor(t == 2 || t == Trit.ERROR ? Color.WHITE : Color.BLACK);
    final var fm = g.getFontMetrics();
    g.drawString(text, x + (w - fm.stringWidth(text)) / 2, y + (h + fm.getAscent()) / 2 - 2);
  }
}
