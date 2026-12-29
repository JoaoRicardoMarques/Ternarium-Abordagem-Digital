package br.ternario;

import com.cburch.logisim.data.Direction;
import com.cburch.logisim.instance.Port;
import java.awt.Graphics2D;

/** Ajuda a desenhar e posicionar portas escritas "olhando para leste" em qualquer direcao. */
final class Geometry {
  private Geometry() {}

  /** Gira o ponto (x, y), dado para direcao leste, para a direcao pedida. */
  static int[] rotate(Direction facing, int x, int y) {
    if (facing == Direction.SOUTH) return new int[] {-y, x};
    if (facing == Direction.WEST) return new int[] {-x, -y};
    if (facing == Direction.NORTH) return new int[] {y, -x};
    return new int[] {x, y};
  }

  static Port port(Direction facing, int x, int y, String type) {
    return port(facing, x, y, type, 1);
  }

  static Port port(Direction facing, int x, int y, String type, int trits) {
    final var p = rotate(facing, x, y);
    return new Port(p[0], p[1], type, Trit.width(trits));
  }

  static void applyRotation(Graphics2D g, Direction facing) {
    if (facing == Direction.SOUTH) g.rotate(Math.PI / 2);
    else if (facing == Direction.WEST) g.rotate(Math.PI);
    else if (facing == Direction.NORTH) g.rotate(-Math.PI / 2);
  }
}
