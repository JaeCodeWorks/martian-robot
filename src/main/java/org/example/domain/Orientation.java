package org.example.domain;

/**
 * The four compass directions a robot can face.
 *
 * <p>
 * Declared in clockwise order (N, E, S, W) so turning is just index arithmetic.
 * North is +y, as the brief defines it: (x, y) to (x, y + 1).
 * </p>
 */
public enum Orientation {

  N(0, 1),
  E(1, 0),
  S(0, -1),
  W(-1, 0);

  private static final Orientation[] CLOCKWISE = values();

  private final int dx;
  private final int dy;

  Orientation(int dx, int dy) {
    this.dx = dx;
    this.dy = dy;
  }

  /** Change in x for one step forward. */
  public int getDx() {
    return dx;
  }

  /** Change in y for one step forward. */
  public int getDy() {
    return dy;
  }

  /** Orientation after a 90 degree turn to the left. */
  public Orientation left() {
    return CLOCKWISE[(ordinal() + CLOCKWISE.length - 1) % CLOCKWISE.length];
  }

  /** Orientation after a 90 degree turn to the right. */
  public Orientation right() {
    return CLOCKWISE[(ordinal() + 1) % CLOCKWISE.length];
  }
}
