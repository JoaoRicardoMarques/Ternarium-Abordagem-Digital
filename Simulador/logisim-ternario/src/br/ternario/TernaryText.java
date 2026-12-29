package br.ternario;

import com.cburch.logisim.instance.InstancePainter;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Desenha a marca "T" das portas ternarias, com um indice opcional (ex.: T com P, N ou S). */
final class TernaryText {
  private TernaryText() {}

  static void draw(InstancePainter painter, int cx, int cy, String subscript) {
    final var g = (Graphics2D) painter.getGraphics().create();
    g.setRenderingHint(
        RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    g.setColor(Color.BLACK);
    final var big = new Font(Font.SANS_SERIF, Font.BOLD, 12);
    final var small = new Font(Font.SANS_SERIF, Font.BOLD, 8);
    g.setFont(big);
    final var fmBig = g.getFontMetrics();
    final var wT = fmBig.stringWidth("T");
    var wSub = 0;
    if (subscript != null && !subscript.isEmpty()) {
      g.setFont(small);
      wSub = g.getFontMetrics().stringWidth(subscript);
    }
    final var x0 = cx - (wT + wSub) / 2;
    final var base = cy + fmBig.getAscent() / 2 - 1;
    g.setFont(big);
    g.drawString("T", x0, base);
    if (wSub > 0) {
      g.setFont(small);
      g.drawString(subscript, x0 + wT, base + 2);
    }
    g.dispose();
  }
}
