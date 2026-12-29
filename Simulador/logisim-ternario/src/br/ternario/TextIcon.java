package br.ternario;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.Icon;

/** Icone simples 16x16 com um texto curto, usado na arvore de ferramentas. */
final class TextIcon implements Icon {
  private final String text;
  private final Color background;

  TextIcon(String text, Color background) {
    this.text = text;
    this.background = background;
  }

  @Override
  public int getIconWidth() {
    return 16;
  }

  @Override
  public int getIconHeight() {
    return 16;
  }

  @Override
  public void paintIcon(Component c, Graphics g0, int x, int y) {
    final var g = (Graphics2D) g0.create();
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g.setRenderingHint(
        RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    g.setColor(background);
    g.fillRoundRect(x, y, 15, 15, 4, 4);
    g.setColor(Color.BLACK);
    g.setStroke(new BasicStroke(1f));
    g.drawRoundRect(x, y, 15, 15, 4, 4);
    final var size = text.length() <= 1 ? 11 : (text.length() == 2 ? 9 : 7);
    g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, size));
    final var fm = g.getFontMetrics();
    g.drawString(text, x + 8 - fm.stringWidth(text) / 2, y + 8 + fm.getAscent() / 2 - 1);
    g.dispose();
  }
}
