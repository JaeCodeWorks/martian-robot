package org.example.domain;

import java.util.HashSet;
import java.util.Set;

/**
 * The rectangular surface of Mars, from (0, 0) up to and including its upper-right corner.
 * <p>
 * The only mutable part of the model: it remembers the scents left by lost robots, so that later robots are not
 * lost at the same grid point. Scents belong to the world, not to any robot, and last as long as the world does.
 * </p>
 */
public final class World {

  private final int maxX;
  private final int maxY;
  private final Set<Position> scents = new HashSet<>();

  /**
   * Creates a world with no scents.
   *
   * @param maxX the x-coordinate of the upper-right corner
   * @param maxY the y-coordinate of the upper-right corner
   * @throws IllegalArgumentException if either coordinate is negative
   */
  public World(int maxX, int maxY) {
    if (maxX < 0 || maxY < 0) {
      throw new IllegalArgumentException("World bounds must not be negative.");
    }
    this.maxX = maxX;
    this.maxY = maxY;
  }

  /** Returns whether {@code position} is on the world, edges included. */
  public boolean contains(Position position) {
    return position.x() >= 0 && position.x() <= maxX
        && position.y() >= 0 && position.y() <= maxY;
  }

  /** Returns whether a robot has previously been lost from {@code position}. */
  public boolean hasScent(Position position) {
    return scents.contains(position);
  }

  /**
   * Records that a robot was lost from {@code position}.
   * Leaving a scent where one already exists changes nothing.
   *
   * @param position the last position of the lost robot occupied
   * @throws IllegalArgumentException if the position is outside the grid
   */
  public void leaveScent(Position position) {
    if (!contains(position)) {
      throw new IllegalArgumentException(String.format("Unable to leave sent at (%s, %s), which is outside the world.",
              position.x(), position.y()));
    }
    scents.add(position);
  }
}
